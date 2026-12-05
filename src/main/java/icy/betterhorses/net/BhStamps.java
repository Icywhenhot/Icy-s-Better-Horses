package icy.betterhorses.net;

import icy.betterhorses.net.network.StampSyncPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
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

    private static List<String> known = List.of();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % SPOT_EVERY != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isSpectator()) spot(player);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sync(handler.player));
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) ->
                ((BhStampHolder) newPlayer).bh_setStamps(((BhStampHolder) oldPlayer).bh_stamps()));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> sync(newPlayer));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> sync(player));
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
        return ((BhStampHolder) player).bh_stamps();
    }

    public static boolean has(@Nullable Player player, String entry, String kind) {
        return player != null && list(player).contains(entry + "/" + kind);
    }

    public static void award(@Nullable ServerPlayer player, HorseBreed breed, String kind) {
        if (player == null) return;
        String entry = entry(breed);
        if (entry == null || has(player, entry, kind)) return;
        List<String> next = new ArrayList<>(list(player));
        next.add(entry + "/" + kind);
        ((BhStampHolder) player).bh_setStamps(next);
        sync(player);
    }

    private static void sync(ServerPlayer player) {
        BhNetworking.sendToPlayer(player, new StampSyncPayload(list(player)));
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
