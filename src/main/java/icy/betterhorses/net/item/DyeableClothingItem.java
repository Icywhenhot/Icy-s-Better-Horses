package icy.betterhorses.net.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

public class DyeableClothingItem extends ClothingItem implements DyeableLeatherItem {

    private final int undyed;

    public DyeableClothingItem(EquipmentSlot slot, SoundEvent sound, int undyed) {
        super(slot, sound);
        this.undyed = undyed;
    }

    @Override
    public int getColor(ItemStack stack) {
        return hasCustomColor(stack) ? DyeableLeatherItem.super.getColor(stack) : undyed;
    }

    public static ItemStack dyed(ItemStack stack, int rgb) {
        ((DyeableLeatherItem) stack.getItem()).setColor(stack, rgb);
        return stack;
    }
}
