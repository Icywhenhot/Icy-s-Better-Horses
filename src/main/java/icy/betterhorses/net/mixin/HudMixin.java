package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Shadow @Final private Minecraft minecraft;

    @WrapOperation(method = "extractFoodLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;getVehicleMaxHearts(Lnet/minecraft/world/entity/LivingEntity;)I"))
    private int bh_keepHungerOnHorseback(Hud hud, LivingEntity vehicle, Operation<Integer> original) {
        return vehicle instanceof AbstractHorse ? 0 : original.call(hud, vehicle);
    }

    @WrapOperation(method = "nextContextualInfoState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;jumpableVehicle()Lnet/minecraft/world/entity/PlayerRideableJumping;"))
    private PlayerRideableJumping bh_xpBarWhileRiding(LocalPlayer player, Operation<PlayerRideableJumping> original) {
        PlayerRideableJumping vehicle = original.call(player);
        return vehicle instanceof AbstractHorse
                && this.minecraft.gameMode.hasExperience()
                && !this.minecraft.options.keyJump.isDown()
                && player.getJumpRidingScale() <= 0.0F
                ? null
                : vehicle;
    }
}
