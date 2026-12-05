package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhHorseAttributes;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.inventory.GearSlot;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public final class HoofEnchants implements HorseFeature {

    public static final ResourceKey<Enchantment> MOMENTUM = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "momentum"));

    private static final String SOUL_KEY = "soul_speed";
    private static final String SOUL_GRIP_KEY = "soul_speed_grip";
    private static final String DEPTH_KEY = "depth_strider";

    private int soul = -1;
    private int depth = -1;

    public static int level(IHorseData data, ResourceKey<Enchantment> key) {
        if (!BhConfig.hoovesEnabled()) {
            return 0;
        }
        ItemStack shoe = data.bh_getGearContainer().getItem(GearSlot.HOOVES.ordinal());
        if (shoe.isEmpty() || !shoe.isEnchanted()) {
            return 0;
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> e : shoe.getEnchantments().entrySet()) {
            if (e.getKey().is(key)) {
                return e.getIntValue();
            }
        }
        return 0;
    }

    public static float fallScale(IHorseData data) {
        return 1.0F - 0.12F * level(data, Enchantments.FEATHER_FALLING);
    }

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (horse.level().isClientSide()) {
            return;
        }
        int s = level(data, Enchantments.SOUL_SPEED);
        if (s > 0 && !horse.onGround() && soul > 0) {
            s = soul;
        } else if (s > 0 && !horse.level().getBlockState(horse.getBlockPosBelowThatAffectsMyMovement())
                .is(BlockTags.SOUL_SPEED_BLOCKS)) {
            s = 0;
        }
        if (s != soul) {
            soul = s;
            BhHorseAttributes.apply(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.GEAR, SOUL_KEY,
                    s > 0 ? 0.405D + 0.105D * (s - 1) : 0.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            BhHorseAttributes.apply(horse, Attributes.MOVEMENT_EFFICIENCY, BhHorseAttributes.Source.GEAR,
                    SOUL_GRIP_KEY, s > 0 ? 1.0D : 0.0D, AttributeModifier.Operation.ADD_VALUE);
        }

        int d = level(data, Enchantments.DEPTH_STRIDER);
        if (d != depth) {
            depth = d;
            BhHorseAttributes.apply(horse, Attributes.WATER_MOVEMENT_EFFICIENCY, BhHorseAttributes.Source.GEAR,
                    DEPTH_KEY, d / 3.0D, AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
