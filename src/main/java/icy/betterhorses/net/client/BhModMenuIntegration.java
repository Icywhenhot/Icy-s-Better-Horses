package icy.betterhorses.net.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import icy.betterhorses.net.BhAbility;
import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.BhTuning;
import icy.betterhorses.net.BreedArchetype;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.IcysBetterHorsesClient;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class BhModMenuIntegration implements ModMenuApi {

    private static final int[] WHISTLE_STEPS =
            {16, 32, 48, 64, 96, 128, 160, 192, 256, 320, 384, 512, 768, 1024, 1536, 2048, 3072, 4096};

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return parent -> null;
        }
        return BhModMenuIntegration::buildScreen;
    }

    public static Screen buildScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("config.icys-better-horses.title"));

        ConfigEntryBuilder eb = builder.entryBuilder();
        boolean locked = BhConfig.serverManaged();

        ConfigCategory general = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.general"));
        if (locked) {
            general.addEntry(eb.startTextDescription(
                    Component.translatable("config.icys-better-horses.server_managed")).build());
        }
        Map<BhFeature, Boolean> picks = new EnumMap<>(BhConfig.featureView());
        for (BhFeature feature : BhFeature.values()) {
            if (!feature.combat()) {
                general.addEntry(bh_toggle(eb, feature, picks));
            }
        }

        List<String> foods = new ArrayList<>(BhConfig.breedingFoodsView());
        general.addEntry(eb.startStrList(
                        Component.translatable("config.icys-better-horses.breeding_foods"), new ArrayList<>(foods))
                .setExpanded(true)
                .setDefaultValue(BhConfig.DEFAULT_BREEDING_FOODS)
                .setTooltip(Component.translatable("config.icys-better-horses.breeding_foods.tooltip"))
                .setCellErrorSupplier(id -> BhConfig.knownItem(id)
                        ? Optional.empty()
                        : Optional.of(Component.translatable("config.icys-better-horses.breeding_foods.unknown")))
                .setSaveConsumer(value -> {
                    foods.clear();
                    foods.addAll(value);
                })
                .build());

        ConfigCategory combat = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.horse_combat"));
        if (locked) {
            combat.addEntry(eb.startTextDescription(
                    Component.translatable("config.icys-better-horses.server_managed")).build());
        }
        for (BhFeature feature : BhFeature.values()) {
            if (feature.combat()) {
                combat.addEntry(bh_toggle(eb, feature, picks));
            }
        }

        BhTuning start = BhConfig.tuningView();
        int[] nums = {start.bondAmount(), start.bondMinutes(), start.spawnWeight(),
                start.groupMin(), start.groupMax(), start.reviveLevels(), start.reviveBondLoss(), start.maxBondedHorses()};
        BhTuning fresh = BhTuning.defaults();
        int[] defaults = {fresh.bondAmount(), fresh.bondMinutes(), fresh.spawnWeight(),
                fresh.groupMin(), fresh.groupMax(), fresh.reviveLevels(), fresh.reviveBondLoss(), fresh.maxBondedHorses()};
        double[] floor = {start.spawnFloor()};
        int[] whistle = {start.whistleRange()};
        BhTuning.Dismount[] dismount = {start.dismount()};

        ConfigCategory tuning = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.tuning"));
        if (locked) {
            tuning.addEntry(eb.startTextDescription(
                    Component.translatable("config.icys-better-horses.server_managed")).build());
        }
        tuning.addEntry(bh_number(eb, "bond_per_interval", nums, 0, 0, 100, defaults[0]));
        tuning.addEntry(bh_number(eb, "bond_interval_minutes", nums, 1, 1, 1440, defaults[1]));
        tuning.addEntry(bh_number(eb, "spawn_weight", nums, 2, 0, 1000, defaults[2]));
        tuning.addEntry(bh_number(eb, "spawn_group_min", nums, 3, 1, 32, defaults[3]));
        tuning.addEntry(bh_number(eb, "spawn_group_max", nums, 4, 1, 32, defaults[4]));
        tuning.addEntry(bh_number(eb, "revive_xp_levels", nums, 5, 0, 1000, defaults[5]));
        tuning.addEntry(bh_number(eb, "revive_bond_loss", nums, 6, 0, 100, defaults[6]));
        tuning.addEntry(bh_number(eb, "max_bonded_horses", nums, 7, 0, 1000, defaults[7]));
        tuning.addEntry(bh_whistle(eb, whistle));
        tuning.addEntry(eb.startEnumSelector(Component.translatable("config.icys-better-horses.dismount_command"),
                        BhTuning.Dismount.class, dismount[0])
                .setDefaultValue(BhTuning.defaults().dismount())
                .setEnumNameProvider(value -> Component.translatable(
                        "command.icys-better-horses." + value.name().toLowerCase(Locale.ROOT)))
                .setTooltip(Component.translatable("config.icys-better-horses.dismount_command.tooltip"))
                .setSaveConsumer(value -> dismount[0] = value)
                .build());
        tuning.addEntry(eb.startDoubleField(
                        Component.translatable("config.icys-better-horses.spawn_probability_floor"), floor[0])
                .setMin(0.0D).setMax(1.0D)
                .setDefaultValue(BhTuning.defaults().spawnFloor())
                .setTooltip(Component.translatable("config.icys-better-horses.spawn_probability_floor.tooltip"))
                .setSaveConsumer(value -> floor[0] = value)
                .build());

        boolean[] masters = {BhConfig.classAbilitiesEnabled(), BhConfig.breedAbilitiesEnabled()};
        Map<BhAbility, Boolean> abilityPicks = new EnumMap<>(BhConfig.abilities());

        ConfigCategory classes = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.class_abilities"));
        classes.addEntry(bh_master(eb, "class_abilities", masters, 0));
        for (BreedArchetype arch : BreedArchetype.values()) {
            List<AbstractConfigListEntry> rows = new ArrayList<>();
            for (BhAbility ability : BhAbility.values()) {
                if (ability.archetype() == arch) {
                    rows.add(bh_ability(eb, ability, abilityPicks));
                }
            }
            if (!rows.isEmpty()) {
                classes.addEntry(eb.startSubCategory(Component.translatable(
                        "config.icys-better-horses.class." + arch.name().toLowerCase(Locale.ROOT)), rows)
                        .setExpanded(true)
                        .build());
            }
        }

        ConfigCategory breeds = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.breed_abilities"));
        breeds.addEntry(bh_master(eb, "breed_abilities", masters, 1));
        for (HorseBreed breed : HorseBreed.values()) {
            List<AbstractConfigListEntry> rows = new ArrayList<>();
            for (BhAbility ability : BhAbility.values()) {
                if (ability.breed() == breed) {
                    rows.add(bh_ability(eb, ability, abilityPicks));
                }
            }
            if (rows.isEmpty()) {
                continue;
            }
            breeds.addEntry(eb.startSubCategory(breed.displayName(), rows)
                    .setExpanded(false)
                    .build());
        }

        BhConfig.Side[] sides = {BhConfig.chargeMeter().side(), BhConfig.harnessGauge().side()};
        int[] gaps = {BhConfig.chargeMeter().gap(), BhConfig.harnessGauge().gap()};
        BhConfig.RadialStyle[] radial = {BhConfig.radialStyle()};
        boolean[] banners = {BhConfig.abilityBanners()};
        boolean[] inventory = {BhConfig.customInventoryScreens(), BhConfig.switcherShowsDestination()};
        int[] book = {BhConfig.bookSize()};

        ConfigCategory hud = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.hud"));
        hud.addEntry(bh_side(eb, "charge_meter_side", sides, 0, BhConfig.DEFAULT_METER));
        hud.addEntry(bh_gap(eb, "charge_meter_gap", gaps, 0, BhConfig.DEFAULT_METER));
        hud.addEntry(bh_side(eb, "harness_gauge_side", sides, 1, BhConfig.DEFAULT_HARNESS));
        hud.addEntry(bh_gap(eb, "harness_gauge_gap", gaps, 1, BhConfig.DEFAULT_HARNESS));
        hud.addEntry(bh_radial(eb, radial));
        hud.addEntry(eb.startBooleanToggle(
                        Component.translatable("config.icys-better-horses.ability_banners"), banners[0])
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.icys-better-horses.ability_banners.tooltip"))
                .setSaveConsumer(value -> banners[0] = value)
                .build());

        hud.addEntry(bh_master(eb, "custom_inventory_screens", inventory, 0));
        hud.addEntry(eb.startBooleanToggle(
                        Component.translatable("config.icys-better-horses.switcher_shows_destination"), inventory[1])
                .setDefaultValue(false)
                .setTooltip(Component.translatable("config.icys-better-horses.switcher_shows_destination.tooltip"))
                .setSaveConsumer(value -> inventory[1] = value)
                .build());
        hud.addEntry(eb.startIntSlider(
                        Component.translatable("config.icys-better-horses.handbook_size"),
                        book[0], BhConfig.MIN_BOOK, BhConfig.MAX_BOOK)
                .setDefaultValue(BhConfig.DEFAULT_BOOK)
                .setTextGetter(value -> Component.literal(value + "%"))
                .setTooltip(Component.translatable("config.icys-better-horses.handbook_size.tooltip"))
                .setSaveConsumer(value -> book[0] = value)
                .build());

        ConfigCategory keybinds = builder.getOrCreateCategory(
                Component.translatable("config.icys-better-horses.category.keybinds"));
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.call_key"), IcysBetterHorsesClient.CALL_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.call_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.radial_key"), IcysBetterHorsesClient.RADIAL_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.radial_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.manage_key"), IcysBetterHorsesClient.MANAGE_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.manage_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.gear_key"), IcysBetterHorsesClient.GEAR_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.gear_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.gear_down_key"), IcysBetterHorsesClient.GEAR_DOWN_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.gear_down_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.rear_key"), IcysBetterHorsesClient.REAR_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.rear_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.free_look_key"),
                        IcysBetterHorsesClient.FREE_LOOK_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.free_look_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.cart_menu_key"),
                        IcysBetterHorsesClient.CART_MENU_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.cart_menu_key.tooltip"))
                .build());
        keybinds.addEntry(eb.fillKeybindingField(
                        Component.translatable("config.icys-better-horses.charge_key"),
                        IcysBetterHorsesClient.CHARGE_KEY)
                .setTooltip(Component.translatable("config.icys-better-horses.charge_key.tooltip"))
                .build());

        builder.setSavingRunnable(() -> {
            BhConfig.apply(picks, new BhTuning(nums[0], nums[1], nums[2], nums[3], nums[4], floor[0], nums[5], nums[6],
                    whistle[0], nums[7], dismount[0]));
            BhConfig.applyAbilities(masters[0], masters[1], abilityPicks);
            BhConfig.applyBreedingFoods(foods);
            BhConfig.applyHud(new BhConfig.Spot(sides[0], gaps[0]), new BhConfig.Spot(sides[1], gaps[1]), radial[0],
                    banners[0], inventory[0], inventory[1], book[0]);
            IcysBetterHorsesClient.sendChargeChoice();
            KeyMapping.resetMapping();
            Minecraft.getInstance().options.save();
        });
        return builder.build();
    }

    private static AbstractConfigListEntry<Boolean> bh_master(
            ConfigEntryBuilder eb, String key, boolean[] flags, int index) {
        return eb.startBooleanToggle(Component.translatable("config.icys-better-horses." + key), flags[index])
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.icys-better-horses." + key + ".tooltip"))
                .setSaveConsumer(value -> flags[index] = value)
                .build();
    }

    private static AbstractConfigListEntry<Boolean> bh_ability(
            ConfigEntryBuilder eb, BhAbility ability, Map<BhAbility, Boolean> picks) {
        String base = "config.icys-better-horses.ability." + ability.key();
        return eb.startBooleanToggle(Component.translatable(base), picks.getOrDefault(ability, ability.fresh()))
                .setDefaultValue(ability.fresh())
                .setTooltip(Component.translatable(base + ".desc"))
                .setSaveConsumer(value -> picks.put(ability, value))
                .build();
    }

    private static AbstractConfigListEntry<Boolean> bh_toggle(
            ConfigEntryBuilder eb, BhFeature feature, Map<BhFeature, Boolean> picks) {
        String base = "config.icys-better-horses." + feature.key();
        return eb.startBooleanToggle(Component.translatable(base), picks.getOrDefault(feature, feature.fresh()))
                .setDefaultValue(feature.fresh())
                .setTooltip(Component.translatable(base + ".tooltip"))
                .setSaveConsumer(value -> picks.put(feature, value))
                .build();
    }

    private static AbstractConfigListEntry<BhConfig.Side> bh_side(
            ConfigEntryBuilder eb, String key, BhConfig.Side[] sides, int index, BhConfig.Spot fallback) {
        String base = "config.icys-better-horses." + key;
        return eb.startEnumSelector(Component.translatable(base), BhConfig.Side.class, sides[index])
                .setDefaultValue(fallback.side())
                .setEnumNameProvider(value -> Component.translatable(
                        "config.icys-better-horses.side." + value.name().toLowerCase(Locale.ROOT)))
                .setTooltip(Component.translatable(base + ".tooltip"))
                .setSaveConsumer(value -> sides[index] = value)
                .build();
    }

    private static AbstractConfigListEntry<BhConfig.RadialStyle> bh_radial(
            ConfigEntryBuilder eb, BhConfig.RadialStyle[] pick) {
        String base = "config.icys-better-horses.radial_style";
        return eb.startEnumSelector(Component.translatable(base), BhConfig.RadialStyle.class, pick[0])
                .setDefaultValue(BhConfig.DEFAULT_RADIAL)
                .setEnumNameProvider(value -> Component.translatable(
                        base + "." + value.name().toLowerCase(Locale.ROOT)))
                .setTooltip(Component.translatable(base + ".tooltip"))
                .setSaveConsumer(value -> pick[0] = value)
                .build();
    }

    private static AbstractConfigListEntry<Integer> bh_gap(
            ConfigEntryBuilder eb, String key, int[] gaps, int index, BhConfig.Spot fallback) {
        String base = "config.icys-better-horses." + key;
        return eb.startIntSlider(Component.translatable(base), gaps[index], 0, BhConfig.MAX_HUD_GAP)
                .setDefaultValue(fallback.gap())
                .setTooltip(Component.translatable(base + ".tooltip"))
                .setSaveConsumer(value -> gaps[index] = value)
                .build();
    }

    private static int bh_whistleStep(int range) {
        if (range == BhTuning.WHISTLE_ANYWHERE) return WHISTLE_STEPS.length;
        int best = 0;
        for (int i = 1; i < WHISTLE_STEPS.length; i++) {
            if (Math.abs(WHISTLE_STEPS[i] - range) < Math.abs(WHISTLE_STEPS[best] - range)) best = i;
        }
        return best;
    }

    private static AbstractConfigListEntry<Integer> bh_whistle(ConfigEntryBuilder eb, int[] range) {
        String base = "config.icys-better-horses.whistle_range";
        int raw = range[0];
        int first = bh_whistleStep(raw);
        return eb.startIntSlider(Component.translatable(base), first, 0, WHISTLE_STEPS.length)
                .setDefaultValue(bh_whistleStep(BhTuning.defaults().whistleRange()))
                .setTextGetter(step -> {
                    if (step >= WHISTLE_STEPS.length) return Component.translatable(base + ".anywhere");
                    int blocks = step == first && raw != BhTuning.WHISTLE_ANYWHERE ? raw : WHISTLE_STEPS[step];
                    return Component.translatable(base + ".blocks", blocks);
                })
                .setTooltip(Component.translatable(base + ".tooltip"))
                .setSaveConsumer(step -> {
                    if (step != first) {
                        range[0] = step >= WHISTLE_STEPS.length ? BhTuning.WHISTLE_ANYWHERE : WHISTLE_STEPS[step];
                    }
                })
                .build();
    }

    private static AbstractConfigListEntry<Integer> bh_number(
            ConfigEntryBuilder eb, String key, int[] values, int index, int min, int max, int fallback) {
        String base = "config.icys-better-horses." + key;
        return eb.startIntField(Component.translatable(base), values[index])
                .setMin(min)
                .setMax(max)
                .setDefaultValue(fallback)
                .setTooltip(Component.translatable(base + ".tooltip"))
                .setSaveConsumer(value -> values[index] = value)
                .build();
    }
}
