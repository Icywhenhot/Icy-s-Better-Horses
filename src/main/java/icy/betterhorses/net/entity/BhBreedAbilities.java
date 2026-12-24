package icy.betterhorses.net.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public final class BhBreedAbilities {

    private BhBreedAbilities() {}

    public static @Nullable Player rider(AbstractHorse horse) {
        return horse.getControllingPassenger() instanceof Player player ? player : null;
    }

    public static final class MovementSampler {

        private static final double SMOOTHING = 0.7D;

        private double lastX;
        private double lastY;
        private double lastZ;
        private boolean primed;
        private double smoothedSpeed;
        private double verticalChange;

        public void sample(AbstractHorse horse) {
            double dx = horse.getX() - lastX;
            double dy = horse.getY() - lastY;
            double dz = horse.getZ() - lastZ;
            lastX = horse.getX();
            lastY = horse.getY();
            lastZ = horse.getZ();

            if (!primed) {
                primed = true;
                return;
            }

            smoothedSpeed = smoothedSpeed * SMOOTHING + Math.sqrt(dx * dx + dz * dz) * (1.0D - SMOOTHING);
            verticalChange = Math.abs(dy);
        }

        public double speed() {
            return smoothedSpeed;
        }

        public boolean isRunningFlat() {
            return primed && smoothedSpeed > MIN_RUN_SPEED && verticalChange < LEVEL_GROUND_TOLERANCE;
        }
    }

    private static final double LEVEL_GROUND_TOLERANCE = 0.35D;

    private static final double MIN_RUN_SPEED = 0.08D;

    public static List<LivingEntity> hostilesNearby(AbstractHorse horse, double radius) {
        AABB box = horse.getBoundingBox().inflate(radius);
        return horse.level().getEntitiesOfClass(LivingEntity.class, box, entity ->
                entity instanceof Enemy && entity.isAlive() && horse.distanceToSqr(entity) <= radius * radius);
    }

    public static void applyQuietEffect(
            LivingEntity target,
            Holder<MobEffect> effect,
            int durationTicks,
            int amplifier) {
        MobEffectInstance existing = target.getEffect(effect);
        if (existing != null && existing.getAmplifier() > amplifier) {
            return;
        }
        if (existing != null && existing.getAmplifier() == amplifier && existing.getDuration() > durationTicks) {
            return;
        }
        target.addEffect(new MobEffectInstance(effect, durationTicks, amplifier, false, false, true));
    }

    public static boolean isDarkOutside(AbstractHorse horse) {
        return horse.level() instanceof ServerLevel level
                && (!level.isBrightOutside() || level.isThundering());
    }

}
