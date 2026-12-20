package icy.betterhorses.net.mixin;

import icy.betterhorses.net.hook.BhLivingEvents;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEventsMixin {

    @ModifyArg(method = "actuallyHurt", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float bh_hurt(DamageSource source, float amount) {
        return BhLivingEvents.hurt((LivingEntity) (Object) this, source, amount);
    }

    @ModifyArg(method = "actuallyHurt", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private float bh_damage(DamageSource source, float amount) {
        BhLivingEvents.damage((LivingEntity) (Object) this, source, amount);
        return amount;
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void bh_afterHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (cir.getReturnValueZ() && !self.level().isClientSide() && !self.isDeadOrDying()) {
            BhLivingEvents.afterHurt(self, source);
        }
    }

    @Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
    private void bh_breathe(int air, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(BhLivingEvents.breathe((LivingEntity) (Object) this, air, cir.getReturnValueI()));
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void bh_tick(CallbackInfo ci) {
        if ((Object) this instanceof Animal) {
            BhLivingEvents.tick((LivingEntity) (Object) this);
        }
    }
}
