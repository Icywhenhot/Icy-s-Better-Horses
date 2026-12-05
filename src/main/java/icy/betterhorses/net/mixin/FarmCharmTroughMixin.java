package icy.betterhorses.net.mixin;

import icy.betterhorses.net.BhFarmCharm;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.registry.BhContent;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MoveToBlockGoal.class)
public abstract class FarmCharmTroughMixin {

    @Shadow @Final protected PathfinderMob mob;

    @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true)
    private void bh_keepCommands(CallbackInfoReturnable<Boolean> cir) {
        if (mob instanceof AbstractHorse horse && BhHorseKind.managed(horse)
                && BhFarmCharm.isTroughGoal((MoveToBlockGoal) (Object) this) && !bh_mayVisit(horse)) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static boolean bh_mayVisit(AbstractHorse horse) {
        if (horse.isVehicle() || horse.isLeashed()) {
            return false;
        }
        IHorseData data = IHorseData.of(horse);
        return !data.bh_isOwned() || data.bh_getCommand().equals(BhContent.COMMAND_WANDER.key());
    }
}
