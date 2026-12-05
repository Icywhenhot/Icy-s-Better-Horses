package icy.betterhorses.net.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import icy.betterhorses.net.BhAbility;
import icy.betterhorses.net.IcysBetterHorsesClient;
import icy.betterhorses.net.tuning.BondRules;
import icy.betterhorses.net.tuning.Tuning;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.Util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

public final class BhHandbookNotes {
    private static final String CHAPTER = "handbook.icys-better-horses.basics.chapter.";
    private static final String FIELD = "handbook.icys-better-horses.field.";
    private static final String CONFIG = "config.icys-better-horses.ability.";
    private static final Map<String, List<Note>> NOTES = load();
    private static final String[] SIZES = {"small", "medium", "large"};

    private BhHandbookNotes() {}

    public static void fill(Map<String, String> state) {
        String tab = state.getOrDefault("tab", "");
        String breed = state.getOrDefault("breed", "");
        String type = state.getOrDefault("class", "");
        boolean classPage = breed.isEmpty() && !type.isEmpty() && (tab.equals("horses") || tab.equals("undead"));
        boolean breedPage = !breed.isEmpty() && NOTES.containsKey(breed)
                && (tab.equals("horses") || tab.equals("undead") || tab.equals("donkeys"));
        state.put("sub_tabs", classPage || breedPage ? "yes" : "");
        boolean open = "abilities".equals(state.get("page")) && (classPage || breedPage);
        state.put("field_on", open ? "yes" : "");
        if (tab.equals("undead") && !breed.isEmpty()) {
            size(state, breed);
        }
        if (tab.equals("basics")) {
            controls(state);
            return;
        }
        if (!open) return;
        String owner = classPage ? "class." + type : breed;
        List<Note> notes = NOTES.getOrDefault(owner, List.of());
        state.put("field_heading_key", FIELD + (classPage ? "class_heading" : "heading"));
        state.put("field_kind", classPage ? "class" : "breed");
        if (!Objects.equals(state.put("field_breed", owner), owner)) {
            state.put("field_slot", notes.isEmpty() ? "0" : Integer.toString(notes.get(0).tier));
        }
        String pick = state.remove("field_pick");
        String slot = pick == null || pick.isEmpty() ? state.getOrDefault("field_slot", "0") : pick;
        if (!slot.equals("1") && !slot.equals("2")) slot = "0";
        state.put("field_slot", slot);
        state.put("field_hover", "");
        if (breedPage) {
            String family = switch (tab) {
                case "undead" -> "undead";
                case "donkeys" -> breed.equals("medium_mule") ? "mule" : "donkeys";
                default -> type;
            };
            state.put("field_family", family);
            String heading = ("undead".equals(family) ? "handbook.icys-better-horses.undead." : "breed.icys-better-horses.") + breed;
            state.put("field_heading", heading);
            state.put("field_compact", Minecraft.getInstance().font.width(I18n.get(heading)) > 80 ? "yes" : "");
        }

        BondRules rules = Tuning.bond();
        for (int i = 0; i < 3; i++) {
            int tier = i;
            List<Note> tierNotes = notes.stream().filter(note -> note.tier == tier).toList();
            String title = switch (tierNotes.size()) {
                case 0 -> FIELD + "no_unlock";
                case 1 -> tierNotes.get(0).title();
                default -> FIELD + "group." + owner + "." + tier;
            };
            String bond = Integer.toString(switch (tier) {
                case 1 -> rules.tierTwo();
                case 2 -> rules.tierThree();
                default -> 0;
            });
            state.put("field_name" + i, title);
            state.put("field_title_compact" + i, Minecraft.getInstance().font.width(I18n.get(title)) > 88 ? "yes" : "");
            state.put("field_bond" + i, bond);
            state.put("field_digits" + i, switch (bond) {
                case "0", "40", "100" -> "";
                default -> bond.length() > 3 ? "small" : "normal";
            });
            state.put("field_body" + i, body(tierNotes));
        }
    }

    private static void size(Map<String, String> state, String breed) {
        if (!breed.equals(state.put("size_breed", breed))) {
            state.put("size", "0");
        }
        int step;
        try {
            step = Integer.parseInt(state.getOrDefault("size", "0"));
        } catch (NumberFormatException e) {
            step = 0;
        }
        int pick = Math.floorMod(step + 1, SIZES.length);
        state.put("size", Integer.toString(pick - 1));
        state.put("undead_size", SIZES[pick]);
    }

