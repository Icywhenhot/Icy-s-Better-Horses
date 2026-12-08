package icy.betterhorses.net.mixin;

import icy.betterhorses.net.Wrangler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobForSaleMixin {

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void bh_forSale(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        if ((Object) this instanceof AbstractHorse horse && !horse.level().isClientSide() && horse.isAlive()
                && Wrangler.seller(horse) != null) {
            cir.setReturnValue(Wrangler.interact(horse, player, hand));
        }
    }

    @Inject(method = "canBeLeashed", at = @At("RETURN"), cancellable = true)
    private void bh_noLeadOnStock(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof AbstractHorse horse && Wrangler.seller(horse) != null) {
            cir.setReturnValue(false);
        }
    }
}
