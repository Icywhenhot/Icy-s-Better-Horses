package icy.betterhorses.net.mixin;

import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class CoachBedMixin {

    @Unique
    private HorseCartEntity bh_wakeCoach;

    @Inject(method = "checkBedExists", at = @At("HEAD"), cancellable = true)
    private void bh_coachBed(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player && HorseCartEntity.coachBedNear(self)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "setPosToBed", at = @At("HEAD"), cancellable = true)
    private void bh_lieOnCoachBed(BlockPos pos, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player)) {
            return;
        }
        HorseCartEntity coach = HorseCartEntity.coachBedAt(self, pos);
        if (coach != null) {
            Vec3 top = coach.bedTop();
            self.setPos(top.x, top.y, top.z);
            ci.cancel();
        }
    }

    @Inject(method = "stopSleeping", at = @At("HEAD"))
    private void bh_rememberCoach(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        this.bh_wakeCoach = self instanceof Player
                ? self.getSleepingPos().map(pos -> HorseCartEntity.coachBedAt(self, pos)).orElse(null)
                : null;
    }

    @Inject(method = "stopSleeping", at = @At("RETURN"))
    private void bh_standBesideCoachBed(CallbackInfo ci) {
        if (this.bh_wakeCoach != null) {
            Vec3 stand = this.bh_wakeCoach.bedsideStand();
            ((LivingEntity) (Object) this).setPos(stand.x, stand.y, stand.z);
            this.bh_wakeCoach = null;
        }
    }
}
