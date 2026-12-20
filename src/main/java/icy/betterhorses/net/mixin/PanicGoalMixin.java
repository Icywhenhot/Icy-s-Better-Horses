package icy.betterhorses.net.mixin;

import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.IHorseData;
import net.minecraft.world.entity.PathfinderMob;
import icy.betterhorses.net.entity.BhBreedDonkey;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PanicGoal.class)
public abstract class PanicGoalMixin {

    @Shadow @Final protected PathfinderMob mob;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void bh_holdTheLine(CallbackInfoReturnable<Boolean> cir) {
        if (this.mob instanceof AbstractHorse horse && BhHorseKind.managed(horse)) {
            IHorseData data = IHorseData.of(horse);
            if (data.bh_getCombatTarget() != null || Bandits.npcRidden(horse) || horse instanceof BhBreedDonkey
                    || data.bh_getHerd() != null && data.bh_getHerd().bolting() && !horse.isOnFire()) {
                cir.setReturnValue(false);
            }
        }
    }
}
