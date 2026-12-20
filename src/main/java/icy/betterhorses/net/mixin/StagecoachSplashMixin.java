package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class StagecoachSplashMixin {

    @WrapOperation(method = "tickRain", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelReader;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos bh_splashOnRoof(LevelReader level, Heightmap.Types type, BlockPos pos, Operation<BlockPos> original) {
        BlockPos ground = original.call(level, type, pos);
        int top = Stagecoach.roofTop((Level) level, ground.getX(), ground.getZ(), ground.getY());
        return top == ground.getY() ? ground : new BlockPos(ground.getX(), top, ground.getZ());
    }
}
