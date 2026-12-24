package icy.betterhorses.net.mixin;

import net.minecraft.world.level.storage.LevelData;
import net.minecraft.server.level.ServerLevel;
import icy.betterhorses.net.CoachBeds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RespawnAnchorBlock.class)
public abstract class CoachAnchorMixin {

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void bh_backToAnchor(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit,
                                 CallbackInfoReturnable<InteractionResult> cir) {
        if (!(level instanceof ServerLevel world) || !(player instanceof ServerPlayer sp)
                || state.getValue(RespawnAnchorBlock.CHARGE) == 0 || !RespawnAnchorBlock.canSetSpawn(world, pos)
                || sp.getRespawnConfig() == null || !sp.getRespawnConfig().isSamePosition(new ServerPlayer.RespawnConfig(
                        LevelData.RespawnData.of(world.dimension(), pos, 0.0F, 0.0F), false))) {
            return;
        }
        if (CoachBeds.get(world.getServer()).forget(sp.getUUID())) {
            sp.sendSystemMessage(Component.translatable("block.minecraft.set_spawn"));
            level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
            cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
        }
    }
}
