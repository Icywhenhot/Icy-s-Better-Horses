package icy.betterhorses.net.mixin;

import icy.betterhorses.net.Bandits;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.raid.Raid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidMixin {

    @Shadow
    private int groupsSpawned;

    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "spawnGroup", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/raid/Raid;updateBossbar()V"))
    private void bh_banditsJoinWave(BlockPos pos, CallbackInfo ci) {
        Bandits.joinWave((Raid) (Object) this, level, pos, groupsSpawned);
    }
}
