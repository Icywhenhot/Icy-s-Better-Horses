package icy.betterhorses.net;

import icy.betterhorses.net.mixin.SpawnPlacementsAccessor;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class BhHorseSpawnRules {

    private BhHorseSpawnRules() {}

    public static void installSpawnPlacementOverride() {
        SpawnPlacementsAccessor.bh_getDataByType().remove(EntityType.HORSE);
        SpawnPlacementsAccessor.bh_callRegister(
                EntityType.HORSE,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BhHorseSpawnRules::checkHorseSpawnRules);
        for (EntityType<? extends AbstractHorse> wild : List.of(ModEntities.GIGANTEUS_HORSE,
                ModEntities.PRZEWALSKI_HORSE, ModEntities.TARPAN_HORSE)) {
            SpawnPlacementsAccessor.bh_getDataByType().remove(wild);
            SpawnPlacementsAccessor.bh_callRegister(wild, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> checkHorseGroundRules(level, reason, pos));
        }
    }

    public static boolean appliesTo(EntityType<?> type) {
        return AbstractHorse.class.isAssignableFrom(type.getBaseClass());
    }

    public static boolean checkHorseLikeGroundRules(EntityType<?> type,
                                                    LevelAccessor level,
                                                    MobSpawnType reason,
                                                    BlockPos pos) {
        return appliesTo(type) && checkHorseGroundRules(level, reason, pos);
    }

    public static boolean checkHorseSpawnRules(EntityType<Horse> type,
                                               ServerLevelAccessor level,
                                               MobSpawnType reason,
                                               BlockPos pos,
                                               RandomSource random) {
        return checkHorseGroundRules(level, reason, pos);
    }

    public static boolean checkHorseGroundRules(LevelAccessor level,
                                                MobSpawnType reason,
                                                BlockPos pos) {
        if (!MobSpawnType.ignoresLightRequirements(reason) && level.getRawBrightness(pos, 0) <= 8) {
            return false;
        }

        BlockState below = level.getBlockState(pos.below());
        return below.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || below.is(BlockTags.SAND)
                || below.is(BlockTags.DIRT)
                || below.is(BlockTags.TERRACOTTA)
                || below.is(BlockTags.SNOW)
                || below.is(Blocks.GRAVEL)
                || below.is(Blocks.ICE)
                || below.is(Blocks.PACKED_ICE)
                || below.is(Blocks.POWDER_SNOW)
                || below.is(Blocks.SNOW)
                || below.is(Blocks.SNOW_BLOCK)
                || below.is(Blocks.STONE);
    }
}
