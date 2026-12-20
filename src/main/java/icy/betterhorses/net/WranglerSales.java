package icy.betterhorses.net;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class WranglerSales extends SavedData {

    private static final Codec<WranglerSales> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("generations", Map.of())
                    .forGetter(data -> data.generations),
            UUIDUtil.STRING_CODEC.listOf().optionalFieldOf("bought", List.of())
                    .forGetter(data -> List.copyOf(data.bought)),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, GlobalPos.CODEC).optionalFieldOf("sites", Map.of())
                    .forGetter(data -> data.sites),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC.listOf()).optionalFieldOf("stock", Map.of())
                    .forGetter(data -> {
                        Map<UUID, List<UUID>> out = new HashMap<>();
                        data.stock.forEach((seller, horses) -> out.put(seller, List.copyOf(horses)));
                        return out;
                    })
    ).apply(instance, WranglerSales::new));
    private static final SavedData.Factory<WranglerSales> TYPE = new SavedData.Factory<>(WranglerSales::empty,
            (tag, registries) -> CODEC.parse(NbtOps.INSTANCE, tag).result().orElseGet(WranglerSales::empty),
            DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<UUID, Integer> generations;
    private final Set<UUID> bought;
    private final Map<UUID, GlobalPos> sites;
    private final Map<UUID, Set<UUID>> stock = new HashMap<>();

    private WranglerSales(Map<UUID, Integer> generations, List<UUID> bought, Map<UUID, GlobalPos> sites,
                          Map<UUID, List<UUID>> stock) {
        this.generations = new HashMap<>(generations);
        this.bought = new HashSet<>(bought);
        this.sites = new HashMap<>(sites);
        stock.forEach((seller, horses) -> this.stock.put(seller, new HashSet<>(horses)));
    }

    static WranglerSales get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE, IcysBetterHorses.MOD_ID + "_wrangler_sales");
    }

    private static WranglerSales empty() {
        return new WranglerSales(Map.of(), List.of(), Map.of(), Map.of());
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CODEC.encodeStart(NbtOps.INSTANCE, this).ifSuccess(data -> tag.merge((CompoundTag) data));
        return tag;
    }

    int generation(UUID seller) {
        return generations.getOrDefault(seller, 0);
    }

    void release(UUID seller) {
        generations.merge(seller, 1, Integer::sum);
        sites.remove(seller);
        stock.remove(seller);
        setDirty();
    }

    boolean hasSite(UUID seller) {
        return sites.containsKey(seller);
    }

    void assign(UUID seller, GlobalPos site) {
        if (!site.equals(sites.put(seller, site))) {
            setDirty();
        }
    }

    List<UUID> at(GlobalPos site) {
        return sites.entrySet().stream().filter(entry -> site.equals(entry.getValue())).map(Map.Entry::getKey).toList();
    }

    boolean bought(UUID horse) {
        return bought.contains(horse);
    }

    void reserve(UUID horse) {
        if (bought.add(horse)) {
            setDirty();
        }
    }

    void clear(UUID horse) {
        if (bought.remove(horse)) {
            setDirty();
        }
    }

    Set<UUID> stock(UUID seller) {
        return Set.copyOf(stock.getOrDefault(seller, Set.of()));
    }

    void addStock(UUID seller, UUID horse) {
        if (stock.computeIfAbsent(seller, key -> new HashSet<>()).add(horse)) {
            setDirty();
        }
    }

    void dropStock(UUID seller, UUID horse) {
        Set<UUID> horses = stock.get(seller);
        if (horses != null && horses.remove(horse)) {
            if (horses.isEmpty()) {
                stock.remove(seller);
            }
            setDirty();
        }
    }
}
