package icy.betterhorses.net;

import icy.betterhorses.net.feature.breed.SlowBlockImmunity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;

public final class BhEventHooks {

    private BhEventHooks() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BhEventHooks::onGrindstone);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BhEventHooks::onInvulnerabilityCheck);
    }

    private static void onGrindstone(GrindstoneEvent.OnPlaceItem event) {
        if (event.getOutput().isEmpty() && event.getTopItem().is(ModItems.HORSE_STABILIZER)
                && !event.getBottomItem().isEmpty()) {
            event.setCanceled(true);
        }
    }

    private static void onInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.getEntity() instanceof LivingEntity target
                && SlowBlockImmunity.shrugsOffSlowBlockDamage(target, event.getSource())) {
            event.setInvulnerable(true);
        }
    }
}
