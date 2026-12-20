package icy.betterhorses.net.mixin;

import icy.betterhorses.net.feature.breed.SlowBlockImmunity;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.BhSurge;
import icy.betterhorses.net.feature.breed.Sidestep;
import icy.betterhorses.net.feature.breed.MammothWorker;
import icy.betterhorses.net.feature.breed.DrownedRider;
import icy.betterhorses.net.feature.breed.DrownedLungs;
import icy.betterhorses.net.feature.breed.SculkHush;
import icy.betterhorses.net.feature.breed.FrostCharge;
import icy.betterhorses.net.feature.breed.RottenRations;
import icy.betterhorses.net.feature.breed.Fury;
import icy.betterhorses.net.feature.breed.ArchetypePerks;
import icy.betterhorses.net.feature.breed.HardyNorthern;
import icy.betterhorses.net.feature.breed.ThickHide;
import icy.betterhorses.net.entity.BhUndeadHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.feature.breed.PegaCompanion;
import icy.betterhorses.net.IHorseData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    @Inject(method = "lerpTo", at = @At("HEAD"))
    private void bh_snapFarHorseTeleport(double x, double y, double z, float yRot, float xRot, int steps, CallbackInfo ci) {
        if (this.level().isClientSide() && (Object) this instanceof AbstractHorse
                && this.distanceToSqr(x, y, z) > 4096.0D) {
            this.moveTo(x, y, z, yRot, xRot);
        }
    }

    @Unique private static final float BH_AIR_MOMENTUM = 0.198F;

    @Unique private boolean bh_triggerHorseMedkitAfterDamage = false;

    protected LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    protected abstract float getDamageAfterArmorAbsorb(DamageSource source, float amount);

    @Shadow
    protected abstract float getDamageAfterMagicAbsorb(DamageSource source, float amount);

    @Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void bh_noNewTargetsInCart(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Mob && (this.getVehicle() instanceof HorseCartEntity
                || this.getVehicle() instanceof AbstractHorse horse && IHorseData.of(horse).bh_hasCartGear())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void bh_sidestep(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!this.bh_turnedAway(source) && Sidestep.dodges((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float bh_scaleIncoming(float amount, DamageSource source) {
        if (this.bh_turnedAway(source)) {
            return amount;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        float scaled = amount * ThickHide.damageScale(self, source) * MammothWorker.resistanceScale(self)
                * RottenRations.damageScale(self, source);
        return Fury.hurt(self, source, scaled);
    }

    @Unique
    private boolean bh_turnedAway(DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        return self.level().isClientSide() || self.isInvulnerableTo(source) || self.isDeadOrDying()
                || source.is(DamageTypeTags.IS_FIRE) && self.hasEffect(MobEffects.FIRE_RESISTANCE);
    }

    @Inject(method = "knockback", at = @At("HEAD"), cancellable = true)
    private void bh_bracedKnockback(CallbackInfo ci) {
        if (MammothWorker.braced((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
    private void bh_skeletonRiderAir(int air, CallbackInfoReturnable<Integer> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        cir.setReturnValue(DrownedLungs.air(self, air, DrownedRider.air(self, air, cir.getReturnValueI())));
    }

    @Inject(method = "getFlyingSpeed", at = @At("RETURN"), cancellable = true)
    private void bh_carryMomentumInAir(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof AbstractHorse horse && BhHorseKind.managed(horse)
                && horse.getControllingPassenger() instanceof Player) {
            cir.setReturnValue(horse.getSpeed() * BH_AIR_MOMENTUM);
        }
    }

    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void bh_shrugOffSlowBlocks(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (SlowBlockImmunity.shrugsOffSlowBlockDamage((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(true);
        }
    }


    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void bh_refuseBadEffects(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect.getEffect().value().isBeneficial()) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && ThickHide.immune(self)) {
            cir.setReturnValue(false);
            return;
        }
        AbstractHorse warden = HardyNorthern.warden(self);
        if (warden == null) {
            return;
        }
        if (!warden.level().isClientSide()) {
            BhSurge.pulse(IHorseData.of(warden), 0, 0);
        }
        cir.setReturnValue(false);
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void bh_queueHorseMedkit(DamageSource source, float amount, CallbackInfo ci) {
        this.bh_triggerHorseMedkitAfterDamage = false;

        LivingEntity self = (LivingEntity) (Object) this;
        if (!BhHorseKind.managed(self) || !(self instanceof IHorseData data)) {
            return;
        }

        if (self.isInvulnerableTo(source) || !ArchetypePerks.hasMedkit(data) || PegaCompanion.holdingKit(self)) {
            return;
        }

        float damageToHealth = this.bh_calculateHealthDamage(self, source, amount);
        float healthAfterDamage = self.getHealth() - damageToHealth;
        if (healthAfterDamage < self.getMaxHealth() * ArchetypePerks.MEDKIT_THRESHOLD.get()) {
            this.bh_triggerHorseMedkitAfterDamage = true;
        }
    }

    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void bh_afterDamage(DamageSource source, float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        RottenRations.hit(self, source, amount);
        FrostCharge.hit(self, source, amount);
        SculkHush.hit(self, source);

        if (!this.bh_triggerHorseMedkitAfterDamage) {
            return;
        }

        this.bh_triggerHorseMedkitAfterDamage = false;

        if (!BhHorseKind.managed(self) || !(self instanceof IHorseData data)) {
            return;
        }

        ArchetypePerks.useMedkit(self, data);
    }

    @Unique
    private float bh_calculateHealthDamage(LivingEntity self, DamageSource source, float amount) {
        float mitigatedDamage = this.getDamageAfterArmorAbsorb(source, amount);
        mitigatedDamage = this.getDamageAfterMagicAbsorb(source, mitigatedDamage);
        return Math.max(mitigatedDamage - self.getAbsorptionAmount(), 0.0F);
    }
}
