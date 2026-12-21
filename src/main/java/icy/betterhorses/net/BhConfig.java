package icy.betterhorses.net;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class BhConfig {

    private static final String KEY_ABILITIES = "abilities";
    private static final String KEY_CLASS_MASTER = "class_abilities";
    private static final String KEY_BREED_MASTER = "breed_abilities";
    private static final String KEY_CLASS_LIST = "class";
    private static final String KEY_BREED_LIST = "breed";
    private static final String KEY_TUNING = "tuning";
    private static final String KEY_BOND_AMOUNT = "bond_per_interval";
    private static final String KEY_BOND_MINUTES = "bond_interval_minutes";
    private static final String KEY_SPAWN_WEIGHT = "spawn_weight";
    private static final String KEY_GROUP_MIN = "spawn_group_min";
    private static final String KEY_GROUP_MAX = "spawn_group_max";
    private static final String KEY_SPAWN_FLOOR = "spawn_probability_floor";
    private static final String KEY_REVIVE_LEVELS = "revive_xp_levels";
    private static final String KEY_REVIVE_BOND_LOSS = "revive_bond_loss";
    private static final String KEY_WHISTLE_RANGE = "whistle_range";
    private static final String KEY_MAX_BONDED = "max_bonded_horses";
    private static final String KEY_DISMOUNT = "dismount_command";
    private static final String KEY_HUD = "hud";
    private static final String KEY_METER_SIDE = "charge_meter_side";
    private static final String KEY_METER_GAP = "charge_meter_gap";
    private static final String KEY_HARNESS_SIDE = "harness_gauge_side";
    private static final String KEY_HARNESS_GAP = "harness_gauge_gap";
    private static final String KEY_RADIAL_STYLE = "radial_style";
    private static final String KEY_BANNERS = "ability_banners";
    private static final String KEY_CUSTOM_SCREENS = "custom_inventory_screens";
    private static final String KEY_SWITCHER_DESTINATION = "switcher_shows_destination";
    private static final String KEY_BOOK_SIZE = "handbook_size";
    private static final String KEY_BREEDING_FOODS = "breeding_foods";

    public static final int MAX_HUD_GAP = 100;
    public static final int MIN_BOOK = 100;
    public static final int MAX_BOOK = 200;
    public static final int DEFAULT_BOOK = 130;

    public enum Side { LEFT, RIGHT }

    public enum RadialStyle { HORSESHOE, DIAL }

    public record Spot(Side side, int gap) {
        public Spot clamped() {
            return new Spot(side, Math.clamp(gap, 0, MAX_HUD_GAP));
        }
    }

    public static final Spot DEFAULT_METER = new Spot(Side.RIGHT, 4);
    public static final Spot DEFAULT_HARNESS = new Spot(Side.LEFT, 4);
    public static final RadialStyle DEFAULT_RADIAL = RadialStyle.HORSESHOE;
    public static final List<String> DEFAULT_BREEDING_FOODS = List.of(
            "minecraft:golden_carrot", "minecraft:golden_apple", "minecraft:enchanted_golden_apple");

    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get()
            .resolve(IcysBetterHorses.RESOURCE_NAMESPACE + ".json");
    private static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create();

    private static final EnumMap<BhFeature, Boolean> features = new EnumMap<>(BhFeature.class);
    private static final EnumMap<BhAbility, Boolean> abilities = new EnumMap<>(BhAbility.class);
    private static final EnumMap<HorseBreed, List<BhAbility>> BREED_ABILITIES = byBreed();
    private static BhTuning tuning = BhTuning.defaults();
    private static boolean classMaster = true;
    private static boolean breedMaster = true;
    private static Spot meter = DEFAULT_METER;
    private static Spot harness = DEFAULT_HARNESS;
    private static RadialStyle radial = DEFAULT_RADIAL;
    private static boolean banners = true;
    private static boolean customScreens = true;
    private static boolean switcherDestination = false;
    private static int bookSize = DEFAULT_BOOK;
    private static List<String> breedingFoods = DEFAULT_BREEDING_FOODS;
    private static volatile @Nullable Set<Item> breedingItems;

    private static @Nullable EnumMap<BhFeature, Boolean> ownFeatures;
    private static @Nullable EnumMap<BhAbility, Boolean> ownAbilities;
    private static @Nullable BhTuning ownTuning;
    private static boolean ownClassMaster;
    private static boolean ownBreedMaster;
    private static @Nullable List<String> ownBreedingFoods;

    static {
        reset();
    }

    private static void reset() {
        features.clear();
        for (BhFeature feature : BhFeature.values()) {
            features.put(feature, feature.fresh());
        }
        abilities.clear();
        for (BhAbility ability : BhAbility.values()) {
            abilities.put(ability, ability.fresh());
        }
        tuning = BhTuning.defaults();
        classMaster = true;
        breedMaster = true;
        meter = DEFAULT_METER;
        harness = DEFAULT_HARNESS;
        radial = DEFAULT_RADIAL;
        banners = true;
        customScreens = true;
        switcherDestination = false;
        bookSize = DEFAULT_BOOK;
        breedingFoods = DEFAULT_BREEDING_FOODS;
        breedingItems = null;
    }

    public static boolean featureEnabled(BhFeature feature) {
        return features.getOrDefault(feature, feature.fresh());
    }

    public static BhTuning tuning() {
        return tuning;
    }

    public static List<String> disabledFeatures() {
        List<String> off = new ArrayList<>();
        for (BhFeature feature : BhFeature.values()) {
            if (!featureEnabled(feature)) off.add(feature.key());
        }
        return off;
    }

    public static List<String> disabledAbilities() {
        List<String> off = new ArrayList<>();
        for (BhAbility ability : BhAbility.values()) {
            if (!abilities.getOrDefault(ability, true)) off.add(ability.key());
        }
        return off;
    }

    public static synchronized void adoptServer(List<String> offFeatures, boolean classOn, boolean breedOn,
                                                List<String> offAbilities, BhTuning serverTuning,
                                                List<String> serverFoods) {
        if (ownFeatures == null) {
            ownFeatures = new EnumMap<>(features);
            ownAbilities = new EnumMap<>(abilities);
            ownTuning = tuning;
            ownClassMaster = classMaster;
            ownBreedMaster = breedMaster;
            ownBreedingFoods = breedingFoods;
        }
        breedingFoods = List.copyOf(serverFoods);
        breedingItems = null;
        for (BhFeature feature : BhFeature.values()) {
            features.put(feature, !offFeatures.contains(feature.key()));
        }
        for (BhAbility ability : BhAbility.values()) {
            abilities.put(ability, !offAbilities.contains(ability.key()));
        }
        tuning = serverTuning.clamped();
        classMaster = classOn;
        breedMaster = breedOn;
    }

    public static synchronized void dropServer() {
        if (ownFeatures == null || ownAbilities == null || ownTuning == null) {
            return;
        }
        features.clear();
        features.putAll(ownFeatures);
        abilities.clear();
        abilities.putAll(ownAbilities);
        tuning = ownTuning;
        classMaster = ownClassMaster;
        breedMaster = ownBreedMaster;
        if (ownBreedingFoods != null) {
            breedingFoods = ownBreedingFoods;
            breedingItems = null;
        }
        ownFeatures = null;
        ownAbilities = null;
        ownTuning = null;
        ownBreedingFoods = null;
    }

    public static boolean serverManaged() {
        return ownFeatures != null;
    }

    private static void reportAbilities() {
        List<String> off = disabledAbilities();
        IcysBetterHorses.LOGGER.info("Abilities: class master {}, breed master {}, disabled {}",
                yesNo(classMaster), yesNo(breedMaster), off.isEmpty() ? "none" : off);
    }

    public static boolean abilityEnabled(BhAbility ability) {
        boolean master = ability.classPerk() ? classMaster : breedMaster;
        return master && abilities.getOrDefault(ability, true);
    }

    public static boolean anyAbilityEnabled(HorseBreed breed) {
        if (!breedMaster) {
            return false;
        }
        for (BhAbility ability : BREED_ABILITIES.get(breed)) {
            if (abilities.getOrDefault(ability, true)) {
                return true;
            }
        }
        return false;
    }

    private static EnumMap<HorseBreed, List<BhAbility>> byBreed() {
        EnumMap<HorseBreed, List<BhAbility>> out = new EnumMap<>(HorseBreed.class);
        for (HorseBreed breed : HorseBreed.values()) {
            List<BhAbility> list = new ArrayList<>();
            for (BhAbility ability : BhAbility.values()) {
                if (ability.appliesTo(breed)) list.add(ability);
            }
            out.put(breed, List.copyOf(list));
        }
        return out;
    }

    public static boolean classAbilitiesEnabled() {
        return classMaster;
    }

    public static boolean breedAbilitiesEnabled() {
        return breedMaster;
    }

    public static synchronized void applyAbilities(boolean classOn, boolean breedOn,
                                                   Map<BhAbility, Boolean> wanted) {
        if (ownAbilities != null) {
            ownClassMaster = classOn;
            ownBreedMaster = breedOn;
            ownAbilities.putAll(wanted);
        } else {
            classMaster = classOn;
            breedMaster = breedOn;
            abilities.putAll(wanted);
        }
        save();
    }

    public static Map<BhAbility, Boolean> abilities() {
        return Map.copyOf(abilities);
    }

    public static Map<BhFeature, Boolean> featureView() {
        return Map.copyOf(ownFeatures != null ? ownFeatures : features);
    }

    public static boolean ownFeature(BhFeature feature) {
        return (ownFeatures != null ? ownFeatures : features).getOrDefault(feature, feature.fresh());
    }

    public static synchronized void setOwnFeature(BhFeature feature, boolean on) {
        (ownFeatures != null ? ownFeatures : features).put(feature, on);
        save();
    }

    public static BhTuning tuningView() {
        return ownTuning != null ? ownTuning : tuning;
    }

    public static synchronized void apply(Map<BhFeature, Boolean> wanted, BhTuning edited) {
        BhTuning safe = edited.clamped();
        if (ownFeatures != null) {
            ownFeatures.putAll(wanted);
            ownTuning = safe;
        } else {
            features.putAll(wanted);
            tuning = safe;
        }
        save();
    }

    public static List<String> breedingFoods() {
        return breedingFoods;
    }

    public static List<String> breedingFoodsView() {
        return ownBreedingFoods != null ? ownBreedingFoods : breedingFoods;
    }

    public static synchronized void applyBreedingFoods(List<String> wanted) {
        List<String> clean = cleanIds(wanted);
        if (ownBreedingFoods != null) {
            ownBreedingFoods = clean;
        } else {
            breedingFoods = clean;
            breedingItems = null;
        }
        save();
    }

    public static boolean breedingFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Set<Item> items = breedingItems;
        if (items == null) {
            items = resolveFoods(breedingFoods);
            breedingItems = items;
        }
        return items.contains(stack.getItem());
    }

    public static boolean knownItem(String raw) {
        ResourceLocation id = ResourceLocation.tryParse(raw.trim());
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    private static Set<Item> resolveFoods(List<String> ids) {
        Set<Item> out = new HashSet<>();
        for (String raw : ids) {
            ResourceLocation id = ResourceLocation.tryParse(raw);
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
                IcysBetterHorses.LOGGER.warn("Breeding food '{}' is not an item, skipping it", raw);
                continue;
            }
            out.add(BuiltInRegistries.ITEM.get(id));
        }
        return Set.copyOf(out);
    }

    private static List<String> cleanIds(List<String> raw) {
        List<String> out = new ArrayList<>();
        for (String id : raw) {
            String trimmed = id == null ? "" : id.trim();
            if (!trimmed.isEmpty() && !out.contains(trimmed)) out.add(trimmed);
        }
        return List.copyOf(out);
    }

    public static Spot chargeMeter() {
        return meter;
    }

    public static Spot harnessGauge() {
        return harness;
    }

    public static RadialStyle radialStyle() {
        return radial;
    }

    public static boolean abilityBanners() {
        return banners;
    }

    public static boolean customInventoryScreens() {
        return customScreens;
    }

    public static boolean switcherShowsDestination() {
        return switcherDestination;
    }

    public static int bookSize() {
        return bookSize;
    }

    public static synchronized void applyHud(Spot meterSpot, Spot harnessSpot, RadialStyle radialPick, boolean showBanners,
                                              boolean customInventory, boolean switcherToDestination, int bookPercent) {
        meter = meterSpot.clamped();
        harness = harnessSpot.clamped();
        radial = radialPick;
        banners = showBanners;
        customScreens = customInventory;
        switcherDestination = switcherToDestination;
        bookSize = Math.clamp(bookPercent, MIN_BOOK, MAX_BOOK);
        save();
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG_PATH)) {
            reset();
            save();
            IcysBetterHorses.LOGGER.info("Created default config at {}", CONFIG_PATH);
            return;
        }

        boolean needsRewrite = false;
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!(parsed instanceof JsonObject root)) {
                throw new JsonParseException("Expected a top-level JSON object");
            }

            reset();
            for (BhFeature feature : BhFeature.values()) {
                needsRewrite |= !root.has(feature.key());
                features.put(feature, readToggle(root, feature.key(), feature.fresh()));
            }

            needsRewrite |= !root.has(KEY_ABILITIES);
            JsonObject section = root.getAsJsonObject(KEY_ABILITIES);
            if (section != null) {
                classMaster = readToggle(section, KEY_CLASS_MASTER, true);
                breedMaster = readToggle(section, KEY_BREED_MASTER, true);
                JsonObject perClass = section.getAsJsonObject(KEY_CLASS_LIST);
                JsonObject perBreed = section.getAsJsonObject(KEY_BREED_LIST);
                for (BhAbility ability : abilities.keySet()) {
                    JsonObject from = ability.classPerk() ? perClass : perBreed;
                    if (from != null) {
                        abilities.put(ability, readToggle(from, ability.key(), ability.fresh()));
                    }
                }
            }

            needsRewrite |= !root.has(KEY_TUNING);
            JsonObject numbers = root.getAsJsonObject(KEY_TUNING);
            BhTuning fallback = BhTuning.defaults();
            if (numbers != null) {
                tuning = new BhTuning(
                        readInt(numbers, KEY_BOND_AMOUNT, fallback.bondAmount()),
                        readInt(numbers, KEY_BOND_MINUTES, fallback.bondMinutes()),
                        readInt(numbers, KEY_SPAWN_WEIGHT, fallback.spawnWeight()),
                        readInt(numbers, KEY_GROUP_MIN, fallback.groupMin()),
                        readInt(numbers, KEY_GROUP_MAX, fallback.groupMax()),
                        readDouble(numbers, KEY_SPAWN_FLOOR, fallback.spawnFloor()),
                        readInt(numbers, KEY_REVIVE_LEVELS, fallback.reviveLevels()),
                        readInt(numbers, KEY_REVIVE_BOND_LOSS, fallback.reviveBondLoss()),
                        readInt(numbers, KEY_WHISTLE_RANGE, fallback.whistleRange()),
                        readInt(numbers, KEY_MAX_BONDED, fallback.maxBondedHorses()),
                        readDismount(numbers, fallback.dismount())).clamped();
                needsRewrite |= !numbers.has(KEY_REVIVE_LEVELS) || !numbers.has(KEY_REVIVE_BOND_LOSS)
                        || !numbers.has(KEY_WHISTLE_RANGE) || !numbers.has(KEY_MAX_BONDED) || !numbers.has(KEY_DISMOUNT);
            }

            needsRewrite |= !root.has(KEY_HUD);
            JsonObject hud = root.getAsJsonObject(KEY_HUD);
            if (hud != null) {
                meter = readSpot(hud, KEY_METER_SIDE, KEY_METER_GAP, DEFAULT_METER);
                harness = readSpot(hud, KEY_HARNESS_SIDE, KEY_HARNESS_GAP, DEFAULT_HARNESS);
                radial = readRadial(hud);
                banners = readToggle(hud, KEY_BANNERS, true);
                customScreens = readToggle(hud, KEY_CUSTOM_SCREENS, true);
                switcherDestination = readToggle(hud, KEY_SWITCHER_DESTINATION, false);
                bookSize = Math.clamp(readInt(hud, KEY_BOOK_SIZE, DEFAULT_BOOK), MIN_BOOK, MAX_BOOK);
                needsRewrite |= !hud.has(KEY_RADIAL_STYLE) || !hud.has(KEY_BANNERS) || !hud.has(KEY_CUSTOM_SCREENS)
                        || !hud.has(KEY_SWITCHER_DESTINATION) || !hud.has(KEY_BOOK_SIZE);
            }

            needsRewrite |= !root.has(KEY_BREEDING_FOODS);
            if (root.get(KEY_BREEDING_FOODS) instanceof JsonArray foods) {
                List<String> ids = new ArrayList<>();
                for (JsonElement food : foods) {
                    if (food.isJsonPrimitive()) ids.add(food.getAsString());
                }
                breedingFoods = cleanIds(ids);
            }
        } catch (Exception exception) {
            reset();
            IcysBetterHorses.LOGGER.warn("Failed to load config from {}. Using defaults for this run; "
                    + "the file is left as it is so nothing you set is lost.", CONFIG_PATH, exception);
            return;
        }

        if (needsRewrite) {
            save();
        }

        IcysBetterHorses.LOGGER.info("Loaded config from {}", CONFIG_PATH);
        reportAbilities();
    }

    public static boolean stabilizerEnabled() {
        return featureEnabled(BhFeature.STABILIZER);
    }

    public static boolean medkitEnabled() {
        return featureEnabled(BhFeature.MEDKIT);
    }

    public static boolean hoovesEnabled() {
        return featureEnabled(BhFeature.HOOVES);
    }

    public static boolean horseExclusivityEnabled() {
        return featureEnabled(BhFeature.HORSE_EXCLUSIVITY);
    }

    public static boolean multiRidingEnabled() {
        return featureEnabled(BhFeature.MULTI_RIDING);
    }

    public static boolean horseCombatEnabled() {
        return featureEnabled(BhFeature.HORSE_COMBAT);
    }

    public static boolean transparentHorsesEnabled() {
        return featureEnabled(BhFeature.TRANSPARENT_HORSES);
    }

    public static boolean genderBreedingEnabled() {
        return featureEnabled(BhFeature.GENDER_BREEDING);
    }

    public static boolean horsePvpEnabled() {
        return featureEnabled(BhFeature.HORSE_PVP);
    }

    public static boolean cartPickupEnabled() {
        return featureEnabled(BhFeature.CART_PICKUP);
    }

    private static boolean readToggle(JsonObject root, String key, boolean defaultValue) {
        if (!root.has(key)) {
            return defaultValue;
        }

        JsonElement element = root.get(key);
        if (element == null || element.isJsonNull()) {
            return defaultValue;
        }

        if (!element.isJsonPrimitive()) {
            IcysBetterHorses.LOGGER.warn("Config key '{}' must be yes/no or true/false. Using default {}.",
                    key, yesNo(defaultValue));
            return defaultValue;
        }

        if (element.getAsJsonPrimitive().isBoolean()) {
            return element.getAsBoolean();
        }

        if (element.getAsJsonPrimitive().isNumber()) {
            return element.getAsInt() != 0;
        }

        String normalized = element.getAsString().trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "yes", "true", "on", "1", "enabled" -> true;
            case "no", "false", "off", "0", "disabled" -> false;
            default -> {
                IcysBetterHorses.LOGGER.warn("Config key '{}' had unknown value '{}'. Using default {}.",
                        key, element.getAsString(), yesNo(defaultValue));
                yield defaultValue;
            }
        };
    }

    private static int readInt(JsonObject root, String key, int defaultValue) {
        JsonElement element = root.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            if (element != null) {
                IcysBetterHorses.LOGGER.warn("Config key '{}' must be a number. Using default {}.", key, defaultValue);
            }
            return defaultValue;
        }
        return element.getAsInt();
    }

    private static double readDouble(JsonObject root, String key, double defaultValue) {
        JsonElement element = root.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            if (element != null) {
                IcysBetterHorses.LOGGER.warn("Config key '{}' must be a number. Using default {}.", key, defaultValue);
            }
            return defaultValue;
        }
        return element.getAsDouble();
    }

    private static Spot readSpot(JsonObject root, String sideKey, String gapKey, Spot defaultValue) {
        Side side = defaultValue.side();
        JsonElement element = root.get(sideKey);
        if (element != null && element.isJsonPrimitive()) {
            side = switch (element.getAsString().trim().toLowerCase(Locale.ROOT)) {
                case "left" -> Side.LEFT;
                case "right" -> Side.RIGHT;
                default -> {
                    IcysBetterHorses.LOGGER.warn("Config key '{}' must be left or right. Using default {}.",
                            sideKey, defaultValue.side().name().toLowerCase(Locale.ROOT));
                    yield defaultValue.side();
                }
            };
        }
        return new Spot(side, readInt(root, gapKey, defaultValue.gap())).clamped();
    }

    private static RadialStyle readRadial(JsonObject root) {
        JsonElement element = root.get(KEY_RADIAL_STYLE);
        if (element == null || !element.isJsonPrimitive()) {
            return DEFAULT_RADIAL;
        }
        return switch (element.getAsString().trim().toLowerCase(Locale.ROOT)) {
            case "horseshoe" -> RadialStyle.HORSESHOE;
            case "dial" -> RadialStyle.DIAL;
            default -> {
                IcysBetterHorses.LOGGER.warn("Config key '{}' must be horseshoe or dial. Using default {}.",
                        KEY_RADIAL_STYLE, DEFAULT_RADIAL.name().toLowerCase(Locale.ROOT));
                yield DEFAULT_RADIAL;
            }
        };
    }

    private static BhTuning.Dismount readDismount(JsonObject root, BhTuning.Dismount fallback) {
        JsonElement element = root.get(KEY_DISMOUNT);
        if (element == null || !element.isJsonPrimitive()) {
            return fallback;
        }
        return switch (element.getAsString().trim().toLowerCase(Locale.ROOT)) {
            case "wander" -> BhTuning.Dismount.WANDER;
            case "follow" -> BhTuning.Dismount.FOLLOW;
            case "stay" -> BhTuning.Dismount.STAY;
            default -> {
                IcysBetterHorses.LOGGER.warn("Config key '{}' must be wander, follow or stay. Using default {}.",
                        KEY_DISMOUNT, fallback.name().toLowerCase(Locale.ROOT));
                yield fallback;
            }
        };
    }

    private static synchronized void save() {
        Map<BhFeature, Boolean> mineFeatures = ownFeatures != null ? ownFeatures : features;
        Map<BhAbility, Boolean> mineAbilities = ownAbilities != null ? ownAbilities : abilities;
        BhTuning mineTuning = ownTuning != null ? ownTuning : tuning;
        boolean mineClass = ownFeatures != null ? ownClassMaster : classMaster;
        boolean mineBreed = ownFeatures != null ? ownBreedMaster : breedMaster;

        JsonObject root = new JsonObject();
        for (BhFeature feature : BhFeature.values()) {
            root.addProperty(feature.key(), yesNo(mineFeatures.getOrDefault(feature, feature.fresh())));
        }

        JsonObject perClass = new JsonObject();
        JsonObject perBreed = new JsonObject();
        for (BhAbility ability : BhAbility.values()) {
            JsonObject into = ability.classPerk() ? perClass : perBreed;
            into.addProperty(ability.key(), yesNo(mineAbilities.getOrDefault(ability, true)));
        }
        JsonObject section = new JsonObject();
        section.addProperty(KEY_CLASS_MASTER, yesNo(mineClass));
        section.addProperty(KEY_BREED_MASTER, yesNo(mineBreed));
        section.add(KEY_CLASS_LIST, perClass);
        section.add(KEY_BREED_LIST, perBreed);
        root.add(KEY_ABILITIES, section);

        JsonObject numbers = new JsonObject();
        numbers.addProperty(KEY_BOND_AMOUNT, mineTuning.bondAmount());
        numbers.addProperty(KEY_BOND_MINUTES, mineTuning.bondMinutes());
        numbers.addProperty(KEY_SPAWN_WEIGHT, mineTuning.spawnWeight());
        numbers.addProperty(KEY_GROUP_MIN, mineTuning.groupMin());
        numbers.addProperty(KEY_GROUP_MAX, mineTuning.groupMax());
        numbers.addProperty(KEY_SPAWN_FLOOR, mineTuning.spawnFloor());
        numbers.addProperty(KEY_REVIVE_LEVELS, mineTuning.reviveLevels());
        numbers.addProperty(KEY_REVIVE_BOND_LOSS, mineTuning.reviveBondLoss());
        numbers.addProperty(KEY_WHISTLE_RANGE, mineTuning.whistleRange());
        numbers.addProperty(KEY_MAX_BONDED, mineTuning.maxBondedHorses());
        numbers.addProperty(KEY_DISMOUNT, mineTuning.dismount().name().toLowerCase(Locale.ROOT));
        root.add(KEY_TUNING, numbers);

        JsonObject hud = new JsonObject();
        hud.addProperty(KEY_METER_SIDE, meter.side().name().toLowerCase(Locale.ROOT));
        hud.addProperty(KEY_METER_GAP, meter.gap());
        hud.addProperty(KEY_HARNESS_SIDE, harness.side().name().toLowerCase(Locale.ROOT));
        hud.addProperty(KEY_HARNESS_GAP, harness.gap());
        hud.addProperty(KEY_RADIAL_STYLE, radial.name().toLowerCase(Locale.ROOT));
        hud.addProperty(KEY_BANNERS, yesNo(banners));
        hud.addProperty(KEY_CUSTOM_SCREENS, yesNo(customScreens));
        hud.addProperty(KEY_SWITCHER_DESTINATION, yesNo(switcherDestination));
        hud.addProperty(KEY_BOOK_SIZE, bookSize);
        root.add(KEY_HUD, hud);

        JsonArray foods = new JsonArray();
        for (String id : ownBreedingFoods != null ? ownBreedingFoods : breedingFoods) {
            foods.add(id);
        }
        root.add(KEY_BREEDING_FOODS, foods);

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException exception) {
            IcysBetterHorses.LOGGER.warn("Failed to save config to {}", CONFIG_PATH, exception);
        }
    }

    private static String yesNo(boolean enabled) {
        return enabled ? "yes" : "no";
    }

    private BhConfig() {}
}
