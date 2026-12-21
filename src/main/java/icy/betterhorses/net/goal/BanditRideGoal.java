package icy.betterhorses.net.goal;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.BhGuns;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModSounds;
import icy.betterhorses.net.entity.Bandit;
import icy.betterhorses.net.feature.HorseCombat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class BanditRideGoal extends Goal {

    private static final double SQUAD_RANGE = 32.0D;
    private static final double GIVE_UP = 40.0D;
    private static final double ORBIT = 0.015D;
    private static final double RUN_UP = 11.0D;
    private static final double OVERSHOOT = 7.0D;
    private static final int CHARGE_TIMEOUT = 80;

    private enum Bow { EMPTY, LOADING, LOADED, AIMED }
    private enum Run { RING, BACK_OFF, CHARGE, PASS }

    private final Bandit bandit;
    private Bow bow = Bow.EMPTY;
    private Run run = Run.RING;
    private int aimDelay;
    private int repath;
    private int seen;
    private int runTicks;
    private long nextCharge;
    private int slot;
    private int squadSize = 1;
    private double base;
    private Vec3 runFrom = Vec3.ZERO;
    private Vec3 runDir = Vec3.ZERO;

    public BanditRideGoal(Bandit bandit) {
        this.bandit = bandit;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = bandit.getTarget();
        return target != null && target.isAlive() && horse() != null && bandit.isHolding(BhGuns::isWeapon)
                && bandit.distanceToSqr(target) < GIVE_UP * GIVE_UP;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        run = Run.RING;
        repath = 0;
        nextCharge = bandit.level().getGameTime() + 40 + bandit.getRandom().nextInt(Bandits.CHARGE_COOLDOWN.ticks());
        bandit.setAggressive(true);
        if (bandit.getTarget() != null) {
            squad(bandit.getTarget());
        }
    }

    @Override
    public void stop() {
        AbstractHorse horse = horse();
        if (horse != null) {
            horse.getNavigation().stop();
        }
        run = Run.RING;
        seen = 0;
        bandit.setAggressive(false);
        if (bandit.isUsingItem()) {
            bandit.stopUsingItem();
            if (!BhGuns.isGun(bandit.getMainHandItem())) {
                bandit.setChargingCrossbow(false);
                bandit.getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            }
            bow = Bow.EMPTY;
        }
    }

    public boolean charging() {
        return run != Run.RING;
    }

    private AbstractHorse horse() {
        Entity vehicle = bandit.getVehicle();
        return vehicle instanceof AbstractHorse horse && horse.isAlive() && Bandits.isMount(horse) ? horse : null;
    }

    @Override
    public void tick() {
        LivingEntity target = bandit.getTarget();
        AbstractHorse horse = horse();
        if (target == null || horse == null) {
            return;
        }
        boolean sees = bandit.getSensing().hasLineOfSight(target);
        seen = sees ? Math.max(1, seen + 1) : Math.min(-1, seen - 1);
        bandit.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (bandit.tickCount % 10 == 0) {
            squad(target);
        }
        ride(horse, target);
        loadAndFire(target, sees);
    }

    private void squad(LivingEntity target) {
        List<Bandit> riders = bandit.level().getEntitiesOfClass(Bandit.class, bandit.getBoundingBox().inflate(SQUAD_RANGE),
                b -> b.isAlive() && b.getTarget() == target && b.getVehicle() instanceof AbstractHorse
                        && (b == bandit || !b.charging()));
        riders.sort(Comparator.comparingInt(Entity::getId));
        squadSize = Math.max(1, riders.size());
        slot = Math.max(0, riders.indexOf(bandit));
        base = (target.getUUID().getLeastSignificantBits() & 0xFFFF) / 65536.0D * Math.PI * 2.0D;
    }

    private boolean someoneCharging(LivingEntity target) {
        for (Bandit b : bandit.level().getEntitiesOfClass(Bandit.class, bandit.getBoundingBox().inflate(SQUAD_RANGE),
                b -> b != bandit && b.getTarget() == target)) {
            if (b.charging()) {
                return true;
            }
        }
        return false;
    }

    private void ride(AbstractHorse horse, LivingEntity target) {
        long now = bandit.level().getGameTime();
        Vec3 here = horse.position();
        Vec3 there = target.position();
        Vec3 flat = new Vec3(there.x - here.x, 0.0D, there.z - here.z);
        double dist = flat.length();

        switch (run) {
            case RING -> {
                if (bow == Bow.LOADED && now >= nextCharge && mayCharge() && !someoneCharging(target)) {
                    run = dist >= RUN_UP * 0.7D ? Run.CHARGE : Run.BACK_OFF;
                    runTicks = 0;
                    runFrom = here;
                    repath = 0;
                    return;
                }
                double angle = base + now * ORBIT + Math.PI * 2.0D * slot / squadSize;
                double r = Bandits.RING.get() + (slot % 2) * 0.5D;
                Vec3 spot = new Vec3(there.x + Math.cos(angle) * r, there.y, there.z + Math.sin(angle) * r);
                double off = Math.sqrt(horse.distanceToSqr(spot.x, horse.getY(), spot.z));
                if (--repath <= 0) {
                    repath = 4;
                    if (off > 0.6D) {
                        horse.getNavigation().moveTo(spot.x, spot.y, spot.z, off > 6.0D ? 1.0D : 0.6D);
                    } else {
                        horse.getNavigation().stop();
                    }
                }
            }
            case BACK_OFF -> {
                runTicks++;
                if (dist >= RUN_UP || runTicks > CHARGE_TIMEOUT) {
                    run = Run.CHARGE;
                    runTicks = 0;
                    repath = 0;
                    return;
                }
                if (--repath <= 0) {
                    repath = 5;
                    Vec3 away = dist < 1.0E-3D ? new Vec3(1.0D, 0.0D, 0.0D) : flat.normalize().scale(-1.0D);
                    Vec3 spot = there.add(away.scale(RUN_UP + 2.0D));
                    horse.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.0D);
                }
            }
            case CHARGE -> {
                runTicks++;
                if (--repath <= 0) {
                    repath = 3;
                    horse.getNavigation().moveTo(target, 1.0D);
                }
                if (horse.getBoundingBox().inflate(0.4D).intersects(target.getBoundingBox())) {
                    if (bandit.level() instanceof ServerLevel level) {
                        HorseCombat.chargeStrike(level, horse, IHorseData.of(horse), target);
                        horse.playSound(ModSounds.HORSE_CHARGE_THUD, 0.5F, 1.0F);
                    }
                    pass(flat, dist);
                } else if (runTicks > CHARGE_TIMEOUT) {
                    pass(flat, dist);
                }
            }
            case PASS -> {
                runTicks++;
                if (runTicks > 40 || horse.position().distanceTo(runFrom) < 1.5D) {
                    run = Run.RING;
                    nextCharge = now + Bandits.CHARGE_COOLDOWN.ticks() + bandit.getRandom().nextInt(60);
                    repath = 0;
                    return;
                }
                if (--repath <= 0) {
                    repath = 5;
                    horse.getNavigation().moveTo(runFrom.x, runFrom.y, runFrom.z, 1.0D);
                }
            }
        }
    }

    private void pass(Vec3 flat, double dist) {
        runDir = dist < 1.0E-3D ? new Vec3(1.0D, 0.0D, 0.0D) : flat.normalize();
        LivingEntity target = bandit.getTarget();
        Vec3 from = target == null ? bandit.position() : target.position();
        runFrom = from.add(runDir.scale(OVERSHOOT));
        run = Run.PASS;
        runTicks = 0;
        repath = 0;
    }

    private static boolean mayCharge() {
        return BhConfig.horseCombatEnabled() && BhFeature.HORSE_CHARGE.on();
    }

    private void loadAndFire(LivingEntity target, boolean sees) {
        boolean gun = BhGuns.isGun(bandit.getMainHandItem());
        if (gun && (bow == Bow.EMPTY || bow == Bow.LOADING)) {
            if (BhGuns.ready(bandit)) {
                bow = Bow.LOADED;
                aimDelay = 30 + bandit.getRandom().nextInt(30);
            }
            return;
        }
        switch (bow) {
            case EMPTY -> {
                bandit.startUsingItem(ProjectileUtil.getWeaponHoldingHand(bandit, Items.CROSSBOW));
                bandit.setChargingCrossbow(true);
                bow = Bow.LOADING;
            }
            case LOADING -> {
                if (!bandit.isUsingItem()) {
                    bow = Bow.EMPTY;
                    bandit.setChargingCrossbow(false);
                    return;
                }
                if (bandit.getTicksUsingItem() >= CrossbowItem.getChargeDuration(bandit.getUseItem(), bandit)) {
                    bandit.releaseUsingItem();
                    bandit.setChargingCrossbow(false);
                    bow = Bow.LOADED;
                    aimDelay = 20 + bandit.getRandom().nextInt(20);
                }
            }
            case LOADED -> {
                if (run == Run.RING && --aimDelay <= 0) {
                    bow = Bow.AIMED;
                }
            }
            case AIMED -> {
                if (run == Run.RING && sees && seen >= 5) {
                    if (gun) {
                        BhGuns.fire(bandit, target);
                    } else {
                        bandit.performRangedAttack(target, 1.0F);
                    }
                    bow = Bow.EMPTY;
                }
            }
        }
    }
}
