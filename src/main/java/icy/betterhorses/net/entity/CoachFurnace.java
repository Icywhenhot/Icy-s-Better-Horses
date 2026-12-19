package icy.betterhorses.net.entity;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CoachFurnace {

    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int RESULT = 2;
    private static final int DEFAULT_COOK = 200;
    private final HorseCartEntity cart;

    private final Items items = new Items();
    private final Map<ResourceKey<Recipe<?>>, Integer> used = new HashMap<>();

    public final class Items extends SimpleContainer {

        Items() {
            super(3);
        }

        public CoachFurnace furnace() {
            return CoachFurnace.this;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            CoachFurnace.this.dirty = true;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            boolean same = !stack.isEmpty() && ItemStack.isSameItemSameComponents(this.getItem(slot), stack);
            super.setItem(slot, stack);
            if (slot == INPUT && !same) {
                CoachFurnace.this.cookProgress = 0;
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return cart.hasFurnace(CoachFurnace.this) && cart.mayKeepMenuOpen(player);
        }
    }
    private int litTime;
    private int litDuration;
    private int cookProgress;
    private int cookTotal = DEFAULT_COOK;
    private boolean dirty;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> litTime;
                case 1 -> litDuration;
                case 2 -> cookProgress;
                default -> cookTotal;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> litTime = value;
                case 1 -> litDuration = value;
                case 2 -> cookProgress = value;
                default -> cookTotal = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    CoachFurnace(HorseCartEntity cart) {
        this.cart = cart;
    }

    public Items items() {
        return this.items;
    }

    public ContainerData data() {
        return this.data;
    }

    boolean lit() {
        return this.litTime > 0;
    }

    boolean takeDirty() {
        boolean was = this.dirty;
        this.dirty = false;
        return was;
    }

    void tick(ServerLevel level) {
        boolean wasLit = this.lit();
        if (this.lit()) {
            this.litTime--;
        }
        ItemStack input = this.items.getItem(INPUT);
        ItemStack fuel = this.items.getItem(FUEL);
        if (this.lit() || !fuel.isEmpty() && !input.isEmpty()) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(input);
            RecipeHolder<? extends AbstractCookingRecipe> recipe = input.isEmpty() ? null
                    : level.recipeAccess().getRecipeFor(RecipeType.SMELTING, recipeInput, level).orElse(null);
            ItemStack result = recipe == null ? ItemStack.EMPTY : recipe.value().assemble(recipeInput);
            boolean canBurn = this.canBurn(result);
            if (!this.lit() && canBurn) {
                this.litTime = this.burnTime(level, fuel);
                this.litDuration = this.litTime;
                if (this.lit()) {
                    ItemStackTemplate remainder = fuel.getItem().getCraftingRemainder();
                    fuel.shrink(1);
                    if (fuel.isEmpty() && remainder != null) {
                        this.items.setItem(FUEL, remainder.create());
                    }
                    this.dirty = true;
                }
            }
            if (this.lit() && canBurn) {
                this.cookTotal = recipe.value().cookingTime();
                this.cookProgress++;
                if (this.cookProgress >= this.cookTotal) {
                    this.cookProgress = 0;
                    this.burn(result);
                    this.used.merge(recipe.id(), 1, Integer::sum);
                }
            } else {
                this.cookProgress = 0;
            }
        } else if (this.cookProgress > 0) {
            this.cookProgress = Math.max(0, this.cookProgress - 2);
        }
        if (wasLit != this.lit()) {
            this.dirty = true;
        }
    }

    private int burnTime(ServerLevel level, ItemStack fuel) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, Blocks.FURNACE.defaultBlockState())
                .withParameter(LootContextParams.ORIGIN, this.cart.position())
                .withParameter(LootContextParams.TOOL, fuel)
                .create(LootContextParamSets.BLOCK);
        return ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime,
                new LootContext.Builder(params).create(Optional.empty()), 0);
    }

    private boolean canBurn(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        ItemStack out = this.items.getItem(RESULT);
        if (out.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(out, result)
                && out.getCount() + result.getCount() <= Math.min(this.items.getMaxStackSize(), out.getMaxStackSize());
    }

    private void burn(ItemStack result) {
        ItemStack out = this.items.getItem(RESULT);
        if (out.isEmpty()) {
            this.items.setItem(RESULT, result.copy());
        } else {
            out.grow(result.getCount());
        }
        this.items.getItem(INPUT).shrink(1);
        this.dirty = true;
    }

    public void award(ServerPlayer player) {
        if (this.used.isEmpty()) {
            return;
        }
        List<RecipeHolder<?>> recipes = new ArrayList<>();
        this.popExperience(player.level(), player.position(), recipes);
        player.awardRecipes(recipes);
    }

    private void popExperience(ServerLevel level, Vec3 at, List<RecipeHolder<?>> recipes) {
        float xp = 0.0F;
        for (Map.Entry<ResourceKey<Recipe<?>>, Integer> entry : this.used.entrySet()) {
            RecipeHolder<?> holder = level.getServer().getRecipeManager().byKey(entry.getKey()).orElse(null);
            if (holder == null) {
                continue;
            }
            recipes.add(holder);
            if (holder.value() instanceof AbstractCookingRecipe cooking) {
                xp += entry.getValue() * cooking.experience();
            }
        }
        this.used.clear();
        this.dirty = true;
        int orbs = Mth.floor(xp);
        if (level.getRandom().nextFloat() < Mth.frac(xp)) {
            orbs++;
        }
        if (orbs > 0) {
            ExperienceOrb.award(level, at, orbs);
        }
    }

    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Items", CoachItems.save(this.items, registries));
        tag.putInt("Lit", this.litTime);
        tag.putInt("LitTotal", this.litDuration);
        tag.putInt("Cook", this.cookProgress);
        tag.putInt("CookTotal", this.cookTotal);
        CompoundTag used = new CompoundTag();
        this.used.forEach((key, count) -> used.putInt(key.identifier().toString(), count));
        tag.put("Used", used);
        return tag;
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        CoachItems.load(tag.getListOrEmpty("Items"), this.items, registries);
        this.litTime = tag.getIntOr("Lit", 0);
        this.litDuration = tag.getIntOr("LitTotal", 0);
        this.cookProgress = tag.getIntOr("Cook", 0);
        this.cookTotal = tag.getIntOr("CookTotal", DEFAULT_COOK);
        this.used.clear();
        CompoundTag used = tag.getCompoundOrEmpty("Used");
        for (String key : used.keySet()) {
            Identifier id = Identifier.tryParse(key);
            if (id != null) {
                this.used.put(ResourceKey.create(Registries.RECIPE, id), used.getIntOr(key, 0));
            }
        }
        this.dirty = false;
    }

    void dropAll(ServerLevel level, double x, double y, double z) {
        for (int slot = 0; slot < this.items.getContainerSize(); slot++) {
            ItemStack stack = this.items.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, x, y, z, stack);
            }
        }
        if (!this.used.isEmpty()) {
            this.popExperience(level, new Vec3(x, y, z), new ArrayList<>());
        }
        this.litTime = 0;
        this.cookProgress = 0;
        this.dirty = true;
    }
}
