package icy.betterhorses.net;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import icy.betterhorses.net.registry.ArchetypeType;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.tuning.Ranges;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.Reader;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class BhBreedLoader {

    private static final String DIR = "better_horses/breed";

    private BhBreedLoader() {}

    public static void register() {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "breeds");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        load(manager);
                    }
                });
    }

    private static void load(ResourceManager manager) {
        Map<Identifier, BhBreedData> loaded = new HashMap<>();
        Map<Identifier, Resource> found = manager.listResources(DIR, id -> id.getPath().endsWith(".json"));

        for (Map.Entry<Identifier, Resource> entry : found.entrySet()) {
            Identifier file = entry.getKey();
            String name = file.getPath();
            name = name.substring(name.lastIndexOf('/') + 1, name.length() - ".json".length());
            Identifier breedId = Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, name);
            if (!BhRegistries.breedTypeRegistry().containsKey(breedId)) {
                IcysBetterHorses.LOGGER.warn("[breeds] {} does not name a registered breed, skipping", file);
                continue;
            }

            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (!(parsed instanceof JsonObject root)) {
                    IcysBetterHorses.LOGGER.warn("[breeds] {} is not a json object, skipping", file);
                    continue;
                }
                loaded.put(breedId, read(breedId, root));
            } catch (Exception exception) {
                IcysBetterHorses.LOGGER.warn("[breeds] could not read {}", file, exception);
            }
        }

        BhBreedData.replaceAll(loaded);
        IcysBetterHorses.LOGGER.info("[breeds] loaded {} breed definitions", loaded.size());
    }

    private static BhBreedData read(Identifier breedId, JsonObject root) {
        BhBreedData fallback = BhBreedData.builtIn(breedId);
        ArchetypeType arch = fallback.archetype();
        if (root.has("class")) {
            String wanted = root.get("class").getAsString();
            ArchetypeType resolved = resolveArchetype(wanted);
            if (resolved != null) {
                arch = resolved;
            } else {
                IcysBetterHorses.LOGGER.warn("[breeds] {} has unknown class '{}', keeping {}",
                        breedId, wanted, arch);
            }
        }
        int rows = root.has("chest_rows") ? clampRows(root, "chest_rows", 0)
                : fallback.classRows() ? BhBreedData.CLASS_ROWS : fallback.chestRows();
        int mid = root.has("mid_chest_rows") ? clampRows(root, "mid_chest_rows", 0)
                : fallback.classMidRows() ? BhBreedData.CLASS_ROWS : fallback.midChestRows();
        int bonded = root.has("bonded_chest_rows") ? clampRows(root, "bonded_chest_rows", 0)
                : fallback.classBondedRows() ? BhBreedData.CLASS_ROWS : fallback.bondedChestRows();
        if (rows >= 0 && bonded >= 0) {
            bonded = Math.max(bonded, rows);
        }
        int weight = root.has("spawn_weight")
                ? Math.max(0, root.get("spawn_weight").getAsInt())
                : fallback.spawnWeight();
        Ranges ranges = Ranges.read(root, msg -> IcysBetterHorses.LOGGER.warn("[breeds] {}: {}", breedId, msg));
        return new BhBreedData(arch, rows, mid, bonded, weight, ranges);
    }

    private static @Nullable ArchetypeType resolveArchetype(String wanted) {
        Identifier location = wanted.indexOf(':') >= 0
                ? Identifier.tryParse(wanted)
                : Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, wanted.toLowerCase(Locale.ROOT));
        return location == null ? null : BhRegistries.archetypeTypeRegistry().getValue(location);
    }

    private static int clampRows(JsonObject root, String key, int fallback) {
        if (!root.has(key)) {
            return fallback;
        }
        return Math.clamp(root.get(key).getAsInt(), 0, 6);
    }
}
