package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractHorse.class, priority = 1100)
public abstract class StagecoachSpeedMixin {

    private static final double BH_PAIR_LOAD = 0.8D;

    @Inject(method = "getRiddenSpeed", at = @At("RETURN"), cancellable = true)
    private void bh_pairPace(Player rider, CallbackInfoReturnable<Float> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        HorseCartEntity cart = IHorseData.of(self).bh_getCartEntity();
        if (cart == null || cart.isRemoved() || !cart.type().isCoach()) {
            return;
        }
        AbstractHorse mate = cart.partnerHorse();
        double own = self.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (mate == null || own <= 0.0D) {
            return;
        }
        double pair = (own + mate.getAttributeValue(Attributes.MOVEMENT_SPEED)) / 2.0D;
        cir.setReturnValue((float) (cir.getReturnValueF() * BH_PAIR_LOAD * pair / own));
    }
}
