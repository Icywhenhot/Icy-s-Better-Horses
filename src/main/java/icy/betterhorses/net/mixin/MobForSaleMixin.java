package icy.betterhorses.net.mixin;

import icy.betterhorses.net.Wrangler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobForSaleMixin {

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void bh_forSale(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if ((Object) this instanceof AbstractHorse horse && horse.level() instanceof ServerLevel && horse.isAlive()) {
            InteractionResult result = Wrangler.interact(horse, player, hand);
            if (result != InteractionResult.PASS) {
                cir.setReturnValue(result);
            }
        }
    }

    @Inject(method = "canBeLeashed", at = @At("RETURN"), cancellable = true)
    private void bh_noLeadOnStock(Player player, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof AbstractHorse horse && horse.level() instanceof ServerLevel level && Wrangler.checkSale(horse, level)) {
            cir.setReturnValue(false);
        }
    }
}
