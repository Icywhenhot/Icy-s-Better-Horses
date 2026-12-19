package icy.betterhorses.net.mixin;

import icy.betterhorses.net.ICoachSleeper;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class CoachBedMixin implements ICoachSleeper {

    @Unique
    private static final EntityDataAccessor<Integer> BH_COACH_BED =
            SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);

    @Unique
    private @Nullable HorseCartEntity bh_coach;
    @Unique
    private @Nullable HorseCartEntity bh_enteringCoach;

    @Override
    public void bh_sleepInCoach(HorseCartEntity coach, BlockPos pos) {
        this.bh_enteringCoach = coach;
        try {
            ((LivingEntity) (Object) this).startSleeping(pos);
        } finally {
            this.bh_enteringCoach = null;
        }
    }

    @Override
    public @Nullable HorseCartEntity bh_sleepingCoach() {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            int id = self.getEntityData().get(BH_COACH_BED);
            return id >= 0 && self.level().getEntity(id) instanceof HorseCartEntity coach && coach.isAlive() ? coach : null;
        }
        return this.bh_coach;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void bh_defineCoachBed(SynchedEntityData.Builder data, CallbackInfo ci) {
        data.define(BH_COACH_BED, -1);
    }

    @Inject(method = "startSleeping", at = @At("HEAD"), cancellable = true)
    private void bh_selectCoach(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        this.bh_coach = this.bh_enteringCoach;
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide()) {
            self.getEntityData().set(BH_COACH_BED, this.bh_coach == null ? -1 : this.bh_coach.getId());
        }
        if (this.bh_coach == null) {
            return;
        }
        if (self.isPassenger()) {
            self.stopRiding();
        }
        Vec3 top = this.bh_coach.bedTop();
        self.setPose(Pose.SLEEPING);
        self.setPos(top.x, top.y, top.z);
        self.setSleepingPos(pos);
        self.setDeltaMovement(Vec3.ZERO);
        self.needsSync = true;
        cir.setReturnValue(true);
    }

    @Inject(method = "checkBedExists", at = @At("HEAD"), cancellable = true)
    private void bh_coachBed(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (this.bh_coach != null) {
            cir.setReturnValue(this.bh_coach.hasSleeper(self));
        }
    }

    @Inject(method = "setPosToBed(Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
    private void bh_lieOnCoachBed(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        HorseCartEntity coach = this.bh_sleepingCoach();
        if (coach != null) {
            LivingEntity self = (LivingEntity) (Object) this;
            Vec3 top = coach.bedTop();
            self.setPos(top.x, top.y, top.z);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "onSyncedDataUpdated", at = @At("TAIL"))
    private void bh_syncCoachBed(EntityDataAccessor<?> key, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide() && BH_COACH_BED.equals(key) && self.isSleeping()) {
            HorseCartEntity coach = this.bh_sleepingCoach();
            if (coach != null) {
                Vec3 top = coach.bedTop();
                self.setPos(top.x, top.y, top.z);
            }
        }
    }

    @Inject(method = "stopSleeping", at = @At("HEAD"))
    private void bh_leaveCoachBed(CallbackInfo ci) {
        if (this.bh_coach != null) {
            ((LivingEntity) (Object) this).clearSleepingPos();
        }
    }

    @Inject(method = "stopSleeping", at = @At("RETURN"))
    private void bh_standBesideCoachBed(CallbackInfo ci) {
        if (this.bh_coach != null) {
            HorseCartEntity coach = this.bh_coach;
            this.bh_coach = null;
            LivingEntity self = (LivingEntity) (Object) this;
            self.getEntityData().set(BH_COACH_BED, -1);
            coach.wakeSleeper(self);
        }
    }
}
