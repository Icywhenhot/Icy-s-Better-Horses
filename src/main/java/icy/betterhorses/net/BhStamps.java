package icy.betterhorses.net;

import icy.betterhorses.net.network.StampSyncPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class BhStamps {
    public static final String SPOTTED = "spotted";
    public static final String TAMED = "tamed";
    public static final String BONDED = "bonded";
    public static final String BRED = "bred";

    private static final double SPOT_RANGE = 24.0D;
    private static final int SPOT_EVERY = 20;
    private static final String[] UNDEAD = {"zombie", "skeleton", "stray", "sculk", "husk", "drowned"};
    private static final String TAG = "bh_stamps";

    private static List<String> known = List.of();

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % SPOT_EVERY != 0) return;
            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                if (!player.isSpectator()) spot(player);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> sync(event.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> sync(event.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> sync(event.getEntity()));
    }

    public static void receive(StampSyncPayload payload) {
        known = List.copyOf(payload.stamps());
    }

    public static @Nullable String entry(HorseBreed breed) {
        String id = breed.id();
        if (breed.isMule() || breed == HorseBreed.MULE_SPECIES) return "medium_mule";
        for (String undead : UNDEAD) {
            if (id.equals(undead + "_species") || id.endsWith("_" + undead + "_horse")) return undead;
        }
        return breed.isRealBreed() ? id : null;
    }

    public static List<String> list(@Nullable Player player) {
        if (player == null) return List.of();
        if (player.level().isClientSide()) return known;
        ListTag tags = persisted(player).getList(TAG, Tag.TAG_STRING);
        List<String> out = new ArrayList<>(tags.size());
        for (int i = 0; i < tags.size(); i++) out.add(tags.getString(i));
        return out;
    }

    public static boolean has(@Nullable Player player, String entry, String kind) {
        return player != null && list(player).contains(entry + "/" + kind);
    }

    public static void award(@Nullable ServerPlayer player, HorseBreed breed, String kind) {
        if (player == null) return;
        String entry = entry(breed);
        if (entry == null || has(player, entry, kind)) return;
        CompoundTag data = persisted(player);
        ListTag tags = data.getList(TAG, Tag.TAG_STRING);
        tags.add(StringTag.valueOf(entry + "/" + kind));
        data.put(TAG, tags);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
        sync(player);
    }

    private static CompoundTag persisted(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            BhNetworking.sendToPlayer(serverPlayer, new StampSyncPayload(list(serverPlayer)));
        }
    }

    private static void spot(ServerPlayer player) {
        List<AbstractHorse> near = player.level().getEntitiesOfClass(AbstractHorse.class,
                player.getBoundingBox().inflate(SPOT_RANGE), h -> h.isAlive() && !h.isInvisible());
        for (AbstractHorse horse : near) {
            IHorseData data = IHorseData.of(horse);
            String entry = entry(data.bh_getBreed());
            if (entry == null || has(player, entry, SPOTTED) || !player.hasLineOfSight(horse)) continue;
            award(player, data.bh_getBreed(), SPOTTED);
        }
    }

    private BhStamps() {}
}
