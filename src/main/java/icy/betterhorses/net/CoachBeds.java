package icy.betterhorses.net;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.mixin.EntitySectionsAccessor;
import icy.betterhorses.net.mixin.ServerLevelEntitiesAccessor;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CoachBeds extends SavedData {

    private static final String FILE_NAME = "icys-better-horses_coach_beds";
    private static final long LOAD_MILLIS = 3000L;

    private record Spot(ResourceKey<Level> dimension, BlockPos pos, UUID coach) {
        static final Codec<Spot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Spot::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Spot::pos),
                UUIDUtil.STRING_CODEC.fieldOf("coach").forGetter(Spot::coach)
        ).apply(instance, Spot::new));

        static Spot of(HorseCartEntity coach) {
            return new Spot(coach.level().dimension(), coach.blockPosition(), coach.getUUID());
        }
    }

    private static final Codec<CoachBeds> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC)
                    .optionalFieldOf("sleepers", Map.of()).forGetter(beds -> beds.sleepers),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Spot.CODEC)
                    .optionalFieldOf("beds", Map.of()).forGetter(beds -> beds.spots)
    ).apply(instance, CoachBeds::new));

    private static final Factory<CoachBeds> FACTORY = new Factory<>(
            () -> new CoachBeds(Map.of(), Map.of()), CoachBeds::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<UUID, UUID> sleepers;
    private final Map<UUID, Spot> spots;

    private CoachBeds(Map<UUID, UUID> sleepers, Map<UUID, Spot> spots) {
        this.sleepers = new HashMap<>(sleepers);
        this.spots = new HashMap<>(spots);
    }

    public static CoachBeds get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE_NAME);
    }

    private static CoachBeds load(CompoundTag tag, HolderLookup.Provider registries) {
        return CODEC.parse(NbtOps.INSTANCE, tag)
                .resultOrPartial(message -> IcysBetterHorses.LOGGER.error("Could not load coach beds: {}", message))
                .orElseGet(() -> new CoachBeds(Map.of(), Map.of()));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CODEC.encodeStart(NbtOps.INSTANCE, this)
                .resultOrPartial(message -> IcysBetterHorses.LOGGER.error("Could not save coach beds: {}", message))
                .ifPresent(out -> tag.merge((CompoundTag) out));
        return tag;
    }

    public boolean holds(UUID bed, HorseCartEntity coach) {
        Spot spot = this.spots.get(bed);
        return spot != null && spot.coach().equals(coach.getUUID());
    }

    public boolean claim(UUID player, UUID bed, HorseCartEntity coach) {
        this.spots.put(bed, Spot.of(coach));
        boolean fresh = !bed.equals(this.sleepers.put(player, bed));
        this.spots.keySet().retainAll(this.sleepers.values());
        this.setDirty();
        return fresh;
    }

    public boolean forget(UUID player) {
        if (this.sleepers.remove(player) == null) {
            return false;
        }
        this.spots.keySet().retainAll(this.sleepers.values());
        this.setDirty();
        return true;
    }

    public void loseCoach(UUID coach) {
        if (this.spots.values().removeIf(spot -> spot.coach().equals(coach))) {
            this.setDirty();
        }
    }

    public void lose(UUID bed, HorseCartEntity coach) {
        if (this.holds(bed, coach)) {
            this.spots.remove(bed);
            this.setDirty();
        }
    }

    public void moved(UUID bed, HorseCartEntity coach) {
        Spot old = this.spots.get(bed);
        if (old == null) {
            return;
        }
        if (!old.coach().equals(coach.getUUID())) {
            ServerLevel level = coach.getServer().getLevel(old.dimension());
            if (level != null && level.getEntity(old.coach()) != null) {
                return;
            }
        }
        Spot now = Spot.of(coach);
        if (!now.equals(old)) {
            this.spots.put(bed, now);
            this.setDirty();
        }
    }

    public static @Nullable DimensionTransition respawn(ServerPlayer player, DimensionTransition.PostDimensionTransition after) {
        CoachBeds beds = get(player.server);
        UUID bed = beds.sleepers.get(player.getUUID());
        if (bed == null) {
            return null;
        }
        Spot spot = beds.spots.get(bed);
        if (spot == null) {
            beds.forget(player.getUUID());
            player.sendSystemMessage(Component.translatable("message.icys-better-horses.coach_bed_gone"));
            return null;
        }
        ServerLevel level = player.server.getLevel(spot.dimension());
        if (level != null && level.dimensionType().bedWorks()) {
            loadAround(level, new ChunkPos(spot.pos()));
            if (level.getEntity(spot.coach()) instanceof HorseCartEntity coach) {
                Vec3 feet = coach.wakeUpIn(player, bed);
                if (feet != null) {
                    return new DimensionTransition(level, feet, Vec3.ZERO, coach.getYRot(), 0.0F, after);
                }
            }
        }
        player.sendSystemMessage(Component.translatable("message.icys-better-horses.coach_bed_blocked"));
        return null;
    }

    private static void loadAround(ServerLevel level, ChunkPos center) {
        if (entitiesLoaded(level, center)) {
            return;
        }
        long deadline = Util.getMillis() + LOAD_MILLIS;
        level.getChunkSource().addRegionTicket(ModTicketTypes.HORSE_TASK, center, 2, center);
        ChunkPos.rangeClosed(center, 1).forEach(pos -> level.getChunk(pos.x, pos.z));
        var entities = ((ServerLevelEntitiesAccessor) level).bh_entityManager();
        while (!entitiesLoaded(level, center) && Util.getMillis() < deadline) {
            level.getChunkSource().pollTask();
            ((EntitySectionsAccessor) entities).bh_storage().flush(false);
            entities.tick();
        }
    }

    private static boolean entitiesLoaded(ServerLevel level, ChunkPos center) {
        return ChunkPos.rangeClosed(center, 1).allMatch(pos -> level.areEntitiesLoaded(pos.toLong()));
    }
}
