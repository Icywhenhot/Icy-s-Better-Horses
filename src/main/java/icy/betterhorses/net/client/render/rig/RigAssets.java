package icy.betterhorses.net.client.render.rig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.anim.Clip;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.server.packs.PackType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RigAssets {

    private static final String MODELS = "geckolib/models";
    private static final String ANIMATIONS = "geckolib/animations";
    private static final String MODEL_SUFFIX = ".geo.json";
    private static final String ANIMATION_SUFFIX = ".animation.json";

    private static Map<Identifier, RigModel> models = Map.of();
    private static Map<Identifier, Map<String, Clip>> clips = Map.of();

    private RigAssets() {
    }

    public static @Nullable RigModel model(Identifier id) {
        return models.get(id);
    }

    public static Map<String, Clip> clips(Identifier id) {
        return clips.getOrDefault(id, Map.of());
    }

    public static void register() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "rigs");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        load(manager);
                    }
                });
    }

    static void load(ResourceManager manager) {
        Map<Identifier, RigModel> nextModels = new HashMap<>();
        Map<Identifier, Map<String, Clip>> nextClips = new HashMap<>();

        for (Map.Entry<Identifier, Resource> entry : manager.listResources(MODELS, path -> path.getPath().endsWith(MODEL_SUFFIX)).entrySet()) {
            Identifier id = shorten(entry.getKey(), MODELS, MODEL_SUFFIX);
            if (id == null) {
                continue;
            }
            try (Reader reader = entry.getValue().openAsReader()) {
                nextModels.put(id, RigModel.read(JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception e) {
                IcysBetterHorses.LOGGER.error("Could not load rig model {}", entry.getKey(), e);
            }
        }

        for (Map.Entry<Identifier, Resource> entry : manager.listResources(ANIMATIONS, path -> path.getPath().endsWith(ANIMATION_SUFFIX)).entrySet()) {
            Identifier id = shorten(entry.getKey(), ANIMATIONS, ANIMATION_SUFFIX);
            if (id == null) {
                continue;
            }
            try (Reader reader = entry.getValue().openAsReader()) {
                nextClips.put(id, readClips(JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception e) {
                IcysBetterHorses.LOGGER.error("Could not load rig animations {}", entry.getKey(), e);
            }
        }

        models = Map.copyOf(nextModels);
        clips = Map.copyOf(nextClips);
    }

    private static @Nullable Identifier shorten(Identifier file, String folder, String suffix) {
        if (!file.getNamespace().equals(IcysBetterHorses.MOD_ID)) {
            return null;
        }
        String path = file.getPath();
        return Identifier.fromNamespaceAndPath(file.getNamespace(),
                path.substring(folder.length() + 1, path.length() - suffix.length()));
    }

    static Map<String, Clip> readClips(JsonObject json) {
        Map<String, Clip> read = new LinkedHashMap<>();
        if (!json.has("animations")) {
            return read;
        }
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("animations").entrySet()) {
            read.put(entry.getKey(), readClip(entry.getKey(), entry.getValue().getAsJsonObject()));
        }
        return read;
    }

    private static Clip readClip(String name, JsonObject json) {
        List<Clip.Track> tracks = new ArrayList<>();
        double longest = 0;
        if (json.has("bones")) {
            for (Map.Entry<String, JsonElement> bone : json.getAsJsonObject("bones").entrySet()) {
                JsonObject channels = bone.getValue().getAsJsonObject();
                Clip.Key[][][] keys = {
                        readChannel(channels.get("scale"), Clip.SCALE),
                        readChannel(channels.get("rotation"), Clip.ROTATION),
                        readChannel(channels.get("position"), Clip.POSITION)};
                tracks.add(new Clip.Track(bone.getKey(), keys));
                for (String channel : new String[] {"position", "rotation", "scale"}) {
                    longest = Math.max(longest, lastStamp(channels.get(channel)));
                }
            }
        }
        double length = json.has("animation_length")
                ? json.get("animation_length").getAsFloat()
                : longest == 0 ? Double.MAX_VALUE : longest;
        return new Clip(name, length, tracks.toArray(new Clip.Track[0]));
    }

    private static double lastStamp(@Nullable JsonElement channel) {
        if (channel == null || !channel.isJsonObject() || channel.getAsJsonObject().has("vector")) {
            return 0;
        }
        double last = 0;
        for (String stamp : channel.getAsJsonObject().keySet()) {
            double time = Double.parseDouble(stamp);
            if (time >= last) {
                last = time;
            }
        }
        return last;
    }

    private static Clip.Key[][] readChannel(@Nullable JsonElement channel, int kind) {
        Clip.Key[][] none = {new Clip.Key[0], new Clip.Key[0], new Clip.Key[0]};
        if (channel == null) {
            return none;
        }
        List<double[]> stamps = new ArrayList<>();
        if (channel.isJsonPrimitive() || channel.isJsonArray()
                || (channel.isJsonObject() && channel.getAsJsonObject().has("vector"))) {
            stamps.add(withTime(0, values(channel, kind)));
        } else {
            for (Map.Entry<String, JsonElement> frame : channel.getAsJsonObject().entrySet()) {
                stamps.add(withTime(Double.parseDouble(frame.getKey()), values(frame.getValue(), kind)));
            }
        }
        if (stamps.isEmpty()) {
            return none;
        }

        Clip.Key[][] axes = new Clip.Key[3][stamps.size()];
        double[] previous = null;
        for (int i = 0; i < stamps.size(); i++) {
            double[] stamp = stamps.get(i);
            double length = stamp[0] - (previous == null ? 0 : previous[0]);
            for (int axis = 0; axis < 3; axis++) {
                double from = previous == null ? stamp[axis + 1] : previous[axis + 1];
                axes[axis][i] = new Clip.Key(stamp[0], length, from, stamp[axis + 1]);
            }
            previous = stamp;
        }
        return axes;
    }

    private static double[] withTime(double time, double[] values) {
        return new double[] {time, values[0], values[1], values[2]};
    }

    private static double[] values(JsonElement element, int kind) {
        JsonElement raw = element.isJsonObject() ? element.getAsJsonObject().get("vector") : element;
        double x;
        double y;
        double z;
        if (raw.isJsonArray()) {
            JsonArray array = raw.getAsJsonArray();
            x = number(array.get(0));
            y = array.size() == 3 ? number(array.get(1)) : x;
            z = array.size() == 3 ? number(array.get(2)) : x;
        } else {
            x = y = z = number(raw);
        }
        if (kind == Clip.ROTATION) {
            return new double[] {Math.toRadians(-x), Math.toRadians(-y), Math.toRadians(z)};
        }
        return new double[] {x, y, z};
    }

    private static double number(JsonElement element) {
        return element.getAsJsonPrimitive().isNumber() ? element.getAsDouble() : Double.parseDouble(element.getAsString().trim());
    }
}
