package icy.betterhorses.net;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

public final class BhBiomeSpawns {

    private static final TagKey<Biome> SPAWNS = TagKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_horses"));
    private static final TagKey<Biome> MODDED_SPAWNS = TagKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_horses_modded"));
    private static final TagKey<Biome> DONKEY_SPAWNS = TagKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_donkeys"));

    private record WildSpawn(TagKey<Biome> biomes, EntityType<?> type, int weight, int min, int max) {}

    private static List<WildSpawn> wild() {
        return List.of(
                new WildSpawn(wildTag("giganteus"), ModEntities.GIGANTEUS_HORSE, 1, 1, 1),
                new WildSpawn(wildTag("przewalski"), ModEntities.PRZEWALSKI_HORSE, 2, 2, 4),
                new WildSpawn(wildTag("tarpan"), ModEntities.TARPAN_HORSE, 2, 2, 4));
    }

    private static TagKey<Biome> wildTag(String breed) {
        return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_wild/" + breed));
    }

    private BhBiomeSpawns() {}

    private static boolean moddedSpawn(Holder<Biome> biome) {
        return biome.is(MODDED_SPAWNS)
                && biome.is(Tags.Biomes.IS_OVERWORLD)
                && biome.unwrapKey().filter(key -> !key.identifier().getNamespace().equals("minecraft")).isPresent();
    }

    private static boolean has(Holder<Biome> biome, EntityType<?> type) {
        var spawns = EnvironmentAttributes.NATURAL_MOB_SPAWNS;
        return biome.value().getAttributes().applyModifier(spawns, spawns.defaultValue())
                .getMobsToSpawn(MobCategory.CREATURE).unwrap().stream()
                .anyMatch(weighted -> weighted.value().type() == type);
    }

    public static void register(RegisterEvent event) {
        event.register(
                NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
                Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "horse_biome_spawns"),
                () -> SpawnModifier.CODEC);
    }

    private enum SpawnModifier implements BiomeModifier {
        INSTANCE;

        private static final MapCodec<SpawnModifier> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase != Phase.ADD) return;
            for (WildSpawn wild : wild()) {
                if (biome.is(wild.biomes())) {
                    builder.getMobSpawnSettings().addSpawn(wild.type(), wild.weight(), wild.min(), wild.max());
                }
            }
            if (biome.is(DONKEY_SPAWNS) && !has(biome, EntityTypes.DONKEY)) {
                builder.getMobSpawnSettings().addSpawn(EntityTypes.DONKEY, 1, 1, 3);
            }
            if (!(biome.is(SPAWNS) || moddedSpawn(biome))) return;

            BhTuning tuning = BhConfig.tuning();
            if (tuning.spawnWeight() <= 0) return;

            if (has(biome, EntityTypes.HORSE)) return;
            float floor = (float) tuning.spawnFloor();

            builder.getMobSpawnSettings().addSpawn(EntityTypes.HORSE, tuning.spawnWeight(), tuning.groupMin(), tuning.groupMax());
            var probability = EnvironmentAttributes.CREATURE_WORLD_GEN_SPAWN_PROBABILITY;
            if (biome.value().getAttributes().applyModifier(probability, probability.defaultValue()) < floor) {
                builder.getAttributes().set(probability, floor);
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return CODEC;
        }
    }
}
