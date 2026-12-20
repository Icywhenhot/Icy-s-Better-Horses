package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.IBanditHorse;
import icy.betterhorses.net.IForSale;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.BhBreedHorse;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Herd {

    public enum Pace {
        WALK(0.10D, 0.06D, 0.14D, 0.18D, 6),
        TROT(0.172D, 0.155D, 0.19D, 0.30D, 8),
        GALLOP(0.42D, 0.30D, 0.52D, 0.60D, 12);

        public final double speed;
        public final int reach;
        private final double min;
        private final double max;
        private final double rush;

        Pace(double speed, double min, double max, double rush, int reach) {
            this.speed = speed;
            this.min = min;
            this.max = max;
            this.rush = rush;
            this.reach = reach;
        }

        public double catchUp(double behind) {
            return Math.clamp(speed * (1.0D + behind * 0.1D), behind < -3.0D ? 0.05D : min, behind > 6.0D ? rush : max);
        }
    }

    private static final int MAX = 12;
    private static final int TRAIL = 32;
    private static final double JOIN_RANGE = 20.0D;
    private static final double LOST_SQ = 64.0D * 64.0D;
    private static final double TRAILING_SQ = 26.0D * 26.0D;
    private static final double WAIT_SQ = 36.0D * 36.0D;
    private static final double SEEN_RANGE = 96.0D;
    private static final int RUN_ODDS = 10;
    private static final int TROT_ODDS = 4;
    private static final int OPEN_GROUND = 16;
    private static final int WARM_UP = 20;
    private static final int WIND_DOWN = 70;
    private static final int FLEE = 360;
    private static final int[] STEPS = {0, 1, -1, -2};

    private final List<AbstractHorse> members = new ArrayList<>();
    private final double[] backs = new double[MAX];
    private final double[] sides = new double[MAX];
    private final Vec3[] trail = new Vec3[TRAIL];
    private int crumbs;
    private Pace top = Pace.WALK;
    private int length;
    private int left;
    private int idle;
    private long seen;
    private long balked;
    private boolean strung;
    public float heading;
    public float course;

    private Herd(RandomSource random) {
        idle = 100 + random.nextInt(400);
    }

    public static void tick(AbstractHorse horse, IHorseData data) {
        if (!(horse.level() instanceof ServerLevel level)) return;
        Herd herd = data.bh_getHerd();
        if (herd == null) {
            if ((horse.tickCount + horse.getId()) % 80 == 0 && roams(horse)) {
                seek(level, horse);
            }
            return;
        }
        if (!roams(horse)) {
            herd.leave(horse);
            return;
        }
        AbstractHorse lead = herd.leader();
        if (lead == horse) {
            herd.step(level, horse);
        } else if (lead.isRemoved() || !lead.isAlive()) {
            herd.leave(lead);
        }
    }

    private static boolean roams(AbstractHorse horse) {
        if (horse.isTamed() || !(horse instanceof BhBreedHorse) || !horse.isAlive() || horse.isRemoved()
                || horse.isVehicle() || horse.isPassenger() || horse.isLeashed() || horse.isNoAi() || horse.isSaddled()) {
            return false;
        }
        IHorseData data = IHorseData.of(horse);
        HorseBreed breed = data.bh_getBreed();
        return !data.bh_isOwned() && !breed.isUndead() && !breed.isMule()
                && ((IForSale) horse).bh_getSeller() == null && !((IBanditHorse) horse).bh_isBanditHorse()
                && BhFeature.WILD_HERDS.on();
    }

    private static List<BhBreedHorse> near(ServerLevel level, AbstractHorse horse) {
        boolean donkey = IHorseData.of(horse).bh_getBreed().isDonkey();
        return level.getEntitiesOfClass(BhBreedHorse.class, horse.getBoundingBox().inflate(JOIN_RANGE, 12.0D, JOIN_RANGE),
                o -> o != horse && roams(o) && IHorseData.of(o).bh_getBreed().isDonkey() == donkey);
    }

    private static void seek(ServerLevel level, AbstractHorse horse) {
        List<BhBreedHorse> near = near(level, horse);
        if (near.isEmpty()) return;
        for (BhBreedHorse other : near) {
            Herd herd = IHorseData.of(other).bh_getHerd();
            if (herd != null && herd.members.size() < MAX) {
                herd.add(horse);
                return;
            }
        }
        Herd fresh = new Herd(horse.getRandom());
        fresh.add(horse);
        for (BhBreedHorse other : near) {
            if (IHorseData.of(other).bh_getHerd() == null && fresh.members.size() < MAX) {
                fresh.add(other);
            }
        }
        if (fresh.members.size() < 2) {
            fresh.leave(horse);
            return;
        }
        fresh.elect();
    }

    private void add(AbstractHorse horse) {
        members.add(horse);
        IHorseData.of(horse).bh_setHerd(this);
        line(members.size() - 1, horse.getRandom());
    }

    private void leave(AbstractHorse horse) {
        boolean led = leader() == horse;
        members.remove(horse);
        IHorseData.of(horse).bh_setHerd(null);
        if (members.size() == 1) {
            IHorseData.of(members.removeFirst()).bh_setHerd(null);
        } else if (led && !members.isEmpty()) {
            elect();
            rest();
        }
    }

    private void elect() {
        for (int i = 0; i < members.size(); i++) {
            if (!members.get(i).isBaby()) {
                members.addFirst(members.remove(i));
                return;
            }
        }
    }

    private void join(Herd other) {
        for (AbstractHorse horse : members) {
            other.add(horse);
        }
        members.clear();
    }

    public AbstractHorse leader() {
        return members.getFirst();
    }

    public boolean moving() {
        return left > 0 && leader().level().getGameTime() - seen < 5L;
    }

    public Pace pace() {
        if (top == Pace.GALLOP) {
            return left < 30 ? Pace.WALK : strung || left < WIND_DOWN || length - left < WARM_UP ? Pace.TROT : Pace.GALLOP;
        }
        return left < 20 ? Pace.WALK : top;
    }

    private void step(ServerLevel level, AbstractHorse lead) {
        seen = level.getGameTime();
        if (lead.tickCount % 40 == 0) {
            for (AbstractHorse horse : List.copyOf(members)) {
                if (horse != lead && (horse.isRemoved() || horse.level() != level || horse.distanceToSqr(lead) > LOST_SQ)) {
                    leave(horse);
                }
            }
            if (members.isEmpty()) return;
        }
        if (left > 0) {
            if (crumbs == 0 || lead.position().distanceToSqr(trail[(crumbs - 1) % TRAIL]) >= 1.0D) {
                trail[crumbs++ % TRAIL] = lead.position();
            }
            if (left % 10 == 0) {
                double last = 0.0D;
                for (AbstractHorse horse : members) {
                    last = Math.max(last, horse.distanceToSqr(lead));
                }
                strung = last > TRAILING_SQ;
                if (last > WAIT_SQ) left = 1;
            }
            if (--left == 0) rest();
            return;
        }
        if (--idle > 0) return;
        for (BhBreedHorse other : near(level, lead)) {
            Herd herd = IHorseData.of(other).bh_getHerd();
            if (herd != null && herd != this && herd.members.size() + members.size() <= MAX) {
                join(herd);
                return;
            }
        }
        idle = 100;
        if (!level.hasNearbyAlivePlayer(lead.getX(), lead.getY(), lead.getZ(), SEEN_RANGE)) return;
        RandomSource random = lead.getRandom();
        if (random.nextInt(RUN_ODDS) == 0 && run(level, random.nextFloat() * 360.0F, 180.0F, OPEN_GROUND, 360 + random.nextInt(280))) {
            return;
        }
        float way = scout(level, random.nextFloat() * 360.0F, 180.0F, Pace.TROT.reach, Pace.WALK.reach);
        if (!Float.isNaN(way)) {
            depart(way, random.nextInt(TROT_ODDS) == 0 ? Pace.TROT : Pace.WALK, 100 + random.nextInt(120));
        }
    }

    private boolean run(ServerLevel level, float way, float spread, int least, int ticks) {
        float open = scout(level, way, spread, OPEN_GROUND + 8, least);
        if (Float.isNaN(open)) return false;
        depart(open, Pace.GALLOP, ticks);
        return true;
    }

    public boolean bolting() {
        return moving() && top == Pace.GALLOP;
    }

    public boolean bolt(ServerLevel level, Vec3 from) {
        if (IHorseData.of(leader()).bh_getBreed().isDonkey()) return false;
        Vec3 away = Vec3.ZERO;
        for (AbstractHorse horse : members) {
            away = away.add(horse.position().subtract(from));
        }
        if (bolting() && (length - left < WARM_UP * 2
                || left > FLEE / 2 && Vec3.directionFromRotation(0.0F, heading).dot(away) > 0.0D)) {
            return true;
        }
        if (level.getGameTime() < balked) return false;
        members.sort(Comparator.comparing(AbstractHorse::isBaby).thenComparingDouble(h -> -h.distanceToSqr(from)));
        float way = (float) (Mth.atan2(away.z, away.x) * Mth.RAD_TO_DEG) - 90.0F;
        for (int i = 0; i < members.size() && (i == 0 || !members.get(i).isBaby()); i++) {
            members.addFirst(members.remove(i));
            if (run(level, way, 100.0F, 4, FLEE) || run(level, way, 180.0F, 2, FLEE)) {
                length += WARM_UP;
                return true;
            }
        }
        balked = level.getGameTime() + 40L;
        return false;
    }

    public void rest() {
        left = 0;
        idle = 300 + leader().getRandom().nextInt(600);
    }

    private void depart(float way, Pace pace, int ticks) {
        heading = way;
        course = way;
        top = pace;
        length = ticks;
        left = ticks;
        crumbs = 0;
        strung = false;
        seen = leader().level().getGameTime();
        Vec3 dir = Vec3.directionFromRotation(0.0F, way);
        List<AbstractHorse> rest = members.subList(1, members.size());
        rest.sort(Comparator.comparingDouble(h -> -h.position().dot(dir)));
        for (int i = 0; i + 1 < rest.size(); i += 2) {
            if (across(rest.get(i), dir) < across(rest.get(i + 1), dir)) {
                rest.add(i, rest.remove(i + 1));
            }
        }
        for (int i = 1; i < members.size(); i++) {
            line(i, leader().getRandom());
        }
    }

    private static double across(AbstractHorse horse, Vec3 dir) {
        return horse.getZ() * dir.x - horse.getX() * dir.z;
    }

    private void line(int i, RandomSource random) {
        backs[i] = 1.7D * i + random.nextDouble() * 0.8D;
        sides[i] = (1.4D + random.nextDouble() * 1.3D) * (i % 2 == 0 ? -1.0D : 1.0D);
    }

    public double back(AbstractHorse horse) {
        return backs[members.indexOf(horse)];
    }

    public double side(AbstractHorse horse) {
        return sides[members.indexOf(horse)];
    }

    public Vec3 behind(double back) {
        Vec3 at = leader().position();
        if (back > 0.0D) {
            for (int i = crumbs - 1; i >= Math.max(0, crumbs - TRAIL); i--) {
                Vec3 crumb = trail[i % TRAIL];
                double gap = at.distanceTo(crumb);
                if (gap >= back) return at.lerp(crumb, back / gap);
                back -= gap;
                at = crumb;
            }
        }
        return at.subtract(Vec3.directionFromRotation(0.0F, crumbs < 2 ? heading : leader().getYRot()).scale(back));
    }

    public float scout(ServerLevel level, float way, float spread, int reach, int least) {
        AbstractHorse lead = leader();
        PathfindingContext ctx = new PathfindingContext(level, lead);
        float best = Float.NaN;
        int far = least - 1;
        for (float off = 0.0F; off <= spread; off += 20.0F) {
            for (int sign = 1; sign >= (off == 0.0F ? 1 : -1); sign -= 2) {
                int got = clear(level, ctx, lead.position(), Vec3.directionFromRotation(0.0F, way + off * sign), reach);
                if (got == reach) return Mth.wrapDegrees(way + off * sign);
                if (got > far) {
                    far = got;
                    best = Mth.wrapDegrees(way + off * sign);
                }
            }
        }
        return best;
    }

    private static int clear(ServerLevel level, PathfindingContext ctx, Vec3 from, Vec3 dir, int reach) {
        int y = Mth.floor(from.y + 0.5D);
        for (int d = 1; d <= reach; d++) {
            double x = from.x + dir.x * d;
            double z = from.z + dir.z * d;
            int mid = ground(level, ctx, x, y, z);
            if (mid == Integer.MIN_VALUE
                    || ground(level, ctx, x - dir.z * 0.9D, y, z + dir.x * 0.9D) == Integer.MIN_VALUE
                    || ground(level, ctx, x + dir.z * 0.9D, y, z - dir.x * 0.9D) == Integer.MIN_VALUE) {
                return d - 1;
            }
            y = mid;
        }
        return reach;
    }

    public static boolean footing(ServerLevel level, AbstractHorse horse, Vec3 at) {
        return ground(level, new PathfindingContext(level, horse), at.x, Mth.floor(at.y + 0.5D), at.z) != Integer.MIN_VALUE;
    }

    private static int ground(ServerLevel level, PathfindingContext ctx, double x, int y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), y, Mth.floor(z));
        if (!level.isPositionEntityTicking(pos)) return Integer.MIN_VALUE;
        for (int step : STEPS) {
            PathType type = WalkNodeEvaluator.getPathTypeStatic(ctx, pos.setY(y + step));
            if (type == PathType.WALKABLE || type == PathType.WATER_BORDER) {
                pos.setY(y + step + 1);
                return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() ? y + step : Integer.MIN_VALUE;
            }
        }
        return Integer.MIN_VALUE;
    }
}