    private static void controls(Map<String, String> state) {
        var mc = Minecraft.getInstance();
        var options = mc.options;
        String page = state.getOrDefault("chapter_page", "");
        if (!page.equals("charge")) state.remove("basics_charge_since");
        if (page.equals("wheel") || "compat".equals(state.get("basic"))) {
            var window = mc.getWindow();
            int pad = 2 * (int) Math.ceil(8 * window.getGuiScale());
            int fit = Math.min((window.getWidth() - pad) / 364, (window.getHeight() - pad) / 195);
            state.put("basics_art", fit >= 3 ? "full" : fit == 2 ? "small" : "tiny");
        }
        switch (page) {
            case "wheel" -> state.put("basics_hint", I18n.get(CHAPTER + "wheel.lead", key(IcysBetterHorsesClient.RADIAL_KEY)));
            case "keys" -> state.put("basics_controls", I18n.get(CHAPTER + "keys.left", key(IcysBetterHorsesClient.CALL_KEY), key(IcysBetterHorsesClient.MANAGE_KEY)));
            case "gaits" -> state.put("basics_controls", I18n.get(CHAPTER + "gaits.left", key(IcysBetterHorsesClient.GEAR_KEY),
                    key(IcysBetterHorsesClient.GEAR_DOWN_KEY), key(options.keyUp), key(IcysBetterHorsesClient.FREE_LOOK_KEY)));
            case "saddle" -> state.put("basics_controls", I18n.get(CHAPTER + "saddle.left", key(IcysBetterHorsesClient.REAR_KEY), key(options.keyInventory)));
            case "hauling" -> state.put("basics_controls", I18n.get(CHAPTER + "hauling.left", key(IcysBetterHorsesClient.CART_MENU_KEY)));
            case "charge" -> {
                state.put("basics_controls", I18n.get(CHAPTER + "charge.right", key(IcysBetterHorsesClient.CHARGE_KEY)));
                long now = Util.getMillis();
                long start = Long.parseLong(state.computeIfAbsent("basics_charge_since", ignored -> Long.toString(now)));
                int ms = (int) ((now - start) % 2300L);
                int charge = Mth.clamp((ms - 250) * 100 / 1400, 0, 100);
                state.put("basics_charge", BhAbilityBadges.chargeIcon(charge).getPath());
            }
            case "defense" -> state.put("basics_controls", I18n.get(CHAPTER + "defense.left", key(IcysBetterHorsesClient.CALL_KEY)));
        }
    }

    private static String key(KeyMapping mapping) {
        return mapping.getTranslatedKeyMessage().getString();
    }

    private static String body(List<Note> notes) {
        if (notes.isEmpty()) return I18n.get(FIELD + "no_unlock.body");
        if (notes.size() == 1) {
            Note note = notes.get(0);
            String body = note.body();
            return note.disabled() ? I18n.get(FIELD + "disabled_note", body) : body;
        }
        StringJoiner text = new StringJoiner(notes.size() == 2 ? "\n\n" : "\n");
        for (Note note : notes) {
            String name = I18n.get(note.title());
            if (note.disabled()) name = I18n.get(FIELD + "disabled", name);
            text.add("\u00a7l" + name + "\u00a7r\n" + note.body());
        }
        return text.toString();
    }

    private static Map<String, List<Note>> load() {
        String path = "/assets/icys-better-horses/icys_lib/books/stable_handbook/field_notes.json";
        try (var reader = new InputStreamReader(Objects.requireNonNull(BhHandbookNotes.class.getResourceAsStream(path)),
                StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, new TypeToken<Map<String, List<Note>>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private record Note(String id, int tier, BhAbility ability) {
        String title() {
            String key = FIELD + "note." + id + ".title";
            return ability == null || Language.getInstance().has(key) ? key : CONFIG + ability.key();
        }

        String body() {
            return Language.getInstance().getOrDefault(FIELD + "note." + id + ".body");
        }

        boolean disabled() {
            return ability != null && !ability.on();
        }
    }
}
