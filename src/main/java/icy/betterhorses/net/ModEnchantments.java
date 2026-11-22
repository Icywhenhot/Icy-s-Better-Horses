package icy.betterhorses.net;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public final class ModEnchantments {

    public static final Enchantment MOMENTUM = Registry.register(BuiltInRegistries.ENCHANTMENT,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "momentum"),
            new Enchantment(Enchantment.Rarity.RARE, EnchantmentCategory.ARMOR_FEET, new EquipmentSlot[]{EquipmentSlot.FEET}) {
                @Override
                public int getMaxLevel() {
                    return 2;
                }

                @Override
                public int getMinCost(int level) {
                    return 15 + (level - 1) * 15;
                }

                @Override
                public int getMaxCost(int level) {
                    return getMinCost(level) + 35;
                }

                @Override
                public boolean canEnchant(ItemStack stack) {
                    return stack.is(ModItems.HORSE_HOOVES);
                }
            });

    private ModEnchantments() {}

    public static void register() {}
}
