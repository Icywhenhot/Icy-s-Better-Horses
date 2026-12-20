package icy.betterhorses.net.mixin;

import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
public abstract class StagecoachWeatherMixin {

    @Redirect(method = "renderSnowAndRain", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
    private int bh_rainStopsOnRoof(Level level, Heightmap.Types type, int x, int z) {
        return Stagecoach.roofTop(level, x, z, level.getHeight(type, x, z));
    }
}
