package icy.betterhorses.net.mixin;

import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.registry.BhContent;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.satisfy.farm_and_charm.core.entity.ai.ApproachFeedingTroughGoal", remap = false)
public abstract class FarmCharmTroughMixin extends MoveToBlockGoal {

    private FarmCharmTroughMixin(PathfinderMob mob, double speed, int range) {
        super(mob, speed, range);
    }

    @Inject(method = {"canUse", "method_6264", "canContinueToUse", "method_6266"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void bh_keepCommands(CallbackInfoReturnable<Boolean> cir) {
        if (this.mob instanceof AbstractHorse horse && BhHorseKind.managed(horse) && !bh_mayVisit(horse)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean bh_mayVisit(AbstractHorse horse) {
        if (horse.isVehicle() || horse.isLeashed()) {
            return false;
        }
        IHorseData data = IHorseData.of(horse);
        return !data.bh_isOwned() || data.bh_getCommand().equals(BhContent.COMMAND_WANDER.key());
    }
}
