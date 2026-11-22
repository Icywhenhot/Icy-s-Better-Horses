package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhHorseAttributes;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModEnchantments;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;

public final class HoofEnchants implements HorseFeature {

    private static final String SOUL_KEY = "soul_speed";
    private static final String SOUL_GRIP_KEY = "soul_speed_grip";
    private static final String DEPTH_KEY = "depth_strider";

    private int soul = -1;
    private float grip = -1.0F;
    private int depth = -1;

    public static int level(IHorseData data, Enchantment ench) {
        if (!BhConfig.hoovesEnabled()) {
            return 0;
        }
        ItemStack shoe = data.bh_getGearContainer().getItem(GearSlot.HOOVES.ordinal());
        return shoe.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(ench, shoe);
    }

    public static int momentum(IHorseData data) {
        return level(data, ModEnchantments.MOMENTUM.get());
    }

    public static float fallScale(IHorseData data) {
        return 1.0F - 0.12F * level(data, Enchantments.FALL_PROTECTION);
    }

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (horse.level().isClientSide()) {
            return;
        }
        int s = level(data, Enchantments.SOUL_SPEED);
        float factor = 1.0F;
        if (s > 0 && !horse.onGround() && soul > 0) {
            s = soul;
            factor = grip;
        } else if (s > 0) {
            BlockState below = horse.level().getBlockState(
                    BlockPos.containing(horse.getX(), horse.getY() - 0.5000001D, horse.getZ()));
            if (below.is(BlockTags.SOUL_SPEED_BLOCKS)) {
                factor = below.getBlock().getSpeedFactor();
            } else {
                s = 0;
            }
        }
        if (s != soul || factor != grip) {
            soul = s;
            grip = factor;
            BhHorseAttributes.apply(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.GEAR, SOUL_KEY,
                    s > 0 ? 0.405D + 0.105D * (s - 1) : 0.0D, AttributeModifier.Operation.MULTIPLY_BASE);
            BhHorseAttributes.apply(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.GEAR, SOUL_GRIP_KEY,
                    s > 0 && factor > 0.0F && factor < 1.0F ? 1.0D / factor - 1.0D : 0.0D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);
        }

        int d = level(data, Enchantments.DEPTH_STRIDER);
        if (d != depth) {
            depth = d;
            BhHorseAttributes.apply(horse, ForgeMod.SWIM_SPEED.get(), BhHorseAttributes.Source.GEAR, DEPTH_KEY,
                    0.5D * d, AttributeModifier.Operation.ADDITION);
        }
    }
}
