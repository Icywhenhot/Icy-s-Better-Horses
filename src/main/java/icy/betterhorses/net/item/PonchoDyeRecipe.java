package icy.betterhorses.net.item;

import icy.betterhorses.net.ModItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class PonchoDyeRecipe extends CustomRecipe {

    public PonchoDyeRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return !assemble(input, level.registryAccess()).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        ItemStack poncho = ItemStack.EMPTY;
        DyeColor color = null;
        for (ItemStack stack : input.getItems()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.PONCHO.get()) && poncho.isEmpty()) {
                poncho = stack;
            } else if (stack.getItem() instanceof DyeItem dye && color == null) {
                color = dye.getDyeColor();
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (poncho.isEmpty() || color == null || color == Poncho.dyed(poncho)) {
            return ItemStack.EMPTY;
        }
        return Poncho.dye(poncho.copyWithCount(1), color);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModItems.PONCHO_DYE.get();
    }
}
