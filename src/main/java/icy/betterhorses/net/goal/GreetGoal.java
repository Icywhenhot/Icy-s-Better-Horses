package icy.betterhorses.net.goal;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.feature.Meeting;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class GreetGoal extends Goal {

    private static final double WALK = 0.10D;
    private static final double CREEP = 0.05D;
    private static final double NEAR = 1.2D;
    private static final double THERE = 0.2D;
    private static final double CLOSE_ENOUGH = 0.5D;
    private static final int FUSSING = 30;
    private static final float TURN = 6.0F;
    private static final float TURN_AWAY = 9.0F;

    private final AbstractHorse horse;
    private @Nullable Meeting meeting;
    private int close;
    private boolean placed;
    private @Nullable Vec3 away;

    public GreetGoal(AbstractHorse horse) {
        this.horse = horse;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return IHorseData.of(horse).bh_social().meeting() != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (meeting == null) return false;
        if (IHorseData.of(horse).bh_social().meeting() == meeting) return true;
        if (away == null && meeting.scared(horse)) {
            away = DefaultRandomPos.getPosAway(horse, 8, 3, meeting.other(horse).position());
        }
        return away != null && horse.hurtTime == 0 && Mth.degreesDifferenceAbs(horse.getYRot(), toward(away)) > 20.0F;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        meeting = IHorseData.of(horse).bh_social().meeting();
        close = 0;
        placed = false;
        away = null;
        horse.getNavigation().stop();
        if (meeting.path(horse) != null) {
            horse.getNavigation().moveTo(meeting.path(horse), HerdGoal.modifier(horse, WALK));
        }
    }

    @Override
    public void stop() {
        horse.getNavigation().stop();
        if (away != null) {
            horse.getNavigation().moveTo(away.x, away.y, away.z, HerdGoal.modifier(horse, WALK));
        }
        meeting = null;
    }

    @Override
    public void tick() {
        if (meeting == null) return;
        if (away != null) {
            face(Mth.approachDegrees(horse.getYRot(), toward(away), TURN_AWAY));
            return;
        }
        Vec3 post = meeting.post(horse);
        double gap = post.subtract(horse.position()).horizontalDistance();
        if (!placed) {
            if (gap > NEAR && !horse.getNavigation().isDone()) {
                meeting.check(horse, false);
                return;
            }
            close++;
            placed = gap < THERE || close > FUSSING && gap < CLOSE_ENOUGH;
            if (!placed) {
                horse.getNavigation().stop();
                horse.getMoveControl().setWantedPosition(post.x, horse.getY(), post.z, HerdGoal.modifier(horse, CREEP));
                meeting.check(horse, false);
                return;
            }
        }
        float yaw = Mth.approachDegrees(horse.getYRot(), meeting.yaw(horse), TURN);
        face(yaw);
        meeting.check(horse, Mth.degreesDifferenceAbs(yaw, meeting.yaw(horse)) < 2.0F);
    }

    private float toward(Vec3 to) {
        return (float) (Mth.atan2(to.z - horse.getZ(), to.x - horse.getX()) * Mth.RAD_TO_DEG) - 90.0F;
    }

    private void face(float yaw) {
        horse.setYRot(yaw);
        horse.setYBodyRot(yaw);
        horse.setYHeadRot(yaw);
        horse.setXRot(0.0F);
    }
}
