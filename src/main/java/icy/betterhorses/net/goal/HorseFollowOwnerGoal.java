package icy.betterhorses.net.goal;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.registry.BhContent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.UUID;

public class HorseFollowOwnerGoal extends Goal {

    private static final double FOLLOW_SPEED = 1.2;
    private static final double STOP_DIST_SQ = 9.0;

    private final AbstractHorse horse;
    private Player owner;

    public HorseFollowOwnerGoal(AbstractHorse horse) {
        this.horse = horse;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (horse.isVehicle()) return false;
        IHorseData data = IHorseData.of(horse);
        if (!data.bh_isOwned() || !data.bh_getCommand().equals(BhContent.COMMAND_FOLLOW.getKey())) return false;
        UUID ownerId = data.bh_getOwner();
        owner = horse.level().getPlayerByUUID(ownerId);
        return owner != null && !owner.isSpectator() && shouldChase();
    }

    @Override
    public boolean canContinueToUse() {
        if (owner == null || !owner.isAlive() || owner.isSpectator()) return false;
        IHorseData data = IHorseData.of(horse);
        return data.bh_getCommand().equals(BhContent.COMMAND_FOLLOW.getKey())
                && shouldChase();
    }

    private boolean shouldChase() {
        return horse.distanceToSqr(owner) > STOP_DIST_SQ && !HorseCartEntity.ownerAboard(horse);
    }

    @Override
    public void tick() {
        if (owner != null) {
            horse.getNavigation().moveTo(owner, FOLLOW_SPEED);
        }
    }

    @Override
    public void stop() {
        owner = null;
        horse.getNavigation().stop();
    }
}
