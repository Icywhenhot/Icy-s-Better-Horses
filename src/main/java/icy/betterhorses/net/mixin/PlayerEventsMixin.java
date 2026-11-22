package icy.betterhorses.net.mixin;

import icy.betterhorses.net.hook.BhLivingEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Player.class)
public abstract class PlayerEventsMixin {

    @ModifyArg(method = "actuallyHurt", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float bh_hurt(DamageSource source, float amount) {
        return BhLivingEvents.hurt((LivingEntity) (Object) this, source, amount);
    }

    @ModifyArg(method = "actuallyHurt", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private float bh_damage(DamageSource source, float amount) {
        BhLivingEvents.damage((LivingEntity) (Object) this, source, amount);
        return amount;
    }
}
