package icy.betterhorses.net.hook;

import icy.betterhorses.net.feature.breed.DrownedLungs;
import icy.betterhorses.net.feature.breed.DrownedRider;
import icy.betterhorses.net.feature.breed.FarmCompanion;
import icy.betterhorses.net.feature.breed.FieldHand;
import icy.betterhorses.net.feature.breed.FrostCharge;
import icy.betterhorses.net.feature.breed.Fury;
import icy.betterhorses.net.feature.breed.RottenRations;
import icy.betterhorses.net.feature.breed.SculkHush;
import icy.betterhorses.net.feature.breed.Sidestep;
import icy.betterhorses.net.feature.breed.MammothWorker;
import icy.betterhorses.net.feature.breed.ThickHide;
import icy.betterhorses.net.Wrangler;
import icy.betterhorses.net.feature.HorseCombat;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class BhLivingEvents {

    private BhLivingEvents() {}

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            LivingAttackEvent evt = new LivingAttackEvent(entity, source, amount);
            Sidestep.attack(evt);
            return !evt.isCanceled();
        });
    }

    public static float hurt(LivingEntity entity, DamageSource source, float amount) {
        LivingHurtEvent evt = new LivingHurtEvent(entity, source, amount);
        RottenRations.damage(evt);
        evt.setAmount(evt.getAmount() * ThickHide.damageScale(entity, source)
                * MammothWorker.resistanceScale(entity));
        Fury.hurt(evt);
        return evt.getAmount();
    }

    public static void damage(LivingEntity entity, DamageSource source, float amount) {
        LivingDamageEvent evt = new LivingDamageEvent(entity, source, amount);
        FrostCharge.hit(evt);
        RottenRations.hit(evt);
        SculkHush.hit(evt);
    }

    public static void afterHurt(LivingEntity entity, DamageSource source) {
        HorseCombat.ignite(entity, source);
        Wrangler.hurt(entity, source);
    }

    public static int breathe(LivingEntity entity, int air, int next) {
        LivingBreatheEvent evt = new LivingBreatheEvent(entity, false, air - next, 4);
        DrownedRider.breathe(evt);
        DrownedLungs.breathe(evt);
        return evt.canBreathe() ? air : air - evt.getConsumeAirAmount();
    }

    public static boolean trample(Entity entity) {
        BlockEvent.FarmlandTrampleEvent evt = new BlockEvent.FarmlandTrampleEvent(entity);
        FieldHand.onTrample(evt);
        return !evt.isCanceled();
    }

    public static void babySpawn(Mob parentA, Mob parentB, AgeableMob child) {
        FarmCompanion.onBabySpawn(new BabyEntitySpawnEvent(parentA, parentB, child));
    }

    public static void tick(LivingEntity entity) {
        FarmCompanion.onAnimalTick(new LivingEvent.LivingTickEvent(entity));
    }
}
