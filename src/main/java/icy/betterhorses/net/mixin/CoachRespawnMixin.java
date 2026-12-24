package icy.betterhorses.net.mixin;

import org.jetbrains.annotations.Nullable;
import icy.betterhorses.net.CoachBeds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class CoachRespawnMixin {

    @Unique
    private boolean bh_copyingSpawn;

    @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
    private void bh_respawnInCoach(boolean keepInventory, TeleportTransition.PostTeleportTransition after,
                                   CallbackInfoReturnable<TeleportTransition> cir) {
        TeleportTransition coach = CoachBeds.respawn((ServerPlayer) (Object) this, after);
        if (coach != null) {
            cir.setReturnValue(coach);
        }
    }

    @Inject(method = "copyRespawnPosition", at = @At("HEAD"))
    private void bh_startCopy(ServerPlayer from, CallbackInfo ci) {
        this.bh_copyingSpawn = true;
    }

    @Inject(method = "copyRespawnPosition", at = @At("RETURN"))
    private void bh_endCopy(ServerPlayer from, CallbackInfo ci) {
        this.bh_copyingSpawn = false;
    }

    @Inject(method = "setRespawnPosition", at = @At("TAIL"))
    private void bh_leaveCoachBed(ServerPlayer.@Nullable RespawnConfig config, boolean sendMessage, CallbackInfo ci) {
        if (!this.bh_copyingSpawn) {
            ServerPlayer self = (ServerPlayer) (Object) this;
            CoachBeds.get(self.level().getServer()).forget(self.getUUID());
        }
    }
}
