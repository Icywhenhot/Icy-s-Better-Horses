package icy.betterhorses.net.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.entity.monster.PatrollingMonster;
import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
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

    @ModifyVariable(method = "spawnPatrolMember", at = @At("STORE"), ordinal = 0)
    private PatrollingMonster bh_swapForBandit(PatrollingMonster mob, ServerLevel level) {
        return bh_bandits ? ModEntities.BANDIT.get().create(level) : mob;
    }
}
