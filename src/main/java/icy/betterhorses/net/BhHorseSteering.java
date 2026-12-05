package icy.betterhorses.net;

import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.inventory.GearSlot;
import icy.betterhorses.net.registry.BhContent;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class BhHorseSteering {

    private static final double FRONT_PASSENGER_Z_OFFSET = 0.35D;
    private static final double REAR_PASSENGER_Z_OFFSET = -0.35D;
    private static final double[] BROAD_BACK_Z = {0.6D, -0.15D, -0.9D};
    private static final double[] THREE_SEAT_Z = {0.5D, -0.05D, -0.6D};
    private static final float FREE_CAMERA_ANGLE_THRESHOLD = 90.0F;

    private static final TagKey<EntityType<?>> BLOCKED_RIDERS = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "blocked_riders"));

    public static final boolean IMMERSIVE_RIDING = FabricLoader.getInstance().isModLoaded("immersive_horse_riding");

    private BhHorseSteering() {}

    public static int bh_seatCount(IHorseData data) {
        if (Objects.equals(data.bh_getBreedKey(), BhContent.BELGIAN.key())
                && BhHorseTraits.bondTier(data.bh_getBond()) >= 1
                && !data.bh_hasGear(GearSlot.CHEST)) {
            return 3;
        }
        if (broadBack(data)) {
            return data.bh_hasGear(GearSlot.CHEST) ? 2 : 3;
        }
        return 2;
    }

    public static boolean broadBack(IHorseData data) {
        return BhAbility.GIGANTEUS_BROAD_BACK.tier(data, BhContent.GIGANTEUS.key()) >= 1;
    }

    public static int benchSeatIndex(AbstractHorse horse, Entity passenger) {
        if (!(passenger instanceof Player)) {
            return 1;
        }
        int seat = 0;
        for (Entity other : horse.getPassengers()) {
            if (other == passenger) {
                break;
            }
            if (other instanceof Player) {
                seat++;
            }
        }
        return Math.min(seat, bh_seatCount(IHorseData.of(horse)) - 1);
    }

    public static @Nullable Vec3 multiRiderOffset(AbstractHorse horse, Entity passenger) {
        if (!BhConfig.multiRidingEnabled() || horse.getPassengers().size() <= 1) {
            return null;
        }

        int passengerIndex = horse.getPassengers().indexOf(passenger);
        if (passengerIndex < 0) {
            return null;
        }

        double zOffset = passengerIndex == 0 ? FRONT_PASSENGER_Z_OFFSET : REAR_PASSENGER_Z_OFFSET;
        if (horse.getPassengers().size() >= 3) {
            double[] seats = broadBack(IHorseData.of(horse)) ? BROAD_BACK_Z : THREE_SEAT_Z;
            zOffset = seats[Math.min(passengerIndex, seats.length - 1)];
        }
        return new Vec3(0.0D, 0.0D, zOffset).yRot(-horse.getYRot() * ((float) Math.PI / 180.0F));
    }

    public static @Nullable Vec2 riddenRotation(AbstractHorse horse, IHorseData data, Player player) {
        if (IMMERSIVE_RIDING) {
            return null;
        }
        if (data.bh_isFreeLook()) {
            return new Vec2(horse.getXRot(), horse.getYRot());
        }

        if (player.xxa != 0.0F || player.zza != 0.0F) {
            return null;
        }

        float playerYRot = Mth.wrapDegrees(player.getYRot());
        float rotationDifference = Mth.wrapDegrees(playerYRot - horse.getYRot());

        if (Math.abs(rotationDifference) > FREE_CAMERA_ANGLE_THRESHOLD) {
            float horseYRot = Mth.wrapDegrees(
                    playerYRot - Math.signum(rotationDifference) * FREE_CAMERA_ANGLE_THRESHOLD);
            return new Vec2(player.getXRot() * 0.5F, horseYRot);
        }

        return new Vec2(player.getXRot() * 0.5F, horse.getYRot());
    }

    public static boolean canAddPassenger(AbstractHorse horse, IHorseData data, Entity passenger) {
        if (passenger instanceof Player && (BhWagonHitch.hitched(horse) || BhFarmCharm.hitched(horse))) {
            return false;
        }
        List<Entity> passengers = horse.getPassengers();
        boolean multiRidingEnabled = BhConfig.multiRidingEnabled() || data.bh_hasCartGear();
        boolean horseExclusivityEnabled = BhConfig.horseExclusivityEnabled();
        if (passengers.size() >= (multiRidingEnabled ? bh_seatCount(data) : 1)) {
            return false;
        }
        boolean npc = !(passenger instanceof Player) && !data.bh_hasCartGear()
                && passenger instanceof LivingEntity && !passenger.getType().is(BLOCKED_RIDERS);
        if ((passenger instanceof Player || npc) && !passengers.isEmpty()
                && data.bh_hasGear(GearSlot.CHEST)
                && !BhBreedData.of(data.bh_getBreedKey()).archetype().allowsChestAndRiders()
                && !broadBack(data)) {
            return false;
        }

        if (npc) {
            if (passengers.isEmpty()) {
                return horse.level().getGameTime() >= data.bh_getNpcLockUntil();
            }
            return multiRidingEnabled && passengers.get(0) instanceof Player;
        }
        if (!(passenger instanceof Player)) {
            return data.bh_hasCartGear()
                    && !passengers.isEmpty()
                    && passengers.get(0) instanceof Player
                    && HorseCartEntity.isCarriableCargo(passenger);
        }

        UUID owner = data.bh_getOwner();
        if (owner == null || !horseExclusivityEnabled) {
            if (passengers.isEmpty()) {
                return true;
            }
            return multiRidingEnabled;
        }

        Player player = (Player) passenger;
        boolean mayDrive = data.bh_maySaddleUp(player.getUUID());
        if (passengers.isEmpty()) {
            return mayDrive;
        }
        if (!multiRidingEnabled) {
            return false;
        }
        if (mayDrive) {
            return true;
        }
        return data.bh_maySaddleUp(passengers.get(0).getUUID());
    }
}
