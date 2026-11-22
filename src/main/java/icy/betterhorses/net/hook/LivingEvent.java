package icy.betterhorses.net.hook;

import net.minecraft.world.entity.LivingEntity;

public final class LivingEvent {

    private LivingEvent() {}

    public static class LivingTickEvent {

        private final LivingEntity entity;

        public LivingTickEvent(LivingEntity entity) {
            this.entity = entity;
        }

        public LivingEntity getEntity() {
            return entity;
        }
    }
}
