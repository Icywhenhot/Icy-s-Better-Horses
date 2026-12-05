package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhHorseCombatAlert;
import icy.betterhorses.net.BhSecondChance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerHurtMixin {

    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"))
    private void bh_rescueRider(Player player, float health, Operation<Void> setHealth,
                                ServerLevel level, DamageSource source, float amount) {
        if (health <= 0.0F && BhSecondChance.intercept(level, player, source, player.getHealth() - health)) {
            return;
        }
        setHealth.call(player, health);
    }

    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void bh_rouseHorses(ServerLevel level, DamageSource source, float amount,
                                CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.isInvulnerableTo(level, source) || !BhConfig.horseCombatEnabled()
                || !(source.getEntity() instanceof LivingEntity threat) || threat == self) {
            return;
        }
        BhHorseCombatAlert.rouse(level, self, threat);
    }
}
