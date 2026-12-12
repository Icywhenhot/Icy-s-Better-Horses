package icy.betterhorses.net.entity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public final class CoachFurnace {

    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int RESULT = 2;
    private static final int DEFAULT_COOK = 200;

    private final SimpleContainer items = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            CoachFurnace.this.dirty = true;
        }
    };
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

    CoachFurnace() {
    }

    public SimpleContainer items() {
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
                this.litTime = level.fuelValues().burnDuration(fuel);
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

    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Items", CoachItems.save(this.items, registries));
        tag.putInt("Lit", this.litTime);
        tag.putInt("LitTotal", this.litDuration);
        tag.putInt("Cook", this.cookProgress);
        tag.putInt("CookTotal", this.cookTotal);
        return tag;
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        CoachItems.load(tag.getListOrEmpty("Items"), this.items, registries);
        this.litTime = tag.getIntOr("Lit", 0);
        this.litDuration = tag.getIntOr("LitTotal", 0);
        this.cookProgress = tag.getIntOr("Cook", 0);
        this.cookTotal = tag.getIntOr("CookTotal", DEFAULT_COOK);
        this.dirty = false;
    }

    void dropAll(ServerLevel level, double x, double y, double z) {
        for (int slot = 0; slot < this.items.getContainerSize(); slot++) {
            ItemStack stack = this.items.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, x, y, z, stack);
            }
        }
        this.litTime = 0;
        this.cookProgress = 0;
        this.dirty = true;
    }
}
