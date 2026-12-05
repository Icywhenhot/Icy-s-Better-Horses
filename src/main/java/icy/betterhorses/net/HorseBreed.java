package icy.betterhorses.net;

import icy.betterhorses.net.feature.breed.BreedAbility;
import icy.betterhorses.net.feature.breed.BrickBreak;
import icy.betterhorses.net.feature.breed.EasyKeeper;
import icy.betterhorses.net.feature.breed.HardyNorthern;
import icy.betterhorses.net.feature.breed.Hearthlight;
import icy.betterhorses.net.feature.breed.Intimidation;
import icy.betterhorses.net.feature.breed.Ironclad;
import icy.betterhorses.net.feature.breed.SecondChance;
import icy.betterhorses.net.feature.breed.SlowBlockImmunity;
import icy.betterhorses.net.feature.breed.StockHorse;
import icy.betterhorses.net.feature.breed.FriesianPresence;
import icy.betterhorses.net.feature.breed.WildInstincts;
import icy.betterhorses.net.feature.breed.Endurance;
import icy.betterhorses.net.feature.breed.StandstillBurst;
import icy.betterhorses.net.feature.breed.TopEnd;
import icy.betterhorses.net.registry.ArchetypeType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.entity.animal.horse.ZombieHorse;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.Set;

public enum HorseBreed {
    THOROUGHBRED(BreedArchetype.RACE, TopEnd::new),
    ARABIAN(BreedArchetype.RACE, Endurance::new),
    QUARTER(BreedArchetype.RACE, StandstillBurst::new),
    FRIESIAN(BreedArchetype.WAR, FriesianPresence::new),
    ANDALUSIAN(BreedArchetype.WAR, SecondChance::new),
    PERCHERON(BreedArchetype.DRAFT, SlowBlockImmunity::new),
    CLYDESDALE(BreedArchetype.DRAFT, Ironclad::new),
    SHIRE(BreedArchetype.DRAFT, Intimidation::new),
    BELGIAN(BreedArchetype.DRAFT, BrickBreak::new),
    ICELANDIC(BreedArchetype.PONY, HardyNorthern::new),
    MUSTANG(BreedArchetype.WAR, WildInstincts::new),
    HAFLINGER(BreedArchetype.PONY, Hearthlight::new),
    MORGAN(BreedArchetype.WESTERN, EasyKeeper::new),
    AMERICAN_PAINT(BreedArchetype.WESTERN),
    APPALOOSA(BreedArchetype.WESTERN, StockHorse::new),

    DONKEY_SPECIES(BreedArchetype.NONE),
    MULE_SPECIES(BreedArchetype.NONE),
    SKELETON_SPECIES(BreedArchetype.NONE),
    ZOMBIE_SPECIES(BreedArchetype.NONE),
    UNKNOWN_SPECIES(BreedArchetype.NONE),

    ANDALUSIAN_DONKEY(BreedArchetype.DONKEY),
    ASINARA_DONKEY(BreedArchetype.DONKEY),
    MAMMOTH_DONKEY(BreedArchetype.DONKEY),
    MINIATURE_DONKEY(BreedArchetype.DONKEY),
    PEGA_DONKEY(BreedArchetype.DONKEY),
    POITOU_DONKEY(BreedArchetype.DONKEY),
    ZAMORANO_DONKEY(BreedArchetype.DONKEY),
    LARGE_SKELETON_HORSE(BreedArchetype.SKELETON),
    MEDIUM_SKELETON_HORSE(BreedArchetype.SKELETON),
    SMALL_SKELETON_HORSE(BreedArchetype.SKELETON),
    LARGE_ZOMBIE_HORSE(BreedArchetype.ZOMBIE),
    MEDIUM_ZOMBIE_HORSE(BreedArchetype.ZOMBIE),
    SMALL_ZOMBIE_HORSE(BreedArchetype.ZOMBIE),
    STRAY_SPECIES(BreedArchetype.NONE),
    SCULK_SPECIES(BreedArchetype.NONE),
    HUSK_SPECIES(BreedArchetype.NONE),
    DROWNED_SPECIES(BreedArchetype.NONE),
    LARGE_STRAY_HORSE(BreedArchetype.SKELETON),
    MEDIUM_STRAY_HORSE(BreedArchetype.SKELETON),
    SMALL_STRAY_HORSE(BreedArchetype.SKELETON),
    LARGE_SCULK_HORSE(BreedArchetype.SKELETON),
    MEDIUM_SCULK_HORSE(BreedArchetype.SKELETON),
    SMALL_SCULK_HORSE(BreedArchetype.SKELETON),
    LARGE_HUSK_HORSE(BreedArchetype.ZOMBIE),
    MEDIUM_HUSK_HORSE(BreedArchetype.ZOMBIE),
    SMALL_HUSK_HORSE(BreedArchetype.ZOMBIE),
    LARGE_DROWNED_HORSE(BreedArchetype.ZOMBIE),
    MEDIUM_DROWNED_HORSE(BreedArchetype.ZOMBIE),
    SMALL_DROWNED_HORSE(BreedArchetype.ZOMBIE),
    SMALL_MULE(BreedArchetype.MULE),
    MEDIUM_MULE(BreedArchetype.MULE),
    LARGE_MULE(BreedArchetype.MULE),
    GIGANTEUS(BreedArchetype.WILD),
    PRZEWALSKI(BreedArchetype.WILD),
    TARPAN(BreedArchetype.WILD);

