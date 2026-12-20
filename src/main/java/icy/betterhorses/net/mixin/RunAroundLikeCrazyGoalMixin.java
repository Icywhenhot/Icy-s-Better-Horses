package icy.betterhorses.net.mixin;

import icy.betterhorses.net.Bandits;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RunAroundLikeCrazyGoal.class)
public abstract class RunAroundLikeCrazyGoalMixin {

    @Shadow @Final private AbstractHorse horse;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void bh_npcsDontGetBucked(CallbackInfoReturnable<Boolean> cir) {
        if (Bandits.npcRidden(horse)) {
            cir.setReturnValue(false);
        }
    }
}
