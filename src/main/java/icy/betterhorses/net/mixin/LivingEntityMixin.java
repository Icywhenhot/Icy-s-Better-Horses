package icy.betterhorses.net.mixin;

import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.BhAbility;
import icy.betterhorses.net.BhSurge;
import icy.betterhorses.net.feature.breed.ArchetypePerks;
import icy.betterhorses.net.feature.breed.HardyNorthern;
import icy.betterhorses.net.feature.breed.ThickHide;
import icy.betterhorses.net.entity.BhUndeadHorse;
import icy.betterhorses.net.feature.breed.MammothWorker;
import icy.betterhorses.net.feature.breed.RottenRations;
import icy.betterhorses.net.feature.breed.DrownedRider;
import icy.betterhorses.net.feature.breed.PegaCompanion;
import icy.betterhorses.net.feature.breed.DrownedLungs;
import icy.betterhorses.net.feature.breed.FrostCharge;
import icy.betterhorses.net.feature.breed.SculkHush;
import icy.betterhorses.net.feature.breed.Fury;
import icy.betterhorses.net.feature.breed.Sidestep;
import icy.betterhorses.net.feature.breed.SlowBlockImmunity;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.BhBreedHorse;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    @Unique private static final float BH_MEDKIT_HEALTH_THRESHOLD_FRACTION = 0.5F;
    @Unique private static final int BH_MEDKIT_EFFECT_DURATION = 20 * 30;
    @Unique private static final float BH_AIR_MOMENTUM = 0.198F;
    @Unique private boolean bh_triggerHorseMedkitAfterDamage = false;

    protected LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    protected abstract float getDamageAfterArmorAbsorb(DamageSource source, float amount);

    @Shadow
    protected abstract float getDamageAfterMagicAbsorb(DamageSource source, float amount);

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void bh_sidestep(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!this.bh_turnedAway(level, source) && Sidestep.dodges((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float bh_scaleIncoming(float amount, ServerLevel level, DamageSource source) {
        if (this.bh_turnedAway(level, source)) {
            return amount;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        float scaled = amount * ThickHide.damageScale(self, source) * MammothWorker.resistanceScale(self)
                * RottenRations.damageScale(self, source);
        return Fury.hurt(self, source, scaled);
    }

    @Unique
    private boolean bh_turnedAway(ServerLevel level, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        return self.isInvulnerableTo(level, source) || self.isDeadOrDying()
                || source.is(DamageTypeTags.IS_FIRE) && self.hasEffect(MobEffects.FIRE_RESISTANCE);
    }

    @Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), cancellable = true)
    private void bh_bracedKnockback(CallbackInfo ci) {
        if (MammothWorker.braced((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "getFlyingSpeed", at = @At("RETURN"), cancellable = true)
    private void bh_carryMomentumInAir(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof AbstractHorse horse && BhHorseKind.managed(horse)
                && horse.getControllingPassenger() instanceof Player) {
            cir.setReturnValue(horse.getSpeed() * BH_AIR_MOMENTUM);
        }
    }

    @Inject(method = "floatInLiquidWhileRidden", at = @At("HEAD"), cancellable = true)
    private void bh_skeletonSinks(CallbackInfo ci) {
        if ((Object) this instanceof BhUndeadHorse undead
                && (undead.bhIsSkeleton() || undead.bhKind().isDrowned() && BhAbility.DROWNED_SWIM.on())) {
            ci.cancel();
        }
    }

    @Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
    private void bh_skeletonRiderAir(int air, CallbackInfoReturnable<Integer> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        cir.setReturnValue(DrownedLungs.air(self, air, DrownedRider.air(self, air, cir.getReturnValueI())));
    }

    @Inject(method = "isEquippableInSlot", at = @At("RETURN"), cancellable = true)
    private void bh_breedTackWithoutTag(ItemStack stack, EquipmentSlot slot, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !((Object) this instanceof BhBreedHorse horse)) {
            return;
        }
        if (slot != EquipmentSlot.SADDLE && slot != EquipmentSlot.BODY) {
            return;
        }
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != slot || !horse.canUseSlot(slot)) {
            return;
        }
        TagKey<EntityType<?>> tag = slot == EquipmentSlot.SADDLE ? EntityTypeTags.CAN_EQUIP_SADDLE : EntityTypeTags.CAN_WEAR_HORSE_ARMOR;
        if (equippable.canBeEquippedBy(EntityTypes.HORSE.builtInRegistryHolder())
                || equippable.allowedEntities().flatMap(HolderSet::unwrapKey).filter(tag::equals).isPresent()) {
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

    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void bh_shrugOffSlowBlocks(ServerLevel level, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (SlowBlockImmunity.shrugsOffSlowBlockDamage((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void bh_queueHorseMedkit(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
        this.bh_triggerHorseMedkitAfterDamage = false;

        LivingEntity self = (LivingEntity) (Object) this;
        if (!BhHorseKind.managed(self) || !(self instanceof IHorseData data)) {
            return;
        }

        if (self.isInvulnerableTo(level, source) || !ArchetypePerks.hasMedkit(data) || PegaCompanion.holdingKit(self)) {
            return;
        }

        float damageToHealth = this.bh_calculateHealthDamage(self, source, amount);
        float healthAfterDamage = self.getHealth() - damageToHealth;
        if (healthAfterDamage < self.getMaxHealth() * ArchetypePerks.MEDKIT_THRESHOLD.get()) {
            this.bh_triggerHorseMedkitAfterDamage = true;
        }
    }

    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void bh_afterDamage(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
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
        BhSurge.pulsePerk(data, ArchetypePerks.MEDKIT_BADGE);
    }


    @Unique
    private float bh_calculateHealthDamage(LivingEntity self, DamageSource source, float amount) {
        float mitigatedDamage = this.getDamageAfterArmorAbsorb(source, amount);
        mitigatedDamage = this.getDamageAfterMagicAbsorb(source, mitigatedDamage);
        return Math.max(mitigatedDamage - self.getAbsorptionAmount(), 0.0F);
    }

}
