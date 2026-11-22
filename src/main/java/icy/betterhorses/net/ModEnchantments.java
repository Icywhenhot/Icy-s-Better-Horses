package icy.betterhorses.net;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEnchantments {

    private static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, IcysBetterHorses.RESOURCE_NAMESPACE);

    public static final EnchantmentCategory HORSESHOE = EnchantmentCategory.create("BH_HORSESHOE",
            item -> item == ModItems.HORSE_HOOVES.get());

    public static final RegistryObject<Enchantment> MOMENTUM = ENCHANTMENTS.register("momentum",
            () -> new Enchantment(Enchantment.Rarity.RARE, HORSESHOE, new EquipmentSlot[]{EquipmentSlot.FEET}) {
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
            });

    private ModEnchantments() {}

    public static void register(IEventBus bus) {
        ENCHANTMENTS.register(bus);
    }
}
