package icy.betterhorses.net.feature.breed;

import icy.betterhorses.net.tuning.Tune;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.feature.HorseCombat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

public final class Guardian {

    private static final Tune RADIUS = Tune.of("donkey_guard", "radius", 12.0D).within(0.0D, 128.0D);

    private Guardian() {}

    public static void hunt(AbstractHorse horse, IHorseData data) {
        if (horse.isBaby() || horse.isVehicle() || data.bh_getCombatTarget() != null) {
            return;
        }
        LivingEntity prey = null;
        double best = RADIUS.get() * RADIUS.get();
        for (LivingEntity e : horse.level().getEntitiesOfClass(LivingEntity.class, horse.getBoundingBox().inflate(RADIUS.get()),
                e -> (e instanceof Wolf || e instanceof Fox) && e.isAlive() && HorseCombat.mayTarget(e)
                        && !(e instanceof OwnableEntity pet && pet.getOwnerReference() != null))) {
            double d = horse.distanceToSqr(e);
            if (d < best) {
                best = d;
                prey = e;
            }
        }
        if (prey != null) {
            data.bh_setCombatTarget(prey.getUUID());
        }
    }
}
