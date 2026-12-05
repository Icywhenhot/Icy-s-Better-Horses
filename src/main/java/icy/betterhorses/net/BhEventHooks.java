package icy.betterhorses.net;

import icy.betterhorses.net.feature.breed.FieldHand;
import icy.betterhorses.net.feature.breed.Fury;
import icy.betterhorses.net.feature.breed.MammothWorker;
import icy.betterhorses.net.feature.breed.RottenRations;
import icy.betterhorses.net.feature.breed.Sidestep;
import icy.betterhorses.net.feature.breed.SlowBlockImmunity;
import icy.betterhorses.net.feature.breed.ThickHide;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

public final class BhEventHooks {

    private BhEventHooks() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(BhEventHooks::onTrample);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BhEventHooks::onGrindstone);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, BhEventHooks::onKnockback);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, BhEventHooks::onExplosion);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, BhEventHooks::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BhEventHooks::onInvulnerabilityCheck);
    }

    private static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (FieldHand.blocksTrample(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onGrindstone(GrindstoneEvent.OnPlaceItem event) {
        if (event.getOutput().isEmpty() && event.getTopItem().is(ModItems.HORSE_STABILIZER)
                && !event.getBottomItem().isEmpty()) {
            event.setCanceled(true);
        }
    }

    private static void onKnockback(LivingKnockBackEvent event) {
        if (MammothWorker.braced(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onExplosion(ExplosionEvent.Start event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof Creeper creeper
                && creeper.level() instanceof ServerLevel level) {
            BhHorseCombatAlert.startle(level, creeper.position());
        }
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (Sidestep.dodges(target, source)) {
            event.setCanceled(true);
            return;
        }
        float scaled = event.getAmount() * ThickHide.damageScale(target, source)
                * MammothWorker.resistanceScale(target) * RottenRations.damageScale(target, source);
        event.setAmount(Fury.hurt(target, source, scaled));
    }

    private static void onInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.getEntity() instanceof LivingEntity target
                && SlowBlockImmunity.shrugsOffSlowBlockDamage(target, event.getSource())) {
            event.setInvulnerable(true);
        }
    }
}