    public record Coat(Variant color, Markings markings) {}

    private final TagKey<Biome> biomeTag = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns/" + name().toLowerCase(java.util.Locale.ROOT)));
    private final TagKey<Biome> moddedTag = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "spawns_modded/" + name().toLowerCase(java.util.Locale.ROOT)));
    private final BreedArchetype archetype;
    private final @Nullable Supplier<BreedAbility> ability;
    private final @Nullable String variant;

    HorseBreed(BreedArchetype archetype) {
        this(archetype, null);
    }

    HorseBreed(BreedArchetype archetype, @Nullable Supplier<BreedAbility> ability) {
        this.archetype = archetype;
        this.ability = ability;
        String found = null;
        for (String v : new String[]{"STRAY", "SCULK", "HUSK", "DROWNED"}) {
            if (name().equals(v + "_SPECIES") || name().endsWith("_" + v + "_HORSE")) found = v;
        }
        this.variant = found;
    }

    public ArchetypeType archetype() {
        return BhBreedData.of(this).archetype();
    }

    BreedArchetype builtInArchetype() {
        return archetype;
    }

    public int chestRows(int bondTier) {
        return BhBreedData.of(this).rowsAt(bondTier);
    }

    public @Nullable BreedAbility newAbility() {
        return ability == null ? null : ability.get();
    }

    private static final HorseBreed[] VALUES = values();
    public static final int HORSE_BREED_COUNT = 15;

    private static final Map<HorseBreed, List<Coat>> COAT_MAP = buildCoatMap();

    private static final Map<String, HorseBreed> BY_ID = buildIdMap();

    public static HorseBreed fromId(int id) {
        if (id < 0 || id >= VALUES.length) return UNKNOWN_SPECIES;
        return VALUES[id];
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public static HorseBreed byId(String id) {
        return BY_ID.getOrDefault(id, UNKNOWN_SPECIES);
    }

    private static Map<String, HorseBreed> buildIdMap() {
        Map<String, HorseBreed> map = new java.util.HashMap<>();
        for (HorseBreed breed : VALUES) {
            map.put(breed.id(), breed);
        }
        return Collections.unmodifiableMap(map);
    }

    public boolean isRealBreed() {
        return ordinal() < HORSE_BREED_COUNT || isDonkey() || isMule()
                || archetype == BreedArchetype.SKELETON || archetype == BreedArchetype.ZOMBIE
                || archetype == BreedArchetype.WILD;
    }

    public boolean isWild() {
        return archetype == BreedArchetype.WILD;
    }

    public boolean isDonkey() {
        return archetype == BreedArchetype.DONKEY;
    }

    public boolean neighs() {
        return !isDonkey() && !isMule() && !isUndead();
    }

    public boolean isMule() {
        return archetype == BreedArchetype.MULE;
    }

    public boolean spawns() {
        return BhBreedData.of(this).spawnWeight() > 0;
    }

    public static HorseBreed anySpawning(RandomSource random) {
        List<HorseBreed> pool = new ArrayList<>();
        for (int i = 0; i < HORSE_BREED_COUNT; i++) {
            if (VALUES[i].spawns()) pool.add(VALUES[i]);
        }
        return pool.isEmpty() ? fromId(random.nextInt(HORSE_BREED_COUNT)) : pool.get(random.nextInt(pool.size()));
    }

    public String noun(String key) {
        return isDonkey() ? key + ".donkey" : isMule() ? key + ".mule" : key;
    }

    public boolean isSkeleton() {
        return this == SKELETON_SPECIES || archetype == BreedArchetype.SKELETON;
    }

    public boolean isZombie() {
        return this == ZOMBIE_SPECIES || archetype == BreedArchetype.ZOMBIE;
    }

    public boolean isUndead() {
        return isSkeleton() || isZombie();
    }

    public boolean isStray() {
        return variantOf("STRAY");
    }

    public boolean isSculk() {
        return variantOf("SCULK");
    }

    public boolean isHusk() {
        return variantOf("HUSK");
    }

    public boolean isDrowned() {
        return variantOf("DROWNED");
    }

    public boolean sameUndeadVariant(HorseBreed other) {
        return variant != null && variant.equals(other.variant);
    }

    private boolean variantOf(String v) {
        return v.equals(variant);
    }

    public Component displayName() {
        return Component.translatable("breed.icys-better-horses." + name().toLowerCase(Locale.ROOT));
    }

    public Component displayName(boolean mixed) {
        if (!mixed || !isRealBreed()) {
            return displayName();
        }
        return Component.translatable(
                "breed.icys-better-horses.mix_format",
                Component.translatable("breed.icys-better-horses." + name().toLowerCase(Locale.ROOT)));
    }

    public List<Coat> allowedCoats() {
        return COAT_MAP.getOrDefault(this, List.of());
    }

    public Coat rollCoat(RandomSource random) {
        List<Coat> coats = allowedCoats();
        if (coats.isEmpty()) return null;
        return coats.get(random.nextInt(coats.size()));
    }

    public TagKey<Biome> biomeTag() {
        return biomeTag;
    }

    public static List<HorseBreed> breedsForBiome(Holder<Biome> biome) {
        List<HorseBreed> matches = new ArrayList<>();
        for (HorseBreed breed : VALUES) {
            if (!breed.isRealBreed() || breed.isDonkey() || breed.isMule() || breed.isUndead() || breed.isWild()) continue;
            if (biome.is(breed.biomeTag()) && breed.spawns()) {
                matches.add(breed);
            }
        }
        if (matches.isEmpty()) {
            for (HorseBreed breed : VALUES) {
                if (breed.isRealBreed() && !breed.isDonkey() && !breed.isMule() && !breed.isUndead() && !breed.isWild() && biome.is(breed.moddedTag) && breed.spawns()) matches.add(breed);
            }
        }
        return matches;
    }

    public static HorseBreed pickDonkey(Holder<Biome> biome, RandomSource random) {
        List<HorseBreed> donkeys = new ArrayList<>();
        List<HorseBreed> here = new ArrayList<>();
        List<HorseBreed> all = new ArrayList<>();
        for (HorseBreed breed : VALUES) {
            if (!breed.isDonkey()) continue;
            all.add(breed);
            if (!breed.spawns()) continue;
            donkeys.add(breed);
            if (biome.is(breed.biomeTag)) here.add(breed);
        }
        List<HorseBreed> pool = !here.isEmpty() ? here : !donkeys.isEmpty() ? donkeys : all;
        return pool.get(random.nextInt(pool.size()));
    }

    public static @Nullable HorseBreed pickForBiome(Holder<Biome> biome, RandomSource random) {
        List<HorseBreed> matches = breedsForBiome(biome);
        if (matches.isEmpty()) {
            return null;
        }
        int total = 0;
        for (HorseBreed breed : matches) {
            total += BhBreedData.of(breed).spawnWeight();
        }
        if (total <= 0) {
            return matches.get(random.nextInt(matches.size()));
        }
        int roll = random.nextInt(total);
        for (HorseBreed breed : matches) {
            roll -= BhBreedData.of(breed).spawnWeight();
            if (roll < 0) {
                return breed;
            }
        }
        return matches.get(matches.size() - 1);
    }

    public static List<HorseBreed> breedsMatchingCoat(Variant color, Markings markings) {
        List<HorseBreed> matches = new ArrayList<>();
        for (HorseBreed breed : VALUES) {
            if (!breed.isRealBreed()) continue;
            for (Coat coat : breed.allowedCoats()) {
                if (coat.color == color && coat.markings == markings) {
                    matches.add(breed);
                    break;
                }
            }
        }
        return matches;
    }

    public static HorseBreed speciesFor(AbstractHorse horse) {
        if (horse instanceof Horse) return null;
        if (horse instanceof Donkey) return DONKEY_SPECIES;
        if (horse instanceof Mule) return MULE_SPECIES;
        if (horse instanceof SkeletonHorse) return SKELETON_SPECIES;
        if (horse instanceof ZombieHorse) return ZOMBIE_SPECIES;
        return UNKNOWN_SPECIES;
    }

    private static Map<HorseBreed, List<Coat>> buildCoatMap() {
        EnumMap<HorseBreed, List<Coat>> map = new EnumMap<>(HorseBreed.class);

        map.put(THOROUGHBRED, List.of(
                new Coat(Variant.BROWN, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.BLACK, Markings.NONE),
                new Coat(Variant.DARK_BROWN, Markings.NONE),
                new Coat(Variant.BROWN, Markings.WHITE),
                new Coat(Variant.CHESTNUT, Markings.WHITE)
        ));

        map.put(ARABIAN, List.of(
                new Coat(Variant.GRAY, Markings.NONE),
                new Coat(Variant.GRAY, Markings.WHITE),
                new Coat(Variant.WHITE, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.BROWN, Markings.NONE),
                new Coat(Variant.BLACK, Markings.NONE)
        ));

        map.put(QUARTER, List.of(
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.WHITE),
                new Coat(Variant.BROWN, Markings.NONE),
                new Coat(Variant.BROWN, Markings.WHITE),
                new Coat(Variant.BLACK, Markings.WHITE),
                new Coat(Variant.CREAMY, Markings.WHITE)
        ));

        map.put(FRIESIAN, List.of(
                new Coat(Variant.BLACK, Markings.NONE)
        ));

        map.put(ANDALUSIAN, List.of(
                new Coat(Variant.GRAY, Markings.NONE),
                new Coat(Variant.WHITE, Markings.NONE),
                new Coat(Variant.BLACK, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.NONE)
        ));

        map.put(PERCHERON, List.of(
                new Coat(Variant.GRAY, Markings.NONE),
                new Coat(Variant.BLACK, Markings.NONE),
                new Coat(Variant.WHITE, Markings.NONE)
        ));

        map.put(CLYDESDALE, List.of(
                new Coat(Variant.BROWN, Markings.WHITE_FIELD),
                new Coat(Variant.BLACK, Markings.WHITE_FIELD),
                new Coat(Variant.DARK_BROWN, Markings.WHITE_FIELD),
                new Coat(Variant.CHESTNUT, Markings.WHITE_FIELD)
        ));

        map.put(SHIRE, List.of(
                new Coat(Variant.BLACK, Markings.WHITE_FIELD),
                new Coat(Variant.BROWN, Markings.WHITE_FIELD),
                new Coat(Variant.GRAY, Markings.WHITE_FIELD),
                new Coat(Variant.DARK_BROWN, Markings.WHITE_FIELD)
        ));

        map.put(BELGIAN, List.of(
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.WHITE),
                new Coat(Variant.CREAMY, Markings.NONE),
                new Coat(Variant.CREAMY, Markings.WHITE)
        ));

        map.put(ICELANDIC, List.of(
                new Coat(Variant.CHESTNUT, Markings.WHITE_FIELD),
                new Coat(Variant.BROWN, Markings.WHITE_FIELD),
                new Coat(Variant.BLACK, Markings.WHITE),
                new Coat(Variant.GRAY, Markings.WHITE_FIELD),
                new Coat(Variant.CREAMY, Markings.WHITE_FIELD),
                new Coat(Variant.DARK_BROWN, Markings.WHITE)
        ));

        map.put(MUSTANG, List.of(
                new Coat(Variant.DARK_BROWN, Markings.NONE),
                new Coat(Variant.BROWN, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.BLACK, Markings.NONE),
                new Coat(Variant.DARK_BROWN, Markings.WHITE),
                new Coat(Variant.CHESTNUT, Markings.WHITE_FIELD)
        ));

        map.put(HAFLINGER, List.of(
                new Coat(Variant.CHESTNUT, Markings.WHITE),
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.CREAMY, Markings.WHITE)
        ));

        map.put(MORGAN, List.of(
                new Coat(Variant.BROWN, Markings.NONE),
                new Coat(Variant.CHESTNUT, Markings.NONE),
                new Coat(Variant.BLACK, Markings.NONE),
                new Coat(Variant.DARK_BROWN, Markings.NONE),
                new Coat(Variant.BROWN, Markings.WHITE)
        ));

        map.put(AMERICAN_PAINT, List.of(
                new Coat(Variant.BROWN, Markings.WHITE_FIELD),
                new Coat(Variant.BLACK, Markings.WHITE_FIELD),
                new Coat(Variant.CHESTNUT, Markings.WHITE_FIELD),
                new Coat(Variant.DARK_BROWN, Markings.WHITE_FIELD),
                new Coat(Variant.WHITE, Markings.WHITE_FIELD),
                new Coat(Variant.CREAMY, Markings.WHITE_FIELD)
        ));

        map.put(APPALOOSA, List.of(
                new Coat(Variant.WHITE, Markings.BLACK_DOTS),
                new Coat(Variant.GRAY, Markings.BLACK_DOTS),
                new Coat(Variant.CHESTNUT, Markings.WHITE_DOTS),
                new Coat(Variant.BROWN, Markings.WHITE_DOTS),
                new Coat(Variant.BLACK, Markings.WHITE_DOTS),
                new Coat(Variant.DARK_BROWN, Markings.WHITE_DOTS)
        ));

        for (Map.Entry<HorseBreed, List<Coat>> entry : map.entrySet()) {
            entry.setValue(Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(map);
    }

}
