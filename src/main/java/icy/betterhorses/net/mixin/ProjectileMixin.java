package icy.betterhorses.net.mixin;

import icy.betterhorses.net.entity.Bandit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {

    @Shadow
    public abstract Entity getOwner();

    @Inject(method = "canHitEntity", at = @At("HEAD"), cancellable = true)
    private void bh_banditsHoldFire(Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (!(getOwner() instanceof Bandit)) {
            return;
        }
        if (target instanceof Raider
                || target instanceof AbstractHorse horse && horse.getControllingPassenger() instanceof Raider) {
            cir.setReturnValue(false);
        }
    }
}
