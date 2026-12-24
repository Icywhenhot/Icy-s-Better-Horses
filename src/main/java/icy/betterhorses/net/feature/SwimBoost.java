package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhAbility;
import icy.betterhorses.net.BhWagonHitch;
import icy.betterhorses.net.BhWaterline;
import icy.betterhorses.net.IHorseData;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

public final class SwimBoost implements HorseFeature {

    private static final double HORIZONTAL_BOOST = 1.148D;

    private static final double WATERLINE = 1.0D;
    private static final double LIFT_PER_BLOCK = 0.10D;
    private static final double LIFT_CAP = 0.08D;

    private static final double STEP_RISE = 0.15D;

    private static final double RIDDEN_SWIM_CAP = 0.3D;

    private static final double HITCHED_DRAFT = 0.6D;
    private static final double HITCHED_EASE = 0.25D;
    private static final double HITCHED_MAX_RISE = 0.15D;
    private static final double WAGON_GRAVITY = 0.04D;

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (!horse.isInWater() || sinks(horse)) {
            return;
        }

        Vec3 motion = horse.getDeltaMovement();
        if (horse.isVehicle() && !swimsFast(horse) && motion.horizontalDistanceSqr() >= 1.0E-6D) {
            horse.setDeltaMovement(motion.x * HORIZONTAL_BOOST, motion.y, motion.z * HORIZONTAL_BOOST);
        }

        capRiddenCurrent(horse);
        motion = horse.getDeltaMovement();

        if (horse.onGround()) {
            return;
        }

        if (BhWagonHitch.hitched(horse)) {
            double surface = BhWaterline.surface(horse.level(), horse.getX(), horse.getY(), horse.getZ());
            if (!Double.isNaN(surface)) {
                double rise = Mth.clamp((surface - HITCHED_DRAFT - horse.getY()) * HITCHED_EASE,
                        -HITCHED_MAX_RISE, HITCHED_MAX_RISE);
                horse.setDeltaMovement(motion.x, rise + WAGON_GRAVITY, motion.z);
                horse.resetFallDistance();
                horse.setOnGround(true);
            }
            return;
        }

        if (horse.horizontalCollision) {
            horse.setDeltaMovement(motion.x, Math.max(motion.y, STEP_RISE), motion.z);
            horse.resetFallDistance();
            return;
        }

        double depth = horse.getFluidTypeHeight(NeoForgeMod.WATER_TYPE.value());
        if (depth <= WATERLINE) {
            return;
        }

        double lift = Math.min((depth - WATERLINE) * LIFT_PER_BLOCK, LIFT_CAP);
        horse.setDeltaMovement(motion.x, Math.min(motion.y + lift, LIFT_CAP), motion.z);
        horse.resetFallDistance();
    }

    private static void capRiddenCurrent(AbstractHorse horse) {
        if (!(horse.getControllingPassenger() instanceof Player) || !horse.isControlledByLocalInstance()
                || horse.isJumping() || swimsFast(horse)) {
            return;
        }
        Vec3 motion = horse.getDeltaMovement();
        double speed = motion.horizontalDistance();
        if (speed > RIDDEN_SWIM_CAP) {
            double scale = RIDDEN_SWIM_CAP / speed;
            horse.setDeltaMovement(motion.x * scale, motion.y, motion.z * scale);
        }
    }

    private static boolean swimsFast(AbstractHorse horse) {
        return horse instanceof SkeletonHorse
                || IHorseData.of(horse).bh_getBreed().isSkeleton()
                || sinks(IHorseData.of(horse))
                || horse.hasEffect(MobEffects.DOLPHINS_GRACE)
                || horse.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) > 0.0D;
    }

    private static boolean sinks(IHorseData data) {
        return data.bh_getBreed().isDrowned() && BhAbility.DROWNED_SWIM.on();
    }

    public static boolean sinks(AbstractHorse horse) {
        IHorseData data = IHorseData.of(horse);
        return horse instanceof SkeletonHorse || data.bh_getBreed().isSkeleton() || sinks(data);
    }
}
