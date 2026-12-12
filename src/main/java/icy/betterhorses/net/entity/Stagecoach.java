package icy.betterhorses.net.entity;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.anim.Sequence;
import icy.betterhorses.net.inventory.CoachCraftingMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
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
    private static final double CARRY_FEET = 0.15D;

    private static final AABB FLOOR = box(-24, 17, 46.5, 24, 20, 112.5);
    private static final AABB INTERIOR_FLOOR = box(-22, 17, 48.5, 22, 20, 110.5);
    private static final AABB DOOR_LEFT = box(-24, 20, 71.5, -22, 52, 87.5);
    private static final AABB DOOR_RIGHT = box(22, 20, 71.5, 24, 52, 87.5);
    private static final AABB[] SHELL = {
            FLOOR,
            box(-24, 20, 46.5, 24, 58, 48.5),
            box(-24, 20, 110.5, 24, 58, 112.5),
            box(-24, 20, 48.5, -22, 58, 71.5),
            box(-24, 20, 87.5, -22, 58, 110.5),
            box(-24, 52, 71.5, -22, 58, 87.5),
            box(22, 20, 48.5, 24, 58, 71.5),
            box(22, 20, 87.5, 24, 58, 110.5),
            box(22, 52, 71.5, 24, 58, 87.5),
            box(-26, 58, 32.5, 26, 65, 114.5),
    };
    private static final AABB[] DRIVER = {
            box(-20, 17, 18.5, 20, 20, 33.5),
            box(-20, 20, 18.5, 20, 29, 21.5),
            box(-20, 29, 32.5, 20, 33, 43.5),
            box(-20, 29, 43.5, 20, 45, 46.5),
            box(-30, 9, 71.5, -21, 11, 87.5),
            box(21, 9, 71.5, 30, 11, 87.5),
    };
    private static final AABB LEFT_CHEST = box(-19, 20, 49, -3, 30, 65);
    private static final AABB LEFT_TALL = box(-19, 20, 49, -3, 36, 65);
    private static final AABB RIGHT_CHEST = box(3, 20, 49, 19, 30, 65);
    private static final AABB RIGHT_TALL = box(3, 20, 49, 19, 36, 65);
    private static final AABB BED = box(-19, 20, 89.5, 19, 31, 110.5);
    private static final AABB BENCH_SEAT = box(-19, 20, 89.5, 19, 29, 110.5);
    private static final AABB FRONT_SEAT = box(-19, 20, 48.5, 19, 29, 69.5);
    private static final AABB FRONT_BACK = box(-20, 28, 48.5, 20, 45, 56.5);
    private static final AABB SPOT_FRONT_BENCH = box(-19, 20, 48.5, 19, 45, 69.5);
    private static final double SEAT_SIDE = 0.45D;
    private static final double SEAT_HEIGHT = 1.75D;
    private static final double FRONT_SEAT_Z = -63.0D / 16.0D;
    private static final double BACK_SEAT_Z = -96.0D / 16.0D;
    private static final AABB BENCH_BACK = box(-20, 28, 102.5, 20, 45, 110.5);

    private static final AABB SPOT_DRIVER = box(-20, 29, 32.5, 20, 46, 46.5);
    private static final AABB SPOT_DOOR_LEFT = box(-25, 20, 71.5, -21, 52, 87.5);
    private static final AABB SPOT_DOOR_RIGHT = box(21, 20, 71.5, 25, 52, 87.5);
    private static final AABB SPOT_DRAWERS = box(-17, 21, 89, 17, 28, 92);
    private static final AABB SPOT_BED = box(-19, 28, 89.5, 19, 32, 110.5);
    private static final AABB SPOT_BENCH = box(-19, 20, 89.5, 19, 45, 110.5);
    static final Vec3 BED_SLEEP = new Vec3(0.0D, 1.8D, -6.25D);
    static final Vec3 BED_TOP = new Vec3(0.0D, 29.0D / 16.0D, -100.0D / 16.0D);
    static final Vec3 BEDSIDE = new Vec3(0.0D, 20.0D / 16.0D, -79.5D / 16.0D);
    static final Vec3 LANTERN = new Vec3(-11.0D / 16.0D, 46.5D / 16.0D, -59.0D / 16.0D);
    private static final AABB ROOF = box(-26, 58, 32.5, 26, 65, 114.5);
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
            int nx = square ? 1 : Math.max(1, (int) Math.ceil(part.getXsize() / PIECE));
            int nz = square ? 1 : Math.max(1, (int) Math.ceil(part.getZsize() / PIECE));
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

    public static List<VoxelShape> collisions(Level level, @Nullable Entity mover, AABB query) {
        List<HorseCartEntity> coaches = level.getEntitiesOfClass(HorseCartEntity.class, query.inflate(8.0D),
                cart -> cart.type().isCoach() && !cart.isRemoved());
        if (coaches.isEmpty()) {
            return List.of();
        }
        List<VoxelShape> out = new ArrayList<>();
        for (HorseCartEntity cart : coaches) {
            if (mover != null && !cart.collidesWith(mover)) {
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
                if (cart.fitted(HorseCartEntity.FIT_FURNACE)) {
                    CoachFurnace oven = cart.coachFurnace(level);
                    user.openMenu(new SimpleMenuProvider(
                            (id, inventory, opener) -> new FurnaceMenu(id, inventory, oven.items(), oven.data()),
                            Component.translatable("container.furnace")));
                } else {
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
