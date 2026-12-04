package icy.betterhorses.net;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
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

    public static final AttachmentType<List<String>> STAMPS = AttachmentType.<List<String>>builder(() -> List.of())
            .serialize(Codec.STRING.listOf().fieldOf("stamps"))
            .copyOnDeath()
            .sync((holder, to) -> holder == to, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()))
            .build();

    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stamps"), () -> STAMPS);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            var server = event.getServer();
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
        return player.hasData(STAMPS) && player.getData(STAMPS).contains(entry + "/" + kind);
    }

    public static void award(@Nullable ServerPlayer player, HorseBreed breed, String kind) {
        if (player == null) return;
        String entry = entry(breed);
        if (entry == null || has(player, entry, kind)) return;
        List<String> next = new ArrayList<>(player.getData(STAMPS));
        next.add(entry + "/" + kind);
        player.setData(STAMPS, List.copyOf(next));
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
