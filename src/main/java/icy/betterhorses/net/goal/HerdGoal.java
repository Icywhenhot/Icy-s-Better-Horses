package icy.betterhorses.net.goal;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.feature.Herd;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class HerdGoal extends Goal {

    private static final double STRAY_SQ = 144.0D;
    private static final double CLOSE_SQ = 49.0D;
    private static final double CUT_OFF_SQ = 196.0D;
    private static final int LOOK_EVERY = 5;

    private final AbstractHorse horse;
    private final boolean foal;
    private int delay;
    private int repath;
    private int bumped;
    private double side;
    private double wide;

    public HerdGoal(AbstractHorse horse, boolean foal) {
        this.horse = horse;
        this.foal = foal;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Herd herd = IHorseData.of(horse).bh_getHerd();
        return herd != null && horse.isBaby() == foal && (herd.moving() || horse.distanceToSqr(herd.leader()) > STRAY_SQ);
    }

    @Override
    public boolean canContinueToUse() {
        Herd herd = IHorseData.of(horse).bh_getHerd();
        return herd != null && (herd.moving() || horse.distanceToSqr(herd.leader()) > CLOSE_SQ);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        Herd herd = IHorseData.of(horse).bh_getHerd();
        delay = herd.leader() == horse ? 0 : horse.getRandom().nextInt(herd.pace() == Herd.Pace.WALK ? 16 : 7);
        repath = 0;
        bumped = 0;
        side = 0.0D;
        wide = 1.0D;
        horse.getNavigation().stop();
    }

    @Override
    public void stop() {
        horse.getNavigation().stop();
    }

    @Override
    public void tick() {
        Herd herd = IHorseData.of(horse).bh_getHerd();
        if (herd == null || delay-- > 0) return;
        if (repath > 0) repath--;
        bumped = horse.horizontalCollision ? bumped + 1 : 0;
        if (!herd.moving()) {
            walkTo(herd.leader().position(), Herd.Pace.TROT.speed);
        } else if (herd.leader() == horse) {
            lead(herd);
        } else {
            follow(herd);
        }
    }

    private void lead(Herd herd) {
        Herd.Pace pace = herd.pace();
        boolean jammed = bumped > 8;
        if (jammed || horse.tickCount % LOOK_EVERY == 0) {
            ServerLevel level = (ServerLevel) horse.level();
            float way = jammed ? horse.getYRot() + 180.0F
                    : Mth.approachDegrees(herd.heading, herd.course, 10.0F) + (float) horse.getRandom().nextGaussian() * 3.0F;
            float open = herd.scout(level, way, 100.0F, pace.reach, 3);
            if (Float.isNaN(open)) {
                open = herd.scout(level, way, 180.0F, pace.reach, 2);
            }
            if (Float.isNaN(open)) {
                herd.rest();
                return;
            }
            herd.heading = open;
            bumped = 0;
            if (Mth.degreesDifferenceAbs(herd.heading, herd.course) > 100.0F) {
                herd.course = herd.heading;
            }
        }
        float turn = Mth.degreesDifferenceAbs(horse.getYRot(), herd.heading);
        float yaw = Mth.approachDegrees(horse.getYRot(), herd.heading, Math.max(pace == Herd.Pace.GALLOP ? 6.0F : 9.0F, turn * 0.25F));
        head(Vec3.directionFromRotation(0.0F, yaw).scale(4.0D).add(horse.position()), pace.speed * (1.0D - 0.5D * Math.min(turn / 90.0F, 1.0F)));
    }

    private void follow(Herd herd) {
        double back = herd.back(horse);
        Vec3 spot = herd.behind(back);
        if (horse.distanceToSqr(spot) > CUT_OFF_SQ || bumped > 10 || repath > 0 && !horse.getNavigation().isDone()) {
            walkTo(spot, herd.pace().catchUp(10.0D));
            return;
        }
        Vec3 ahead = herd.behind(back - 2.0D);
        Vec3 dir = ahead.subtract(herd.behind(back + 2.0D)).multiply(1.0D, 0.0D, 1.0D).normalize();
        Vec3 right = new Vec3(-dir.z, 0.0D, dir.x);
        if ((horse.tickCount + horse.getId()) % LOOK_EVERY == 0) {
            wide = roomFor(ahead, right, herd.side(horse));
        }
        side += (herd.side(horse) * wide - side) * 0.12D;
        spot = spot.add(right.scale(side));
        double behind = spot.subtract(horse.position()).dot(dir);
        head(spot.add(dir.scale(Math.max(4.0D, 4.0D - behind))), herd.pace().catchUp(behind));
    }

    private double roomFor(Vec3 at, Vec3 right, double want) {
        ServerLevel level = (ServerLevel) horse.level();
        for (double part = 1.0D; part > 0.2D; part -= 0.4D) {
            if (Herd.footing(level, horse, at.add(right.scale(want * part)))) return part;
        }
        return 0.0D;
    }

    private void walkTo(Vec3 at, double speed) {
        if (repath > 0) return;
        repath = 20;
        horse.getNavigation().moveTo(at.x, at.y, at.z, modifier(speed));
    }

    private void head(Vec3 at, double speed) {
        horse.getNavigation().stop();
        horse.getMoveControl().setWantedPosition(at.x, horse.getY(), at.z, modifier(speed));
        horse.getLookControl().setLookAt(at.x, horse.getEyeY(), at.z);
    }

    private double modifier(double speed) {
        return modifier(horse, speed);
    }

    static double modifier(AbstractHorse horse, double speed) {
        return Math.sqrt(speed / 2.16D) / horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }
}
