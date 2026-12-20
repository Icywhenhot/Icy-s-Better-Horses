package icy.betterhorses.net.mixin;

import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
public abstract class StagecoachSplashMixin {

    @Redirect(method = "tickRain", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelReader;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos bh_splashOnRoof(LevelReader level, Heightmap.Types type, BlockPos pos) {
        BlockPos ground = level.getHeightmapPos(type, pos);
        int top = Stagecoach.roofTop((Level) level, ground.getX(), ground.getZ(), ground.getY());
        return top == ground.getY() ? ground : new BlockPos(ground.getX(), top, ground.getZ());
    }
}
