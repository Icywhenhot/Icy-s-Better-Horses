package icy.betterhorses.net.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class Poncho extends ClothingItem {

    private static final String COLOR = "PonchoColor";

    public Poncho() {
        super(EquipmentSlot.CHEST, SoundEvents.ARMOR_EQUIP_LEATHER);
    }

    public static @Nullable DyeColor dyed(ItemStack stack) {
        return stack.hasTag() ? DyeColor.byName(stack.getTag().getString(COLOR), null) : null;
    }

    public static DyeColor color(ItemStack stack) {
        DyeColor color = dyed(stack);
        return color == null ? DyeColor.RED : color;
    }

    public static ItemStack dye(ItemStack stack, DyeColor color) {
        stack.getOrCreateTag().putString(COLOR, color.getName());
        return stack;
    }
}
