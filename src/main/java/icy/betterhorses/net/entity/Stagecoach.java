package icy.betterhorses.net.entity;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.anim.Sequence;
import icy.betterhorses.net.inventory.CoachCraftingMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Stagecoach {

    public static final int OPEN_DRAWERS = 1;
    public static final int OPEN_LEFT = 2;
    public static final int OPEN_RIGHT = 4;
    public static final int OPEN_DOOR_LEFT = 8;
    public static final int OPEN_DOOR_RIGHT = 16;
    public static final int STORAGE_BITS = OPEN_DRAWERS | OPEN_LEFT | OPEN_RIGHT;

    public static final int CHEST_ROWS = 4;
    public static final int DRAWER_ROWS = 6;
    public static final int DRAWER_COLUMNS = 9;
    public static final int CABIN_SEATS = 4;

    static final Sequence DRAWER_OPEN = Sequence.hold("drawer open");
    static final Sequence DRAWER_CLOSE = Sequence.hold("drawer close");
    static final Sequence LEFT_OPEN = Sequence.hold("chest open");
    static final Sequence LEFT_CLOSE = Sequence.hold("chest close");
    static final Sequence RIGHT_OPEN = Sequence.hold("chest right open");
    static final Sequence RIGHT_CLOSE = Sequence.hold("chest right close");
    static final Sequence DOOR_LEFT_OPEN = Sequence.hold("door left open");
    static final Sequence DOOR_LEFT_CLOSE = Sequence.hold("door left close");
    static final Sequence DOOR_RIGHT_OPEN = Sequence.hold("door right open");
    static final Sequence DOOR_RIGHT_CLOSE = Sequence.hold("door right close");

    private static final double USE_REACH = 5.0D;
    private static final double PIECE = 0.25D;
    private static final double JAMB_PIECE = 1.0D / 32.0D;
    private static final double CARRY_FEET = 0.15D;
    private static final double STEP_HEIGHT = 11.0D / 16.0D;
    private static final double TOW_STEP = 0.125D;
    private static final double TOW_RADIUS = 7.75D;

    private static final AABB FLOOR = box(-26, 17, 46.5, 26, 20, 116.5);
    private static final AABB INTERIOR_FLOOR = box(-24, 17, 48.5, 24, 20, 114.5);
    private static final AABB DOOR_LEFT = box(-26, 20, 71.5, -24, 56, 91.5);
    private static final AABB DOOR_RIGHT = box(24, 20, 71.5, 26, 56, 91.5);
    private static final AABB ROOF = box(-28, 62, 32.5, 28, 69, 118.5);
    private static final AABB BED_RAIL = box(-24, 28.0435, 92.4565, 24, 30.0435, 94.4565);
    private static final AABB[] SHELL = {
            FLOOR,
            box(-26, 20, 46.5, 26, 62, 48.5),
            box(-26, 20, 114.5, 26, 62, 116.5),
            box(-26, 20, 48.5, -24, 62, 69.5),
            box(-26, 20, 93.5, -24, 62, 114.5),
            box(-26, 56, 71.5, -24, 62, 91.5),
            box(24, 20, 48.5, 26, 62, 69.5),
            box(24, 20, 93.5, 26, 62, 114.5),
            box(24, 56, 71.5, 26, 62, 91.5),
            ROOF, BED_RAIL,
    };
    private static final List<AABB> JAMBS = List.of(
            box(-26, 20, 69.5, -24, 62, 71.5), box(-26, 20, 91.5, -24, 62, 93.5),
            box(24, 20, 69.5, 26, 62, 71.5), box(24, 20, 91.5, 26, 62, 93.5));
    private static final AABB[] DRIVER = {
            box(-22, 17, 18.5, 22, 20, 33.5),
            box(-22, 20, 18.5, 22, 29, 21.5),
            box(-22, 29, 32.5, 22, 33.6957, 43.5),
            box(-22, 29, 43.5, 22, 47.7826, 46.5),
            box(-32, 9, 71.5, -23, 11, 91.5),
            box(23.21, 9, 71.5, 32.21, 11, 91.5),
    };
    private static final AABB LEFT_CHEST = box(-19, 20, 49, -3, 30, 65);
    private static final AABB LEFT_TALL = box(-19, 20, 49, -3, 36, 65);
    private static final AABB RIGHT_CHEST = box(3, 20, 49, 19, 30, 65);
    private static final AABB RIGHT_TALL = box(3, 20, 49, 19, 36, 65);
    private static final double BED_FRONT = 93.5D;
    private static final double MATTRESS_TOP = 29.0D;
    private static final AABB BED = box(-24, 20, BED_FRONT, 24, MATTRESS_TOP, 114.5);
    private static final AABB PILLOW = box(-23, MATTRESS_TOP, 98.5, -15.5, 30, 111.5);
    private static final AABB BENCH_SEAT = box(-20.5, 20, BED_FRONT, 20.5, 29, 114.5);
    private static final AABB FRONT_SEAT = box(-20.5, 20, 48.5, 20.5, 29, 69.5);
    private static final AABB FRONT_BACK = box(-22, 28, 48.5, 22, 45, 56.5);
    private static final AABB SPOT_FRONT_BENCH = box(-22, 20, 48.5, 22, 45, 69.5);
    private static final double SEAT_SIDE = 0.45D;
    private static final double SEAT_HEIGHT = 1.75D;
    private static final double FRONT_SEAT_Z = -63.0D / 16.0D;
    private static final double BACK_SEAT_Z = -100.0D / 16.0D;
    private static final AABB BENCH_BACK = box(-22, 28, 106.5, 22, 45, 114.5);

    private static final AABB SPOT_DRIVER = box(-22, 29, 32.5, 22, 48, 46.5);
    private static final AABB SPOT_DOOR_LEFT = box(-27, 20, 71.5, -23, 56, 91.5);
    private static final AABB SPOT_DOOR_RIGHT = box(23, 20, 71.5, 27, 56, 91.5);
    private static final AABB SPOT_DRAWERS = box(-24, 20, BED_FRONT, 24, 28, BED_FRONT + 1);
    private static final AABB SPOT_BED = box(-24, 28, BED_FRONT, 24, MATTRESS_TOP, 114.5);
    private static final AABB SPOT_BENCH = box(-22, 20, BED_FRONT, 22, 45, 114.5);
    static final Vec3 BED_TOP = new Vec3(-9.5D / 16.0D, MATTRESS_TOP / 16.0D, -105.0D / 16.0D);
    static final Vec3 BEDSIDE = new Vec3(0.0D, 20.0D / 16.0D, -81.5D / 16.0D);
    static final Vec3 LANTERN = new Vec3(-11.0D / 16.0D, 50.5D / 16.0D, -59.0D / 16.0D);
    private static final AABB TOW_BOUNDS = box(-32.21, 9, 18.5, 32.21, 69, 118.5);
    private static final double ROOF_SEARCH = 48.0D;
    private static long roofTick = Long.MIN_VALUE;
    private static List<HorseCartEntity> roofCoaches = List.of();

    enum Spot {
        DRIVER, FRONT_BENCH, BENCH, BED, DRAWERS, LEFT, RIGHT, DOOR_LEFT, DOOR_RIGHT
    }

    private Stagecoach() {
    }

    private static AABB box(double x0, double y0, double z0, double x1, double y1, double z1) {
        return new AABB(-x1 / 16.0D, y0 / 16.0D, -z1 / 16.0D, -x0 / 16.0D, y1 / 16.0D, -z0 / 16.0D);
    }

    static List<AABB> solids(HorseCartEntity cart) {
        List<AABB> out = new ArrayList<>(List.of(SHELL));
        out.addAll(JAMBS);
        out.addAll(List.of(DRIVER));
        int open = cart.openBits();
        if ((open & OPEN_DOOR_LEFT) == 0) {
            out.add(DOOR_LEFT);
        }
        if ((open & OPEN_DOOR_RIGHT) == 0) {
            out.add(DOOR_RIGHT);
        }
        if (frontBench(cart)) {
            out.add(FRONT_SEAT);
            out.add(FRONT_BACK);
        }
        if (cart.fitted(HorseCartEntity.FIT_LEFT_CHEST)) {
            out.add(LEFT_CHEST);
        } else if (cart.fitted(HorseCartEntity.FIT_FURNACE)) {
            out.add(LEFT_TALL);
        }
        if (cart.fitted(HorseCartEntity.FIT_RIGHT_CHEST)) {
            out.add(RIGHT_CHEST);
        } else if (cart.fitted(HorseCartEntity.FIT_CRAFTING)) {
            out.add(RIGHT_TALL);
        }
        if (cart.fitted(HorseCartEntity.FIT_BED)) {
            out.add(BED);
        } else {
            out.add(BENCH_SEAT);
            out.add(BENCH_BACK);
        }
        return out;
    }

    public static boolean frontBench(HorseCartEntity cart) {
        return !cart.fitted(HorseCartEntity.FIT_LEFT_CHEST) && !cart.fitted(HorseCartEntity.FIT_FURNACE)
                && !cart.fitted(HorseCartEntity.FIT_RIGHT_CHEST) && !cart.fitted(HorseCartEntity.FIT_CRAFTING);
    }

    static List<Vec3> seats(HorseCartEntity cart) {
        List<Vec3> out = new ArrayList<>();
        if (frontBench(cart)) {
            out.add(new Vec3(-SEAT_SIDE, SEAT_HEIGHT, FRONT_SEAT_Z));
            out.add(new Vec3(SEAT_SIDE, SEAT_HEIGHT, FRONT_SEAT_Z));
        }
        if (!cart.fitted(HorseCartEntity.FIT_BED)) {
            out.add(new Vec3(-SEAT_SIDE, SEAT_HEIGHT, BACK_SEAT_Z));
            out.add(new Vec3(SEAT_SIDE, SEAT_HEIGHT, BACK_SEAT_Z));
        }
        return out;
    }

    static List<AABB> worldPieces(HorseCartEntity cart, List<AABB> local) {
        double rad = cart.getYRot() * Math.PI / 180.0D;
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        boolean square = Math.abs(sin) < 1.0E-3D || Math.abs(cos) < 1.0E-3D;
        List<AABB> out = new ArrayList<>();
        for (AABB part : local) {
            double spacing = JAMBS.contains(part) ? JAMB_PIECE : PIECE;
            int nx = square ? 1 : Math.max(1, (int) Math.ceil(part.getXsize() / spacing));
            int nz = square ? 1 : Math.max(1, (int) Math.ceil(part.getZsize() / spacing));
            double sx = part.getXsize() / nx;
            double sz = part.getZsize() / nz;
            for (int i = 0; i < nx; i++) {
                for (int k = 0; k < nz; k++) {
                    double x0 = part.minX + i * sx;
                    double z0 = part.minZ + k * sz;
                    double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
                    for (int c = 0; c < 4; c++) {
                        double lx = x0 + ((c & 1) == 0 ? 0 : sx);
                        double lz = z0 + ((c & 2) == 0 ? 0 : sz);
                        double wx = lx * cos - lz * sin;
                        double wz = lx * sin + lz * cos;
                        minX = Math.min(minX, wx); maxX = Math.max(maxX, wx);
                        minZ = Math.min(minZ, wz); maxZ = Math.max(maxZ, wz);
                    }
                    out.add(new AABB(cart.getX() + minX, cart.getY() + part.minY, cart.getZ() + minZ,
                            cart.getX() + maxX, cart.getY() + part.maxY, cart.getZ() + maxZ));
                }
            }
        }
        return out;
    }

    static boolean towClear(HorseCartEntity cart, Vec3 from, float oldYaw, Vec3 to, float yaw, boolean sweep) {
        double turn = Mth.wrapDegrees(yaw - oldYaw);
        double stride = from.distanceTo(to) + TOW_RADIUS * Math.abs(Math.toRadians(turn));
        if (sweep && stride < 1.0E-5D) {
            return true;
        }
        int steps = sweep ? Math.max(1, (int) Math.ceil(stride / TOW_STEP)) : 1;
        List<TowPose> path = new ArrayList<>(steps);
        AABB bounds = null;
        for (int i = 1; i <= steps; i++) {
            double progress = (double) i / steps;
            TowPose pose = new TowPose(from.lerp(to, progress), oldYaw + turn * progress);
            AABB box = pose.bounds(TOW_BOUNDS);
            path.add(pose);
            bounds = bounds == null ? box : bounds.minmax(box);
        }
        if (!cart.level().getWorldBorder().isWithinBounds(bounds)) {
            return false;
        }
        List<AABB> parts = solids(cart);
        TowPose start = new TowPose(from, oldYaw);
        for (VoxelShape shape : cart.level().getBlockCollisions(cart, bounds)) {
            for (AABB block : shape.toAabbs()) {
                for (AABB part : parts) {
                    double allowed = sweep ? start.overlap(part, block) : 0.0D;
                    for (TowPose pose : path) {
                        if (pose.overlap(part, block) > allowed + 1.0E-6D) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private record TowPose(Vec3 pos, double cos, double sin) {
        TowPose(Vec3 pos, double yaw) {
            this(pos, Math.cos(Math.toRadians(yaw)), Math.sin(Math.toRadians(yaw)));
        }

        private AABB bounds(AABB part) {
            Vec3 center = part.getCenter();
            double x = this.pos.x + center.x * this.cos - center.z * this.sin;
            double z = this.pos.z + center.x * this.sin + center.z * this.cos;
            double hx = (part.getXsize() * Math.abs(this.cos) + part.getZsize() * Math.abs(this.sin)) * 0.5D;
            double hz = (part.getXsize() * Math.abs(this.sin) + part.getZsize() * Math.abs(this.cos)) * 0.5D;
            return new AABB(x - hx, this.pos.y + part.minY, z - hz, x + hx, this.pos.y + part.maxY, z + hz);
        }

        private double overlap(AABB part, AABB block) {
            AABB bounds = this.bounds(part);
            if (!bounds.intersects(block)) {
                return 0.0D;
            }
            Vec3 center = block.getCenter().subtract(this.pos);
            double x = center.x * this.cos + center.z * this.sin;
            double z = -center.x * this.sin + center.z * this.cos;
            double hx = (block.getXsize() * Math.abs(this.cos) + block.getZsize() * Math.abs(this.sin)) * 0.5D;
            double hz = (block.getXsize() * Math.abs(this.sin) + block.getZsize() * Math.abs(this.cos)) * 0.5D;
            double localX = Math.min(x + hx - part.minX, part.maxX - x + hx);
            double localZ = Math.min(z + hz - part.minZ, part.maxZ - z + hz);
            double worldX = Math.min(bounds.maxX - block.minX, block.maxX - bounds.minX);
            double worldY = Math.min(bounds.maxY - block.minY, block.maxY - bounds.minY);
            double worldZ = Math.min(bounds.maxZ - block.minZ, block.maxZ - bounds.minZ);
            return Math.max(0.0D, Math.min(Math.min(localX, localZ), Math.min(worldX, Math.min(worldY, worldZ))));
        }
    }

    static boolean trapped(HorseCartEntity cart, ServerPlayer player) {
        Vec3 feet = cart.toLocal(player.position());
        if (feet.y < FLOOR.maxY - 0.15D || feet.y >= ROOF.minY || feet.z < FLOOR.minZ || feet.z > FLOOR.maxZ
                || feet.x < FLOOR.minX - 0.15D || feet.x > FLOOR.maxX + 0.15D) {
            return false;
        }
        AABB box = player.getBoundingBox().deflate(0.05D);
        return cart.coachPieces().stream().anyMatch(piece -> piece.intersects(box))
                || cart.level().getBlockCollisions(player, box).iterator().hasNext();
    }

    static boolean overCabin(Vec3 local) {
        return local.x > INTERIOR_FLOOR.minX && local.x < INTERIOR_FLOOR.maxX
                && local.z > INTERIOR_FLOOR.minZ && local.z < INTERIOR_FLOOR.maxZ && local.y < ROOF.minY;
    }

    static boolean aboveFloor(Vec3 local) {
        return local.y > INTERIOR_FLOOR.maxY - CARRY_FEET;
    }

    static @Nullable Vec3 doorExit(HorseCartEntity cart, Entity passenger) {
        Vec3 local = cart.toLocal(passenger.position());
        AABB near = local.x >= 0.0D ? DOOR_LEFT : DOOR_RIGHT;
        AABB far = near == DOOR_LEFT ? DOOR_RIGHT : DOOR_LEFT;
        double yaw = Math.toRadians(cart.getYRot());
        double half = passenger.getDimensions(Pose.STANDING).width() * 0.5D
                * (Math.abs(Math.sin(yaw)) + Math.abs(Math.cos(yaw)));
        for (AABB door : List.of(near, far)) {
            double side = Math.copySign(1.0D, door.getCenter().x);
            for (double offset : new double[]{0.08D, 0.32D, 0.58D}) {
                Vec3 spot = cart.toWorld(new Vec3(side * (FLOOR.maxX + half + offset), 0.0D, door.getCenter().z));
                Vec3 feet = landing(cart, passenger, spot);
                if (feet != null) {
                    return feet;
                }
            }
        }
        return null;
    }

    private static @Nullable Vec3 landing(HorseCartEntity cart, Entity passenger, Vec3 spot) {
        BlockPos base = BlockPos.containing(spot);
        Level level = cart.level();
        if (!level.hasChunkAt(base)) {
            return null;
        }
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos pos = base.offset(0, dy, 0);
            double height = level.getBlockFloorHeight(pos);
            if (!DismountHelper.isBlockFloorValid(height)) {
                continue;
            }
            Vec3 feet = new Vec3(spot.x, pos.getY() + height, spot.z);
            if (level.getFluidState(BlockPos.containing(feet)).isEmpty() && clearExit(cart, passenger, feet)) {
                return feet;
            }
        }
        Vec3 step = spot.add(0.0D, STEP_HEIGHT, 0.0D);
        AABB feet = passenger.getDimensions(Pose.STANDING).makeBoundingBox(step);
        AABB support = new AABB(feet.minX, feet.minY - 0.05D, feet.minZ, feet.maxX, feet.minY, feet.maxZ);
        return level.getFluidState(BlockPos.containing(step)).isEmpty() && clearExit(cart, passenger, step)
                && cart.coachPieces().stream().anyMatch(piece -> piece.intersects(support)) ? step : null;
    }

    static boolean clearExit(HorseCartEntity cart, Entity passenger, Vec3 feet) {
        AABB box = passenger.getDimensions(Pose.STANDING).makeBoundingBox(feet).deflate(1.0E-5D);
        return cart.level().getWorldBorder().isWithinBounds(box) && cart.level().noCollision(passenger, box)
                && cart.coachPieces().stream().noneMatch(piece -> piece.intersects(box))
                && collisions(cart.level(), passenger, box).isEmpty();
    }

    public static List<VoxelShape> collisions(Level level, @Nullable Entity mover, AABB query) {
        List<HorseCartEntity> coaches = level.getEntitiesOfClass(HorseCartEntity.class, query.inflate(8.0D),
                cart -> cart.type().isCoach() && !cart.isRemoved());
        if (coaches.isEmpty()) {
            return List.of();
        }
        List<VoxelShape> out = new ArrayList<>();
        for (HorseCartEntity cart : coaches) {
            if (mover != null && !cart.bh_collidesWith(mover)) {
                continue;
            }
            for (AABB piece : cart.coachPieces()) {
                if (piece.intersects(query)) {
                    out.add(Shapes.create(piece));
                }
            }
        }
        return out;
    }

    static @Nullable Spot spotLookedAt(HorseCartEntity cart, Player player) {
        Vec3 eye = cart.toLocal(player.getEyePosition());
        Vec3 end = cart.toLocal(player.getEyePosition().add(player.getViewVector(1.0F).scale(USE_REACH)));
        double blocked = Double.MAX_VALUE;
        for (AABB wall : SHELL) {
            blocked = Math.min(blocked, distance(wall, eye, end));
        }
        for (AABB wall : JAMBS) {
            blocked = Math.min(blocked, distance(wall, eye, end));
        }
        int open = cart.openBits();
        if ((open & OPEN_DOOR_LEFT) == 0) {
            blocked = Math.min(blocked, distance(DOOR_LEFT, eye, end));
        }
        if ((open & OPEN_DOOR_RIGHT) == 0) {
            blocked = Math.min(blocked, distance(DOOR_RIGHT, eye, end));
        }
        Spot best = null;
        double nearest = Double.MAX_VALUE;
        for (Spot spot : Spot.values()) {
            AABB area = area(cart, spot);
            if (area == null) {
                continue;
            }
            double d = distance(area, eye, end);
            if (spot == Spot.BED) {
                d = Math.min(d, distance(PILLOW, eye, end));
            }
            if (spot == Spot.BED || spot == Spot.BENCH) {
                d = Math.min(d, distance(BED_RAIL, eye, end));
            }
            boolean door = spot == Spot.DOOR_LEFT || spot == Spot.DOOR_RIGHT || spot == Spot.DRIVER;
            if (d < nearest && (door || d <= blocked + 1.0E-4D)) {
                nearest = d;
                best = spot;
            }
        }
        return best;
    }

    private static @Nullable AABB area(HorseCartEntity cart, Spot spot) {
        return switch (spot) {
            case DRIVER -> SPOT_DRIVER;
            case FRONT_BENCH -> frontBench(cart) ? SPOT_FRONT_BENCH : null;
            case BENCH -> cart.fitted(HorseCartEntity.FIT_BED) ? null : SPOT_BENCH;
            case BED -> cart.fitted(HorseCartEntity.FIT_BED) ? SPOT_BED : null;
            case DRAWERS -> cart.fitted(HorseCartEntity.FIT_BED) && cart.hasChest() ? SPOT_DRAWERS : null;
            case LEFT -> cart.fitted(HorseCartEntity.FIT_LEFT_CHEST) || cart.fitted(HorseCartEntity.FIT_FURNACE) ? LEFT_TALL : null;
            case RIGHT -> cart.fitted(HorseCartEntity.FIT_RIGHT_CHEST) || cart.fitted(HorseCartEntity.FIT_CRAFTING) ? RIGHT_TALL : null;
            case DOOR_LEFT -> SPOT_DOOR_LEFT;
            case DOOR_RIGHT -> SPOT_DOOR_RIGHT;
        };
    }

    private static double distance(AABB box, Vec3 from, Vec3 to) {
        if (box.contains(from)) {
            return 0.0D;
        }
        Optional<Vec3> hit = box.clip(from, to);
        return hit.map(v -> v.distanceTo(from)).orElse(Double.MAX_VALUE);
    }

    static InteractionResult interact(HorseCartEntity cart, Player player, InteractionHand hand) {
        boolean client = cart.level().isClientSide();
        AbstractHorse mate = cart.partnerCandidate(player);
        if (mate != null) {
            if (client) {
                return InteractionResult.SUCCESS;
            }
            return cart.hitchPartner((ServerPlayer) player, mate) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (player.isSecondaryUseActive()) {
            if (player instanceof ServerPlayer serverPlayer) {
                cart.openMenu(serverPlayer);
            }
            return client ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        Spot spot = spotLookedAt(cart, player);
        if (spot == null) {
            return InteractionResult.PASS;
        }
        if (client) {
            return InteractionResult.SUCCESS;
        }
        ServerPlayer user = (ServerPlayer) player;
        ServerLevel level = (ServerLevel) cart.level();
        switch (spot) {
            case DRIVER -> cart.takeReins(user);
            case BENCH, FRONT_BENCH -> cart.takeRearSeat(user);
            case BED -> cart.sleepInBed(user, level);
            case DRAWERS -> openStorage(cart, user, OPEN_DRAWERS);
            case LEFT -> {
                if (cart.fitted(HorseCartEntity.FIT_FURNACE) && cart.playerMayUseStorage(user)) {
                    CoachFurnace oven = cart.coachFurnace(level);
                    user.openMenu(new SimpleMenuProvider(
                            (id, inventory, opener) -> new FurnaceMenu(id, inventory, oven.items(), oven.data()),
                            Component.translatable("container.furnace")));
                } else if (cart.fitted(HorseCartEntity.FIT_LEFT_CHEST)) {
                    openStorage(cart, user, OPEN_LEFT);
                }
            }
            case RIGHT -> {
                if (cart.fitted(HorseCartEntity.FIT_CRAFTING)) {
                    user.openMenu(new SimpleMenuProvider(
                            (id, inventory, opener) -> new CoachCraftingMenu(id, inventory, cart),
                            Component.translatable("container.crafting")));
                } else {
                    openStorage(cart, user, OPEN_RIGHT);
                }
            }
            case DOOR_LEFT -> cart.toggleDoor(OPEN_DOOR_LEFT);
            case DOOR_RIGHT -> cart.toggleDoor(OPEN_DOOR_RIGHT);
        }
        return InteractionResult.CONSUME;
    }

    private static void openStorage(HorseCartEntity cart, ServerPlayer player, int part) {
        if (!cart.playerMayUseStorage(player)) {
            return;
        }
        Container contents = part == OPEN_DRAWERS ? cart.drawerView() : cart.coachChest(part == OPEN_LEFT);
        if (contents == null) {
            return;
        }
        Component title = Component.translatable(part == OPEN_DRAWERS
                ? "container.icys-better-horses.stagecoach_drawers"
                : "container.icys-better-horses.stagecoach_chest");
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, opener) -> part == OPEN_DRAWERS
                        ? ChestMenu.sixRows(id, inventory, contents)
                        : new ChestMenu(MenuType.GENERIC_9x4, id, inventory, contents, CHEST_ROWS),
                title));
        cart.watchStorage(player, part);
    }

    public static int roofTop(Level level, int x, int z, int ground) {
        if (level.getGameTime() != roofTick) {
            roofTick = level.getGameTime();
            roofCoaches = List.of();
            Entity viewer = level.players().isEmpty() ? null : level.players().getFirst();
            if (viewer != null) {
                roofCoaches = level.getEntitiesOfClass(HorseCartEntity.class,
                        viewer.getBoundingBox().inflate(ROOF_SEARCH), cart -> cart.type().isCoach());
            }
        }
        int top = ground;
        for (HorseCartEntity cart : roofCoaches) {
            Vec3 local = cart.toLocal(new Vec3(x + 0.5D, cart.getY(), z + 0.5D));
            if (local.x >= ROOF.minX && local.x <= ROOF.maxX && local.z >= ROOF.minZ && local.z <= ROOF.maxZ) {
                top = Math.max(top, (int) Math.ceil(cart.getY() + ROOF.maxY));
            }
        }
        return top;
    }

    public static boolean stalled(AbstractHorse horse) {
        HorseCartEntity cart = IHorseData.of(horse).bh_getCartEntity();
        return cart != null && !cart.isRemoved() && cart.type().isCoach() && !cart.hasPartner();
    }

    public static boolean standingOnFloor(Vec3 feet, double cartX, double cartY, double cartZ, float yaw) {
        double rad = yaw * Math.PI / 180.0D;
        double dx = feet.x - cartX;
        double dz = feet.z - cartZ;
        double lx = dx * Math.cos(rad) + dz * Math.sin(rad);
        double lz = -dx * Math.sin(rad) + dz * Math.cos(rad);
        double ly = feet.y - cartY;
        return lx > INTERIOR_FLOOR.minX && lx < INTERIOR_FLOOR.maxX && lz > INTERIOR_FLOOR.minZ && lz < INTERIOR_FLOOR.maxZ
                && Math.abs(ly - INTERIOR_FLOOR.maxY) < CARRY_FEET;
    }
}
