package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WeatherEffectRenderer.class)
public abstract class StagecoachSplashMixin {

    @WrapOperation(method = "tickRainParticles", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos bh_splashOnRoof(ClientLevel level, Heightmap.Types type, BlockPos pos, Operation<BlockPos> original) {
        BlockPos ground = original.call(level, type, pos);
        int top = Stagecoach.roofTop(level, ground.getX(), ground.getZ(), ground.getY());
        return top == ground.getY() ? ground : new BlockPos(ground.getX(), top, ground.getZ());
    }
}
