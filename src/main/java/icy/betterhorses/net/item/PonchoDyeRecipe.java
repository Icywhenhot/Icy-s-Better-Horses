package icy.betterhorses.net.item;

import icy.betterhorses.net.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class PonchoDyeRecipe extends CustomRecipe {

    public PonchoDyeRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input, level.registryAccess()).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack poncho = ItemStack.EMPTY;
        DyeColor color = null;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.PONCHO) && poncho.isEmpty()) {
                poncho = stack;
            } else if (stack.getItem() instanceof DyeItem dye && color == null) {
                color = dye.getDyeColor();
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (poncho.isEmpty() || color == null || color == poncho.get(ModItems.PONCHO_COLOR)) {
            return ItemStack.EMPTY;
        }
        ItemStack out = poncho.copyWithCount(1);
        out.set(ModItems.PONCHO_COLOR, color);
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModItems.PONCHO_DYE;
    }
}
