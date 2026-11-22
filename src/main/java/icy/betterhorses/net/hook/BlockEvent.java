package icy.betterhorses.net.hook;

import net.minecraft.world.entity.Entity;

public final class BlockEvent {

    private BlockEvent() {}

    public static class FarmlandTrampleEvent {

        private final Entity entity;
        private boolean canceled;

        public FarmlandTrampleEvent(Entity entity) {
            this.entity = entity;
        }

        public Entity getEntity() {
            return entity;
        }

        public boolean isCanceled() {
            return canceled;
        }

        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }
    }
}
