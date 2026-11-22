package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public final class HearthShoes implements HorseFeature {

    private static final ResourceLocation SHOE = new ResourceLocation("hearthandharvest", "horseshoe");
    private static final UUID THEIR_SPEED = UUID.fromString("9e7c1f20-3b4a-4d8e-b6f2-1a5c0d9e7f33");
    private static final UUID SPEED = UUID.fromString("5b1f6c8e-2d47-4a93-8e0c-71f3a9d2b604");

    public static boolean isShoe(ItemStack stack) {
        return !stack.isEmpty() && SHOE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean shod(IHorseData data) {
        return BhConfig.hoovesEnabled() && isShoe(data.bh_getGearContainer().getItem(GearSlot.HOOVES.ordinal()));
    }

    public static boolean shrugsOff(IHorseData data, DamageSource source) {
        return (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH)) && shod(data);
    }

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (horse.level().isClientSide()) {
            return;
        }
        boolean shod = shod(data);
        if (shod && !horse.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            horse.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
        }
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        double boost = 0.0D;
        if (shod && horse.onGround() && speed.getModifier(THEIR_SPEED) == null) {
            float factor = horse.level().getBlockState(horse.blockPosition().below()).getBlock().getSpeedFactor();
            if (factor > 0.0F && factor < 1.0F) {
                boost = 1.0F / factor - 1.0F;
            }
        }
        AttributeModifier curr = speed.getModifier(SPEED);
        if (curr != null && curr.getAmount() == boost) {
            return;
        }
        if (curr != null) {
            speed.removeModifier(SPEED);
        }
        if (boost > 0.0D) {
            speed.addTransientModifier(new AttributeModifier(SPEED, "Horseshoe speed",
                    boost, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }
}
