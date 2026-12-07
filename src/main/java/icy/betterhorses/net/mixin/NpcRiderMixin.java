package icy.betterhorses.net.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class NpcRiderMixin {

    @Inject(method = "isMobControlled", at = @At("HEAD"), cancellable = true)
    private void bh_npcsDontGetBucked(CallbackInfoReturnable<Boolean> cir) {
        Entity rider = ((AbstractHorse) (Object) this).getFirstPassenger();
        if (rider instanceof Mob) {
            cir.setReturnValue(true);
        }
    }
}
