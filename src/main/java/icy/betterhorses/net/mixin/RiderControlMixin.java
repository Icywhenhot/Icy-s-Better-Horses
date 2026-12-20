package icy.betterhorses.net.mixin;

import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.IBanditHorse;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class RiderControlMixin implements IBanditHorse {

    @Unique
    private static final EntityDataAccessor<Boolean> BH_BANDIT_HORSE =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.BOOLEAN);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void bh_defineBanditHorse(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(BH_BANDIT_HORSE, false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_saveBanditHorse(CompoundTag output, CallbackInfo ci) {
        if (bh_isBanditHorse()) {
            output.putBoolean("BH_BanditHorse", true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_loadBanditHorse(CompoundTag input, CallbackInfo ci) {
        bh_setBanditHorse(input.getBoolean("BH_BanditHorse"));
    }

    @Override
    public boolean bh_isBanditHorse() {
        return ((Entity) (Object) this).getEntityData().get(BH_BANDIT_HORSE);
    }

    @Override
    public void bh_setBanditHorse(boolean bandit) {
        ((Entity) (Object) this).getEntityData().set(BH_BANDIT_HORSE, bandit);
    }

    @Inject(method = "getControllingPassenger", at = @At("HEAD"), cancellable = true)
    private void bh_banditHorseIgnoresReins(CallbackInfoReturnable<LivingEntity> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self.getFirstPassenger() instanceof Player && Bandits.isFeral(self)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "tameWithName", at = @At("RETURN"))
    private void bh_banditHorseBroken(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            bh_setBanditHorse(false);
        }
    }
}
