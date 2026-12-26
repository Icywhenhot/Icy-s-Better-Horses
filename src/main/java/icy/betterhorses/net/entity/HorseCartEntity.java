package icy.betterhorses.net.entity;

import icy.betterhorses.net.BhVoice;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.monster.Monster;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.OwnableEntity;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhCriteria;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.BhHorseSteering;
import icy.betterhorses.net.BhWaterline;
import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.CoachBeds;
import icy.betterhorses.net.ICoachSleeper;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.feature.SwimBoost;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.BhRiderSeat;
import icy.betterhorses.net.ModEntities;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.inventory.CartMenu;
import icy.betterhorses.net.item.HorseCartItem;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Mob;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import icy.betterhorses.net.mixin.ShovelItemAccessor;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;

import icy.betterhorses.net.anim.BonePose;
import icy.betterhorses.net.anim.Clip;
import icy.betterhorses.net.anim.ClipPlayer;
import icy.betterhorses.net.anim.Sequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public final class HorseCartEntity extends Entity {

    public static final float WIDTH = 2.0F;
    public static final float HEIGHT = 1.5F;

    private static final double FOLLOW_OFFSET = 0.0D;
    private static final float YAW_OFFSET = 0.0F;

    private static final float SLACK_CATCHUP = 0.3F;
    private static final float MAX_SLACK = 8.0F;
    private static final float MAX_TILT = 25.0F;
    private static final float TILT_EASE = 0.3F;
    private static final float MAX_TILT_STEP = 3.0F;
    private static final double WHEEL_SIDE = 1.16D;
    private static final double PROBE_UP = 1.0D;
    private static final double PROBE_DOWN = 3.0D;
    private static final double FLOAT_DRAFT = 0.6D;
    private static final float FLOAT_EASE = 0.25F;
    private static final double MAX_FLOAT_SPEED = 0.15D;

    private static final double BED_HALF_WIDTH = 0.95D;
    private static final double BED_FLOOR_HEIGHT = 0.8125D;

    private static final double SEAT_SIDE = 0.45D;

    private static final int CHEST_SLOTS = CartType.CHEST_SLOTS;
    private static final float CART_BREAK_DAMAGE = 40.0F;
    private static final double REAR_SEAT_SIDE = 0.45D;
    private static final float MAX_CARGO_WIDTH = EntityTypes.OAK_BOAT.getWidth();
    private static final double BOARD_SCAN_HEIGHT = 1.6D;
    private static final int RESTORE_BOARD_TICKS = 80;
    private static final double FOLLOWER_BOARD_RANGE = 3.0D;

    private static final TagKey<Block> PLOUGHABLE = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "ploughable"));
    private static final TagKey<Block> PLOUGH_CLEARS = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "plough_clears"));
    private static final TagKey<EntityType<?>> CARGO_BLOCKED = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "cart_cargo_blocked"));
    private static final TagKey<EntityType<?>> CARGO_ALLOWED = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "cart_cargo_allowed"));
    private static final TagKey<EntityType<?>> NEUTRAL = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "cart_pickup_neutral"));

    public static final int PICKUP_ON = 1;
    public static final int PICKUP_PASSIVE = 2;
    public static final int PICKUP_NEUTRAL = 4;
    public static final int PICKUP_HOSTILE = 8;
    public static final int PICKUP_DEFAULT = PICKUP_ON | PICKUP_PASSIVE | PICKUP_NEUTRAL;

    private static final double PLOW_BEHIND = 4.2D;
    private static final int PLOW_HALF_WIDTH = 1;
    private static final int PLOW_REACH = 2;

    private static final double SPEED_SMOOTHING_UP = 0.12D;
    private static final int STOP_RAMP_TICKS = 16;
    private static final double STILL_SPEED = 0.02D;
    private static final int RESUME_TICKS = 2;
    private static final int SPEED_SYNC_STEPS = 128;
    private static final double REFERENCE_SPEED = 0.35D;
    private static final double MIN_ANIM_SPEED = 0.15D;
    private static final double MAX_ANIM_SPEED = 1.5D;
    private static final int STRAND_EASE_TICKS = 12;
    private static final float STRAND_SETTLE = 0.85F;

    private static final EntityDataAccessor<Integer> DATA_HORSE_ID =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CHEST_OPEN =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_ROLL_SPEED =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_PLACED =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_CHEST =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_PLOW =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TYPE =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HIDDEN =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PICKUP =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FIT =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BED_COLOR =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> DATA_PARTNER_ID =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final Map<Integer, long[]> CLIENT_PARTNERS = new HashMap<>();
    private static final double PARTNER_REACH = 10.0D;
    private static final double COACH_BOX_HEIGHT = 69.0D / 16.0D;
    private static final double COACH_HALF_WIDTH = 28.0D / 16.0D;
    private static final int FURNACE_SAVE_TICKS = 40;
    private static final EntityDataAccessor<Integer> DATA_OPEN =
            SynchedEntityData.defineId(HorseCartEntity.class, EntityDataSerializers.INT);
    private static final Map<UUID, HorseCartEntity> SERVER_PARTNERS = new HashMap<>();
    private static final double STORAGE_REACH = 10.0D;
    private static final int STUCK_TICKS = 8;
    private static final int ARRIVAL_TICKS = 200;
    private static final int ABOARD_TICKS = 20;

    public static final int FIT_BED = 1;
    public static final int FIT_LEFT_CHEST = 2;
    public static final int FIT_FURNACE = 4;
    public static final int FIT_RIGHT_CHEST = 8;
    public static final int FIT_CRAFTING = 16;
    public static final int FIT_FURNACE_LIT = 32;

    private final ClipPlayer wheelPlayer = new ClipPlayer();
    private final ClipPlayer chestPlayer = new ClipPlayer();
    private final ClipPlayer posePlayer = new ClipPlayer();
    private final ClipPlayer ploughPlayer = new ClipPlayer();

    private @Nullable UUID horseUuid;
    private int horseGeneration = -1;
    private @Nullable Vec3 towPos;
    private float towYaw;
    private @Nullable AbstractHorse horse;

    private int cargoRestoreDeadline = RESTORE_BOARD_TICKS;

    private final List<ServerPlayer> viewers = new ArrayList<>();
    private final SimpleContainer placedChest = new SimpleContainer(CHEST_SLOTS);
    private final Rig rig = new Rig();
    private ItemStack placedCart = ItemStack.EMPTY;
    private ItemStack placedChestItem = ItemStack.EMPTY;
    private ItemStack placedPlow = ItemStack.EMPTY;
    private float damageTaken;
    private boolean chestAnimPrimed = false;
    private boolean easeToStand;

    private double prevX;
    private double prevZ;

    private @Nullable CoachFurnace furnace;
    private @Nullable ServerPlayer sleeper;
    private @Nullable UUID bedId;
    private final Map<UUID, Arrival> arrivals = new HashMap<>();
    private Map<Integer, Integer> stuck = Map.of();
    private int furnaceSaveTicks;
    private @Nullable AbstractHorse partner;
    private @Nullable BlockPos lanternLight;
    private final Map<ServerPlayer, StorageView> storageViewers = new HashMap<>();
    private @Nullable CoachChest leftChest;
    private @Nullable CoachChest rightChest;
    private @Nullable DrawerView drawers;
    private int doorBits;
    private int primedParts;
    private @Nullable List<AABB> pieces;
    private double piecesX;
    private double piecesY;
    private double piecesZ;
    private float piecesYaw;
    private int piecesKey = -1;
    private final ClipPlayer drawerPlayer = new ClipPlayer();
    private final ClipPlayer leftChestPlayer = new ClipPlayer();
    private final ClipPlayer rightChestPlayer = new ClipPlayer();
    private final ClipPlayer doorLeftPlayer = new ClipPlayer();
    private final ClipPlayer doorRightPlayer = new ClipPlayer();

    private record StorageView(int part, AbstractContainerMenu menu) {
    }

    private static final class Arrival {
        private final Vec3 from;
        private Vec3 stood;
        private int age;
        private int aboard;

        Arrival(Vec3 from, Vec3 stood) {
            this.from = from;
            this.stood = stood;
        }
    }

    private boolean settled;
    private float slackYaw;
    private float slackYawO;
    private float tilt;
    private float tiltO;
    private float lift;
    private float liftO;

    private float bedBounce;
    private float bedRock;

    private double smoothedSpeed;
    private @Nullable Vec3 gluedAt;
    private double coastFromSpeed;
    private int coastTicks;
    private int movingTicks;

    public HorseCartEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.prevX = this.getX();
        this.prevZ = this.getZ();
    }

    public boolean isPlaced() {
        return this.entityData.get(DATA_PLACED);
    }

    public CartType type() {
        return CartType.byOrdinal(this.entityData.get(DATA_TYPE));
    }

    private void applyType(CartType type) {
        if (type == this.type()) {
            return;
        }
        this.entityData.set(DATA_TYPE, type.ordinal());
        this.setBoundingBox(this.makeBoundingBox(this.position()));
        this.checkSleeper();
        this.dropOverflowPassengers();
    }

    private ItemStack setupStack() {
        if (this.isPlaced()) {
            return this.placedCart;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        return boundHorse == null ? ItemStack.EMPTY
                : IHorseData.of(boundHorse).bh_getGearContainer().getItem(GearSlot.STABILIZER.ordinal());
    }

    private void mirrorSetup(ItemStack setup) {
        int hidden = 0;
        List<CartType.Part> parts = this.type().parts();
        for (int i = 0; i < parts.size(); i++) {
            if (HorseCartItem.partHidden(setup, parts.get(i).key())) {
                hidden |= 1 << i;
            }
        }
        this.entityData.set(DATA_HIDDEN, hidden);
        this.entityData.set(DATA_PICKUP, HorseCartItem.pickup(setup));
        int fit = this.entityData.get(DATA_FIT) & FIT_FURNACE_LIT;
        ItemStack bed = HorseCartItem.fitting(setup, CartType.Attachment.BED);
        if (!bed.isEmpty()) {
            fit |= FIT_BED;
        }
        DyeColor bedColor = Block.byItem(bed.getItem()) instanceof BedBlock fittedBed ? fittedBed.getColor() : DyeColor.WHITE;
        this.entityData.set(DATA_BED_COLOR, bedColor.getId());
        ItemStack left = HorseCartItem.fitting(setup, CartType.Attachment.LEFT);
        if (GearSlot.isStorageChest(left)) {
            fit |= FIT_LEFT_CHEST;
        } else if (left.is(Items.FURNACE)) {
            fit |= FIT_FURNACE;
        }
        ItemStack right = HorseCartItem.fitting(setup, CartType.Attachment.RIGHT);
        if (GearSlot.isStorageChest(right)) {
            fit |= FIT_RIGHT_CHEST;
        } else if (right.is(Items.CRAFTING_TABLE)) {
            fit |= FIT_CRAFTING;
        }
        if ((fit & FIT_FURNACE) == 0) {
            fit &= ~FIT_FURNACE_LIT;
        }
        this.entityData.set(DATA_FIT, fit);
        this.mirrorBed(setup);
        Component name = setup.get(DataComponents.CUSTOM_NAME);
        if (!Objects.equals(name, this.getCustomName())) {
            this.setCustomName(name);
        }
    }

    private void mirrorBed(ItemStack setup) {
        if (this.level().isClientSide()) {
            return;
        }
        UUID id = HorseCartItem.bedId(setup);
        if (id != null && !(this.type().isCoach() && this.fitted(FIT_BED))) {
            HorseCartItem.setBedId(setup, null);
            id = null;
        }
        if (this.bedId != null && !this.bedId.equals(id)) {
            this.loseBed();
        }
        this.bedId = id;
    }

    private void loseBed() {
        if (this.bedId != null && this.level() instanceof ServerLevel level) {
            CoachBeds.get(level.getServer()).lose(this.bedId, this);
        }
    }

    public static boolean bedSpawns(ServerLevel level, BlockPos pos) {
        return level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos).canSetSpawn(level);
    }

    private void claimBed(ServerPlayer player, ServerLevel level) {
        ItemStack setup = this.setupStack();
        if (setup.isEmpty() || !bedSpawns(level, this.blockPosition())) {
            return;
        }
        CoachBeds beds = CoachBeds.get(level.getServer());
        if (this.bedId == null || !beds.holds(this.bedId, this)) {
            this.bedId = UUID.randomUUID();
            HorseCartItem.setBedId(setup, this.bedId);
        }
        if (beds.claim(player.getUUID(), this.bedId, this)) {
            player.sendSystemMessage(Component.translatable("block.minecraft.set_spawn"));
        }
    }

    public @Nullable Vec3 wakeUpIn(ServerPlayer player, UUID bed) {
        ItemStack setup = this.setupStack();
        if (setup.isEmpty()) {
            return null;
        }
        if (!this.isPlaced()) {
            this.applyType(IHorseData.of(this.resolveHorse()).bh_getCartType());
        }
        this.mirrorSetup(setup);
        if (!bed.equals(this.bedId)) {
            return null;
        }
        Vec3 feet = this.wakeSpot(player, !this.isPlaced() && this.rolling());
        if (feet != null) {
            this.arrivals.put(player.getUUID(), new Arrival(this.position(), feet));
        }
        return feet;
    }

    private @Nullable Vec3 wakeSpot(ServerPlayer player, boolean moving) {
        List<Vec3> spots = new ArrayList<>();
        spots.add(this.bedsideStand());
        if (this.sleeper == null || !this.hasSleeper(this.sleeper)) {
            spots.add(moving ? 1 : 0, this.bedTop());
        }
        Vec3 door = Stagecoach.doorExit(this, player);
        if (door != null) {
            spots.add(door);
        }
        for (Vec3 spot : spots) {
            AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(spot);
            if (Stagecoach.clearExit(this, player, spot) && this.level().getBlockStates(box)
                    .noneMatch(state -> state.getFluidState().is(FluidTags.LAVA) || state.is(BlockTags.FIRE))) {
                return spot;
            }
        }
        return null;
    }

    private void tendArrivals(ServerLevel level) {
        var it = this.arrivals.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            Arrival arrival = entry.getValue();
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || !player.isAlive() || player.level() != level || player.isSpectator()
                    || player.isPassenger() || player.isSleeping() || ++arrival.age > ARRIVAL_TICKS) {
                it.remove();
                continue;
            }
            Vec3 feet = this.toLocal(player.position());
            boolean over = Stagecoach.overCabin(feet);
            boolean moved = this.position().distanceToSqr(arrival.from) > 1.0D;
            if (over && Stagecoach.aboveFloor(feet) && !Stagecoach.trapped(this, player)) {
                if (moved && !player.position().equals(arrival.stood) && ++arrival.aboard >= ABOARD_TICKS) {
                    it.remove();
                }
                arrival.stood = player.position();
                continue;
            }
            arrival.aboard = 0;
            if (player.position().subtract(arrival.stood).horizontalDistanceSqr() > 1.0D) {
                it.remove();
            } else if ((over || moved) && arrival.age % 5 == 0) {
                Vec3 spot = this.wakeSpot(player, moved);
                if (spot != null) {
                    player.teleportTo(spot.x, spot.y, spot.z);
                    player.resetFallDistance();
                    arrival.stood = spot;
                }
            }
        }
    }

    public int fitMask() {
        return this.entityData.get(DATA_FIT);
    }

    public DyeColor bedColor() {
        return DyeColor.byId(this.entityData.get(DATA_BED_COLOR));
    }

    public boolean fitted(int flag) {
        return (this.entityData.get(DATA_FIT) & flag) != 0;
    }

    void setFurnaceLit(boolean lit) {
        int fit = this.entityData.get(DATA_FIT);
        this.entityData.set(DATA_FIT, lit ? fit | FIT_FURNACE_LIT : fit & ~FIT_FURNACE_LIT);
    }

    public boolean cargoColumnOpen(int column) {
        return column < this.type().chestColumns() && this.hasChest();
    }

    public boolean hasCargo() {
        return this.hasChest();
    }

    private ItemStack fittingItem(CartType.Attachment slot) {
        ItemStack setup = this.setupStack();
        return setup.isEmpty() ? ItemStack.EMPTY : HorseCartItem.fitting(setup, slot);
    }

    private void fit(CartType.Attachment slot, ItemStack stack) {
        ItemStack setup = this.setupStack();
        if (setup.isEmpty()) {
            return;
        }
        List<Vec3> seats = this.type().isCoach() ? Stagecoach.seats(this) : List.of();
        if (slot == CartType.Attachment.LEFT && this.fitted(FIT_FURNACE) && !stack.is(Items.FURNACE)
                && this.level() instanceof ServerLevel level) {
            this.coachFurnace(level).dropAll(level, this.getX(), this.getY() + 1.0D, this.getZ());
            HorseCartItem.setFurnace(setup, new CompoundTag());
            this.furnace = null;
        }
        HorseCartItem.setFitting(setup, slot, stack);
        this.mirrorSetup(setup);
        this.checkSleeper();
        if (!seats.isEmpty()) {
            List<Vec3> remaining = Stagecoach.seats(this);
            List<Entity> riders = List.copyOf(this.getPassengers());
            for (int i = Math.min(riders.size(), seats.size()) - 1; i >= 0; i--) {
                if (!remaining.contains(seats.get(i))) {
                    this.setDown(riders.get(i));
                }
            }
        }
        if (!stack.isEmpty()) {
            this.playSound(SoundEvents.WOOD_PLACE, 1.0F, 1.0F);
        }
    }

    public boolean partHidden(int index) {
        return (this.entityData.get(DATA_HIDDEN) & (1 << index)) != 0;
    }

    private static boolean ownedBy(AbstractHorse horse, Player player) {
        UUID owner = IHorseData.of(horse).bh_getOwner();
        if (owner == null && horse.getOwnerReference() != null) {
            owner = horse.getOwnerReference().getUUID();
        }
        return player.getUUID().equals(owner);
    }

    public boolean shaded() {
        if (this.type().isCoach()) {
            return true;
        }
        List<CartType.Part> parts = this.type().parts();
        for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i).shades() && !this.partHidden(i)) {
                return true;
            }
        }
        return false;
    }

    public int pickup() {
        return this.entityData.get(DATA_PICKUP);
    }

    private void dropOverflowPassengers() {
        int seats = this.rearCapacity();
        List<Entity> riders = this.getPassengers();
        for (int i = riders.size() - 1; i >= seats; i--) {
            this.setDown(riders.get(i));
        }
    }

    private int rearCapacity() {
        if (this.type().isCoach()) {
            return Stagecoach.seats(this).size();
        }
        return this.type().rearSeats(this.hasChest());
    }

    public enum Refusal {
        DRAFT_ONLY("cart_size_draft_only", "draft"),
        RIDERS("cart_size_passengers", "riders"),
        PLOUGH("cart_size_plough", "plough"),
        CHEST("cart_size_chest_full", "chest"),
        BLOCKED("cart_size_blocked", "blocked"),
        PARTNER("cart_size_partner", "partner");

        private final String message;
        private final String label;

        Refusal(String message, String label) {
            this.message = message;
            this.label = label;
        }

        public Component message() {
            return Component.translatable("message.icys-better-horses." + this.message);
        }

        public Component label() {
            return Component.translatable("gui.icys-better-horses.cart.refuse." + this.label);
        }
    }

    public @Nullable Refusal switchRefusal(CartType type, @Nullable Container chest) {
        if (type == this.type()) {
            return null;
        }
        if (type.isLarge() && !this.isPlaced()) {
            AbstractHorse boundHorse = this.boundHorse();
            if (boundHorse == null || !IHorseData.of(boundHorse).bh_mayUseLargeCart()) {
                return Refusal.DRAFT_ONLY;
            }
        }
        if (this.type().isCoach() && !type.isCoach() && this.hasPartner()) {
            return Refusal.PARTNER;
        }
        if (this.getPassengers().size() > type.rearSeats(this.hasChest())) {
            return Refusal.RIDERS;
        }
        if (this.hasPlough() && !type.takesPlough()) {
            return Refusal.PLOUGH;
        }
        if (this.hasChest() && CartType.itemsOutside(chest, type)) {
            return Refusal.CHEST;
        }
        if (this.isPlaced()
                && !this.level().noCollision(this, boxFor(type, this.position(), this.getYRot()))) {
            return Refusal.BLOCKED;
        }
        return null;
    }

    public void switchType(ServerPlayer player, CartType type) {
        if (type == this.type() || !this.playerMayHandleCargo(player)) {
            return;
        }
        Refusal refusal = this.switchRefusal(type, this.chestContainer());
        if (refusal != null) {
            player.sendSystemMessage(refusal.message());
            return;
        }
        ItemStack setup = this.setupStack();
        if (setup.isEmpty()) {
            return;
        }
        HorseCartItem.setType(setup, type);
        AbstractHorse boundHorse = this.isPlaced() ? null : this.resolveHorse();
        if (boundHorse != null) {
            IHorseData.of(boundHorse).bh_syncCartType();
        }
        this.applyType(type);
        this.mirrorSetup(setup);
        this.playSound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 1.0F, 1.0F);
    }

    public void togglePart(int index) {
        List<CartType.Part> parts = this.type().parts();
        ItemStack setup = this.setupStack();
        if (index < 0 || index >= parts.size() || setup.isEmpty()) {
            return;
        }
        String key = parts.get(index).key();
        HorseCartItem.setPartHidden(setup, key, !HorseCartItem.partHidden(setup, key));
        this.mirrorSetup(setup);
        this.playSound(SoundEvents.WOOL_PLACE, 0.8F, 1.0F);
    }

    public void togglePickup(int flag) {
        ItemStack setup = this.setupStack();
        if (setup.isEmpty() || !BhConfig.cartPickupEnabled()) {
            return;
        }
        HorseCartItem.setPickup(setup, HorseCartItem.pickup(setup) ^ flag);
        this.mirrorSetup(setup);
    }

    public static HorseCartEntity preview(Level level, CartType type, boolean standing) {
        HorseCartEntity cart = new HorseCartEntity(ModEntities.HORSE_CART, level);
        cart.setId(-1);
        cart.entityData.set(DATA_PLACED, standing);
        cart.entityData.set(DATA_TYPE, type.ordinal());
        return cart;
    }

    public void dressPreview(boolean chest, boolean plough, int hidden, int fit, DyeColor bedColor) {
        this.entityData.set(DATA_FIT, fit);
        this.entityData.set(DATA_BED_COLOR, bedColor.getId());
        this.entityData.set(DATA_HAS_CHEST, chest);
        this.entityData.set(DATA_HAS_PLOW, plough);
        this.entityData.set(DATA_HIDDEN, hidden);
    }

    public static @Nullable HorseCartEntity place(ServerLevel level, Vec3 pos, float yaw, ItemStack stack) {
        HorseCartEntity cart = new HorseCartEntity(ModEntities.HORSE_CART, level);
        CartType stored = HorseCartItem.storedType(stack);
        cart.placedCart = stack.copyWithCount(1);
        HorseCartItem.setBedId(cart.placedCart, null);
        cart.entityData.set(DATA_PLACED, true);
        cart.entityData.set(DATA_TYPE, (stored == null ? CartType.BUGGY : stored).ordinal());
        cart.mirrorSetup(cart.placedCart);
        cart.setNoGravity(false);
        cart.setYRot(yaw);
        cart.setYBodyRot(yaw);
        cart.setYHeadRot(yaw);
        cart.setPos(pos.x, pos.y, pos.z);
        if (!level.noCollision(cart)) {
            return null;
        }
        if (!level.addFreshEntity(cart)) {
            return null;
        }
        cart.playSound(SoundEvents.WOOD_PLACE, 1.0F, 1.0F);
        return cart;
    }

    public static void strand(AbstractHorse horse) {
        if (!(horse.level() instanceof ServerLevel level)) {
            return;
        }
        IHorseData data = IHorseData.of(horse);
        SimpleContainer gear = data.bh_getGearContainer();
        ItemStack cartItem = gear.getItem(GearSlot.STABILIZER.ordinal());
        if (!cartItem.is(ModItems.HORSE_CART)) {
            return;
        }
        HorseCartEntity cart = data.bh_getCartEntity();
        boolean fresh = cart == null || cart.isRemoved() || cart.isPlaced();
        if (fresh) {
            cart = new HorseCartEntity(ModEntities.HORSE_CART, level);
            cart.setPos(horse.getX(), horse.getY(), horse.getZ());
            cart.setYRot(horse.yBodyRot);
            cart.setYBodyRot(horse.yBodyRot);
            cart.setYHeadRot(horse.yBodyRot);
        }
        cart.closeViewers();
        cart.closeStorage();
        cart.unloadPassengers();
        cart.saveCoachStorage(level);

        cart.placedCart = cartItem.copyWithCount(1);
        if (HorseCartItem.storedType(cart.placedCart) == null) {
            HorseCartItem.setType(cart.placedCart, data.bh_getCartType());
        }
        gear.setItem(GearSlot.STABILIZER.ordinal(), ItemStack.EMPTY);
        if (data.bh_hasCartChest()) {
            ItemStack chest = data.bh_getCartChestItem();
            cart.placedChestItem = chest.isEmpty() ? new ItemStack(Items.CHEST) : chest.copy();
            SimpleContainer from = data.bh_getCartChestContainer();
            for (int slot = 0; slot < Math.min(from.getContainerSize(), cart.placedChest.getContainerSize()); slot++) {
                cart.placedChest.setItem(slot, from.removeItemNoUpdate(slot));
            }
            data.bh_setCartChest(ItemStack.EMPTY);
        }
        if (data.bh_hasCartPlough()) {
            cart.placedPlow = data.bh_getCartPlough().copy();
            data.bh_setCartPlough(ItemStack.EMPTY);
        }
        data.bh_setCartId(null);

        cart.horse = null;
        cart.horseUuid = null;
        cart.entityData.set(DATA_HORSE_ID, -1);
        CartType stored = HorseCartItem.storedType(cart.placedCart);
        cart.entityData.set(DATA_TYPE, (stored == null ? CartType.BUGGY : stored).ordinal());
        cart.entityData.set(DATA_HAS_CHEST, !cart.placedChestItem.isEmpty());
        cart.entityData.set(DATA_HAS_PLOW, !cart.placedPlow.isEmpty());
        cart.entityData.set(DATA_ROLL_SPEED, 0.0F);
        cart.mirrorSetup(cart.placedCart);
        cart.setNoGravity(false);
        cart.entityData.set(DATA_PLACED, true);
        if (fresh) {
            level.addFreshEntity(cart);
        }
        IcysBetterHorses.LOGGER.info("[cart] horse {} let go of its cart, left it standing at {}",
                horse.getUUID(), cart.blockPosition());
    }

    public void detach(ServerPlayer player) {
        AbstractHorse lead = this.isPlaced() ? null : this.resolveHorse();
        if (lead == null || IHorseData.of(lead).bh_getCartEntity() != this || !this.playerMayHandleCargo(player)) {
            return;
        }
        AbstractHorse mate = this.partner;
        for (Entity rider : List.copyOf(lead.getPassengers())) {
            if (rider instanceof Player) {
                rider.stopRiding();
            }
        }
        strand(lead);
        letWander(lead);
        if (mate != null) {
            this.releasePartner(this.placedCart);
            letWander(mate);
        }
        this.playSound(SoundEvents.LEAD_BREAK, 1.0F, 1.0F);
    }

    private static void letWander(AbstractHorse horse) {
        IHorseData data = IHorseData.of(horse);
        data.bh_setWanderCenter(horse.blockPosition());
        data.bh_setCommand(BhContent.COMMAND_WANDER.key());
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.HORSE_CART);
    }

    public static @Nullable HorseCartEntity spawnFor(AbstractHorse horse) {
        if (!(horse.level() instanceof ServerLevel level)) {
            return null;
        }
        if (IHorseData.of(horse).bh_getCartId() == null) {
            HorseCartItem.setBedId(IHorseData.of(horse).bh_getGearContainer().getItem(GearSlot.STABILIZER.ordinal()), null);
        }
        HorseCartEntity cart = new HorseCartEntity(ModEntities.HORSE_CART, level);
        cart.entityData.set(DATA_TYPE, IHorseData.of(horse).bh_getCartType().ordinal());
        cart.bindTo(horse);
        cart.followHorse(horse);
        return level.addFreshEntity(cart) ? cart : null;
    }

    public void bindTo(AbstractHorse boundHorse) {
        this.horse = boundHorse;
        this.horseUuid = boundHorse.getUUID();
        this.horseGeneration = IHorseData.of(boundHorse).bh_getGeneration();
        this.entityData.set(DATA_HORSE_ID, boundHorse.getId());
        IHorseData.of(boundHorse).bh_setCartId(this.getUUID());
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            AbstractHorse boundHorse = this.clientHorse();
            if (boundHorse != null) {
                this.glueToHorse(boundHorse);
            } else {
                this.gluedAt = null;
                if (this.isPlaced()) {
                    this.slackYawO = this.slackYaw;
                    this.tiltO = this.tilt;
                    this.tilt *= STRAND_SETTLE;
                    this.liftO = this.lift;
                    this.lift *= STRAND_SETTLE;
                }
            }
            this.updateClientSpeed();
            int partnerId = this.entityData.get(DATA_PARTNER_ID);
            if (partnerId != -1) {
                CLIENT_PARTNERS.put(partnerId, new long[]{this.level().getGameTime(), this.getId()});
            }
            return;
        }

        if (this.isPlaced()) {
            this.settleOnGround();
            this.updateViewers();
            this.coachTick(null);
            return;
        }

        if (this.horseUuid != null && this.horseGeneration >= 0
                && this.horseGeneration < HorseTracker.getGeneration(this.horseUuid)) {
            this.closeViewers();
            this.discard();
            return;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        if (boundHorse == null && this.horseUuid != null) {
            this.closeViewers();
            var last = HorseTracker.getLastKnownPosition(this.horseUuid);
            Entity loaded = ((ServerLevel) this.level()).getEntityInAnyDimension(this.horseUuid);
            RemovalReason reason = this.horse == null ? null : this.horse.getRemovalReason();
            if (loaded != null ? loaded.level() != this.level()
                    : reason != null && (reason.shouldDestroy() || reason == RemovalReason.CHANGED_DIMENSION)
                    || last != null && !last.dimension().equals(this.level().dimension())) {
                this.discard();
            }
            return;
        }
        if (boundHorse == null || !boundHorse.isAlive() || boundHorse.isRemoved()
                || !IHorseData.of(boundHorse).bh_hasCartGear()) {
            this.closeViewers();
            this.discard();
            return;
        }
        IHorseData data = IHorseData.of(boundHorse);
        UUID cartId = data.bh_getCartId();
        if (cartId != null && !getUUID().equals(cartId)) {
            if (level().getEntity(cartId) instanceof HorseCartEntity replacement) {
                for (Entity passenger : List.copyOf(getPassengers())) {
                    passenger.startRiding(replacement, true, true);
                }
            }
            this.closeViewers();
            this.discard();
            return;
        }
        this.horseGeneration = data.bh_getGeneration();
        this.followHorse(boundHorse);
        if (this.isPlaced()) {
            return;
        }
        this.updateRollSpeed();
        data.bh_setCartId(getUUID());
        this.entityData.set(DATA_HAS_CHEST, data.bh_hasCartChest());
        this.entityData.set(DATA_HAS_PLOW, data.bh_hasCartPlough());
        this.applyType(data.bh_getCartType());
        this.mirrorSetup(this.setupStack());
        this.tillGround();
        this.updateViewers();
        this.shiftBenchCargo(boundHorse);
        this.tryBoardNearbyMobs();
        this.tendPassengers();
        this.coachTick(boundHorse);
    }

    public static boolean isPartner(AbstractHorse horse) {
        long[] seen = CLIENT_PARTNERS.get(horse.getId());
        return seen != null && horse.level().getGameTime() - seen[0] < 10L;
    }

    public static @Nullable HorseCartEntity clientCoachOfPartner(AbstractHorse horse) {
        long[] seen = CLIENT_PARTNERS.get(horse.getId());
        if (seen == null || horse.level().getGameTime() - seen[0] >= 10L) {
            return null;
        }
        return horse.level().getEntity((int) seen[1]) instanceof HorseCartEntity cart ? cart : null;
    }

    public @Nullable AbstractHorse partnerHorse() {
        if (!this.level().isClientSide()) {
            return this.partner;
        }
        int id = this.entityData.get(DATA_PARTNER_ID);
        return id != -1 && this.level().getEntity(id) instanceof AbstractHorse found ? found : null;
    }

    public Vec3 partnerOffset(float leadYaw) {
        return new Vec3(2.0D * this.type().lateral(), 0.0D, 0.0D).yRot(-leadYaw * Mth.DEG_TO_RAD);
    }

    public Vec3 bedTop() {
        return this.toWorld(Stagecoach.BED_TOP);
    }

    public Vec3 renderBed(float partialTick, Vec3 offset) {
        Vec3 base = this.gluedRenderPosition(partialTick);
        if (base == null) {
            base = this.getPosition(partialTick);
        }
        return base.add(Stagecoach.BED_TOP.add(offset).add(0.0D, 0.01D, 0.0D)
                .xRot(this.renderTilt(partialTick) * Mth.DEG_TO_RAD)
                .yRot(-this.gluedRenderYaw(partialTick) * Mth.DEG_TO_RAD));
    }

    public Vec3 bedsideStand() {
        return this.toWorld(Stagecoach.BEDSIDE);
    }

    public boolean hasSleeper(LivingEntity player) {
        return this.sleeper == player && this.isAlive() && player.level() == this.level()
                && ((ICoachSleeper) player).bh_sleepingCoach() == this
                && this.type().isCoach() && this.fitted(FIT_BED) && (this.isPlaced() || !this.rolling())
                && player.distanceToSqr(this.bedTop()) < 1.0D;
    }

    private void checkSleeper() {
        ServerPlayer player = this.sleeper;
        if (player == null) {
            return;
        }
        if (!player.isAlive() || player.isRemoved() || ((ICoachSleeper) player).bh_sleepingCoach() != this) {
            this.sleeper = null;
        } else if (!this.hasSleeper(player)) {
            player.stopSleeping();
        }
    }

    public void wakeSleeper(LivingEntity player) {
        if (this.sleeper != player) {
            return;
        }
        this.sleeper = null;
        if (player.isRemoved() || player.level() != this.level() || player.distanceToSqr(this.bedTop()) >= 1.0D) {
            return;
        }
        Vec3 stand = this.bedsideStand();
        if (!Stagecoach.clearExit(this, player, stand)) {
            stand = Stagecoach.doorExit(this, player);
        }
        if (stand != null) {
            player.setPos(stand.x, stand.y, stand.z);
        }
    }

    private void coachTick(@Nullable AbstractHorse lead) {
        if (!(this.level() instanceof ServerLevel level) || !this.type().isCoach()) {
            return;
        }
        this.checkSleeper();
        if (this.bedId != null) {
            CoachBeds.get(level.getServer()).moved(this.bedId, this);
        }
        this.tendArrivals(level);
        if (this.fitted(FIT_FURNACE)) {
            CoachFurnace oven = this.coachFurnace(level);
            oven.tick(level);
            this.setFurnaceLit(oven.lit());
            if (oven.takeDirty() || oven.lit() && ++this.furnaceSaveTicks >= FURNACE_SAVE_TICKS) {
                this.furnaceSaveTicks = 0;
                this.saveFurnace(level);
            }
        }
        this.tendPartner(level, lead);
        this.tendStorage(level);
        this.tendLantern(level);
        this.tendTrapped();
    }

    private void tendTrapped() {
        Map<Integer, Integer> next = new HashMap<>();
        for (ServerPlayer player : this.level().getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(0.5D),
                p -> p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.isSleeping()
                        && !this.arrivals.containsKey(p.getUUID()) && Stagecoach.trapped(this, p))) {
            int since = this.stuck.getOrDefault(player.getId(), this.tickCount);
            if (this.tickCount - since >= STUCK_TICKS) {
                Vec3 exit = Stagecoach.doorExit(this, player);
                if (exit != null) {
                    player.teleportTo(exit.x, exit.y, exit.z);
                    player.resetFallDistance();
                    continue;
                }
            }
            next.put(player.getId(), since);
        }
        this.stuck = next;
    }

    private void tendLantern(ServerLevel level) {
        BlockPos spot = BlockPos.containing(this.toWorld(Stagecoach.LANTERN));
        if (spot.equals(this.lanternLight)) {
            return;
        }
        this.clearLantern(level);
        if (level.getBlockState(spot).isAir()) {
            level.setBlock(spot, Blocks.LIGHT.defaultBlockState(), Block.UPDATE_ALL);
            this.lanternLight = spot;
        }
    }

    private void clearLantern(ServerLevel level) {
        if (this.lanternLight != null && level.getBlockState(this.lanternLight).is(Blocks.LIGHT)) {
            level.setBlock(this.lanternLight, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        this.lanternLight = null;
    }

    @Override
    public void onRemoval(RemovalReason reason) {
        this.checkSleeper();
        if (this.level() instanceof ServerLevel level) {
            if (this.isPlaced() && reason.shouldDestroy()) {
                this.loseBed();
            } else if (this.bedId != null && reason == RemovalReason.UNLOADED_TO_CHUNK) {
                CoachBeds.get(level.getServer()).moved(this.bedId, this);
            }
        }
        if (this.level() instanceof ServerLevel level && this.lanternLight != null
                && (reason.shouldDestroy() || reason == RemovalReason.DISCARDED)) {
            this.clearLantern(level);
        }
        super.onRemoval(reason);
    }

    private void tendStorage(ServerLevel level) {
        int open = 0;
        var it = this.storageViewers.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            if (entry.getKey().containerMenu != entry.getValue().menu() || entry.getKey().isRemoved()) {
                it.remove();
            } else {
                open |= entry.getValue().part();
            }
        }
        int was = this.openBits() & Stagecoach.STORAGE_BITS;
        if (open != was) {
            boolean opening = Integer.bitCount(open) > Integer.bitCount(was);
            this.playSound(opening ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, 0.6F, 1.0F);
        }
        this.entityData.set(DATA_OPEN, open | this.doorBits);
        this.saveCoachChests(level);
    }

    private void saveCoachStorage(ServerLevel level) {
        this.saveFurnace(level);
        this.saveCoachChests(level);
    }

    private void saveCoachChests(ServerLevel level) {
        ItemStack setup = this.setupStack();
        if (setup.isEmpty()) {
            return;
        }
        for (boolean left : new boolean[]{true, false}) {
            CoachChest chest = left ? this.leftChest : this.rightChest;
            if (chest != null && chest.takeDirty()) {
                HorseCartItem.setChest(setup, left, CoachItems.save(chest, level.registryAccess()));
            }
        }
    }

    public int openBits() {
        return this.entityData.get(DATA_OPEN);
    }

    public boolean hasPartner() {
        return this.entityData.get(DATA_PARTNER_ID) != -1;
    }

    void toggleDoor(int bit) {
        this.doorBits ^= bit;
        this.entityData.set(DATA_OPEN, (this.openBits() & Stagecoach.STORAGE_BITS) | this.doorBits);
        boolean open = (this.doorBits & bit) != 0;
        this.playSound(open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE, 1.0F, 1.0F);
    }

    void watchStorage(ServerPlayer player, int part) {
        this.storageViewers.put(player, new StorageView(part, player.containerMenu));
    }

    boolean playerMayUseStorage(Player player) {
        return this.playerMayHandleCargo(player);
    }

    @Nullable Container drawerView() {
        SimpleContainer cargo = this.chestContainer();
        if (cargo == null || !this.hasChest()) {
            return null;
        }
        if (this.drawers == null || this.drawers.cargo != cargo) {
            this.drawers = new DrawerView(cargo);
        }
        return this.drawers;
    }

    @Nullable Container coachChest(boolean left) {
        if (!this.fitted(left ? FIT_LEFT_CHEST : FIT_RIGHT_CHEST)) {
            return null;
        }
        CoachChest chest = left ? this.leftChest : this.rightChest;
        if (chest == null) {
            chest = new CoachChest(left);
            ItemStack setup = this.setupStack();
            if (!setup.isEmpty()) {
                CoachItems.load(HorseCartItem.chest(setup, left), chest, this.registryAccess());
            }
            chest.takeDirty();
            if (left) {
                this.leftChest = chest;
            } else {
                this.rightChest = chest;
            }
        }
        return chest;
    }

    public boolean coachChestEmpty(boolean left) {
        Container chest = this.coachChest(left);
        return chest == null || chest.isEmpty();
    }

    boolean takeReins(Player player) {
        AbstractHorse boundHorse = this.resolveHorse();
        if (boundHorse == null) {
            return false;
        }
        boolean room = boundHorse.getPassengers().size() < BhHorseSteering.bh_seatCount(IHorseData.of(boundHorse));
        if (room && this.playerMayTakeBench(boundHorse, player)) {
            IHorseData.of(boundHorse).bh_ridePlayer(player);
            return player.getVehicle() == boundHorse;
        }
        return false;
    }

    boolean takeRearSeat(Player player) {
        if (!this.rearSeatsFree()) {
            return false;
        }
        return player.startRiding(this);
    }

    public boolean collidesWith(Entity entity) {
        if (entity == this || entity instanceof HorseCartEntity) {
            return false;
        }
        AbstractHorse lead = this.boundHorse();
        Entity vehicle = entity.getVehicle();
        if (entity == lead || vehicle == this || lead != null && vehicle == lead) {
            return false;
        }
        int mate = this.entityData.get(DATA_PARTNER_ID);
        return mate == -1 || entity.getId() != mate && (vehicle == null || vehicle.getId() != mate);
    }

    public List<AABB> coachPieces() {
        int key = this.fitMask() << 8 | this.openBits();
        if (this.pieces == null || key != this.piecesKey || this.piecesX != this.getX() || this.piecesY != this.getY()
                || this.piecesZ != this.getZ() || this.piecesYaw != this.getYRot()) {
            this.pieces = Stagecoach.worldPieces(this, Stagecoach.solids(this));
            this.piecesKey = key;
            this.piecesX = this.getX();
            this.piecesY = this.getY();
            this.piecesZ = this.getZ();
            this.piecesYaw = this.getYRot();
        }
        return this.pieces;
    }

    public static @Nullable HorseCartEntity coachOfPartner(AbstractHorse horse) {
        HorseCartEntity cart = SERVER_PARTNERS.get(horse.getUUID());
        if (cart == null || cart.isRemoved() || cart.partner != horse) {
            return null;
        }
        return cart;
    }

    public void unhitchPartner() {
        ItemStack setup = this.setupStack();
        if (!setup.isEmpty()) {
            this.releasePartner(setup);
            this.playSound(SoundEvents.LEAD_UNTIED, 1.0F, 1.0F);
        }
    }

    private final class CoachChest extends SimpleContainer {
        private final boolean left;
        private boolean dirty;

        CoachChest(boolean left) {
            super(Stagecoach.CHEST_ROWS * 9);
            this.left = left;
        }

        boolean takeDirty() {
            boolean was = this.dirty;
            this.dirty = false;
            return was;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            this.dirty = true;
        }

        @Override
        public boolean stillValid(Player player) {
            return isAlive() && fitted(this.left ? FIT_LEFT_CHEST : FIT_RIGHT_CHEST)
                    && player.distanceToSqr(HorseCartEntity.this) < STORAGE_REACH * STORAGE_REACH;
        }
    }

    private final class DrawerView implements Container {
        private final SimpleContainer cargo;

        DrawerView(SimpleContainer cargo) {
            this.cargo = cargo;
        }

        private int map(int slot) {
            return (slot / Stagecoach.DRAWER_COLUMNS) * CartType.CHEST_COLUMNS + slot % Stagecoach.DRAWER_COLUMNS;
        }

        @Override
        public int getContainerSize() {
            return Stagecoach.DRAWER_ROWS * Stagecoach.DRAWER_COLUMNS;
        }

        @Override
        public boolean isEmpty() {
            for (int slot = 0; slot < this.getContainerSize(); slot++) {
                if (!this.getItem(slot).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return this.cargo.getItem(this.map(slot));
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return this.cargo.removeItem(this.map(slot), amount);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return this.cargo.removeItemNoUpdate(this.map(slot));
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            this.cargo.setItem(this.map(slot), stack);
        }

        @Override
        public void setChanged() {
            this.cargo.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return isAlive() && hasChest() && this.cargo == chestContainer() && player.distanceToSqr(HorseCartEntity.this) < STORAGE_REACH * STORAGE_REACH;
        }

        @Override
        public void clearContent() {
            for (int slot = 0; slot < this.getContainerSize(); slot++) {
                this.setItem(slot, ItemStack.EMPTY);
            }
        }
    }

    CoachFurnace coachFurnace(ServerLevel level) {
        if (this.furnace == null) {
            this.furnace = new CoachFurnace(this);
            ItemStack setup = this.setupStack();
            if (!setup.isEmpty()) {
                this.furnace.load(HorseCartItem.furnace(setup), level.registryAccess());
            }
        }
        return this.furnace;
    }

    boolean hasFurnace(CoachFurnace furnace) {
        return this.type().isCoach() && this.fitted(FIT_FURNACE) && this.furnace == furnace;
    }

    private void saveFurnace(ServerLevel level) {
        ItemStack setup = this.setupStack();
        if (this.furnace != null && !setup.isEmpty()) {
            HorseCartItem.setFurnace(setup, this.furnace.save(level.registryAccess()));
        }
    }

    private void tendPartner(ServerLevel level, @Nullable AbstractHorse lead) {
        ItemStack setup = this.setupStack();
        UUID id = setup.isEmpty() ? null : HorseCartItem.partner(setup).orElse(null);
        if (id == null) {
            this.partner = null;
            this.entityData.set(DATA_PARTNER_ID, -1);
            return;
        }
        if (lead == null) {
            this.releasePartner(setup);
            return;
        }
        if (this.partner == null || !this.partner.getUUID().equals(id)) {
            this.partner = level.getEntity(id) instanceof AbstractHorse found ? found : null;
        }
        AbstractHorse mate = this.partner;
        if (mate == null) {
            this.entityData.set(DATA_PARTNER_ID, -1);
            return;
        }
        if (!mate.isAlive() || mate.isRemoved() || mate.isLeashed() || mate.isVehicle() || mate == lead
                || mate.distanceToSqr(lead) > PARTNER_REACH * PARTNER_REACH) {
            this.releasePartner(setup);
            return;
        }
        Vec3 spot = this.partnerSpot(mate, lead.position(), lead.yBodyRot);
        if (spot == null) {
            spot = lead.position().add(this.partnerOffset(lead.yBodyRot));
        }
        mate.setPos(spot.x, spot.y, spot.z);
        mate.setYRot(lead.getYRot());
        mate.setYBodyRot(lead.yBodyRot);
        mate.setYHeadRot(lead.yBodyRot);
        mate.setDeltaMovement(Vec3.ZERO);
        mate.getNavigation().stop();
        mate.resetFallDistance();
        this.entityData.set(DATA_PARTNER_ID, mate.getId());
        SERVER_PARTNERS.put(mate.getUUID(), this);
    }

    private @Nullable Vec3 partnerSpot(AbstractHorse mate, Vec3 hitch, float yaw) {
        Vec3 spot = hitch.add(this.partnerOffset(yaw));
        double step = mate.maxUpStep();
        for (double rise : new double[]{0.0D, step * 0.5D, step}) {
            Vec3 at = spot.add(0.0D, rise, 0.0D);
            if (this.level().noBlockCollision(mate, mate.getDimensions(mate.getPose()).makeBoundingBox(at))) {
                return at;
            }
        }
        return null;
    }

    private boolean partnerFits(Vec3 hitch, float yaw) {
        AbstractHorse mate = this.partnerHorse();
        if (mate == null || this.partnerSpot(mate, hitch, yaw) != null) {
            return true;
        }
        return !this.level().noBlockCollision(mate, mate.getBoundingBox());
    }

    private void releasePartner(ItemStack setup) {
        HorseCartItem.setPartner(setup, null);
        if (this.partner != null) {
            SERVER_PARTNERS.remove(this.partner.getUUID());
        }
        this.partner = null;
        this.entityData.set(DATA_PARTNER_ID, -1);
    }

    @Nullable AbstractHorse partnerCandidate(Player player) {
        AbstractHorse lead = this.boundHorse();
        if (lead == null || this.isPlaced() || this.entityData.get(DATA_PARTNER_ID) != -1) {
            return null;
        }
        List<AbstractHorse> led = this.level().getEntitiesOfClass(AbstractHorse.class,
                player.getBoundingBox().inflate(PARTNER_REACH),
                horse -> horse != lead && !horse.isBaby() && horse.isTamed() && horse.getLeashHolder() == player);
        return led.isEmpty() ? null : led.getFirst();
    }

    boolean hitchPartner(ServerPlayer player, AbstractHorse mate) {
        ItemStack setup = this.setupStack();
        if (setup.isEmpty() || HorseCartItem.partner(setup).isPresent()) {
            return false;
        }
        AbstractHorse lead = this.boundHorse();
        if (lead == null || !ownedBy(lead, player)) {
            player.sendSystemMessage(Component.translatable("message.icys-better-horses.partner_not_your_coach"));
            return true;
        }
        IHorseData mateData = IHorseData.of(mate);
        if (!ownedBy(mate, player)) {
            player.sendSystemMessage(Component.translatable(mateData.bh_getBreed().noun("message.icys-better-horses.partner_not_yours")));
            return true;
        }
        if (!mateData.bh_mayPullCart()) {
            player.sendSystemMessage(Component.translatable("message.icys-better-horses.partner_cant_pull", mate.getDisplayName()));
            return true;
        }
        mate.dropLeash();
        HorseCartItem.setPartner(setup, mate.getUUID());
        this.partner = mate;
        this.playSound(SoundEvents.LEAD_TIED, 1.0F, 1.0F);
        return true;
    }

    public static boolean ownerAboard(AbstractHorse horse) {
        IHorseData data = IHorseData.of(horse);
        HorseCartEntity cart = data.bh_getCartEntity();
        if (cart == null || !cart.type().isCoach() || !data.bh_isOwned()) {
            return false;
        }
        Player owner = horse.level().getPlayerByUUID(data.bh_getOwner());
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            return false;
        }
        Vec3 at = cart.toLocal(owner.position());
        return at.y > 0.0D && at.y < 6.0D && Stagecoach.overCabin(new Vec3(at.x, 0.0D, at.z));
    }

    Vec3 toLocal(Vec3 world) {
        double rad = this.getYRot() * Mth.DEG_TO_RAD;
        double dx = world.x - this.getX();
        double dz = world.z - this.getZ();
        return new Vec3(dx * Math.cos(rad) + dz * Math.sin(rad), world.y - this.getY(),
                -dx * Math.sin(rad) + dz * Math.cos(rad));
    }

    Vec3 toWorld(Vec3 local) {
        return this.position().add(local.yRot(-this.getYRot() * Mth.DEG_TO_RAD));
    }

    void sleepInBed(ServerPlayer player, ServerLevel level) {
        if (player.isSleeping()) {
            return;
        }
        if (level.isBrightOutside()) {
            player.sendOverlayMessage(Component.translatable("block.minecraft.bed.no_sleep"));
            return;
        }
        if (!this.isPlaced() && this.rolling()) {
            player.sendOverlayMessage(Component.translatable("message.icys-better-horses.coach_moving"));
            return;
        }
        if (this.sleeper != null && this.sleeper.isAlive() && this.sleeper.isSleeping() && this.hasSleeper(this.sleeper)) {
            player.sendOverlayMessage(Component.translatable("block.minecraft.bed.occupied"));
            return;
        }
        BlockPos pos = BlockPos.containing(this.bedTop());
        if (level.getBlockState(pos).getBlock() instanceof BedBlock) {
            return;
        }
        if (!level.getEntitiesOfClass(Monster.class, new AABB(pos).inflate(8.0D, 5.0D, 8.0D),
                monster -> monster.isPreventingPlayerRest(level, player)).isEmpty()) {
            player.sendOverlayMessage(Component.translatable("block.minecraft.bed.not_safe"));
            return;
        }
        player.stopRiding();
        this.sleeper = player;
        ((ICoachSleeper) player).bh_sleepInCoach(this, pos);
        level.updateSleepingPlayerList();
        if (player.isSleeping()) {
            BhCriteria.fire(player, BhCriteria.COACH_SLEEP);
            this.claimBed(player, level);
        }
    }

    private void settleOnGround() {
        double surface = BhWaterline.surface(this.level(), this.getX(), this.getY(), this.getZ());
        if (!Double.isNaN(surface)) {
            double rise = Mth.clamp((surface - FLOAT_DRAFT - this.getY()) * FLOAT_EASE, -MAX_FLOAT_SPEED, MAX_FLOAT_SPEED);
            this.setDeltaMovement(0.0D, rise, 0.0D);
            this.move(MoverType.SELF, this.getDeltaMovement());
            return;
        }
        if (this.onGround()) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        this.setDeltaMovement(0.0D, Math.max(this.getDeltaMovement().y - 0.04D, -0.5D), 0.0D);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    private void tendPassengers() {
        for (Entity passenger : this.getPassengers()) {
            setSeatedPose(passenger, true);
            disarmPassenger(passenger);
        }
        for (Entity passenger : this.benchCargo()) {
            setSeatedPose(passenger, true);
            disarmPassenger(passenger);
        }
    }

    private static void disarmPassenger(Entity passenger) {
        if (!(passenger instanceof Mob mob)) {
            return;
        }
        mob.setTarget(null);
        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }

    public void unloadPassengers() {
        this.cargoRestoreDeadline = 0;
        for (Entity passenger : List.copyOf(this.getPassengers())) {
            this.setDown(passenger);
        }
        for (Entity passenger : List.copyOf(this.benchCargo())) {
            this.setDown(passenger);
        }
    }

    public void releaseFollowersOf(Player owner) {
        List<Entity> riders = new ArrayList<>(this.getPassengers());
        riders.addAll(this.benchCargo());
        for (Entity rider : riders) {
            if (rider != owner && rider.getType().builtInRegistryHolder().is(BhRiderSeat.SELF_SEATED)
                    && rider instanceof OwnableEntity pet && pet.getOwnerReference() != null && owner.getUUID().equals(pet.getOwnerReference().getUUID())) {
                this.setDown(rider);
            }
        }
    }

    private void shiftBenchCargo(AbstractHorse boundHorse) {
        List<Entity> cargo = this.benchCargo();
        if (cargo.isEmpty() || boundHorse.getPassengers().stream().anyMatch(rider -> rider instanceof Player)) {
            return;
        }
        for (Entity passenger : List.copyOf(cargo)) {
            if (this.rearSeatsFree() && this.canCarry(passenger)
                    && !passenger.getType().builtInRegistryHolder().is(BhRiderSeat.SELF_SEATED)) {
                passenger.stopRiding();
                passenger.startRiding(this, true, true);
            } else {
                this.setDown(passenger);
            }
        }
    }

    public static void dropBenchCargo(AbstractHorse horse) {
        for (Entity passenger : List.copyOf(horse.getPassengers())) {
            if (!(passenger instanceof Player) && isCarriableCargo(passenger)) {
                passenger.stopRiding();
                setSeatedPose(passenger, false);
            }
        }
    }

    public void setDown(Entity passenger) {
        if (this.type().isCoach()) {
            Vec3 exit = Stagecoach.doorExit(this, passenger);
            passenger.stopRiding();
            setSeatedPose(passenger, false);
            if (exit != null) {
                passenger.teleportTo(exit.x, exit.y, exit.z);
                passenger.resetFallDistance();
            }
            return;
        }
        passenger.stopRiding();
        setSeatedPose(passenger, false);
        Vec3 beside = this.position().add(
                new Vec3(this.getBbWidth() * 0.5D + 0.6D, 0.0D, 0.0D)
                        .yRot(-this.getYRot() * ((float) Math.PI / 180.0F)));
        passenger.teleportTo(beside.x, this.getY(), beside.z);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (this.type().isCoach()) {
            Vec3 exit = Stagecoach.doorExit(this, passenger);
            if (exit != null) {
                return exit;
            }
            Vec3 stand = this.bedsideStand();
            if (Stagecoach.clearExit(this, passenger, stand)) {
                return stand;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    private boolean restoringCargo() {
        return this.tickCount <= this.cargoRestoreDeadline;
    }

    private static void setSeatedPose(Entity passenger, boolean seated) {
        if (passenger.getType().builtInRegistryHolder().is(BhRiderSeat.SELF_SEATED)) return;
        if (passenger instanceof TamableAnimal tamable) {
            tamable.setInSittingPose(seated || tamable.isOrderedToSit());
        } else if (passenger instanceof Fox fox) {
            fox.setSitting(seated);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide()) {
            setSeatedPose(passenger, false);
        }
    }

    private void updateRollSpeed() {
        double dx = this.getX() - this.prevX;
        double dz = this.getZ() - this.prevZ;
        this.prevX = this.getX();
        this.prevZ = this.getZ();

        if (this.tickCount <= 1) {
            return;
        }

        float speed = Math.round(Math.sqrt(dx * dx + dz * dz) * SPEED_SYNC_STEPS) / (float) SPEED_SYNC_STEPS;
        this.entityData.set(DATA_ROLL_SPEED, speed);
    }

    private boolean rolling() {
        return this.level().isClientSide() ? this.smoothedSpeed > STILL_SPEED : this.entityData.get(DATA_ROLL_SPEED) >= STILL_SPEED;
    }

    private void updateClientSpeed() {
        double instant = this.entityData.get(DATA_ROLL_SPEED);

        this.movingTicks = instant >= STILL_SPEED ? Math.min(this.movingTicks + 1, RESUME_TICKS) : 0;

        if (this.movingTicks >= RESUME_TICKS) {
            this.smoothedSpeed += (instant - this.smoothedSpeed) * SPEED_SMOOTHING_UP;
            this.coastFromSpeed = this.smoothedSpeed;
            this.coastTicks = 0;
            return;
        }

        if (this.coastTicks < STOP_RAMP_TICKS) {
            this.coastTicks++;
        }
        this.smoothedSpeed = this.coastTicks >= STOP_RAMP_TICKS
                ? 0.0D
                : this.coastFromSpeed * (1.0D - (double) this.coastTicks / STOP_RAMP_TICKS);
    }

    private void followHorse(AbstractHorse boundHorse) {
        Vec3 hitch = boundHorse.position();
        float yaw = boundHorse.yBodyRot;
        Vec3 target = cartPosFor(hitch.x, hitch.y, hitch.z, yaw);
        this.settle(boundHorse, target);
        Vec3 next = target.add(0.0D, this.lift, 0.0D);
        if (this.type().isCoach() && this.towPos != null) {
            boolean sweep = this.position().distanceToSqr(next) < 100.0D;
            if (!Stagecoach.towClear(this, this.position(), this.getYRot(), next, this.slackYaw, sweep)
                    || !this.partnerFits(hitch, yaw)) {
                this.slackYaw = this.slackYawO;
                this.tilt = this.tiltO;
                this.lift = this.liftO;
                if (sweep) {
                    this.stopTow(boundHorse);
                } else if (!this.level().isClientSide()) {
                    strand(boundHorse);
                }
                return;
            }
        }
        this.towPos = hitch;
        this.towYaw = yaw;
        this.setYRot(this.slackYaw);
        this.setYBodyRot(this.slackYaw);
        this.setYHeadRot(this.slackYaw);

        this.setPos(next.x, next.y, next.z);
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void stopTow(AbstractHorse lead) {
        if (this.level().isClientSide() && !lead.isLocalInstanceAuthoritative()) {
            return;
        }
        Vec3 hitch = this.towPos;
        if (hitch == null) {
            return;
        }
        boolean moved = lead.position().distanceToSqr(hitch) > 1.0E-8D;
        if (moved) {
            lead.setPos(hitch.x, hitch.y, hitch.z);
        }
        lead.setDeltaMovement(Vec3.ZERO);
        lead.setYBodyRot(this.towYaw);
        for (Entity rider : lead.getPassengers()) {
            lead.positionRider(rider);
        }
        if (moved && lead.getControllingPassenger() instanceof ServerPlayer player) {
            player.connection.send(ClientboundMoveVehiclePacket.fromEntity(lead));
        }
    }

    public boolean canTowAt(Vec3 hitch, float yaw) {
        Vec3 at = this.cartPosFor(hitch.x, hitch.y, hitch.z, yaw);
        AbstractHorse mate = this.partnerHorse();
        return Stagecoach.towClear(this, at, yaw, at, yaw, false)
                && !this.level().containsAnyLiquid(boxFor(this.type(), at, yaw))
                && (mate == null || this.partnerSpot(mate, hitch, yaw) != null);
    }

    public void followTeleport(AbstractHorse boundHorse) {
        this.ejectPassengers();
        this.settled = false;
        this.towPos = null;
        this.teleportTo(boundHorse.getX(), boundHorse.getY(), boundHorse.getZ());
        this.followHorse(boundHorse);
    }

    private void settle(AbstractHorse boundHorse, Vec3 hitch) {
        float horseYaw = boundHorse.yBodyRot + YAW_OFFSET;
        if (!this.settled) {
            this.settled = true;
            this.slackYaw = horseYaw;
            this.tilt = 0.0F;
            this.lift = 0.0F;
        }
        this.slackYawO = this.slackYaw;
        this.tiltO = this.tilt;
        this.liftO = this.lift;

        this.slackYaw += Mth.wrapDegrees(horseYaw - this.slackYaw) * SLACK_CATCHUP;
        float lag = Mth.wrapDegrees(horseYaw - this.slackYaw);
        if (Math.abs(lag) > MAX_SLACK) {
            this.slackYaw = horseYaw - Math.copySign(MAX_SLACK, lag);
        }

        boolean swimming = boundHorse.isInWater() && !boundHorse.onGround() && !SwimBoost.sinks(boundHorse);
        double surface = swimming ? BhWaterline.surface(this.level(), hitch.x, hitch.y, hitch.z) : Double.NaN;
        float floatTarget = Double.isNaN(surface) ? 0.0F : (float) Math.max(0.0D, surface - FLOAT_DRAFT - hitch.y);
        this.lift += (floatTarget - this.lift) * FLOAT_EASE;

        if (swimming || boundHorse.onGround()) {
            float target = swimming ? 0.0F : this.groundTilt(hitch);
            this.tilt += Mth.clamp((target - this.tilt) * TILT_EASE, -MAX_TILT_STEP, MAX_TILT_STEP);
        }
    }

    private float groundTilt(Vec3 hitch) {
        double behind = this.type().axleBehind();
        float rad = -this.slackYaw * Mth.DEG_TO_RAD;
        double ground = Math.max(
                this.groundBelow(hitch.add(new Vec3(-WHEEL_SIDE, 0.0D, -behind).yRot(rad))),
                this.groundBelow(hitch.add(new Vec3(WHEEL_SIDE, 0.0D, -behind).yRot(rad))));
        float angle = (float) Math.toDegrees(Math.atan2(hitch.y - ground, behind));
        return Mth.clamp(angle, -MAX_TILT, MAX_TILT);
    }

    private double groundBelow(Vec3 wheel) {
        Vec3 top = new Vec3(wheel.x, wheel.y + PROBE_UP, wheel.z);
        Vec3 bottom = new Vec3(wheel.x, wheel.y - PROBE_DOWN, wheel.z);
        BlockHitResult hit = this.level().clip(new ClipContext(top, bottom,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return hit.getType() == HitResult.Type.MISS ? bottom.y : hit.getLocation().y;
    }

    private void glueToHorse(AbstractHorse boundHorse) {
        InterpolationHandler interpolation = this.getInterpolation();
        if (interpolation != null) {
            interpolation.cancel();
        }

        if (this.type().isCoach() && this.gluedAt != null) {
            this.setPos(this.gluedAt);
        }
        Vec3 last = this.position();
        this.followHorse(boundHorse);
        this.gluedAt = this.position();
        IHorseData.of(boundHorse).bh_bindCartEntity(this);

        Vec3 previous = this.type().isCoach() ? last
                : cartPosFor(boundHorse.xo, boundHorse.yo + this.liftO, boundHorse.zo, boundHorse.yBodyRotO);
        this.xo = previous.x;
        this.yo = previous.y;
        this.zo = previous.z;
        this.yRotO = this.slackYawO;
    }

    private Vec3 cartPosFor(double horseX, double horseY, double horseZ, float horseYaw) {
        double rad = Math.toRadians(horseYaw);
        double lateral = this.type().lateral();
        return new Vec3(
                horseX - Math.sin(rad) * FOLLOW_OFFSET + Math.cos(rad) * lateral,
                horseY,
                horseZ + Math.cos(rad) * FOLLOW_OFFSET + Math.sin(rad) * lateral);
    }

    public @Nullable Vec3 gluedRenderPosition(float partialTick) {
        AbstractHorse boundHorse = this.clientHorse();
        if (boundHorse == null) {
            return null;
        }
        if (this.type().isCoach()) {
            return this.getPosition(partialTick);
        }
        Vec3 horsePos = boundHorse.getPosition(partialTick);
        return cartPosFor(horsePos.x, horsePos.y + this.renderLift(partialTick), horsePos.z,
                renderBodyYaw(boundHorse, partialTick));
    }

    public float gluedRenderYaw(float partialTick) {
        return this.settled ? Mth.rotLerp(partialTick, this.slackYawO, this.slackYaw) : this.getYRot();
    }

    public float renderTilt(float partialTick) {
        return Mth.lerp(partialTick, this.tiltO, this.tilt);
    }

    public void recordBed(float bounce, float rock) {
        this.bedBounce = bounce;
        this.bedRock = rock;
    }

    public float bedBounce() {
        return this.bedBounce;
    }

    public float bedRock() {
        return this.bedRock;
    }

    public float renderLift(float partialTick) {
        return Mth.lerp(partialTick, this.liftO, this.lift);
    }

    private static float renderBodyYaw(AbstractHorse boundHorse, float partialTick) {
        return Mth.rotLerp(partialTick, boundHorse.yBodyRotO, boundHorse.yBodyRot);
    }

    private @Nullable AbstractHorse resolveHorse() {
        if (this.horse != null && this.horse.level() == this.level() && this.horse.isAlive() && !this.horse.isRemoved()) {
            return this.horse;
        }
        if (this.horseUuid != null && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getEntity(this.horseUuid) instanceof AbstractHorse resolved) {
            this.horse = resolved;
            this.entityData.set(DATA_HORSE_ID, resolved.getId());
            return resolved;
        }
        return null;
    }

    private @Nullable AbstractHorse clientHorse() {
        int id = this.entityData.get(DATA_HORSE_ID);
        return id != -1 && this.level().getEntity(id) instanceof AbstractHorse boundHorse
                ? boundHorse
                : null;
    }

    public @Nullable AbstractHorse boundHorse() {
        return this.level().isClientSide() ? this.clientHorse() : this.horse;
    }

    public static Vec3 benchSeatOffset(AbstractHorse boundHorse, int seatIndex) {
        HorseCartEntity cart = IHorseData.of(boundHorse).bh_getCartEntity();
        return cart != null && cart.settled && !cart.isRemoved()
                ? benchSeatOffset(boundHorse, seatIndex, cart.slackYaw, cart.tilt, cart.lift)
                : benchSeatOffset(boundHorse, seatIndex, boundHorse.yBodyRot, 0.0F, 0.0F);
    }

    public static Vec3 benchSeatOffset(AbstractHorse boundHorse, int seatIndex, float cartYaw, float cartTilt,
                                       float cartLift) {
        double side = benchShared(boundHorse) ? (seatIndex <= 0 ? -SEAT_SIDE : SEAT_SIDE) : 0.0D;
        CartType type = IHorseData.of(boundHorse).bh_getCartType();
        return new Vec3(side + type.lateral(), type.benchHeight(), FOLLOW_OFFSET - type.benchBehind())
                .xRot(cartTilt * Mth.DEG_TO_RAD)
                .yRot(-cartYaw * ((float) Math.PI / 180.0F))
                .add(0.0D, cartLift, 0.0D);
    }

    private static boolean benchShared(AbstractHorse boundHorse) {
        return boundHorse.getPassengers().size() > 1;
    }

    public Vec3 renderSeat(Entity passenger, float partialTick) {
        float yaw = this.gluedRenderYaw(partialTick);
        float cartTilt = this.renderTilt(partialTick);
        Vec3 riding = passenger.getVehicle() == null ? Vec3.ZERO : passenger.getVehicleAttachmentPoint(passenger.getVehicle());
        if (this.hasPassenger(passenger)) {
            Vec3 base = this.gluedRenderPosition(partialTick);
            if (base == null) {
                base = this.getPosition(partialTick);
            }
            return base.add(this.carriageSeatOffset(Math.max(0, this.getPassengers().indexOf(passenger)), yaw, cartTilt))
                    .subtract(riding);
        }
        AbstractHorse boundHorse = this.clientHorse();
        if (boundHorse == null) {
            return passenger.getPosition(partialTick);
        }
        Vec3 seat = benchSeatOffset(boundHorse, BhHorseSteering.benchSeatIndex(boundHorse, passenger),
                yaw, cartTilt, this.renderLift(partialTick));
        return boundHorse.getPosition(partialTick).add(seat).subtract(riding);
    }

    private Vec3 carriageSeatOffset(int seatIndex, float cartYaw) {
        return this.carriageSeatOffset(seatIndex, cartYaw, this.tilt);
    }

    private Vec3 carriageSeatOffset(int seatIndex, float cartYaw, float cartTilt) {
        CartType size = this.type();
        if (size.isCoach()) {
            List<Vec3> seats = Stagecoach.seats(this);
            Vec3 seat = seats.isEmpty() ? Vec3.ZERO : seats.get(Math.min(seatIndex, seats.size() - 1));
            return seat.xRot(cartTilt * Mth.DEG_TO_RAD).yRot(-cartYaw * ((float) Math.PI / 180.0F));
        }
        seatIndex += size.rearSeatCount() - this.rearCapacity();
        double side = seatIndex % 2 == 0 ? -REAR_SEAT_SIDE : REAR_SEAT_SIDE;
        double rowShift = seatIndex < 2 ? -size.rearRowSpacing() : size.rearRowSpacing();
        return new Vec3(side, size.rearSeatHeight(), -(size.rearSeatBehind() + rowShift))
                .xRot(cartTilt * Mth.DEG_TO_RAD)
                .yRot(-cartYaw * ((float) Math.PI / 180.0F));
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        int seatIndex = Math.max(0, this.getPassengers().indexOf(passenger));
        return this.carriageSeatOffset(seatIndex, this.getYRot());
    }

    private void boardFollowers() {
        if (!this.rearSeatsFree()) {
            return;
        }
        for (LivingEntity mob : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(FOLLOWER_BOARD_RANGE), this::followsRearRider)) {
            if (!this.rearSeatsFree()) {
                return;
            }
            if (!mob.isPassenger() && !mob.isVehicle() && mob.isAlive() && this.canCarry(mob)) {
                mob.startRiding(this, false, true);
            }
        }
    }

    private boolean followsRearRider(LivingEntity mob) {
        if (!mob.getType().builtInRegistryHolder().is(BhRiderSeat.SELF_SEATED) || !(mob instanceof OwnableEntity pet)
                || pet.getOwnerReference() == null
                || mob instanceof TamableAnimal tamable && tamable.isOrderedToSit()) {
            return false;
        }
        for (Entity rider : this.getPassengers()) {
            if (rider instanceof Player && rider.getUUID().equals(pet.getOwnerReference().getUUID())) {
                return true;
            }
        }
        return false;
    }

    private boolean canCarry(Entity candidate) {
        if (candidate instanceof Player) {
            return true;
        }
        if (candidate == this.boundHorse()) {
            return false;
        }
        return isCarriableCargo(candidate);
    }

    public static boolean isCarriableCargo(Entity candidate) {
        if (!(candidate instanceof LivingEntity)
                || candidate instanceof Player
                || candidate instanceof AbstractHorse
                || candidate.is(CARGO_BLOCKED)) {
            return false;
        }
        return candidate.is(CARGO_ALLOWED) || candidate.getBbWidth() < MAX_CARGO_WIDTH;
    }

    private AABB boardScanBox() {
        AABB bed = this.getBoundingBox();
        return new AABB(bed.minX, bed.minY, bed.minZ, bed.maxX, bed.minY + BOARD_SCAN_HEIGHT, bed.maxZ)
                .inflate(0.1D);
    }

    private static boolean wanted(LivingEntity mob, int pickup) {
        int kind;
        if (mob instanceof NeutralMob || mob.is(NEUTRAL)) {
            kind = PICKUP_NEUTRAL;
        } else if (mob instanceof Enemy) {
            kind = PICKUP_HOSTILE;
        } else {
            kind = PICKUP_PASSIVE;
        }
        return (pickup & kind) != 0;
    }

    private void tryBoardNearbyMobs() {
        this.boardFollowers();
        if (!BhConfig.cartPickupEnabled()) {
            return;
        }
        boolean restoring = this.restoringCargo();
        int pickup = this.pickup();
        if (!restoring && (pickup & PICKUP_ON) == 0) {
            return;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        if (!this.rearSeatsFree() && !this.benchSeatFree(boundHorse)) {
            return;
        }
        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, boardScanBox())) {
            if (!this.rearSeatsFree() && !this.benchSeatFree(boundHorse)) {
                break;
            }
            if (candidate instanceof Player
                    || candidate.isPassenger()
                    || candidate.isVehicle()
                    || !candidate.isAlive()
                    || !this.canCarry(candidate)
                    || !restoring && !wanted(candidate, pickup)) {
                continue;
            }
            if (this.rearSeatsFree()) {
                candidate.startRiding(this, restoring, true);
            } else {
                candidate.startRiding(boundHorse, false, true);
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hitLocation) {
        if (this.type().isCoach()) {
            return Stagecoach.interact(this, player, hand);
        }
        boolean clientSide = this.level().isClientSide();
        ItemStack held = player.getItemInHand(hand);

        if ((held.is(ItemTags.HOES) || held.is(ItemTags.SHOVELS))
                && !this.hasPlough() && this.type().takesPlough()) {
            if (clientSide) {
                return InteractionResult.SUCCESS;
            }
            return this.attachPlough(player, held) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (GearSlot.isStorageChest(held) && !this.hasChest()) {
            if (clientSide) {
                return InteractionResult.SUCCESS;
            }
            return this.attachChest(player, held) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (held.is(Items.SHEARS) && (this.hasPlough() || this.hasChest())) {
            if (clientSide) {
                return InteractionResult.SUCCESS;
            }
            if (this.hasPlough()) {
                this.shearPlough(player, hand);
            } else {
                this.shearChest(player, hand);
            }
            return InteractionResult.CONSUME;
        }

        if (player.isSecondaryUseActive()) {
            if (player instanceof ServerPlayer serverPlayer) {
                this.openMenu(serverPlayer);
            }
            return clientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        if (clientSide) {
            return this.clientHorse() != null ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        if (boundHorse == null) {
            return InteractionResult.PASS;
        }

        boolean benchHasRoom = boundHorse.getPassengers().size()
                < BhHorseSteering.bh_seatCount(IHorseData.of(boundHorse));
        if (benchHasRoom && this.playerMayTakeBench(boundHorse, player)) {
            IHorseData.of(boundHorse).bh_ridePlayer(player);
            if (player.getVehicle() == boundHorse) {
                return InteractionResult.CONSUME;
            }
        }
        if (this.rearSeatsFree()) {
            player.startRiding(this);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public boolean hasChest() {
        return this.entityData.get(DATA_HAS_CHEST);
    }

    public boolean hasPlough() {
        return this.entityData.get(DATA_HAS_PLOW);
    }

    public Container rig() {
        return this.rig;
    }

    private ItemStack chestItem() {
        if (this.isPlaced()) {
            return this.placedChestItem;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        return boundHorse == null ? ItemStack.EMPTY : IHorseData.of(boundHorse).bh_getCartChestItem();
    }

    private ItemStack ploughItem() {
        if (this.isPlaced()) {
            return this.placedPlow;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        return boundHorse == null ? ItemStack.EMPTY : IHorseData.of(boundHorse).bh_getCartPlough();
    }

    private void setPlough(ItemStack hoe) {
        if (this.isPlaced()) {
            this.placedPlow = hoe;
        } else {
            AbstractHorse boundHorse = this.resolveHorse();
            if (boundHorse != null) {
                IHorseData.of(boundHorse).bh_setCartPlough(hoe);
            }
        }
        this.entityData.set(DATA_HAS_PLOW, !hoe.isEmpty());
    }

    private void fitPlough(ItemStack hoe) {
        this.setPlough(hoe);
        if (!hoe.isEmpty()) {
            this.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 1.0F);
        }
    }

    private boolean attachPlough(Player player, ItemStack held) {
        if (!this.playerMayHandleCargo(player)) {
            return false;
        }
        this.fitPlough(held.copyWithCount(1));
        held.consume(1, player);
        return true;
    }

    private void shearPlough(Player player, InteractionHand hand) {
        if (!this.playerMayHandleCargo(player)) {
            return;
        }
        this.dropPlough();
        player.getItemInHand(hand).hurtAndBreak(1, player, hand);
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
    }

    private void dropPlough() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack hoe = this.ploughItem();
        if (hoe.isEmpty()) {
            return;
        }
        this.setPlough(ItemStack.EMPTY);
        this.spawnAtLocation(level, hoe);
    }

    private void tillGround() {
        if (!(this.level() instanceof ServerLevel level) || !this.hasPlough() || !this.type().takesPlough()) {
            return;
        }
        if (this.entityData.get(DATA_ROLL_SPEED) < STILL_SPEED) {
            return;
        }
        ItemStack tool = this.ploughItem();
        if (tool.isEmpty()) {
            return;
        }

        AbstractHorse boundHorse = this.resolveHorse();
        LivingEntity driver = boundHorse == null ? null : boundHorse.getControllingPassenger();

        float rad = -this.getYRot() * ((float) Math.PI / 180.0F);
        float pitch = this.tilt * Mth.DEG_TO_RAD;
        int turned = 0;
        for (int lane = -PLOW_HALF_WIDTH; lane <= PLOW_HALF_WIDTH; lane++) {
            Vec3 spot = this.position().add(new Vec3(lane, 0.0D, -PLOW_BEHIND).xRot(pitch).yRot(rad));
            BlockPos furrow = BlockPos.containing(spot).below();
            for (int y = PLOW_REACH; y >= -PLOW_REACH; y--) {
                BlockPos pos = furrow.above(y);
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || clearable(state)) continue;
                if (this.turnOver(level, pos, driver, tool)) turned++;
                break;
            }
        }
        if (turned == 0) {
            return;
        }

        this.playSound(tool.is(ItemTags.SHOVELS) ? SoundEvents.SHOVEL_FLATTEN : SoundEvents.HOE_TILL, 1.0F, 1.0F);
        tool.hurtAndBreak(turned, level, null, item -> {});
        if (tool.isEmpty()) {
            this.setPlough(ItemStack.EMPTY);
            this.playSound(SoundEvents.ITEM_BREAK.value(), 0.8F, 0.9F);
        }
    }

    private boolean turnOver(ServerLevel level, BlockPos pos, @Nullable LivingEntity driver, ItemStack tool) {
        BlockState ground = level.getBlockState(pos);
        BlockPos up = pos.above();
        BlockState cover = level.getBlockState(up);
        boolean bare = cover.isAir();
        if (!bare && !clearable(cover)) {
            return false;
        }
        if (driver instanceof ServerPlayer sp && !level.mayInteract(sp, pos)) {
            return false;
        }
        BlockState turned = null;
        if (tool.is(ItemTags.SHOVELS)) {
            turned = ShovelItemAccessor.bh_flattenables().get(ground.getBlock());
            if (turned == ground) turned = null;
        } else if (tillable(ground)) {
            turned = Blocks.FARMLAND.defaultBlockState();
        }
        if (turned == null) {
            if (bare || !cover.is(BlockTags.CROPS)) return false;
            level.destroyBlock(up, true, driver);
            return true;
        }
        if (!bare) {
            level.destroyBlock(up, true, driver);
        }
        if (ground.is(Blocks.ROOTED_DIRT) && !tool.is(ItemTags.SHOVELS)) {
            Block.popResource(level, pos, new ItemStack(Items.HANGING_ROOTS));
        }
        level.setBlockAndUpdate(pos, turned);
        return true;
    }

    private static boolean tillable(BlockState state) {
        return state.is(PLOUGHABLE);
    }

    private static boolean clearable(BlockState state) {
        return BhFeature.PLOUGH_FOLIAGE.on() && state.is(PLOUGH_CLEARS)
                || BhFeature.PLOUGH_CROPS.on() && state.is(BlockTags.CROPS);
    }

    public @Nullable SimpleContainer chestContainer() {
        if (this.isPlaced()) {
            return this.placedChest;
        }
        AbstractHorse boundHorse = this.resolveHorse();
        return boundHorse == null ? null : IHorseData.of(boundHorse).bh_getCartChestContainer();
    }

    private void setChest(ItemStack chest) {
        if (this.isPlaced()) {
            this.placedChestItem = chest;
        } else {
            AbstractHorse boundHorse = this.resolveHorse();
            if (boundHorse != null) {
                IHorseData.of(boundHorse).bh_setCartChest(chest);
            }
        }
        this.entityData.set(DATA_HAS_CHEST, !chest.isEmpty());
    }

    private void fitChest(ItemStack chest) {
        this.setChest(chest);
        if (!chest.isEmpty()) {
            this.dropOverflowPassengers();
            this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 1.0F);
        }
    }

    private boolean attachChest(Player player, ItemStack held) {
        if (!this.playerMayHandleCargo(player)) {
            return false;
        }

        this.fitChest(held.copyWithCount(1));
        held.consume(1, player);
        return true;
    }

    private void shearChest(Player player, InteractionHand hand) {
        SimpleContainer contents = this.chestContainer();
        if (contents == null || !this.playerMayHandleCargo(player)) {
            return;
        }

        if (!contents.isEmpty()) {
            this.playSound(SoundEvents.VILLAGER_NO, 1.0F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(
                        Component.translatable("message.icys-better-horses.cart_chest_not_empty"));
            }
            return;
        }

        this.closeViewers();
        this.dropChest();
        player.getItemInHand(hand).hurtAndBreak(1, player, hand);
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
    }

    private void dropChest() {
        if (!this.hasChest() || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (!this.isPlaced()) {
            AbstractHorse boundHorse = this.resolveHorse();
            if (boundHorse != null) {
                IHorseData.of(boundHorse).bh_dropCartChest();
            }
            this.entityData.set(DATA_HAS_CHEST, false);
            return;
        }

        ItemStack chest = this.placedChestItem.isEmpty() ? new ItemStack(Items.CHEST) : this.placedChestItem;
        this.setChest(ItemStack.EMPTY);
        for (int slot = 0; slot < this.placedChest.getContainerSize(); slot++) {
            ItemStack stack = this.placedChest.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(level, stack);
            }
        }
        this.spawnAtLocation(level, chest);
    }

    public void openMenu(ServerPlayer player) {
        SimpleContainer contents = this.chestContainer();
        if (contents == null || !this.playerMayHandleCargo(player)) {
            return;
        }

        int tab = this.hasCargo() ? CartMenu.TAB_CARGO : CartMenu.TAB_CART;
        HorseCartEntity cart = this;
        player.openMenu(new ExtendedMenuProvider<CartMenu.Opening>() {
            @Override
            public CartMenu.Opening getScreenOpeningData(ServerPlayer opener) {
                return new CartMenu.Opening(cart.getId(), tab);
            }

            @Override
            public Component getDisplayName() {
                return cart.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player opener) {
                return new CartMenu(containerId, inventory, cart, contents, tab);
            }
        });
        if (isViewing(player) && !this.viewers.contains(player)) {
            this.viewers.add(player);
        }
    }

    private void updateViewers() {
        if (!this.viewers.isEmpty()) {
            this.viewers.removeIf(viewer -> {
                if (!isViewing(viewer)) return true;
                if (mayKeepMenuOpen(viewer)) return false;
                viewer.closeContainer();
                return true;
            });
        }
        this.setChestOpen(this.hasCargo() && !this.viewers.isEmpty());
    }

    private void closeViewers() {
        for (ServerPlayer viewer : List.copyOf(this.viewers)) {
            viewer.closeContainer();
        }
        this.viewers.clear();
        this.setChestOpen(false);
    }

    private void closeStorage() {
        for (var entry : List.copyOf(this.storageViewers.entrySet())) {
            if (entry.getKey().containerMenu == entry.getValue().menu()) {
                entry.getKey().closeContainer();
            }
        }
        this.storageViewers.clear();
        this.drawers = null;
    }

    public boolean mayKeepMenuOpen(Player player) {
        if (!this.isAlive() || !player.isAlive() || player.level() != level()
                || player.distanceToSqr(this.getBoundingBox().getCenter()) > 64.0D) return false;
        if (isPlaced()) return true;
        AbstractHorse horse = resolveHorse();
        return horse != null && horse.isAlive() && (!BhConfig.horseExclusivityEnabled()
                || IHorseData.of(horse).bh_mayHandle(player.getUUID()));
    }

    private void setChestOpen(boolean open) {
        if (open == this.entityData.get(DATA_CHEST_OPEN)) {
            return;
        }
        this.entityData.set(DATA_CHEST_OPEN, open);
        this.playSound(open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, 0.5F, 1.0F);
    }

    private boolean isViewing(Player viewer) {
        return viewer.isAlive() && !viewer.isRemoved()
                && viewer.containerMenu instanceof CartMenu menu && menu.cart() == this;
    }

    private boolean playerMayHandleCargo(Player player) {
        AbstractHorse boundHorse = this.resolveHorse();
        if (boundHorse == null || !BhConfig.horseExclusivityEnabled()) {
            return true;
        }
        if (IHorseData.of(boundHorse).bh_mayHandle(player.getUUID())) {
            return true;
        }

        BhVoice.angry(boundHorse, 1.0F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.icys-better-horses.not_inventory_owner"));
        }
        return false;
    }

    private boolean playerMayTakeBench(AbstractHorse boundHorse, Player player) {
        if (!BhConfig.horseExclusivityEnabled()) {
            return true;
        }
        IHorseData data = IHorseData.of(boundHorse);
        if (data.bh_maySaddleUp(player.getUUID())) {
            return true;
        }
        List<Entity> passengers = boundHorse.getPassengers();
        return !passengers.isEmpty() && data.bh_maySaddleUp(passengers.get(0).getUUID());
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.rearSeatsFree() && this.canCarry(passenger);
    }

    private boolean rearSeatsFree() {
        return (!this.isPlaced() || this.type().isCoach()) && this.getPassengers().size() < this.rearCapacity();
    }

    private boolean benchSeatFree(@Nullable AbstractHorse boundHorse) {
        if (boundHorse == null) {
            return false;
        }
        List<Entity> passengers = boundHorse.getPassengers();
        return passengers.size() == 1 && passengers.get(0) instanceof Player;
    }

    public int cargoCount() {
        return this.getPassengers().size() + this.benchCargo().size();
    }

    private List<Entity> benchCargo() {
        AbstractHorse boundHorse = this.level().isClientSide() ? this.clientHorse() : this.resolveHorse();
        if (boundHorse == null) {
            return List.of();
        }
        return boundHorse.getPassengers().stream().filter(passenger -> !(passenger instanceof Player)).toList();
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected AABB makeBoundingBox(Vec3 pos) {
        return boxFor(this.type(), pos, this.getYRot());
    }

    private static AABB boxFor(CartType size, Vec3 pos, float yaw) {
        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        double centerX = pos.x + sin * size.bedCenterBehind();
        double centerZ = pos.z - cos * size.bedCenterBehind();

        double absSin = Math.abs(sin);
        double absCos = Math.abs(cos);
        double width = size.isCoach() ? COACH_HALF_WIDTH : BED_HALF_WIDTH;
        double halfX = size.bedHalfLength() * absSin + width * absCos;
        double halfZ = size.bedHalfLength() * absCos + width * absSin;

        return new AABB(
                centerX - halfX, pos.y, centerZ - halfZ,
                centerX + halfX, pos.y + (size.isCoach() ? COACH_BOX_HEIGHT : BED_FLOOR_HEIGHT), centerZ + halfZ);
    }

    @Override
    public boolean canBeCollidedWith(Entity entity) {
        if (this.type().isCoach()) {
            return false;
        }
        if (entity == null) {
            return true;
        }
        AbstractHorse bound = this.boundHorse();
        if (bound != null && (entity == bound || entity.getVehicle() == bound)) {
            return false;
        }
        return !this.hasPassenger(entity);
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return this.canBeCollidedWith(entity);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isPlaced() || this.isRemoved()) {
            return false;
        }

        boolean instant = source.getEntity() instanceof Player player && player.getAbilities().instabuild;
        this.damageTaken += amount * 10.0F;
        this.markHurt();
        if (instant || this.damageTaken > CART_BREAK_DAMAGE) {
            this.breakIntoItems(level, !instant);
        }
        return true;
    }

    private void breakIntoItems(ServerLevel level, boolean dropCart) {
        this.closeViewers();
        if (this.type().isCoach()) {
            this.unloadPassengers();
            this.saveCoachStorage(level);
        }
        this.dropChest();
        this.dropPlough();
        if (dropCart) {
            this.spawnAtLocation(level, this.placedCart.isEmpty()
                    ? new ItemStack(ModItems.HORSE_CART) : this.placedCart.copy());
        }
        this.playSound(SoundEvents.WOOD_BREAK, 1.0F, 1.0F);
        this.discard();
    }

    @Override
    public boolean shouldBeSaved() {
        return this.isPlaced() || this.horseUuid != null || !this.getPassengers().isEmpty();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_PLACED.equals(key) && this.level().isClientSide() && this.isPlaced() && this.tickCount > 0) {
            this.easeToStand = true;
        }
        if (DATA_TYPE.equals(key)) {
            this.setBoundingBox(this.makeBoundingBox(this.position()));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_HORSE_ID, -1);
        builder.define(DATA_CHEST_OPEN, false);
        builder.define(DATA_ROLL_SPEED, 0.0F);
        builder.define(DATA_PLACED, false);
        builder.define(DATA_HAS_CHEST, false);
        builder.define(DATA_HAS_PLOW, false);
        builder.define(DATA_TYPE, CartType.BUGGY.ordinal());
        builder.define(DATA_HIDDEN, 0);
        builder.define(DATA_PICKUP, PICKUP_DEFAULT);
        builder.define(DATA_FIT, 0);
        builder.define(DATA_BED_COLOR, DyeColor.WHITE.getId());
        builder.define(DATA_PARTNER_ID, -1);
        builder.define(DATA_OPEN, 0);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.lanternLight = input.read("BhLantern", BlockPos.CODEC).orElse(null);
        this.horseUuid = input.read("BhHorse", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        this.horseGeneration = input.getIntOr("BhHorseGeneration", -1);
        this.entityData.set(DATA_PLACED, input.getBooleanOr("BhPlaced", false));
        if (this.isPlaced()) {
            this.setNoGravity(false);
        }
        this.placedChestItem = input.getBooleanOr("BhHasChest", false)
                ? input.read("BhChestItem", ItemStack.CODEC).orElseGet(() -> new ItemStack(Items.CHEST))
                : ItemStack.EMPTY;
        this.entityData.set(DATA_HAS_CHEST, !this.placedChestItem.isEmpty());
        this.placedPlow = input.read("BhPlow", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.entityData.set(DATA_HAS_PLOW, !this.placedPlow.isEmpty());
        boolean legacyLarge = input.getBooleanOr("BhLarge", false);
        this.placedCart = input.read("BhCart", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (this.isPlaced() && this.placedCart.isEmpty()) {
            this.placedCart = new ItemStack(ModItems.HORSE_CART);
            HorseCartItem.setType(this.placedCart, CartType.defaultFor(legacyLarge));
        }
        CartType stored = HorseCartItem.storedType(this.placedCart);
        this.entityData.set(DATA_TYPE, (stored == null ? CartType.defaultFor(legacyLarge) : stored).ordinal());
        if (!this.placedCart.isEmpty()) {
            this.mirrorSetup(this.placedCart);
        }
        this.damageTaken = input.getFloatOr("BhDamage", 0.0F);
        this.placedChest.clearContent();
        for (BhCartSlot entry : input.listOrEmpty("BhChestItems", BhCartSlot.CODEC)) {
            if (entry.slot() >= 0 && entry.slot() < this.placedChest.getContainerSize()) {
                this.placedChest.setItem(entry.slot(), entry.stack());
            }
        }
        if (!input.getBooleanOr("BhChestWide", false) && !legacyLarge) {
            CartType.widenLegacyRows(this.placedChest);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (this.lanternLight != null) output.store("BhLantern", BlockPos.CODEC, this.lanternLight);
        if (this.horseUuid != null) {
            output.store("BhHorse", net.minecraft.core.UUIDUtil.CODEC, this.horseUuid);
            output.putInt("BhHorseGeneration", this.horseGeneration);
        }
        output.putBoolean("BhPlaced", this.isPlaced());
        output.putBoolean("BhHasChest", this.hasChest());
        if (!this.placedChestItem.isEmpty()) {
            output.store("BhChestItem", ItemStack.CODEC, this.placedChestItem);
        }
        if (!this.placedPlow.isEmpty()) {
            output.store("BhPlow", ItemStack.CODEC, this.placedPlow);
        }
        if (!this.placedCart.isEmpty()) {
            output.store("BhCart", ItemStack.CODEC, this.placedCart);
        }
        output.putBoolean("BhChestWide", true);
        output.putFloat("BhDamage", this.damageTaken);
        ValueOutput.TypedOutputList<BhCartSlot> items = output.list("BhChestItems", BhCartSlot.CODEC);
        for (int slot = 0; slot < this.placedChest.getContainerSize(); slot++) {
            ItemStack stack = this.placedChest.getItem(slot);
            if (!stack.isEmpty()) {
                items.add(new BhCartSlot(slot, stack));
            }
        }
    }

    public record BhCartSlot(int slot, ItemStack stack) {
        public static final Codec<BhCartSlot> CODEC =
                RecordCodecBuilder.create(instance -> instance.group(
                        Codec.INT.fieldOf("Slot").forGetter(BhCartSlot::slot),
                        ItemStack.CODEC.fieldOf("Item").forGetter(BhCartSlot::stack)
                ).apply(instance, BhCartSlot::new));
    }

    public void animate(double age, float partialTick, boolean frozen, Function<String, Clip> clips, BonePose pose) {
        this.wheelPlayer.process(age, partialTick, frozen, clips, this::wheelRule);
        this.chestPlayer.process(age, partialTick, frozen, clips, this::chestRule);
        this.posePlayer.process(age, partialTick, frozen, clips, this::poseRule);
        this.ploughPlayer.process(age, partialTick, frozen, clips, this::ploughRule);
        if (this.type().isCoach()) {
            this.drawerPlayer.process(age, partialTick, frozen, clips,
                    p -> this.partRule(p, Stagecoach.OPEN_DRAWERS, Stagecoach.DRAWER_OPEN, Stagecoach.DRAWER_CLOSE));
            this.leftChestPlayer.process(age, partialTick, frozen, clips,
                    p -> this.partRule(p, Stagecoach.OPEN_LEFT, Stagecoach.LEFT_OPEN, Stagecoach.LEFT_CLOSE));
            this.rightChestPlayer.process(age, partialTick, frozen, clips,
                    p -> this.partRule(p, Stagecoach.OPEN_RIGHT, Stagecoach.RIGHT_OPEN, Stagecoach.RIGHT_CLOSE));
            this.doorLeftPlayer.process(age, partialTick, frozen, clips,
                    p -> this.partRule(p, Stagecoach.OPEN_DOOR_LEFT, Stagecoach.DOOR_LEFT_OPEN, Stagecoach.DOOR_LEFT_CLOSE));
            this.doorRightPlayer.process(age, partialTick, frozen, clips,
                    p -> this.partRule(p, Stagecoach.OPEN_DOOR_RIGHT, Stagecoach.DOOR_RIGHT_OPEN, Stagecoach.DOOR_RIGHT_CLOSE));
            this.drawerPlayer.pose(pose);
            this.leftChestPlayer.pose(pose);
            this.rightChestPlayer.pose(pose);
            this.doorLeftPlayer.pose(pose);
            this.doorRightPlayer.pose(pose);
        }
        this.wheelPlayer.pose(pose);
        this.chestPlayer.pose(pose);
        this.posePlayer.pose(pose);
        this.ploughPlayer.pose(pose);
    }

    private boolean poseRule(ClipPlayer player) {
        if (!this.isPlaced()) {
            if (player.current() != null) {
                player.reset();
            }
            return false;
        }
        if (this.easeToStand) {
            player.transitionTicks(STRAND_EASE_TICKS);
        }
        return player.play(this.type().standing());
    }

    private boolean ploughRule(ClipPlayer player) {
        Sequence dragging = this.type().tilling();
        if (dragging == null || !this.hasPlough() || this.smoothedSpeed <= 0.0D) {
            if (player.current() != null) {
                player.reset();
            }
            return false;
        }
        player.speed((float) Mth.clamp(this.smoothedSpeed / REFERENCE_SPEED, MIN_ANIM_SPEED, MAX_ANIM_SPEED));
        return player.play(dragging);
    }

    private boolean partRule(ClipPlayer player, int bit, Sequence open, Sequence close) {
        if ((this.openBits() & bit) != 0) {
            this.primedParts |= bit;
            return player.play(open);
        }
        if ((this.primedParts & bit) == 0) {
            return false;
        }
        return player.play(close);
    }

    private boolean chestRule(ClipPlayer player) {
        if (!this.hasCargo() || this.type().isCoach()) {
            this.chestAnimPrimed = false;
            if (player.current() != null) {
                player.reset();
            }
            return false;
        }
        if (this.entityData.get(DATA_CHEST_OPEN)) {
            this.chestAnimPrimed = true;
            return player.play(this.type().chestOpening());
        }
        if (!this.chestAnimPrimed) {
            return false;
        }
        return player.play(this.type().chestClosing());
    }

    private boolean wheelRule(ClipPlayer player) {
        if (this.smoothedSpeed <= 0.0D) {
            player.speed(0.0F);
            return false;
        }
        double floor = this.coastTicks > 0 ? 0.0D : MIN_ANIM_SPEED;
        player.speed((float) Mth.clamp(this.smoothedSpeed / REFERENCE_SPEED, floor, MAX_ANIM_SPEED));
        return player.play(this.type().wheelsRolling());
    }
    private final class Rig implements Container {

        @Override
        public int getContainerSize() {
            return CartType.Attachment.values().length;
        }

        @Override
        public boolean isEmpty() {
            for (int slot = 0; slot < this.getContainerSize(); slot++) {
                if (!this.getItem(slot).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            CartType.Attachment kind = CartType.Attachment.values()[slot];
            return switch (kind) {
                case CHEST -> chestItem();
                case PLOUGH -> ploughItem();
                default -> fittingItem(kind);
            };
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return this.removeItemNoUpdate(slot);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack was = this.getItem(slot);
            this.setItem(slot, ItemStack.EMPTY);
            return was;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            CartType.Attachment kind = CartType.Attachment.values()[slot];
            switch (kind) {
                case CHEST -> fitChest(stack);
                case PLOUGH -> fitPlough(stack);
                default -> fit(kind, stack);
            }
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
        }
    }
}
