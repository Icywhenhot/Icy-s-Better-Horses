package icy.betterhorses.net;

import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class HorsePlacement {
    private HorsePlacement() {}

    private static final double CART_HALF_WIDTH = 1.2D;
    private static final double CART_HEIGHT = 1.5D;
    private static final double[] ARRIVE_DISTANCES = {10.0D, 8.0D, 12.0D};
    private static final float[] ARRIVE_ANGLES = {0.0F, 25.0F, -25.0F, 50.0F, -50.0F, 75.0F, -75.0F};

    public record Spot(Vec3 pos, float yaw) {}

    public static @Nullable Vec3 find(AbstractHorse horse, BlockPos target) {
        Spot spot = spot(horse, target, horse.getYRot());
        return spot == null ? null : spot.pos();
    }

    public static @Nullable Spot spot(AbstractHorse horse, BlockPos target, float facing) {
        ServerLevel level = (ServerLevel) horse.level();
        boolean cart = IHorseData.of(horse).bh_hasCartGear();
        for (int radius = 0; radius <= 4; radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != radius) continue;
                    for (int y : new int[]{0, 1, -1, 2, -2}) {
                        BlockPos pos = target.offset(x, y, z);
                        if (!level.hasChunkAt(pos) || !level.isInWorldBounds(pos)) continue;
                        Vec3 at = Vec3.atBottomCenterOf(pos);
                        AABB box = horse.getBoundingBox().move(at.subtract(horse.position()));
                        if (!clear(level, horse, box)) continue;
                        if (!cart) return new Spot(at, facing);
                        Float yaw = cartYaw(level, horse, at, facing);
                        if (yaw != null) return new Spot(at, yaw);
                    }
                }
            }
        }
        return null;
    }

    private static boolean clear(ServerLevel level, AbstractHorse horse, AABB box) {
        if (!level.getWorldBorder().isWithinBounds(box)
                || !level.noCollision(horse, box) || level.containsAnyLiquid(box)) return false;
        for (BlockPos inside : BlockPos.betweenClosed(
                BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX - 0.001D, box.maxY - 0.001D, box.maxZ - 0.001D))) {
            var state = level.getBlockState(inside);
            if (!level.hasChunkAt(inside) || !level.isInWorldBounds(inside)
                    || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)
                    || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE)
                    || state.is(Blocks.POWDER_SNOW)) {
                return false;
            }
        }
        for (BlockPos floor : BlockPos.betweenClosed(
                BlockPos.containing(box.minX + 0.05D, box.minY - 0.01D, box.minZ + 0.05D),
                BlockPos.containing(box.maxX - 0.05D, box.minY - 0.01D, box.maxZ - 0.05D))) {
            var state = level.getBlockState(floor);
            if (!state.isFaceSturdy(level, floor, Direction.UP)
                    || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CACTUS)
                    || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) {
                return false;
            }
        }
        return true;
    }

    private static @Nullable Float cartYaw(ServerLevel level, AbstractHorse horse, Vec3 at, float facing) {
        HorseCartEntity cart = IHorseData.of(horse).bh_getCartEntity();
        double reach = (cart != null ? cart.type().axleBehind() : 2.0D) + 1.0D;
        for (int turn = 0; turn < 4; turn++) {
            float yaw = facing + turn * 90.0F;
            if (cart != null && cart.type().isCoach()) {
                if (cart.canTowAt(at, yaw)) {
                    return yaw;
                }
                continue;
            }
            Vec3 back = Vec3.directionFromRotation(0.0F, yaw).scale(-1.0D);
            boolean fits = true;
            for (double d = 1.0D; d <= reach && fits; d += 1.0D) {
                Vec3 c = at.add(back.scale(d));
                AABB box = new AABB(c.x - CART_HALF_WIDTH, c.y, c.z - CART_HALF_WIDTH,
                        c.x + CART_HALF_WIDTH, c.y + CART_HEIGHT, c.z + CART_HALF_WIDTH);
                fits = level.getWorldBorder().isWithinBounds(box)
                        && level.noCollision(cart != null ? cart : horse, box.deflate(0.05D))
                        && !level.containsAnyLiquid(box);
            }
            if (fits) return yaw;
        }
        return null;
    }

    public static boolean teleport(AbstractHorse horse, BlockPos target) {
        Spot spot = cartAllowed(horse) ? spot(horse, target, horse.getYRot()) : null;
        if (spot == null) return false;
        moveTo(horse, spot);
        return true;
    }

    public static boolean cartAllowed(AbstractHorse horse) {
        IHorseData data = IHorseData.of(horse);
        return !data.bh_hasCartGear() || data.bh_getBreed().isMule();
    }

    private static void moveTo(AbstractHorse horse, Spot spot) {
        HorseCartEntity cart = IHorseData.of(horse).bh_getCartEntity();
        horse.ejectPassengers();
        horse.teleportTo(spot.pos().x, spot.pos().y, spot.pos().z);
        horse.setYRot(spot.yaw());
        horse.setYBodyRot(spot.yaw());
        horse.setYHeadRot(spot.yaw());
        horse.fallDistance = 0.0F;
        horse.setDeltaMovement(Vec3.ZERO);
        if (cart != null && !cart.isRemoved()) {
            cart.followTeleport(horse);
        }
    }

    public static boolean arrive(AbstractHorse horse, ServerPlayer player) {
        if (!cartAllowed(horse)) return false;
        ServerLevel level = (ServerLevel) player.level();
        float behind = player.getYRot() + 180.0F;
        List<Spot> spots = new ArrayList<>();
        for (double dist : ARRIVE_DISTANCES) {
            for (float angle : ARRIVE_ANGLES) {
                Vec3 dir = Vec3.directionFromRotation(0.0F, behind + angle);
                BlockPos target = BlockPos.containing(player.position().add(dir.scale(dist)));
                float facing = behind + angle + 180.0F;
                Spot spot = spot(horse, target, facing);
                if (spot != null && spot.pos().distanceToSqr(player.position()) > 25.0D) spots.add(spot);
            }
        }
        if (spots.isEmpty()) return teleport(horse, player.blockPosition());
        spots.sort(Comparator.comparingInt(s -> seen(level, player, horse, s.pos()) ? 1 : 0));
        for (Spot spot : spots) {
            moveTo(horse, spot);
            Path path = horse.getNavigation().createPath(player, 1);
            if (path != null && path.canReach()) {
                face(horse, player);
                return true;
            }
        }
        moveTo(horse, spots.getFirst());
        face(horse, player);
        return true;
    }

    private static void face(AbstractHorse horse, ServerPlayer player) {
        if (IHorseData.of(horse).bh_hasCartGear()) return;
        float yaw = (float) (Mth.atan2(player.getZ() - horse.getZ(), player.getX() - horse.getX())
                * Mth.RAD_TO_DEG) - 90.0F;
        horse.setYRot(yaw);
        horse.setYBodyRot(yaw);
        horse.setYHeadRot(yaw);
    }

    private static boolean seen(ServerLevel level, ServerPlayer player, AbstractHorse horse, Vec3 at) {
        Vec3 eye = player.getEyePosition();
        Vec3 head = at.add(0.0D, horse.getBbHeight() * 0.8D, 0.0D);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 to = head.subtract(eye).normalize();
        if (look.dot(to) < 0.2D) return false;
        return level.clip(new ClipContext(eye, head, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player))
                .getType() == HitResult.Type.MISS;
    }
}
