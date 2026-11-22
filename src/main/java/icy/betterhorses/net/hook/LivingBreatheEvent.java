package icy.betterhorses.net.hook;

import net.minecraft.world.entity.LivingEntity;

public class LivingBreatheEvent {

    private final LivingEntity entity;
    private boolean canBreathe;
    private int consume;
    private int refill;

    public LivingBreatheEvent(LivingEntity entity, boolean canBreathe, int consume, int refill) {
        this.entity = entity;
        this.canBreathe = canBreathe;
        this.consume = consume;
        this.refill = refill;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public boolean canBreathe() {
        return canBreathe;
    }

    public void setCanBreathe(boolean canBreathe) {
        this.canBreathe = canBreathe;
    }

    public int getConsumeAirAmount() {
        return consume;
    }

    public void setConsumeAirAmount(int consume) {
        this.consume = consume;
    }

    public int getRefillAirAmount() {
        return refill;
    }

    public void setRefillAirAmount(int refill) {
        this.refill = refill;
    }
}
