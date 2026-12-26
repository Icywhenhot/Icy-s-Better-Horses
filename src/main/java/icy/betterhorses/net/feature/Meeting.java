package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhFarmCarts;
import icy.betterhorses.net.BhVoice;
import icy.betterhorses.net.BhWagonHitch;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.IBanditHorse;
import icy.betterhorses.net.IForSale;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModSounds;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.goal.HorseStayGoal;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.CommandType;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public final class Meeting {

    private record Muzzle(double reach, double high, double neck, double base) {

        double swing(double at) {
            double r = Math.hypot(reach - neck, high - base);
            double up = at - base;
            return Math.sqrt(Math.max(0.1D, r * r - up * up));
        }
    }

    private enum Stance { ANGLED, ABREAST, PASSING }

    private record Layout(Vec3 walker, float walkerYaw, Vec3 host, float hostYaw, Vec3 spot) {}

    private static final class Guest {
        final AbstractHorse horse;
        final Vec3 post;
        final float yaw;
        final @Nullable Path path;
        final ResourceKey<CommandType> command;
        boolean set;
        int seen;

        Guest(AbstractHorse horse, Vec3 post, float yaw, @Nullable Path path) {
            this.horse = horse;
            this.post = post;
            this.yaw = yaw;
            this.path = path;
            this.command = IHorseData.of(horse).bh_getCommand();
        }
    }

    private static final double RANGE = 10.0D;
    private static final double TALLER = 0.7D;
    private static final double LOWEST_OVER_FENCE = 1.25D;
    private static final int TRIES = 14;
    private static final int PATHS = 3;
    private static final int WALK_LIMIT = 300;
    private static final int GRACE = 15;
    private static final int LENGTH = 120;
    private static final int STRIKE = 74;
    private static final double PUSHED = 0.7D;
    private static final double FOLLOW_SQ = 7.5D;

    private final Guest walker;
    private final Guest host;
    private final Vec3 spot;
    private int age;
    private long began = -1L;
    private long ticked;
    private boolean done;
    private @Nullable AbstractHorse cross;

    private Meeting(Guest walker, Guest host, Vec3 spot) {
        this.walker = walker;
        this.host = host;
        this.spot = spot;
    }

    private static Muzzle muzzle(AbstractHorse horse) {
        return switch (IHorseData.of(horse).bh_getBreed()) {
            case ARABIAN, MORGAN, SMALL_SKELETON_HORSE, SMALL_ZOMBIE_HORSE, SMALL_STRAY_HORSE, SMALL_SCULK_HORSE,
                 SMALL_HUSK_HORSE, SMALL_DROWNED_HORSE -> new Muzzle(1.69D, 1.43D, 0.68D, 1.14D);
            case PERCHERON, CLYDESDALE, BELGIAN, LARGE_SKELETON_HORSE, LARGE_ZOMBIE_HORSE, LARGE_STRAY_HORSE,
                 LARGE_SCULK_HORSE, LARGE_HUSK_HORSE, LARGE_DROWNED_HORSE -> new Muzzle(1.82D, 1.92D, 0.79D, 1.57D);
            case SHIRE -> new Muzzle(1.83D, 2.10D, 0.80D, 1.75D);
            case GIGANTEUS -> new Muzzle(2.11D, 2.56D, 0.97D, 2.12D);
            case FRIESIAN -> new Muzzle(1.71D, 1.68D, 0.70D, 1.39D);
            case ICELANDIC -> new Muzzle(1.55D, 1.28D, 0.67D, 0.96D);
            case HAFLINGER, PRZEWALSKI -> new Muzzle(1.50D, 1.48D, 0.68D, 1.27D);
            case TARPAN -> new Muzzle(1.69D, 1.47D, 0.73D, 1.14D);
            case ANDALUSIAN_DONKEY -> new Muzzle(1.48D, 1.65D, 0.54D, 1.21D);
            case ASINARA_DONKEY -> new Muzzle(1.36D, 1.29D, 0.52D, 0.91D);
            case MAMMOTH_DONKEY, POITOU_DONKEY -> new Muzzle(1.53D, 1.83D, 0.57D, 1.33D);
            case PEGA_DONKEY -> new Muzzle(1.57D, 1.70D, 0.56D, 1.27D);
            case ZAMORANO_DONKEY -> new Muzzle(1.46D, 1.47D, 0.52D, 1.02D);
            case SMALL_MULE -> new Muzzle(1.57D, 1.49D, 0.67D, 1.15D);
            case LARGE_MULE -> new Muzzle(1.80D, 1.86D, 0.77D, 1.51D);
            default -> new Muzzle(1.69D, 1.56D, 0.68D, 1.27D);
        };
    }

    public static boolean free(AbstractHorse horse) {
        return calm(horse) && horse.onGround() && !horse.isEating() && horse.goalSelector.getAvailableGoals().stream()
                .noneMatch(goal -> goal.isRunning() && goal.getPriority() <= 4 && goal.getFlags().contains(Goal.Flag.MOVE)
                        && !(goal.getGoal() instanceof HorseStayGoal));
    }

    private static boolean calm(AbstractHorse horse) {
        if (!(horse instanceof BhBreedHorse) || !horse.isAlive() || horse.isRemoved() || horse.isBaby()
                || horse.isVehicle() || horse.isPassenger() || horse.isLeashed() || horse.isNoAi() || horse.isInWater()
                || horse.isStanding() || horse.isInLove() || horse.getScale() != 1.0F || horse.hurtTime > 0 || horse.isOnFire()) {
            return false;
        }
        IHorseData data = IHorseData.of(horse);
        return data.bh_getSpookTicks() <= 0 && data.bh_getCombatTarget() == null && !data.bh_hasCartGear()
                && (data.bh_getHerd() == null || !data.bh_getHerd().moving())
                && !BhWagonHitch.hitched(horse) && !BhFarmCarts.hitched(horse) && HorseCartEntity.coachOfPartner(horse) == null
                && ((IForSale) horse).bh_getSeller() == null && !((IBanditHorse) horse).bh_isBanditHorse();
    }

    private static boolean greets(AbstractHorse horse) {
        return free(horse) && IHorseData.of(horse).bh_getBreed() != HorseBreed.MINIATURE_DONKEY;
    }

    private static boolean stays(AbstractHorse horse) {
        IHorseData data = IHorseData.of(horse);
        return data.bh_isOwned() && data.bh_getCommand().equals(BhContent.COMMAND_STAY.getKey());
    }

    private static @Nullable Player followed(AbstractHorse horse) {
        IHorseData data = IHorseData.of(horse);
        return data.bh_isOwned() && data.bh_getCommand().equals(BhContent.COMMAND_FOLLOW.getKey())
                ? horse.level().getPlayerByUUID(data.bh_getOwner()) : null;
    }

    private static boolean strays(@Nullable Player owner, Vec3 post) {
        return owner != null && owner.position().distanceToSqr(post) > FOLLOW_SQ;
    }

    static boolean seek(ServerLevel level, AbstractHorse horse) {
        if (!greets(horse)) return false;
        long now = level.getGameTime();
        double high = muzzle(horse).high();
        List<BhBreedHorse> near = level.getEntitiesOfClass(BhBreedHorse.class, horse.getBoundingBox().inflate(RANGE, 1.0D, RANGE),
                o -> o != horse && greets(o) && IHorseData.of(o).bh_social().ready(now)
                        && Math.abs(muzzle(o).high() - high) <= TALLER && !(stays(o) && stays(horse)));
        if (near.isEmpty()) return false;
        AbstractHorse other = Util.getRandom(near, horse.getRandom());
        boolean waits = stays(horse) || followed(horse) != null && followed(other) == null && !stays(other);
        Meeting plan = waits ? arrange(level, other, horse) : arrange(level, horse, other);
        if (plan == null) return false;
        plan.ticked = now;
        IHorseData.of(plan.walker.horse).bh_social().join(plan);
        IHorseData.of(plan.host.horse).bh_social().join(plan);
        return true;
    }

    private static @Nullable Meeting arrange(ServerLevel level, AbstractHorse walker, AbstractHorse host) {
        Muzzle a = muzzle(walker);
        Muzzle b = muzzle(host);
        double high = Mth.lerp(0.35D, Math.min(a.high(), b.high()), Math.max(a.high(), b.high()));
        BlockHitResult rail = level.clip(new ClipContext(host.position().add(0.0D, 0.6D, 0.0D), walker.position().add(0.0D, 0.6D, 0.0D),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, walker));
        boolean fence = rail.getType() == HitResult.Type.BLOCK && rail.getDirection().getAxis().isHorizontal();
        Player leadA = followed(walker);
        Player leadB = followed(host);
        if (fence && high < LOWEST_OVER_FENCE) return null;
        RandomSource random = walker.getRandom();
        int paths = 0;
        for (int i = 0; i < TRIES && paths < PATHS; i++) {
            Layout plan = fence && !stays(host) ? overRail(host.getY(), a, b, high, rail, random)
                    : beside(walker, host, a, b, high, random);
            if (strays(leadA, plan.walker) || strays(leadB, plan.host)
                    || !stands(level, walker, plan.walker) || !stands(level, host, plan.host)
                    || boxAt(walker, plan.walker).inflate(0.04D).intersects(boxAt(host, plan.host))
                    || !open(level, walker, plan.walker, plan.spot) || !open(level, host, plan.host, plan.spot)) {
                continue;
            }
            paths++;
            Path there = route(walker, plan.walker);
            Path here = route(host, plan.host);
            if (there == null && far(walker, plan.walker) || here == null && far(host, plan.host)) continue;
            return new Meeting(new Guest(walker, plan.walker, plan.walkerYaw, there), new Guest(host, plan.host, plan.hostYaw, here), plan.spot);
        }
        return null;
    }

    private static Layout beside(AbstractHorse walker, AbstractHorse host, Muzzle a, Muzzle b, double high, RandomSource random) {
        Vec3 to = walker.position().subtract(host.position());
        float toward = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0F;
        double side = random.nextBoolean() ? 1.0D : -1.0D;
        float yaw;
        float turned;
        double bendA = 0.0D;
        double bendB = 0.0D;
        switch (Util.getRandom(Stance.values(), random)) {
            case ABREAST -> {
                yaw = Math.round(host.getYRot() / 90.0F) * 90.0F + random.nextInt(17) - 8;
                side = Mth.wrapDegrees(toward - yaw) < 0.0F ? 1.0D : -1.0D;
                turned = yaw + (float) side * random.nextInt(8);
                double half = (walker.getBbWidth() + host.getBbWidth()) * 0.25D + 0.09D;
                bendA = -side * lean(half, a, high);
                bendB = side * lean(half, b, high);
            }
            case PASSING -> {
                yaw = toward + (float) side * 15.0F;
                turned = yaw + 180.0F + random.nextInt(17) - 8;
                double bend = side * (15.0D + random.nextInt(25)) * Mth.DEG_TO_RAD;
                bendA = bend;
                bendB = bend;
            }
            default -> {
                float open = 90.0F + random.nextInt(55);
                yaw = toward + (float) side * (90.0F - open * 0.5F);
                turned = yaw + (float) side * open;
            }
        }
        Vec3 spot = muzzleAt(host.position(), yaw, b, high, bendB, 1.0D);
        return new Layout(muzzleAt(spot, turned, a, high, bendA, -1.0D), turned, host.position(), yaw, spot);
    }

    private static Layout overRail(double y, Muzzle a, Muzzle b, double high, BlockHitResult rail, RandomSource random) {
        BlockPos at = rail.getBlockPos();
        Direction out = rail.getDirection();
        double along = random.nextDouble() * 4.0D - 2.0D;
        Vec3 spot = new Vec3(at.getX() + 0.5D + (out.getAxis() == Direction.Axis.X ? 0.0D : along), y + high,
                at.getZ() + 0.5D + (out.getAxis() == Direction.Axis.Z ? 0.0D : along));
        int slant = random.nextInt(81) - 40;
        float yaw = out.getOpposite().toYRot() + slant;
        float turned = out.toYRot() - slant + random.nextInt(11) - 5;
        return new Layout(muzzleAt(spot, turned, a, high, 0.0D, -1.0D), turned, muzzleAt(spot, yaw, b, high, 0.0D, -1.0D), yaw, spot);
    }

    private static double lean(double half, Muzzle muzzle, double high) {
        return Math.asin(Mth.clamp(half / muzzle.swing(high), 0.0D, 0.9D));
    }

    private static Vec3 muzzleAt(Vec3 from, float yaw, Muzzle muzzle, double high, double bend, double way) {
        double swing = muzzle.swing(high);
        Vec3 ahead = Vec3.directionFromRotation(0.0F, yaw);
        Vec3 left = new Vec3(ahead.z, 0.0D, -ahead.x);
        return from.add(ahead.scale(way * (muzzle.neck() + swing * Math.cos(bend)))).add(left.scale(way * swing * Math.sin(bend)))
                .add(0.0D, way * high, 0.0D);
    }

    private static AABB boxAt(AbstractHorse horse, Vec3 post) {
        return horse.getDimensions(horse.getPose()).makeBoundingBox(post).deflate(1.0E-3D);
    }

    private static boolean stands(ServerLevel level, AbstractHorse horse, Vec3 post) {
        if (!far(horse, post)) return true;
        AABB box = boxAt(horse, post);
        return Herd.footing(level, horse, post) && level.noCollision(horse, box)
                && !level.noCollision(horse, box.contract(0.0D, box.getYsize() - 0.1D, 0.0D).move(0.0D, -0.2D, 0.0D));
    }

    private boolean calm(ServerLevel level, Guest guest) {
        return guest.horse.level() == level && calm(guest.horse) && IHorseData.of(guest.horse).bh_social().meeting() == this
                && guest.command.equals(IHorseData.of(guest.horse).bh_getCommand());
    }

    private static boolean open(ServerLevel level, AbstractHorse horse, Vec3 post, Vec3 spot) {
        Vec3 from = new Vec3(post.x, spot.y, post.z);
        return level.clip(new ClipContext(from, spot, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, horse)).getType() == HitResult.Type.MISS;
    }

    private static boolean far(AbstractHorse horse, Vec3 post) {
        return horse.position().distanceToSqr(post) > 0.04D;
    }

    private static @Nullable Path route(AbstractHorse horse, Vec3 post) {
        if (!far(horse, post)) return null;
        Path path = horse.getNavigation().createPath(BlockPos.containing(post), 0);
        return path != null && path.canReach() && path.getNodeCount() < horse.position().distanceTo(post) * 2.0D + 6.0D ? path : null;
    }

    private Guest guest(AbstractHorse horse) {
        return walker.horse == horse ? walker : host;
    }

    public AbstractHorse other(AbstractHorse horse) {
        return walker.horse == horse ? host.horse : walker.horse;
    }

    public @Nullable Path path(AbstractHorse horse) {
        return guest(horse).path;
    }

    public Vec3 post(AbstractHorse horse) {
        return guest(horse).post;
    }

    public float yaw(AbstractHorse horse) {
        return guest(horse).yaw;
    }

    public boolean scared(AbstractHorse horse) {
        return cross != null && cross != horse && done && !stays(horse) && horse.isAlive();
    }

    public void check(AbstractHorse horse, boolean set) {
        Guest guest = guest(horse);
        guest.seen = age;
        guest.set = set;
    }

    void tick(ServerLevel level, AbstractHorse horse) {
        if (!calm(level, walker) || !calm(level, host)) {
            end();
            return;
        }
        long now = level.getGameTime();
        if (horse != walker.horse) {
            if (now - ticked > GRACE) end();
            return;
        }
        ticked = now;
        age++;
        if (age - walker.seen > GRACE || age - host.seen > GRACE || pushed(walker) || pushed(host)) {
            end();
            return;
        }
        if (began >= 0L) {
            play((int) (now - began));
        } else if (walker.set && host.set) {
            begin(now);
        } else if (age > WALK_LIMIT) {
            end();
        }
    }

    private boolean pushed(Guest guest) {
        return guest.set && guest.horse.position().subtract(guest.post).horizontalDistance() > PUSHED;
    }

    private void begin(long now) {
        began = now;
        RandomSource random = walker.horse.getRandom();
        if (random.nextFloat() < friction()) {
            cross = random.nextInt(3) == 0 ? walker.horse : host.horse;
        }
        Vec3 off = walker.horse.position().subtract(walker.post).add(host.horse.position().subtract(host.post)).scale(0.5D);
        for (Guest guest : List.of(walker, host)) {
            int clip = cross == null ? Greeting.GREET : cross == guest.horse ? Greeting.STOMP : Greeting.STARTLE;
            IHorseData.of(guest.horse).bh_setGreeting(new Greeting(clip, began, spot.add(off)));
        }
    }

    private void play(int t) {
        if (t == 24) BhVoice.snort(walker.horse, 0.5F);
        if (cross == null) {
            if (t == 54) BhVoice.nicker(host.horse, 0.5F);
        } else if (t == 56) {
            if (cross.getRandom().nextBoolean()) {
                BhVoice.squeal(cross, 0.7F);
            } else {
                BhVoice.warn(cross, 0.8F, 1.0F);
            }
        } else if (t == STRIKE) {
            cross.playSound(ModSounds.HORSE_STOMP, 0.6F, 1.0F);
        } else if (t == STRIKE + 8) {
            BhVoice.snort(other(cross), 0.7F);
        }
        if (t >= LENGTH) {
            done = true;
            end();
        }
    }

    private float friction() {
        IHorseData a = IHorseData.of(walker.horse);
        IHorseData b = IHorseData.of(host.horse);
        float odds = 0.35F;
        if (a.bh_getHerd() != null && a.bh_getHerd() == b.bh_getHerd()) odds -= 0.25F;
        if (a.bh_isOwned() && Objects.equals(a.bh_getOwner(), b.bh_getOwner())) {
            odds -= 0.002F * Math.min(a.bh_getBond(), b.bh_getBond());
        }
        if (stallion(a) && stallion(b)) odds += 0.25F;
        if (a.bh_isGelded() || b.bh_isGelded()) odds -= 0.08F;
        if (a.bh_getBreed().isWild() || b.bh_getBreed().isWild()) odds += 0.1F;
        if (a.bh_getBreed().isDonkey() != b.bh_getBreed().isDonkey()) odds += 0.1F;
        return Math.max(odds, 0.05F);
    }

    private static boolean stallion(IHorseData data) {
        return !data.bh_isGelded() && data.bh_getGender().equals(BhContent.MALE.getKey());
    }

    void end() {
        for (Guest guest : List.of(walker, host)) {
            Social social = IHorseData.of(guest.horse).bh_social();
            if (social.meeting() == this) social.leave(guest.horse);
        }
    }
}
