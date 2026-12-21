package icy.betterhorses.net;

import icy.betterhorses.net.feature.HorseCombat;
import icy.betterhorses.net.mixin.MobAccessor;
import icy.betterhorses.net.tuning.Tune;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class WranglerRider {

    public static final Tune RIDES = Tune.of("wrangler", "daily_rides", 1.0D).within(0.0D, 1.0D);
    private static final Tune DEFEND = Tune.of("wrangler", "fights_raiders", 1.0D).within(0.0D, 1.0D);

    private static final String RIDE_KEY = "wrangler_ride";
    private static final double HOP_STEP = 1.6D;
    private static final double WALK = 0.55D;
    private static final double TROT = 0.9D;
    private static final double GALLOP = 1.45D;
    private static final double CALL_PACE = 1.1D;
    private static final double ROUTE_MIN = 12.0D;
    private static final double ROUTE_MAX = 32.0D;
    private static final double RAID_SIGHT = 22.0D;
    private static final double RING = 8.0D;
    private static final double MOUNT_REACH = 1.9D;
    private static final int MIN_GAP = 6000;
    private static final int GAP_SPREAD = 8000;
    private static final int FIRST_GAP = 1200;
    private static final int LEG_TIMEOUT = 320;
    private static final int FETCH_TIMEOUT = 400;
    private static final int CALL_TIMEOUT = 240;
    private static final int CALM_TICKS = 100;

    private enum Phase { FETCH, CALL, RIDE, HOME, PEN, FIGHT }

    private static final class Ride {
        Phase phase;
        AbstractHorse horse;
        BlockPos pen;
        Vec3 mountSpot;
        final List<Vec3> route = new ArrayList<>();
        final List<Double> paces = new ArrayList<>();
        int leg;
        int misses;
        int ticks;
        long nextCall;
        @Nullable LivingEntity target;
        int reload;
        int calm;
        double ringAngle;
        int chargeIn;
        boolean charging;
        boolean collecting;
        ItemStack stowed = ItemStack.EMPTY;
        float stowedChance;
        boolean armed;
    }

    private static final Map<Villager, Ride> RIDES_NOW = new WeakHashMap<>();
    private static final Map<Villager, Long> NEXT = new WeakHashMap<>();
    private static final Map<AbstractHorse, Villager> RIDDEN = new WeakHashMap<>();

    private WranglerRider() {
    }

    public static boolean busy(AbstractHorse horse) {
        return RIDDEN.containsKey(horse);
    }

    static void stop(AbstractHorse horse) {
        if (horse.getFirstPassenger() instanceof Villager rider && rider.getUUID().equals(Wrangler.seller(horse))) {
            rider.stopRiding();
        }
        Villager villager = RIDDEN.get(horse);
        if (villager != null) {
            Ride ride = RIDES_NOW.get(villager);
            if (ride != null && ride.horse == horse) {
                if (villager.getVehicle() == horse && horse.getFirstPassenger() == villager && !horse.isTamed()) {
                    villager.stopRiding();
                }
                finish(villager, ride);
            }
        }
    }

    static void stop(Villager villager) {
        Ride ride = RIDES_NOW.get(villager);
        if (ride != null) {
            if (ride.collecting && villager.getVehicle() == ride.horse && ride.horse.getFirstPassenger() == villager) {
                villager.stopRiding();
            }
            finish(villager, ride);
        }
    }

    public static void saveHand(Villager villager, CompoundTag output) {
        Ride ride = RIDES_NOW.get(villager);
        if (ride != null && ride.armed) {
            output.putFloat("BH_StowedDropChance", ride.stowedChance);
            if (!ride.stowed.isEmpty()) {
                output.put("BH_StowedHand", ride.stowed.save(villager.registryAccess()));
            }
        }
    }

    public static void restoreHand(Villager villager, CompoundTag input) {
        if (input.contains("BH_StowedDropChance")) {
            villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.parseOptional(villager.registryAccess(), input.getCompound("BH_StowedHand")));
            villager.setDropChance(EquipmentSlot.MAINHAND, input.getFloat("BH_StowedDropChance"));
        } else if (Wrangler.isWrangler(villager) && BhGuns.isWeapon(villager.getMainHandItem())
                && ((MobAccessor) villager).bh_dropChance(EquipmentSlot.MAINHAND) == 0.0F) {
            villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            villager.setDropChance(EquipmentSlot.MAINHAND, Mob.DEFAULT_EQUIPMENT_DROP_CHANCE);
        }
    }

    public static void settle(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, Attributes.STEP_HEIGHT, BhHorseAttributes.Source.ABILITY, RIDE_KEY);
    }

    public static boolean tick(Villager villager, ServerLevel level) {
        if (!Wrangler.isWrangler(villager) || villager.isBaby()) {
            stop(villager);
            return false;
        }
        Ride ride = RIDES_NOW.get(villager);
        if (villager.isPassenger() && (!(villager.getVehicle() instanceof AbstractHorse horse)
                || horse.getFirstPassenger() != villager || !mayRide(villager, ride, horse))) {
            stop(villager);
            return false;
        }
        if (ride != null && ride.horse != null && !mayRide(villager, ride, ride.horse)) {
            finish(villager, ride);
            return false;
        }
        if (ride == null) {
            if (villager.getVehicle() instanceof AbstractHorse stranded) {
                ride = begin(villager, stranded, Phase.HOME);
                ride.mountSpot = villager.position();
            } else if (!villager.isSleeping() && !villager.isTrading() && villager.tickCount % 10 == 0
                    && DEFEND.get() > 0.0D && raider(villager, level) != null) {
                ride = begin(villager, null, Phase.FIGHT);
            } else if (villager.tickCount % 20 == 0) {
                ride = maybeRide(villager, level);
            }
            if (ride == null) {
                return false;
            }
        }
        ride.ticks++;
        if (!ride.collecting && ride.phase != Phase.FIGHT && villager.tickCount % 10 == 0 && DEFEND.get() > 0.0D) {
            LivingEntity foe = raider(villager, level);
            if (foe != null) {
                ride.phase = Phase.FIGHT;
                ride.target = foe;
                ride.ticks = 0;
            }
        }
        switch (ride.phase) {
            case FETCH -> fetch(villager, ride, level);
            case CALL -> call(villager, ride, level);
            case RIDE -> ride(villager, ride, level);
            case HOME -> home(villager, ride);
            case PEN -> pen(villager, ride, level);
            case FIGHT -> fight(villager, ride, level);
        }
        return RIDES_NOW.containsKey(villager);
    }

    private static Ride begin(Villager villager, @Nullable AbstractHorse horse, Phase phase) {
        Ride ride = new Ride();
        ride.phase = phase;
        ride.horse = horse;
        if (horse != null) {
            ride.pen = penOf(villager, horse);
            RIDDEN.put(horse, villager);
        }
        ride.mountSpot = villager.position();
        RIDES_NOW.put(villager, ride);
        villager.getNavigation().stop();
        return ride;
    }

    private static @Nullable Ride maybeRide(Villager villager, ServerLevel level) {
        if (RIDES.get() <= 0.0D || villager.isSleeping() || villager.isTrading() || !level.isDay()) {
            return null;
        }
        long now = level.getGameTime();
        long next = NEXT.computeIfAbsent(villager, v -> now + FIRST_GAP + v.getRandom().nextInt(GAP_SPREAD));
        if (now < next) {
            return null;
        }
        NEXT.put(villager, now + MIN_GAP + villager.getRandom().nextInt(GAP_SPREAD));
        List<AbstractHorse> herd = new ArrayList<>();
        for (AbstractHorse horse : Wrangler.stock(villager, level)) {
            if (ready(horse) && room(villager, horse, villager.position())) {
                herd.add(horse);
            }
        }
        if (herd.isEmpty()) {
            return null;
        }
        return begin(villager, herd.get(villager.getRandom().nextInt(herd.size())), Phase.FETCH);
    }

    private static boolean ready(AbstractHorse horse) {
        return horse.isAlive() && !horse.isBaby() && !horse.isPassenger() && !horse.isVehicle()
                && !horse.isLeashed() && !((IForSale) horse).bh_billSold() && !busy(horse);
    }

    private static boolean owns(Villager villager, AbstractHorse horse) {
        return !horse.isTamed() && !horse.isPassenger() && !((IForSale) horse).bh_billSold()
                && villager.getUUID().equals(Wrangler.seller(horse));
    }

    private static boolean mayRide(Villager villager, @Nullable Ride ride, AbstractHorse horse) {
        return owns(villager, horse) || ride != null && ride.collecting && ride.horse == horse && wild(horse);
    }

    private static boolean wild(AbstractHorse horse) {
        return horse.isAlive() && !horse.isTamed() && !horse.isPassenger() && !horse.isLeashed()
                && Wrangler.seller(horse) == null && !((IForSale) horse).bh_billSold();
    }

    static boolean fetchStock(Villager villager, ServerLevel level, BlockPos pen) {
        if (villager.isNoAi() || villager.isPassenger() || villager.isSleeping() || villager.isTrading()
                || RIDES_NOW.containsKey(villager)) {
            return false;
        }
        AbstractHorse target = null;
        double nearest = Double.MAX_VALUE;
        Vec3 spot = Vec3.atBottomCenterOf(pen);
        for (AbstractHorse horse : level.getEntitiesOfClass(AbstractHorse.class, villager.getBoundingBox().inflate(24.0D),
                h -> ready(h) && wild(h) && !h.hasCustomName() && !Bandits.isFeral(h)
                        && !h.isSaddled())) {
            double distance = villager.distanceToSqr(horse);
            if (distance >= nearest || !room(villager, horse, spot)) {
                continue;
            }
            if (distance > MOUNT_REACH * MOUNT_REACH || !villager.hasLineOfSight(horse)) {
                var path = villager.getNavigation().createPath(horse, 1);
                if (path == null || !path.canReach()) {
                    continue;
                }
            }
            nearest = distance;
            target = horse;
        }
        if (target == null) {
            return false;
        }
        Ride ride = begin(villager, target, Phase.FETCH);
        ride.collecting = true;
        ride.pen = pen.immutable();
        return true;
    }

    private static BlockPos penOf(Villager villager, AbstractHorse horse) {
        BlockPos assigned = ((IForSale) horse).bh_getPen();
        if (assigned != null) {
            return assigned;
        }
        BlockPos best = horse.blockPosition();
        double near = Double.MAX_VALUE;
        for (BlockPos spot : ((IWranglerYard) villager).bh_yard()) {
            double d = spot.distSqr(horse.blockPosition());
            if (d < near && d < 64.0D) {
                near = d;
                best = spot;
            }
        }
        return best;
    }

    private static void fetch(Villager villager, Ride ride, ServerLevel level) {
        if (!alive(villager, ride)) {
            return;
        }
        if (ride.ticks % 20 == 1) {
            villager.getNavigation().moveTo(ride.horse, 0.6D);
        }
        if (ride.collecting) {
            if (villager.distanceTo(ride.horse) < MOUNT_REACH && villager.hasLineOfSight(ride.horse)
                    && mount(villager, ride, level)) {
                villager.getNavigation().stop();
                ride.mountSpot = Vec3.atBottomCenterOf(ride.pen);
                ride.phase = Phase.HOME;
                ride.ticks = 0;
            } else if (ride.ticks > FETCH_TIMEOUT) {
                finish(villager, ride);
            }
            return;
        }
        boolean close = villager.distanceTo(ride.horse) < 5.0D;
        boolean stuck = ride.ticks > 40 && villager.getNavigation().isDone();
        if (close || stuck || ride.ticks > FETCH_TIMEOUT) {
            villager.getNavigation().stop();
            if (!close || !room(villager, ride.horse, villager.position())) {
                finish(villager, ride);
                return;
            }
            ride.mountSpot = villager.position();
            ride.phase = Phase.CALL;
            ride.ticks = 0;
            whistle(villager);
            hop(ride.horse);
        }
    }

    private static void call(Villager villager, Ride ride, ServerLevel level) {
        if (!alive(villager, ride)) {
            return;
        }
        villager.getLookControl().setLookAt(ride.horse);
        ride.horse.getMoveControl().setWantedPosition(villager.getX(), villager.getY(), villager.getZ(), CALL_PACE);
        if (villager.distanceTo(ride.horse) < MOUNT_REACH && mount(villager, ride, level)) {
            planRoute(villager, ride, level);
            ride.phase = Phase.RIDE;
            ride.ticks = 0;
        } else if (ride.ticks > CALL_TIMEOUT) {
            finish(villager, ride);
        }
    }

    private static boolean room(Villager villager, AbstractHorse horse, Vec3 feet) {
        return horse.level().noCollision(horse, horse.getBoundingBox().move(feet.subtract(horse.position()))
                .expandTowards(0.0D, villager.getBbHeight() * 0.65D, 0.0D));
    }

    private static boolean mount(Villager villager, Ride ride, ServerLevel level) {
        if (!room(villager, ride.horse, ride.horse.position()) || !villager.startRiding(ride.horse, true)) {
            return false;
        }
        hop(ride.horse);
        Bandits.startRide(ride.horse);
        ride.horse.playSound(SoundEvents.HORSE_AMBIENT, 0.8F, 1.0F);
        ride.nextCall = level.getGameTime() + 200 + villager.getRandom().nextInt(300);
        return true;
    }

    private static void planRoute(Villager villager, Ride ride, ServerLevel level) {
        RandomSource random = villager.getRandom();
        Vec3 centre = Vec3.atBottomCenterOf(ride.pen);
        int legs = 4 + random.nextInt(4);
        int gallop = 1 + random.nextInt(legs - 1);
        ride.route.clear();
        ride.paces.clear();
        double angle = random.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < legs; i++) {
            angle += 0.6D + random.nextDouble() * 1.4D;
            double radius = ROUTE_MIN + random.nextDouble() * (ROUTE_MAX - ROUTE_MIN);
            int x = Mth.floor(centre.x + Math.cos(angle) * radius);
            int z = Mth.floor(centre.z + Math.sin(angle) * radius);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            ride.route.add(new Vec3(x + 0.5D, y, z + 0.5D));
            ride.paces.add(i == gallop ? GALLOP : i == 0 ? WALK : random.nextBoolean() ? TROT : random.nextInt(4) == 0 ? GALLOP : WALK);
        }
        ride.leg = 0;
    }

    private static void ride(Villager villager, Ride ride, ServerLevel level) {
        if (!mounted(villager, ride)) {
            return;
        }
        villager.setYRot(ride.horse.getYRot());
        if (level.getGameTime() >= ride.nextCall) {
            ride.nextCall = level.getGameTime() + 240 + villager.getRandom().nextInt(400);
            if (villager.getRandom().nextBoolean()) {
                whistle(villager);
            } else {
                ride.horse.playSound(ModSounds.HORSE_NEIGH, 0.9F, 1.0F);
            }
        }
        if (ride.leg >= ride.route.size()) {
            ride.phase = Phase.HOME;
            ride.ticks = 0;
            return;
        }
        Vec3 goal = ride.route.get(ride.leg);
        boolean idle = ride.horse.getNavigation().isDone();
        if (ride.ticks == 1 || idle && ride.ticks % 10 == 0) {
            if (!ride.horse.getNavigation().moveTo(goal.x, goal.y, goal.z, ride.paces.get(ride.leg))) {
                ride.misses++;
            }
        }
        boolean there = ride.horse.position().distanceToSqr(goal.x, ride.horse.getY(), goal.z) < 9.0D;
        if (there || ride.misses > 3 || ride.ticks > LEG_TIMEOUT) {
            ride.leg++;
            ride.ticks = 0;
            ride.misses = 0;
        }
    }

    private static void home(Villager villager, Ride ride) {
        if (!mounted(villager, ride)) {
            return;
        }
        Vec3 spot = ride.mountSpot;
        if (ride.ticks == 1 || ride.ticks % 40 == 0) {
            ride.horse.getNavigation().moveTo(spot.x, spot.y, spot.z, WALK);
        }
        if (ride.horse.position().distanceToSqr(spot) < 6.25D || ride.ticks > LEG_TIMEOUT * 2) {
            ride.horse.getNavigation().stop();
            villager.stopRiding();
            Bandits.endRide(ride.horse);
            whistle(villager);
            unarm(villager, ride);
            ride.phase = Phase.PEN;
            ride.ticks = 0;
        }
    }

    private static void pen(Villager villager, Ride ride, ServerLevel level) {
        AbstractHorse horse = ride.horse;
        if (horse == null || !horse.isAlive()) {
            finish(villager, ride);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(ride.pen);
        horse.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, WALK + 0.2D);
        villager.getLookControl().setLookAt(horse);
        if (horse.position().distanceToSqr(spot.x, horse.getY(), spot.z) < 1.0D || ride.ticks > CALL_TIMEOUT) {
            finish(villager, ride);
            if (ride.collecting && horse.position().distanceToSqr(spot) < 2.25D && wild(horse)) {
                Wrangler.finishCapture(villager, level, horse, ride.pen);
            }
        }
    }

    private static void fight(Villager villager, Ride ride, ServerLevel level) {
        arm(villager, ride);
        if (ride.ticks % 20 == 1 || ride.target == null || !ride.target.isAlive()) {
            ride.target = raider(villager, level);
        }
        LivingEntity target = ride.target;
        if (target == null) {
            if (++ride.calm > CALM_TICKS) {
                ride.calm = 0;
                if (villager.getVehicle() == ride.horse && ride.horse != null) {
                    ride.phase = Phase.HOME;
                    ride.ticks = 0;
                } else {
                    unarm(villager, ride);
                    finish(villager, ride);
                }
            }
            return;
        }
        ride.calm = 0;
        villager.getLookControl().setLookAt(target);
        boolean sees = villager.hasLineOfSight(target);
        boolean ready = BhGuns.ready(villager);
        if (--ride.reload <= 0 && ready && sees && villager.distanceTo(target) < RAID_SIGHT) {
            shoot(villager, target, level);
            ride.reload = 28 + villager.getRandom().nextInt(16);
        }
        if (ride.horse == null || !ride.horse.isAlive()) {
            AbstractHorse nearest = null;
            for (AbstractHorse horse : Wrangler.stock(villager, level)) {
                if (ready(horse) && room(villager, horse, villager.position())
                        && (nearest == null || horse.distanceTo(villager) < nearest.distanceTo(villager))) {
                    nearest = horse;
                }
            }
            if (nearest == null) {
                villager.getNavigation().stop();
                return;
            }
            ride.horse = nearest;
            ride.pen = penOf(villager, nearest);
            ride.mountSpot = villager.position();
            RIDDEN.put(nearest, villager);
            hop(nearest);
            whistle(villager);
        }
        if (villager.getVehicle() != ride.horse) {
            if (ride.ticks % 10 == 1) {
                villager.getNavigation().moveTo(ride.horse, 0.75D);
            }
            ride.horse.getMoveControl().setWantedPosition(villager.getX(), villager.getY(), villager.getZ(), CALL_PACE);
            if (villager.distanceTo(ride.horse) < MOUNT_REACH && mount(villager, ride, level)) {
                villager.getNavigation().stop();
                ride.chargeIn = 60 + villager.getRandom().nextInt(80);
            }
            return;
        }
        if (ride.charging) {
            ride.horse.getNavigation().moveTo(target, GALLOP + 0.15D);
            if (ride.horse.distanceTo(target) < 2.6D) {
                HorseCombat.chargeStrike(level, ride.horse, IHorseData.of(ride.horse), target);
                ride.horse.playSound(ModSounds.HORSE_CHARGE_THUD, 0.5F, 1.0F);
                ride.charging = false;
                ride.chargeIn = 100 + villager.getRandom().nextInt(100);
            } else if (--ride.chargeIn < -80) {
                ride.charging = false;
                ride.chargeIn = 80;
            }
            return;
        }
        if (--ride.chargeIn <= 0) {
            ride.charging = true;
            ride.horse.playSound(ModSounds.HORSE_NEIGH, 1.0F, 1.1F);
            return;
        }
        ride.ringAngle += 0.05D;
        if (ride.ticks % 10 == 1) {
            double x = target.getX() + Math.cos(ride.ringAngle) * RING;
            double z = target.getZ() + Math.sin(ride.ringAngle) * RING;
            ride.horse.getNavigation().moveTo(x, target.getY(), z, TROT + 0.3D);
        }
    }

    private static void shoot(Villager villager, LivingEntity target, ServerLevel level) {
        ItemStack bow = villager.getMainHandItem();
        if (BhGuns.isGun(bow)) {
            BhGuns.fire(villager, target);
            return;
        }
        Arrow arrow = new Arrow(level, villager, new ItemStack(Items.ARROW), bow.isEmpty() ? null : bow);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        double dx = target.getX() - villager.getX();
        double dy = target.getY(0.3333D) - arrow.getY();
        double dz = target.getZ() - villager.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + flat * 0.2D, dz, 3.15F, 5.0F);
        level.addFreshEntity(arrow);
        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), SoundEvents.CROSSBOW_SHOOT,
                SoundSource.NEUTRAL, 1.0F, 1.0F / (villager.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    private static @Nullable LivingEntity raider(Villager villager, ServerLevel level) {
        Raider best = null;
        double near = RAID_SIGHT * RAID_SIGHT;
        for (Raider raider : level.getEntitiesOfClass(Raider.class, villager.getBoundingBox().inflate(RAID_SIGHT),
                r -> r.isAlive() && !r.isSpectator())) {
            double d = raider.distanceToSqr(villager);
            if (d < near) {
                near = d;
                best = raider;
            }
        }
        return best;
    }

    private static void arm(Villager villager, Ride ride) {
        if (!ride.armed) {
            ride.stowed = villager.getMainHandItem().copy();
            ride.stowedChance = ((MobAccessor) villager).bh_dropChance(EquipmentSlot.MAINHAND);
            villager.setItemSlot(EquipmentSlot.MAINHAND, BhGuns.sidearm());
            villager.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            villager.setAggressive(true);
            ride.armed = true;
        }
    }

    private static void unarm(Villager villager, Ride ride) {
        if (ride.armed) {
            villager.setItemSlot(EquipmentSlot.MAINHAND, ride.stowed);
            villager.setDropChance(EquipmentSlot.MAINHAND, ride.stowedChance);
            villager.setAggressive(false);
            ride.armed = false;
        }
    }

    private static void hop(AbstractHorse horse) {
        settle(horse);
        double lift = HOP_STEP - horse.getAttributeValue(Attributes.STEP_HEIGHT);
        if (lift > 0.0D) {
            BhHorseAttributes.apply(horse, Attributes.STEP_HEIGHT, BhHorseAttributes.Source.ABILITY, RIDE_KEY,
                    lift, AttributeModifier.Operation.ADD_VALUE);
        }
    }

    private static void whistle(Villager villager) {
        villager.playSound(ModSounds.CALL_WHISTLE, 0.8F, 0.9F + villager.getRandom().nextFloat() * 0.2F);
    }

    private static boolean alive(Villager villager, Ride ride) {
        if (ride.horse == null || !ride.horse.isAlive() || ride.horse.isVehicle() && villager.getVehicle() != ride.horse
                || ride.horse.isLeashed()) {
            finish(villager, ride);
            return false;
        }
        return true;
    }

    private static boolean mounted(Villager villager, Ride ride) {
        if (ride.horse == null || !ride.horse.isAlive() || villager.getVehicle() != ride.horse) {
            finish(villager, ride);
            return false;
        }
        return true;
    }

    private static void finish(Villager villager, Ride ride) {
        unarm(villager, ride);
        if (ride.horse != null) {
            if (!ride.horse.isTamed() && (Wrangler.seller(ride.horse) == null || villager.getUUID().equals(Wrangler.seller(ride.horse)))) {
                ride.horse.getNavigation().stop();
                Bandits.endRide(ride.horse);
                settle(ride.horse);
                if (owns(villager, ride.horse)) {
                    Wrangler.corral(ride.horse);
                }
            }
            RIDDEN.remove(ride.horse, villager);
        }
        RIDES_NOW.remove(villager);
    }
}
