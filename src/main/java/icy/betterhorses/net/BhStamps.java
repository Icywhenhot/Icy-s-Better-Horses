package icy.betterhorses.net;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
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

    public static final AttachmentType<List<String>> STAMPS = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "stamps"),
            b -> b.persistent(Codec.STRING.listOf())
                    .copyOnDeath()
                    .syncWith(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), AttachmentSyncPredicate.targetOnly()));

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % SPOT_EVERY != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isSpectator()) spot(player);
            }
        });
    }

    public static @Nullable String entry(HorseBreed breed) {
        String id = breed.id();
        if (breed.isMule() || breed == HorseBreed.MULE_SPECIES) return "medium_mule";
        for (String undead : UNDEAD) {
            if (id.equals(undead + "_species") || id.endsWith("_" + undead + "_horse")) return undead;
        }
        return breed.isRealBreed() ? id : null;
    }

    public static boolean has(@Nullable Player player, String entry, String kind) {
        if (player == null) return false;
        List<String> stamps = player.getAttached(STAMPS);
        return stamps != null && stamps.contains(entry + "/" + kind);
    }

    public static void award(@Nullable ServerPlayer player, HorseBreed breed, String kind) {
        if (player == null) return;
        String entry = entry(breed);
        if (entry == null || has(player, entry, kind)) return;
        List<String> next = new ArrayList<>(player.getAttachedOrElse(STAMPS, List.of()));
        next.add(entry + "/" + kind);
        player.setAttached(STAMPS, List.copyOf(next));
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
