package icy.betterhorses.net.mixin;

import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractHorse.class, priority = 900)
public abstract class StagecoachHorseMixin {

    private static final int BH_HEAVY_NAG_TICKS = 40;

    @Inject(method = "getRiddenInput", at = @At("RETURN"), cancellable = true)
    private void bh_stagecoachNeedsTwo(Player rider, Vec3 travel, CallbackInfoReturnable<Vec3> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!Stagecoach.stalled(self)) {
            return;
        }
        if (self.level().isClientSide() && cir.getReturnValue().lengthSqr() > 1.0E-4D
                && self.tickCount % BH_HEAVY_NAG_TICKS == 0) {
            rider.displayClientMessage(Component.translatable("message.icys-better-horses.stagecoach_one_horse"), true);
        }
        cir.setReturnValue(Vec3.ZERO);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void bh_unhitchPartner(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!player.isSecondaryUseActive() || !player.getItemInHand(hand).isEmpty()) {
            return;
        }
        if (self.level().isClientSide()) {
            if (HorseCartEntity.isPartner(self)) {
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
            return;
        }
        HorseCartEntity cart = HorseCartEntity.coachOfPartner(self);
        if (cart != null) {
            cart.unhitchPartner();
            cir.setReturnValue(InteractionResult.CONSUME);
        }
    }

    @Inject(method = "openCustomInventoryScreen", at = @At("HEAD"), cancellable = true)
    private void bh_partnerShowsLead(Player player, CallbackInfo ci) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        HorseCartEntity cart = HorseCartEntity.coachOfPartner(self);
        AbstractHorse lead = cart == null ? null : cart.boundHorse();
        if (lead != null && lead != self) {
            lead.openCustomInventoryScreen(player);
            ci.cancel();
        }
    }
}
