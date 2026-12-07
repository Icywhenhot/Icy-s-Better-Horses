package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PatrolSpawner.class)
public abstract class PatrolSpawnerMixin {

    @Unique
    private boolean bh_bandits;

    @Inject(method = "spawnPatrolMember", at = @At("HEAD"))
    private void bh_rollBandits(ServerLevel level, BlockPos pos, RandomSource random, boolean leader,
                                CallbackInfoReturnable<Boolean> cir) {
        if (leader) {
            bh_bandits = Bandits.rollPatrol(random);
        }
    }

    @WrapOperation(method = "spawnPatrolMember", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityType;create(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/EntitySpawnReason;)Lnet/minecraft/world/entity/Entity;"))
    private Entity bh_swapForBandit(EntityType<?> type, Level level, EntitySpawnReason reason, Operation<Entity> original) {
        return original.call(bh_bandits ? ModEntities.BANDIT : type, level, reason);
    }
}
