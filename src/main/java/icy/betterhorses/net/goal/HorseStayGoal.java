package icy.betterhorses.net.goal;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.registry.BhContent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

import java.util.EnumSet;

public class HorseStayGoal extends Goal {

    private final AbstractHorse horse;

    public HorseStayGoal(AbstractHorse horse) {
        this.horse = horse;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (horse.isVehicle()) return false;
        IHorseData data = IHorseData.of(horse);
        if (!data.bh_isOwned() || data.bh_social().meeting() != null) return false;
        var command = data.bh_getCommand();
        return command.equals(BhContent.COMMAND_STAY.getKey())
                || (command.equals(BhContent.COMMAND_FOLLOW.getKey()) || command.equals(BhContent.COMMAND_WANDER.getKey()))
                && HorseCartEntity.ownerAboard(horse);
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        horse.getNavigation().stop();
    }

    @Override
    public void tick() {
        horse.getNavigation().stop();
    }
}
