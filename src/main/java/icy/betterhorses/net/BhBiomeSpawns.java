package icy.betterhorses.net;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

import java.util.function.Predicate;

import java.util.List;

public final class BhBiomeSpawns {

    private static final TagKey<Biome> SPAWNS = TagKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "spawns_horses"));
    private static final TagKey<Biome> MODDED_SPAWNS = TagKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "spawns_horses_modded"));

    private static final TagKey<Biome> DONKEY_SPAWNS = TagKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "spawns_donkeys"));

    private record WildSpawn(TagKey<Biome> biomes, EntityType<?> type, int weight, int min, int max) {}

    private static final List<WildSpawn> WILD = List.of(
            new WildSpawn(wildTag("giganteus"), ModEntities.GIGANTEUS_HORSE, 1, 1, 1),
            new WildSpawn(wildTag("przewalski"), ModEntities.PRZEWALSKI_HORSE, 2, 2, 4),
            new WildSpawn(wildTag("tarpan"), ModEntities.TARPAN_HORSE, 2, 2, 4));

    private static TagKey<Biome> wildTag(String breed) {
        return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "spawns_wild/" + breed));
    }

    private BhBiomeSpawns() {}

    public static void register() {
        Predicate<BiomeSelectionContext> modded = BiomeSelectors.foundInOverworld()
                .and(ctx -> !ctx.getBiomeKey().identifier().getNamespace().equals("minecraft"))
                .and(BiomeSelectors.tag(MODDED_SPAWNS));
        BiomeModifications.create(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "horse_biome_spawns"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(SPAWNS).or(modded), (selectionContext, context) -> {
                    BhTuning tuning = BhConfig.tuning();
                    if (tuning.spawnWeight() <= 0) {
                        return;
                    }
                    MobSpawnSettings mobSettings = selectionContext.getBiome().getMobSettings();
                    boolean alreadyHasHorse = mobSettings.getMobs(MobCategory.CREATURE).unwrap().stream()
                            .anyMatch(weighted -> weighted.value().type() == EntityTypes.HORSE);
                    float floor = (float) tuning.spawnFloor();
                    boolean boostedProbability = !alreadyHasHorse
                            && mobSettings.getCreatureProbability() < floor;

                    if (!alreadyHasHorse) {
                        context.getMobSpawnSettings().addSpawn(
                                MobCategory.CREATURE,
                                new MobSpawnSettings.SpawnerData(
                                        EntityTypes.HORSE, tuning.groupMin(), tuning.groupMax()),
                                tuning.spawnWeight());
                    }

                    if (boostedProbability) {
                        context.getMobSpawnSettings().setCreatureGenerationProbability(floor);
                    }
                });
        BiomeModifications.create(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "donkey_biome_spawns"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(DONKEY_SPAWNS), (selectionContext, context) -> {
                    if (BhConfig.tuning().spawnWeight() <= 0) {
                        return;
                    }
                    boolean has = selectionContext.getBiome().getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
                            .anyMatch(weighted -> weighted.value().type() == EntityTypes.DONKEY);
                    if (!has) {
                        context.getMobSpawnSettings().addSpawn(MobCategory.CREATURE,
                                new MobSpawnSettings.SpawnerData(EntityTypes.DONKEY, 1, 3), 1);
                    }
                });
        for (WildSpawn wild : WILD) {
            BiomeModifications.create(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID,
                            BuiltInRegistries.ENTITY_TYPE.getKey(wild.type()).getPath() + "_spawns"))
                    .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(wild.biomes()), (selectionContext, context) -> {
                        if (BhConfig.tuning().spawnWeight() > 0) {
                            context.getMobSpawnSettings().addSpawn(MobCategory.CREATURE,
                                    new MobSpawnSettings.SpawnerData(wild.type(), wild.min(), wild.max()), wild.weight());
                        }
                    });
        }
    }
}
