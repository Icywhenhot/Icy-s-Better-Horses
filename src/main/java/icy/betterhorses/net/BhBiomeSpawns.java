package icy.betterhorses.net;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

import java.util.List;
import java.util.function.Predicate;

public final class BhBiomeSpawns {

    private static final TagKey<Biome> SPAWNS = TagKey.create(Registries.BIOME,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_horses"));
    private static final TagKey<Biome> MODDED_SPAWNS = TagKey.create(Registries.BIOME,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_horses_modded"));

    private static final TagKey<Biome> DONKEY_SPAWNS = TagKey.create(Registries.BIOME,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_donkeys"));

    private record WildSpawn(TagKey<Biome> biomes, EntityType<?> type, int weight, int min, int max) {}

    private static final List<WildSpawn> WILD = List.of(
            new WildSpawn(wildTag("giganteus"), ModEntities.GIGANTEUS_HORSE, 1, 1, 1),
            new WildSpawn(wildTag("przewalski"), ModEntities.PRZEWALSKI_HORSE, 2, 2, 4),
            new WildSpawn(wildTag("tarpan"), ModEntities.TARPAN_HORSE, 2, 2, 4));

    private static TagKey<Biome> wildTag(String breed) {
        return TagKey.create(Registries.BIOME, new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_wild/" + breed));
    }

    private BhBiomeSpawns() {}

    public static void register() {
        for (WildSpawn wild : WILD) {
            BiomeModifications
                    .create(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE,
                            BuiltInRegistries.ENTITY_TYPE.getKey(wild.type()).getPath() + "_spawns"))
                    .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(wild.biomes()), (selection, modification) -> {
                        if (BhConfig.tuning().spawnWeight() > 0) {
                            modification.getSpawnSettings().addSpawn(MobCategory.CREATURE,
                                    new MobSpawnSettings.SpawnerData(wild.type(), wild.weight(), wild.min(), wild.max()));
                        }
                    });
        }
        BiomeModifications
                .create(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "donkey_biome_spawns"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(DONKEY_SPAWNS), (selection, modification) -> {
                    if (BhConfig.tuning().spawnWeight() > 0 && selection.getBiome().getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
                            .noneMatch(spawn -> spawn.type == EntityType.DONKEY)) {
                        modification.getSpawnSettings().addSpawn(MobCategory.CREATURE,
                                new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 1, 3));
                    }
                });
        Predicate<BiomeSelectionContext> modded = BiomeSelectors.foundInOverworld()
                .and(ctx -> !ctx.getBiomeKey().location().getNamespace().equals("minecraft"))
                .and(BiomeSelectors.tag(MODDED_SPAWNS));
        BiomeModifications
                .create(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "horse_biome_spawns"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(SPAWNS).or(modded), (selection, modification) -> {
                    BhTuning tuning = BhConfig.tuning();
                    if (tuning.spawnWeight() <= 0) {
                        return;
                    }

                    MobSpawnSettings mobSettings = selection.getBiome().getMobSettings();
                    boolean alreadyHasHorse = mobSettings.getMobs(MobCategory.CREATURE).unwrap().stream()
                            .anyMatch(spawn -> spawn.type == EntityType.HORSE);
                    float floor = (float) tuning.spawnFloor();

                    if (!alreadyHasHorse) {
                        modification.getSpawnSettings().addSpawn(MobCategory.CREATURE,
                                new MobSpawnSettings.SpawnerData(EntityType.HORSE,
                                        tuning.spawnWeight(), tuning.groupMin(), tuning.groupMax()));
                    }
                    if (!alreadyHasHorse && mobSettings.getCreatureProbability() < floor) {
                        modification.getSpawnSettings().setCreatureSpawnProbability(floor);
                    }
                });
    }
}
