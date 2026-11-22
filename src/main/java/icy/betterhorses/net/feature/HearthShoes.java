package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.IcysBetterHorses;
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

public final class HearthShoes implements HorseFeature {

    private static final ResourceLocation SHOE = ResourceLocation.fromNamespaceAndPath("hearthandharvest", "horseshoe");
    private static final ResourceLocation THEIR_SPEED = ResourceLocation.fromNamespaceAndPath("hearthandharvest", "horseshoe_speed");
    private static final ResourceLocation SPEED = ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "hearth_horseshoe_speed");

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
        if (shod && horse.onGround() && !speed.hasModifier(THEIR_SPEED)) {
            float factor = horse.level().getBlockState(horse.blockPosition().below()).getBlock().getSpeedFactor();
            if (factor > 0.0F && factor < 1.0F) {
                boost = 1.0F / factor - 1.0F;
            }
        }
        AttributeModifier curr = speed.getModifier(SPEED);
        if (curr != null && curr.amount() == boost) {
            return;
        }
        if (curr != null) {
            speed.removeModifier(SPEED);
        }
        if (boost > 0.0D) {
            speed.addTransientModifier(new AttributeModifier(SPEED, boost,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }
}
