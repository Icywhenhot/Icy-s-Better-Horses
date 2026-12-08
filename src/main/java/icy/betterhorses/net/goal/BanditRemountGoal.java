package icy.betterhorses.net.goal;

import icy.betterhorses.net.entity.Bandit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

import java.util.EnumSet;

public class BanditRemountGoal extends Goal {

    private static final double GIVE_UP_DIST = 48.0D;
    private static final double REACH = 2.2D;
    private static final double CALL_DIST = 6.0D;
    private static final int GIVE_UP_TICKS = 600;
    private static final int CALL_EVERY = 80;

    private final Bandit bandit;
    private AbstractHorse horse;
    private int ticks;
    private int repath;
    private long calledAt;

    public BanditRemountGoal(Bandit bandit) {
        this.bandit = bandit;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (bandit.isPassenger()) {
            return false;
        }
        AbstractHorse h = bandit.steed();
        if (h == null) {
            bandit.forgetSteed();
            return false;
        }
        if (h.isVehicle() || bandit.distanceToSqr(h) > GIVE_UP_DIST * GIVE_UP_DIST) {
            return false;
        }
        horse = h;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !bandit.isPassenger() && horse != null && horse.isAlive() && !horse.isTamed() && !horse.isVehicle()
                && ticks < GIVE_UP_TICKS && bandit.distanceToSqr(horse) < GIVE_UP_DIST * GIVE_UP_DIST;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        repath = 0;
        calledAt = Long.MIN_VALUE / 2;
    }

    @Override
    public void stop() {
        if (ticks >= GIVE_UP_TICKS) {
            bandit.forgetSteed();
        }
        if (horse != null && !bandit.isPassenger()) {
            horse.getNavigation().stop();
        }
        bandit.getNavigation().stop();
        horse = null;
    }

    @Override
    public void tick() {
        ticks++;
        bandit.getLookControl().setLookAt(horse, 30.0F, 30.0F);
        double dist = bandit.distanceTo(horse);
        if (dist <= REACH) {
            if (bandit.remount(horse)) {
                rejoin();
            }
            return;
        }
        long now = bandit.level().getGameTime();
        boolean called = now - calledAt < CALL_EVERY * 2L;
        if (dist > CALL_DIST && now - calledAt >= CALL_EVERY) {
            bandit.whistle();
            calledAt = now;
            called = true;
        }
        if (--repath <= 0) {
            repath = 10;
            bandit.getNavigation().moveTo(horse, 1.0D);
            if (called) {
                horse.getNavigation().moveTo(bandit, 2.0D);
            }
        }
    }

    private void rejoin() {
        if (bandit.getTarget() != null) {
            return;
        }
        for (Bandit mate : bandit.level().getEntitiesOfClass(Bandit.class, bandit.getBoundingBox().inflate(GIVE_UP_DIST),
                b -> b != bandit && b.getTarget() != null && b.getTarget().isAlive())) {
            LivingEntity target = mate.getTarget();
            if (bandit.canAttack(target)) {
                bandit.setTarget(target);
                return;
            }
        }
    }
}
