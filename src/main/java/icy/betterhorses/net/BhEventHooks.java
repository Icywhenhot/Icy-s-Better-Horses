package icy.betterhorses.net;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.eventbus.api.EventPriority;

public final class BhEventHooks {

    private BhEventHooks() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, BhEventHooks::onGrindstone);
    }

    private static void onGrindstone(GrindstoneEvent.OnPlaceItem event) {
        if (event.getOutput().isEmpty() && event.getTopItem().is(ModItems.HORSE_STABILIZER.get())
                && !event.getBottomItem().isEmpty()) {
            event.setCanceled(true);
        }
    }
}
