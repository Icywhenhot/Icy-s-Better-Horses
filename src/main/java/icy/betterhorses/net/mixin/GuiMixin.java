package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import icy.betterhorses.net.client.BhInventoryEffects;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    private void bh_hideEffectsBehindHorseScreen(GuiGraphics gfx, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.minecraft.screen instanceof HorseInventoryScreen screen && BhInventoryEffects.fits(screen)) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "renderFoodLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;getVehicleMaxHearts(Lnet/minecraft/world/entity/LivingEntity;)I"))
    private int bh_keepHungerOnHorseback(Gui gui, LivingEntity vehicle, Operation<Integer> original) {
        return vehicle instanceof AbstractHorse ? 0 : original.call(gui, vehicle);
    }

    @Inject(method = "maybeRenderJumpMeter", at = @At("HEAD"), cancellable = true)
    private void bh_jumpBarOnlyWhileCharging(GuiGraphics gfx, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.bh_xpOverJumpBar()) {
            ci.cancel();
        }
    }

    @WrapOperation(method = {"maybeRenderExperienceBar", "isExperienceBarVisible"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;jumpableVehicle()Lnet/minecraft/world/entity/PlayerRideableJumping;"))
    private PlayerRideableJumping bh_xpBarWhileRiding(LocalPlayer player, Operation<PlayerRideableJumping> original) {
        return this.bh_xpOverJumpBar() ? null : original.call(player);
    }

    @Unique
    private boolean bh_xpOverJumpBar() {
        LocalPlayer player = this.minecraft.player;
        return player != null
                && player.jumpableVehicle() instanceof AbstractHorse
                && !this.minecraft.options.keyJump.isDown()
                && player.getJumpRidingScale() <= 0.0F;
    }
}
