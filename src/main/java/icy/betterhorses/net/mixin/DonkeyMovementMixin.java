package icy.betterhorses.net.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.injection.Redirect;
import icy.betterhorses.net.feature.breed.WinterFeet;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class DonkeyMovementMixin {

    @Redirect(method = "travel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    private float bh_iceTraction(Block block) {
        return WinterFeet.friction((LivingEntity) (Object) this, block.getFriction());
    }
}
