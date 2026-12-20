package icy.betterhorses.net.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import icy.betterhorses.net.BhAttributes;
import icy.betterhorses.net.feature.Bonding;
import icy.betterhorses.net.goal.HerdGoal;
import icy.betterhorses.net.goal.HorseBegGoal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

import icy.betterhorses.net.BhAbility;
import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.BhGears;
import icy.betterhorses.net.BhSurge;
import icy.betterhorses.net.ModSounds;
import icy.betterhorses.net.BhCriteria;
import icy.betterhorses.net.BhStamps;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.HorseStabilizerState;
import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.BhHorseInteraction;
import icy.betterhorses.net.BhHorseStorage;
import icy.betterhorses.net.BhHorseTraits;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.BhVanillaHorseSwap;
import icy.betterhorses.net.BhHorseSteering;
import icy.betterhorses.net.BhBreedData;
import icy.betterhorses.net.registry.BhBreeds;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.registry.BreedType;
import icy.betterhorses.net.registry.CommandType;
import icy.betterhorses.net.registry.GenderType;
import icy.betterhorses.net.registry.SpeciesType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.IHorseAbilityHost;
import icy.betterhorses.net.feature.BreedAbilities;
import icy.betterhorses.net.feature.breed.BreedAbility;
import icy.betterhorses.net.feature.CartRig;
import icy.betterhorses.net.feature.breed.ArchetypePerks;
import icy.betterhorses.net.feature.HorseCombat;
import icy.betterhorses.net.feature.FrostHooves;
import icy.betterhorses.net.feature.HearthShoes;
import icy.betterhorses.net.feature.CowboyOutfit;
import icy.betterhorses.net.feature.Herd;
import icy.betterhorses.net.feature.HoofEnchants;
import icy.betterhorses.net.feature.HorseFeature;
import icy.betterhorses.net.api.HorseFeaturesEvent;
import icy.betterhorses.net.registry.AbilityType;
import icy.betterhorses.net.feature.RiderGate;
import icy.betterhorses.net.feature.Stabilizer;
import icy.betterhorses.net.feature.SpeedRecord;
import icy.betterhorses.net.feature.SaddleWatch;
import icy.betterhorses.net.feature.SwimBoost;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.item.HorseCartItem;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.goal.HorseEscapeHazardGoal;
import icy.betterhorses.net.goal.HorseFollowOwnerGoal;
import icy.betterhorses.net.goal.HorseReturnHomeGoal;
import icy.betterhorses.net.goal.DefendOwnerGoal;
import icy.betterhorses.net.goal.HorseStayGoal;
import icy.betterhorses.net.goal.SpookGoal;
import icy.betterhorses.net.goal.HorseWanderBoundsGoal;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import icy.betterhorses.net.network.HorseJumpPayload;
import icy.betterhorses.net.BhNetworking;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.UUID;
import icy.betterhorses.net.BhRiderSeat;
import icy.betterhorses.net.entity.BhBreedEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin extends Animal implements IHorseData, IHorseAbilityHost {

    @Shadow
    protected SimpleContainer inventory;

    @Shadow
    private int eatingCounter;

    @Shadow
    private int standCounter;

    @Shadow
    protected abstract void doPlayerRide(Player player);

    @Shadow
    private void eating() {
    }

    @Shadow
    private @Nullable Vec3 getDismountLocationInDirection(Vec3 direction, LivingEntity passenger) {
        return null;
    }

    @Unique private volatile @Nullable UUID bh_owner = null;
    @Unique private ResourceKey<CommandType> bh_command = BhContent.COMMAND_FOLLOW.key();
    @Unique private @Nullable BlockPos bh_home = null;
    @Unique private @Nullable ResourceKey<Level> bh_homeDim = null;
    @Unique private @Nullable BlockPos bh_wanderCenter = null;
    @Unique private int bh_bond = 0;
    @Unique private int bh_tuneGen = -1;
    @Unique private boolean bh_nameTagBondReceived = false;
    @Unique private int bh_generation = 0;
    @Unique private @Nullable UUID bh_identity = null;
    @Unique
    private final SimpleContainer bh_gearContainer = new SimpleContainer(GearSlot.COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            AbstractHorseMixin.this.bh_syncGearFlags();
        }
    };
    @Unique
    private final SimpleContainer bh_bannerContainer = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            AbstractHorseMixin.this.bh_syncBanner();
        }
    };
    @Unique private static final int BH_CHEST_MAX_SLOTS = 54;
    @Unique private final SimpleContainer bh_chestContainer = new SimpleContainer(BH_CHEST_MAX_SLOTS);
    @Unique private static final int BH_CART_CHEST_SIZE = CartType.CHEST_SLOTS;
    @Unique private @Nullable SimpleContainer bh_cartChestContainer;
    @Unique private ItemStack bh_cartPlow = ItemStack.EMPTY;
    @Unique private ItemStack bh_cartChestItem = ItemStack.EMPTY;
    @Unique private boolean bh_fedGoldenAppleThisTick = false;
    @Unique private boolean bh_lovedBeforeEating;
    @Unique private int bh_eats;
    @Unique private CompoundTag bh_extra = new CompoundTag();

    @Override
    public CompoundTag bh_persistentData() {
        return bh_extra;
    }
    @Unique private float bh_begTilt;
    @Unique private float bh_begTiltO;
    @Unique private int bh_begLean = 1;
    @Unique private static final int BH_BRUSH_COOLDOWN = 6000;
    @Unique private static final double BH_IDLE_TROT_SPEED = 0.27D;
    @Unique private long bh_brushReadyAt;
    @Unique private static final float BH_HURT_NEIGH_CHANCE = 0.3F;
    @Unique private static final int BH_GRAZE_ROLL_INTERVAL = 1200;
    @Unique private static final int BH_GRAZE_HURT_COOLDOWN_TICKS = 200;
    @Unique private int bh_grazeBlockedUntilTick = 0;
    @Unique private int bh_gear = 0;
    @Unique private int bh_jumpCue;
    @Unique private @Nullable UUID bh_combatTarget = null;
    @Unique private int bh_spookTicks = 0;
    // block damage that a horse nobody is riding walks away from; lava is left to vanilla panic
    @Unique private static final TagKey<DamageType> BH_FLEES_BLOCK = TagKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "horse_flees_block"));
    @Unique private static final int BH_HAZARD_ESCAPE_TICKS = 40;
    @Unique private int bh_hazardEscapeTicks = 0;

    @Unique private @Nullable Vec3 bh_lastPos = null;
    @Unique private Vec3 bh_moved = Vec3.ZERO;
    @Unique private @Nullable Herd bh_herd;

    @Unique private final SaddleWatch bh_saddle = new SaddleWatch();
    @Unique private final CartRig bh_cartRig = new CartRig();
    @Unique private final HorseCombat bh_combat = new HorseCombat();
    @Unique private final BreedAbilities bh_abilities = new BreedAbilities();
    @Unique private final Bonding bh_bonding = new Bonding();
    @Unique private boolean bh_feedingTreat;

    @Unique private HorseFeature[] bh_features;

    @Unique
    private boolean bh_ours() {
        return BhHorseKind.managed((AbstractHorse) (Object) this);
    }

    @Inject(method = "createBaseHorseAttributes", at = @At("RETURN"))
    private static void bh_addCustomAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue()
                .add(BhAttributes.STEP_HEIGHT_ADDITION)
                .add(BhAttributes.SWIM_SPEED);
    }

    @Unique
    private HorseFeature[] bh_features() {
        if (bh_features == null) {
            bh_features = new HorseFeature[]{
            bh_saddle,
            (horse, data) -> bh_clearGearWhenUnridden(horse),
            new SpeedRecord(),
            new RiderGate(),
            new Stabilizer(),
            bh_cartRig,
            new SwimBoost(),
            new FrostHooves(),
            new HearthShoes(),
            new HoofEnchants(),
            new CowboyOutfit(),
            bh_combat,
            bh_abilities,
            bh_bonding,
            Herd::tick,
            };
            if (bh_ours()) {
                HorseFeaturesEvent event = new HorseFeaturesEvent((AbstractHorse) (Object) this);
                HorseFeaturesEvent.EVENT.invoker().collect(event);
                java.util.List<HorseFeature> features = new java.util.ArrayList<>(java.util.Arrays.asList(bh_features));
                features.addAll(event.features());
                bh_features = features.toArray(HorseFeature[]::new);
            }
        }
        return bh_features;
    }

    @Unique private static final float BH_HOOVES_FALL_DAMAGE_MULTIPLIER = 0.5F;

    @Unique private static final EntityDataAccessor<Integer> BH_BOND =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.INT);
    @Unique private static final EntityDataAccessor<Integer> BH_STABILIZER_STATE =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.INT);
    @Unique private static final EntityDataAccessor<Integer> BH_GEAR_FLAGS =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.INT);
    @Unique private static final EntityDataAccessor<Integer> BH_DEPTH_STRIDER =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.INT);
    @Unique private static final EntityDataAccessor<String> BH_GENDER_ID =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.STRING);
    @Unique private static final EntityDataAccessor<String> BH_BREED_ID =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.STRING);
    @Unique private static final EntityDataAccessor<String> BH_SPECIES_ID =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.STRING);
    @Unique private static final EntityDataAccessor<Boolean> BH_BREED_MIXED =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.BOOLEAN);
    @Unique private static final EntityDataAccessor<Integer> BH_GEAR = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_GAIT_GEAR = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_COMBAT = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_KICK = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_STOMP = bh_intKey();
    @Unique private int bh_channel;
    @Unique private static final EntityDataAccessor<Integer> BH_SURGE = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_PULSE = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_PERK = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_CHARGE = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_STABILIZER_CHARGE = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_SURGE_1 = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_SURGE_2 = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_SURGE_3 = bh_intKey();
    @Unique private static final EntityDataAccessor<String> BH_COMMAND_ID =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.STRING);
    @Unique private static final EntityDataAccessor<Boolean> BH_FREE_LOOK = bh_boolKey();
    @Unique private static final EntityDataAccessor<Boolean> BH_GELDED = bh_boolKey();
    @Unique private static final EntityDataAccessor<Boolean> BH_CART = bh_boolKey();
    @Unique private static final EntityDataAccessor<Integer> BH_CARPET = bh_intKey();
    @Unique private static final EntityDataAccessor<Boolean> BH_CART_CHEST = bh_boolKey();
    @Unique private static final EntityDataAccessor<Boolean> BH_CART_PLOW = bh_boolKey();
    @Unique private static final EntityDataAccessor<Integer> BH_CART_TYPE = bh_intKey();
    @Unique private static final EntityDataAccessor<Integer> BH_BEG = bh_intKey();
    @Unique private static final EntityDataAccessor<Boolean> BH_ENDER_CHEST = bh_boolKey();
    @Unique private static final EntityDataAccessor<Boolean> BH_UPGRADED_SADDLE = bh_boolKey();
    @Unique private static final EntityDataAccessor<ItemStack> BH_BARDING =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.ITEM_STACK);
    @Unique private static final EntityDataAccessor<ItemStack> BH_BANNER =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.ITEM_STACK);
    @Unique private static final EntityDataAccessor<String> BH_OWNER_ID =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.STRING);
    @Unique private static final EntityDataAccessor<String> BH_TREAT =
            SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.STRING);

    @Unique
    private static EntityDataAccessor<Integer> bh_intKey() {
        return SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.INT);
    }

    @Unique
    private static EntityDataAccessor<Boolean> bh_boolKey() {
        return SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.BOOLEAN);
    }

    protected AbstractHorseMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void bh_defineSynchedData(CallbackInfo ci) {
        this.entityData.define(BH_BOND, 0);
        this.entityData.define(BH_STABILIZER_STATE, 0);
        this.entityData.define(BH_GEAR_FLAGS, 0);
        this.entityData.define(BH_DEPTH_STRIDER, 0);
        this.entityData.define(BH_GENDER_ID, "");
        this.entityData.define(BH_BREED_ID, "");
        this.entityData.define(BH_SPECIES_ID, "");
        this.entityData.define(BH_BREED_MIXED, false);
        this.entityData.define(BH_GELDED, false);
        this.entityData.define(BH_GEAR, 0);
        this.entityData.define(BH_GAIT_GEAR, 0);
        this.entityData.define(BH_COMBAT, 0);
        this.entityData.define(BH_KICK, 0);
        this.entityData.define(BH_STOMP, 0);
        this.entityData.define(BH_SURGE, 0);
        this.entityData.define(BH_PULSE, 0);
        this.entityData.define(BH_PERK, 0);
        this.entityData.define(BH_CHARGE, BhSurge.HIDDEN);
        this.entityData.define(BH_STABILIZER_CHARGE, 0);
        this.entityData.define(BH_SURGE_1, 0);
        this.entityData.define(BH_SURGE_2, 0);
        this.entityData.define(BH_SURGE_3, 0);
        this.entityData.define(BH_COMMAND_ID, BhContent.COMMAND_FOLLOW.key().location().toString());
        this.entityData.define(BH_FREE_LOOK, false);
        this.entityData.define(BH_CART, false);
        this.entityData.define(BH_CARPET, -1);
        this.entityData.define(BH_CART_CHEST, false);
        this.entityData.define(BH_CART_PLOW, false);
        this.entityData.define(BH_CART_TYPE, CartType.BUGGY.ordinal());
        this.entityData.define(BH_ENDER_CHEST, false);
        this.entityData.define(BH_UPGRADED_SADDLE, false);
        this.entityData.define(BH_BARDING, ItemStack.EMPTY);
        this.entityData.define(BH_BANNER, ItemStack.EMPTY);
        this.entityData.define(BH_OWNER_ID, "");
        this.entityData.define(BH_BEG, 0);
        this.entityData.define(BH_TREAT, "");
    }

    @Unique
    private <T> void bh_push(EntityDataAccessor<T> key, T value) {
        if (((AbstractHorse) (Object) this).level().isClientSide()) {
            return;
        }
        if (!this.entityData.get(key).equals(value)) {
            this.entityData.set(key, value);
        }
    }

    @Override
    public @Nullable UUID bh_getOwner() {
        if (level().isClientSide()) {
            return bh_parseOwner(this.entityData.get(BH_OWNER_ID));
        }
        return bh_owner;
    }

    @Override
    public void bh_setOwner(@Nullable UUID owner) {
        this.bh_owner = owner;
        bh_push(BH_OWNER_ID, owner == null ? "" : owner.toString());
        if (!level().isClientSide()) {
            AbstractHorse self = (AbstractHorse) (Object) this;
            if (owner != null) {
                HorseTracker.register(self);
            } else {
                HorseTracker.disown(self);
            }
        }
    }

    @Unique
    private static @Nullable UUID bh_parseOwner(String synced) {
        if (synced == null || synced.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(synced);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Override
    public ResourceKey<CommandType> bh_getCommand() {
        if (((AbstractHorse) (Object) this).level().isClientSide()) {
            ResourceLocation loc = ResourceLocation.tryParse(this.entityData.get(BH_COMMAND_ID));
            return loc != null ? ResourceKey.create(BhRegistries.COMMAND_TYPES, loc) : BhContent.COMMAND_FOLLOW.key();
        }
        return bh_command;
    }

    @Override
    public void bh_setCommand(ResourceKey<CommandType> command) {
        this.bh_command = command;
        bh_push(BH_COMMAND_ID, command.location().toString());
    }

    @Override
    public @Nullable BlockPos bh_getHome() {
        return bh_home;
    }

    @Override
    public void bh_setHome(@Nullable BlockPos pos) {
        this.bh_home = pos;
        this.bh_homeDim = pos == null ? null : ((AbstractHorse) (Object) this).level().dimension();
    }

    @Override
    public @Nullable ResourceKey<Level> bh_getHomeDimension() {
        return this.bh_homeDim;
    }

    @Override
    public @Nullable BlockPos bh_getWanderCenter() {
        return bh_wanderCenter;
    }

    @Override
    public void bh_setWanderCenter(@Nullable BlockPos pos) {
        this.bh_wanderCenter = pos == null ? null : pos.immutable();
    }

    @Override
    public int bh_getBond() {
        return this.entityData.get(BH_BOND);
    }

    @Override
    public void bh_setBond(int level) {
        int previous = this.bh_bond;
        int max = Tuning.bond().maxBond();
        this.bh_bond = Math.max(0, Math.min(Math.max(max, previous), level));
        bh_push(BH_BOND, this.bh_bond);
        bh_applyBondAttributes();
        if (previous < max && this.bh_bond >= max) {
            bh_awardOwner(BhCriteria.BOND_MAX);
            bh_stampOwner(BhStamps.BONDED);
        }
    }

    @Unique
    private void bh_stampOwner(String kind) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        UUID owner = this.bh_getOwner();
        MinecraftServer server = self.level().getServer();
        if (self.level().isClientSide() || owner == null || server == null) return;
        BhStamps.award(server.getPlayerList().getPlayer(owner), this.bh_getBreed(), kind);
    }

    @Unique
    private void bh_awardOwner(String key) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self.level().isClientSide()) return;
        UUID owner = this.bh_getOwner();
        MinecraftServer server = self.level().getServer();
        if (owner == null || server == null) return;
        BhCriteria.fire(server.getPlayerList().getPlayer(owner), key);
    }

    @Override
    public int bh_getGeneration() {
        return this.bh_generation;
    }

    @Override
    public void bh_setGeneration(int generation) {
        this.bh_generation = generation;
    }

    @Override
    public UUID bh_getIdentity() {
        return bh_identity != null ? bh_identity : ((AbstractHorse) (Object) this).getUUID();
    }

    @Override
    public void bh_setIdentity(UUID identity) {
        this.bh_identity = identity;
    }

    @Override
    public boolean bh_hasReceivedNameTagBond() {
        return this.bh_nameTagBondReceived;
    }

    @Override
    public void bh_setReceivedNameTagBond(boolean received) {
        this.bh_nameTagBondReceived = received;
    }

    @Override
    public ResourceKey<GenderType> bh_getGender() {
        ResourceLocation loc = ResourceLocation.tryParse(this.entityData.get(BH_GENDER_ID));
        return loc != null ? ResourceKey.create(BhRegistries.GENDER_TYPES, loc) : BhContent.MALE.key();
    }

    @Override
    public void bh_setGender(ResourceKey<GenderType> gender) {
        bh_push(BH_GENDER_ID, gender.location().toString());
    }

    @Override
    public boolean bh_isGelded() {
        return this.entityData.get(BH_GELDED);
    }

    @Override
    public void bh_setGelded(boolean gelded) {
        bh_push(BH_GELDED, gelded);
        if (gelded) {
            this.resetLove();
        }
    }

    @Inject(method = "canParent", at = @At("HEAD"), cancellable = true)
    private void bh_geldedCantParent(CallbackInfoReturnable<Boolean> cir) {
        if (this.entityData.get(BH_GELDED)) {
            cir.setReturnValue(false);
        }
    }

    @Override
    public HorseBreed bh_getBreed() {
        ResourceKey<BreedType> key = bh_getBreedKey();
        if (key != null) {
            return HorseBreed.byId(key.location().getPath());
        }
        ResourceKey<SpeciesType> species = bh_getSpecies();
        if (species.equals(BhContent.SPECIES_DONKEY.key())) return HorseBreed.DONKEY_SPECIES;
        if (species.equals(BhContent.SPECIES_MULE.key())) return HorseBreed.MULE_SPECIES;
        if (species.equals(BhContent.SPECIES_SKELETON.key())) return HorseBreed.SKELETON_SPECIES;
        if (species.equals(BhContent.SPECIES_ZOMBIE.key())) return HorseBreed.ZOMBIE_SPECIES;
        return HorseBreed.UNKNOWN_SPECIES;
    }

    @Override
    public void bh_setBreed(HorseBreed breed) {
        ResourceKey<BreedType> key = BhBreeds.keyOf(breed);
        if (key != null) {
            bh_setBreedKey(key);
        } else {
            bh_setSpecies(BhBreeds.speciesOf(breed));
        }
    }

    @Override
    public @Nullable ResourceKey<BreedType> bh_getBreedKey() {
        if ((Object) this instanceof BhBreedEntity breedEntity) {
            return breedEntity.bhFixedBreed();
        }
        String raw = this.entityData.get(BH_BREED_ID);
        if (raw.isEmpty()) {
            return null;
        }
        ResourceLocation loc = ResourceLocation.tryParse(raw);
        return loc == null ? null : ResourceKey.create(BhRegistries.BREED_TYPES, loc);
    }

    @Override
    public void bh_setBreedKey(@Nullable ResourceKey<BreedType> breed) {
        bh_push(BH_BREED_ID, breed == null ? "" : breed.location().toString());
        if (breed != null) {
            bh_push(BH_SPECIES_ID, BhContent.SPECIES_NONE.key().location().toString());
        }
    }

    @Override
    public ResourceKey<SpeciesType> bh_getSpecies() {
        if ((Object) this instanceof BhBreedEntity) {
            return BhContent.SPECIES_NONE.key();
        }
        ResourceLocation loc = ResourceLocation.tryParse(this.entityData.get(BH_SPECIES_ID));
        return loc != null ? ResourceKey.create(BhRegistries.SPECIES_TYPES, loc) : BhContent.SPECIES_NONE.key();
    }

    @Override
    public void bh_setSpecies(ResourceKey<SpeciesType> species) {
        bh_push(BH_SPECIES_ID, species.location().toString());
        if (!species.equals(BhContent.SPECIES_NONE.key())) {
            bh_push(BH_BREED_ID, "");
        }
    }

    @Override
    public boolean bh_isMixedBreed() {
        return this.entityData.get(BH_BREED_MIXED);
    }

    @Override
    public void bh_setMixedBreed(boolean mixed) {
        bh_push(BH_BREED_MIXED, mixed);
    }

    @Override
    public HorseStabilizerState bh_getStabilizerState() {
        return HorseStabilizerState.fromId(this.entityData.get(BH_STABILIZER_STATE));
    }

    @Override
    public void bh_setStabilizerState(HorseStabilizerState state) {
        bh_push(BH_STABILIZER_STATE, state.ordinal());
    }

    @Override
    public int bh_getGearFlags() {
        return this.entityData.get(BH_GEAR_FLAGS);
    }

    @Override
    public int bh_getDepthStrider() {
        return this.entityData.get(BH_DEPTH_STRIDER);
    }

    @Override
    public void bh_setDepthStrider(int lvl) {
        bh_push(BH_DEPTH_STRIDER, lvl);
    }

    @Override
    public boolean bh_hasUpgradedSaddle() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        return self.level().isClientSide()
                ? this.entityData.get(BH_UPGRADED_SADDLE)
                : inventory != null && inventory.getItem(0).is(ModItems.UPGRADED_SADDLE);
    }

    @Override
    public void bh_equipUpgradedSaddle(ItemStack saddle) {
        if (inventory != null) inventory.setItem(0, saddle);
    }

    @Override
    public ItemStack bh_getBarding() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        return self.level().isClientSide()
                ? this.entityData.get(BH_BARDING)
                : (inventory != null ? inventory.getItem(AbstractHorse.INV_SLOT_ARMOR) : ItemStack.EMPTY);
    }

    @Override
    public SimpleContainer bh_getGearContainer() {
        return bh_gearContainer;
    }

    @Override
    public SimpleContainer bh_getBannerContainer() {
        return bh_bannerContainer;
    }

    @Override
    public ItemStack bh_getBanner() {
        return ((AbstractHorse) (Object) this).level().isClientSide()
                ? this.entityData.get(BH_BANNER)
                : bh_bannerContainer.getItem(0);
    }

    @Unique
    private void bh_syncBanner() {
        if (!((AbstractHorse) (Object) this).level().isClientSide()) {
            this.entityData.set(BH_BANNER, icy.betterhorses.net.BhBanners.renderCopy(bh_bannerContainer.getItem(0)));
        }
    }

    @Override
    public SimpleContainer bh_getChestContainer() {
        return bh_chestContainer;
    }

    @Override
    public boolean bh_hasChestGear() {
        ItemStack chestGear = bh_gearContainer.getItem(GearSlot.CHEST.ordinal());
        return GearSlot.isChest(chestGear);
    }

    @Override
    public void bh_onChestGearRemoved(ItemStack previousChestGear) {
        if (GearSlot.isStorageChest(previousChestGear)) {
            bh_dropChestContents();
        }
    }

    @Override
    public void bh_onUpgradedSaddleRemoved(ItemStack previousSaddle) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel)) return;
        bh_dropCartChest();
        bh_dropCartPlough();
        BhHorseStorage.dropContainerContents(self, serverLevel, bh_gearContainer);
        bh_dropChestContents();
        bh_syncGearFlags();
    }

    @Override
    public @Nullable HorseCartEntity bh_getCartEntity() {
        return this.bh_cartRig.cart();
    }

    @Override
    public void bh_bindCartEntity(HorseCartEntity cart) {
        this.bh_cartRig.bind(cart);
    }

    @Unique private @Nullable UUID bh_cartId;
    @Unique private int bh_bondRemainder;
    @Unique private long bh_rescueReadyAt;
    @Unique private long bh_npcLockUntil;

    @Override
    public int bh_getBondRemainder() { return bh_bondRemainder; }

    @Override
    public void bh_setBondRemainder(int value) { bh_bondRemainder = value; }

    @Override
    public Bonding bh_bonding() { return bh_bonding; }

    @Override
    public String bh_getShownTreat() { return this.entityData.get(BH_TREAT); }

    @Override
    public void bh_showTreat(String id) { bh_push(BH_TREAT, id); }

    @Override
    public long bh_getRescueReadyAt() { return bh_rescueReadyAt; }

    @Override
    public void bh_setRescueReadyAt(long value) { bh_rescueReadyAt = value; }

    @Override
    public long bh_getNpcLockUntil() { return bh_npcLockUntil; }

    @Override
    public void bh_setNpcLockUntil(long until) { bh_npcLockUntil = until; }

    @Override
    public void bh_onRemoved() {
        for (HorseFeature feature : bh_features()) feature.onRemoved((AbstractHorse) (Object) this, this);
    }

    @Override
    public @Nullable UUID bh_getCartId() {
        return bh_cartId;
    }

    @Override
    public void bh_setCartId(@Nullable UUID id) {
        bh_cartId = id;
    }

    @Override
    public CartType bh_getCartType() {
        return CartType.byOrdinal(this.entityData.get(BH_CART_TYPE));
    }

    @Override
    public void bh_syncCartType() {
        CartType stored = HorseCartItem.storedType(this.bh_gearContainer.getItem(GearSlot.STABILIZER.ordinal()));
        boolean large = this.bh_mayUseLargeCart();
        CartType type = stored == null ? CartType.defaultFor(large)
                : stored.isLarge() && !large ? CartType.BUGGY : stored;
        bh_push(BH_CART_TYPE, type.ordinal());
    }

    @Override
    public ItemStack bh_getCartChestItem() {
        return bh_cartChestItem;
    }

    @Override
    public boolean bh_hasCartChest() {
        return this.entityData.get(BH_CART_CHEST);
    }

    @Override
    public void bh_setCartChest(ItemStack chest) {
        bh_cartChestItem = chest;
        bh_push(BH_CART_CHEST, !chest.isEmpty());
    }

    @Override
    public SimpleContainer bh_getCartChestContainer() {
        if (bh_cartChestContainer == null) {
            bh_cartChestContainer = new SimpleContainer(BH_CART_CHEST_SIZE);
        }
        return bh_cartChestContainer;
    }

    @Override
    public void bh_dropCartChest() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel) || !bh_hasCartChest()) {
            return;
        }
        ItemStack chest = bh_cartChestItem.isEmpty() ? new ItemStack(Items.CHEST) : bh_cartChestItem;
        bh_setCartChest(ItemStack.EMPTY);
        if (bh_cartChestContainer != null) {
            BhHorseStorage.dropContainerContents(self, serverLevel, bh_cartChestContainer);
        }
        self.spawnAtLocation(chest);
    }

    @Override
    public boolean bh_hasCartPlough() {
        return this.entityData.get(BH_CART_PLOW);
    }

    @Override
    public ItemStack bh_getCartPlough() {
        return bh_cartPlow;
    }

    @Override
    public void bh_setCartPlough(ItemStack hoe) {
        bh_cartPlow = hoe;
        bh_push(BH_CART_PLOW, !hoe.isEmpty());
    }

    @Override
    public void bh_dropCartPlough() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel) || bh_cartPlow.isEmpty()) {
            return;
        }
        ItemStack hoe = bh_cartPlow;
        bh_setCartPlough(ItemStack.EMPTY);
        self.spawnAtLocation(hoe);
    }

    @Override
    public boolean bh_hasAnyEquipment() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self.isSaddled()
                || !inventory.getItem(AbstractHorse.INV_SLOT_ARMOR).isEmpty()) {
            return true;
        }
        return !this.inventory.isEmpty() || !bh_gearContainer.isEmpty() || !bh_chestContainer.isEmpty()
                || !bh_bannerContainer.isEmpty()
                || bh_hasCartChest() || bh_hasCartPlough();
    }

    @Override
    public void bh_disown() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        self.ejectPassengers();
        self.setOwnerUUID(null);
        self.setTamed(false);
        bh_setBond(0);
        bh_setHome(null);
        bh_setWanderCenter(self.blockPosition());
        bh_setCommand(BhContent.COMMAND_WANDER.key());
        bh_setOwner(null);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_onWrite(CompoundTag output, CallbackInfo ci) {
        if (!bh_extra.isEmpty()) output.put("BH_Extra", bh_extra.copy());
        if (bh_ours()) output.put("BH_Abilities", bh_abilities.write());
        output.put("BH_Bonding", bh_bonding.write());
        if (bh_owner != null) {
            output.putUUID("BH_Owner", bh_owner);
        }
        output.putString("BH_CommandId", bh_command.location().toString());
        output.putInt("BH_Bond", bh_bond);
        output.putInt("BH_BondRemainder", bh_bondRemainder);
        output.putLong("BH_RescueReadyAt", bh_rescueReadyAt);
        output.putLong("BH_BrushReadyAt", bh_brushReadyAt);
        output.putInt("BH_Generation", bh_generation);
        output.putUUID("BH_Identity", bh_getIdentity());
        output.putInt("BH_NameTagBondGiven", bh_nameTagBondReceived ? 1 : 0);
        if (bh_home != null) {
            bh_writeBlockPos(output, "BH_Home", bh_home);
        }
        if (bh_homeDim != null) {
            output.putString("BH_HomeDim", bh_homeDim.location().toString());
        }
        if (bh_wanderCenter != null) {
            bh_writeBlockPos(output, "BH_WanderCenter", bh_wanderCenter);
        }
        AbstractHorse self = (AbstractHorse) (Object) this;
        BhHorseStorage.writeContainer(output, "BH_Gear", bh_gearContainer);
        BhHorseStorage.writeContainer(output, "BH_Banner", bh_bannerContainer);
        BhHorseStorage.writeContainer(output, "BH_Chest", bh_chestContainer);
        output.putBoolean("BH_CartChestOn", this.entityData.get(BH_CART_CHEST));
        if (!bh_cartChestItem.isEmpty()) {
            output.put("BH_CartChestItem", bh_cartChestItem.save(new CompoundTag()));
        }
        output.putBoolean("BH_CartChestWide", true);
        if (bh_cartId != null) output.putUUID("BH_CartId", bh_cartId);
        if (bh_cartChestContainer != null) {
            BhHorseStorage.writeContainer(output, "BH_CartChest", bh_cartChestContainer);
        }
        if (!bh_cartPlow.isEmpty()) {
            output.put("BH_CartPlow", bh_cartPlow.save(new CompoundTag()));
        }
        output.putString("BH_GenderId", this.entityData.get(BH_GENDER_ID));
        String breedRaw = this.entityData.get(BH_BREED_ID);
        if (!breedRaw.isEmpty()) {
            output.putString("BH_BreedId", breedRaw);
        }
        output.putString("BH_SpeciesId", this.entityData.get(BH_SPECIES_ID));
        output.putBoolean("BH_BreedMixed", this.entityData.get(BH_BREED_MIXED));
        if (this.entityData.get(BH_GELDED)) {
            output.putBoolean("BH_Gelded", true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_onRead(CompoundTag input, CallbackInfo ci) {
        bh_extra = input.getCompound("BH_Extra").copy();
        bh_owner = input.hasUUID("BH_Owner") ? input.getUUID("BH_Owner") : null;
        bh_cartId = input.hasUUID("BH_CartId") ? input.getUUID("BH_CartId") : null;
        if (bh_owner == null) {
            bh_owner = ((AbstractHorse) (Object) this).getOwnerUUID();
        }
        bh_push(BH_OWNER_ID, bh_owner == null ? "" : bh_owner.toString());
        if (input.contains("BH_CommandId", Tag.TAG_STRING)) {
            ResourceLocation loc = ResourceLocation.tryParse(input.getString("BH_CommandId"));
            bh_command = loc != null ? ResourceKey.create(BhRegistries.COMMAND_TYPES, loc) : BhContent.COMMAND_FOLLOW.key();
        } else if (input.contains("BH_Command", Tag.TAG_INT)) {
            bh_command = bh_legacyCommandKey(input.getInt("BH_Command"));
        } else {
            bh_command = BhContent.COMMAND_FOLLOW.key();
        }
        bh_push(BH_COMMAND_ID, bh_command.location().toString());
        bh_bond = input.getInt("BH_Bond");
        bh_bondRemainder = Math.floorMod(input.getInt("BH_BondRemainder"), 2);
        bh_rescueReadyAt = input.getLong("BH_RescueReadyAt");
        bh_brushReadyAt = input.getLong("BH_BrushReadyAt");
        bh_generation = input.getInt("BH_Generation");
        bh_identity = input.hasUUID("BH_Identity") ? input.getUUID("BH_Identity") : null;
        bh_push(BH_BOND, bh_bond);
        bh_nameTagBondReceived = input.contains("BH_NameTagBondGiven")
                ? input.getInt("BH_NameTagBondGiven") != 0
                : bh_bond > 0;
        bh_home = BhHorseStorage.readLegacyBlockPos(input, "BH_Home");
        bh_homeDim = input.contains("BH_HomeDim", Tag.TAG_STRING)
                ? ResourceKey.create(Registries.DIMENSION, ResourceLocation.tryParse(input.getString("BH_HomeDim")))
                : null;
        bh_wanderCenter = BhHorseStorage.readLegacyBlockPos(input, "BH_WanderCenter");
        if (bh_home != null && bh_homeDim == null) {
            bh_homeDim = ((AbstractHorse) (Object) this).level().dimension();
        }
        bh_applyBondAttributes();
        bh_tuneGen = Tuning.generation();
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (input.contains("Health", Tag.TAG_ANY_NUMERIC) && input.getFloat("Health") > self.getHealth()) {
            self.setHealth(input.getFloat("Health"));
        }
        BhHorseStorage.readContainer(input, "BH_Gear", bh_gearContainer);
        BhHorseStorage.readContainer(input, "BH_Banner", bh_bannerContainer);
        bh_syncBanner();
        BhHorseStorage.readContainer(input, "BH_Chest", bh_chestContainer);
        boolean oldCartChest = input.contains("BH_CartChest", Tag.TAG_BYTE);
        boolean cartChestOn = oldCartChest ? input.getBoolean("BH_CartChest") : input.getBoolean("BH_CartChestOn");
        bh_setCartChest(!cartChestOn ? ItemStack.EMPTY
                : input.contains("BH_CartChestItem", Tag.TAG_COMPOUND)
                ? ItemStack.of(input.getCompound("BH_CartChestItem"))
                : new ItemStack(Items.CHEST));
        if (bh_hasCartChest()) {
            BhHorseStorage.readContainer(input, oldCartChest ? "BH_CartChestItems" : "BH_CartChest", bh_getCartChestContainer());
        }
        bh_setCartPlough(input.contains("BH_CartPlow", Tag.TAG_COMPOUND)
                ? ItemStack.of(input.getCompound("BH_CartPlow"))
                : ItemStack.EMPTY);
        BhHorseStorage.restoreUpgradedSaddle(inventory, input);
        bh_syncGearFlags();
        bh_afterLoad();

        bh_push(BH_GELDED, input.getBoolean("BH_Gelded"));
        if (input.contains("BH_GenderId", Tag.TAG_STRING)) {
            bh_push(BH_GENDER_ID, input.getString("BH_GenderId"));
        } else if (input.contains("BH_Gender", Tag.TAG_INT)) {
            bh_push(BH_GENDER_ID, (input.getInt("BH_Gender") == 0 ? BhContent.MALE : BhContent.FEMALE)
                    .key().location().toString());
        } else {
            bh_push(BH_GENDER_ID, (this.random.nextBoolean() ? BhContent.MALE : BhContent.FEMALE)
                    .key().location().toString());
        }
        if (input.contains("BH_BreedId", Tag.TAG_STRING)) {
            bh_readBreedId(input.getString("BH_BreedId"));
            bh_push(BH_BREED_MIXED, input.getBoolean("BH_BreedMixed"));
        } else if (input.contains("BH_Breed", Tag.TAG_INT)) {
            bh_applyLegacyBreed(HorseBreed.fromId(input.getInt("BH_Breed")));
            bh_push(BH_BREED_MIXED, input.getBoolean("BH_BreedMixed"));
        } else {
            bh_assignBreedPreservingCoat();
        }
        if (input.contains("BH_SpeciesId", Tag.TAG_STRING)) {
            bh_push(BH_SPECIES_ID, input.getString("BH_SpeciesId"));
        } else if (input.contains("BH_Species", Tag.TAG_INT)) {
            bh_push(BH_SPECIES_ID, bh_legacySpeciesKey(input.getInt("BH_Species")).location().toString());
        }

        boolean legacyLarge = input.contains("BH_CartLarge") ? input.getBoolean("BH_CartLarge") : this.bh_mayUseLargeCart();
        ItemStack cartGear = bh_gearContainer.getItem(GearSlot.STABILIZER.ordinal());
        if (input.contains("BH_CartLarge") && cartGear.is(ModItems.HORSE_CART)
                && HorseCartItem.storedType(cartGear) == null) {
            HorseCartItem.setType(cartGear, CartType.defaultFor(legacyLarge));
        }
        if (bh_hasCartChest() && !input.getBoolean("BH_CartChestWide") && !legacyLarge) {
            CartType.widenLegacyRows(bh_getCartChestContainer());
        }
        bh_syncCartType();
        if (bh_ours()) bh_abilities.read(self, this, input.getCompound("BH_Abilities"));
        bh_bonding.read(this, input.getCompound("BH_Bonding"));
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void bh_assignTraitsOnSpawn(ServerLevelAccessor level,
                                        DifficultyInstance difficulty,
                                        MobSpawnType reason,
                                        @Nullable SpawnGroupData groupData,
                                        @Nullable CompoundTag dataTag,
                                        CallbackInfoReturnable<SpawnGroupData> cir) {
        bh_push(BH_GENDER_ID, (this.random.nextBoolean() ? BhContent.MALE : BhContent.FEMALE)
                .key().location().toString());

        if ((Object) this instanceof BhBreedEntity breedEntity) {
            bh_push(BH_BREED_ID, breedEntity.bhFixedBreed().location().toString());
            bh_push(BH_SPECIES_ID, BhContent.SPECIES_NONE.key().location().toString());
            bh_push(BH_BREED_MIXED, false);
            return;
        }

        if (bh_getBreedKey() != null || !bh_getSpecies().equals(BhContent.SPECIES_NONE.key())) {
            return;
        }

        AbstractHorse self = (AbstractHorse) (Object) this;
        HorseBreed species = HorseBreed.speciesFor(self);
        if (species != null) {
            bh_push(BH_SPECIES_ID, BhBreeds.speciesOf(species).location().toString());
            bh_push(BH_BREED_MIXED, false);
        }
    }

    @Unique
    private static ResourceKey<CommandType> bh_legacyCommandKey(int ordinal) {
        return switch (ordinal) {
            case 1 -> BhContent.COMMAND_STAY.key();
            case 2 -> BhContent.COMMAND_RETURN_HOME.key();
            case 3 -> BhContent.COMMAND_SET_HOME.key();
            case 4 -> BhContent.COMMAND_WANDER.key();
            case 5 -> BhContent.COMMAND_ABILITY.key();
            default -> BhContent.COMMAND_FOLLOW.key();
        };
    }

    @Unique
    private static ResourceKey<SpeciesType> bh_legacySpeciesKey(int ordinal) {
        return switch (ordinal) {
            case 1 -> BhContent.SPECIES_DONKEY.key();
            case 2 -> BhContent.SPECIES_MULE.key();
            case 3 -> BhContent.SPECIES_SKELETON.key();
            case 4 -> BhContent.SPECIES_ZOMBIE.key();
            default -> BhContent.SPECIES_NONE.key();
        };
    }

    @Unique
    private void bh_readBreedId(String raw) {
        if (raw.indexOf(':') < 0) {
            bh_applyLegacyBreed(HorseBreed.byId(raw));
            return;
        }
        ResourceLocation loc = ResourceLocation.tryParse(raw);
        if (loc != null && BhRegistries.breedTypeRegistry().containsKey(loc)) {
            bh_push(BH_BREED_ID, loc.toString());
            bh_push(BH_SPECIES_ID, BhContent.SPECIES_NONE.key().location().toString());
            return;
        }
        bh_push(BH_BREED_ID, "");
        bh_push(BH_SPECIES_ID, BhContent.SPECIES_NONE.key().location().toString());
    }

    @Unique
    private void bh_applyLegacyBreed(HorseBreed legacy) {
        ResourceKey<BreedType> key = BhBreeds.keyOf(legacy);
        if (key != null) {
            bh_push(BH_BREED_ID, key.location().toString());
            bh_push(BH_SPECIES_ID, BhContent.SPECIES_NONE.key().location().toString());
        } else {
            bh_push(BH_BREED_ID, "");
            bh_push(BH_SPECIES_ID, BhBreeds.speciesOf(legacy).location().toString());
        }
    }

    @Unique
    private static void bh_writeBlockPos(CompoundTag tag, String key, BlockPos pos) {
        tag.putInt(key + "X", pos.getX());
        tag.putInt(key + "Y", pos.getY());
        tag.putInt(key + "Z", pos.getZ());
    }

    @Unique
    private void bh_assignBreedPreservingCoat() {
        HorseBreed picked = BhHorseTraits.pickBreed((AbstractHorse) (Object) this, this.random);
        bh_applyLegacyBreed(picked);
        bh_push(BH_BREED_MIXED, false);
    }

    @Inject(method = "createInventory", at = @At("TAIL"))
    private void bh_onCreateInventory(CallbackInfo ci) {
        bh_afterInventoryChange();
        this.bh_syncGearFlags();
    }

    @Inject(method = "containerChanged", at = @At("TAIL"))
    private void bh_onContainerChanged(Container invBasic, CallbackInfo ci) {
        this.bh_syncGearFlags();
    }

    @Override
    public @Nullable UUID bh_getCombatTarget() {
        return this.bh_combatTarget;
    }

    @Override
    public void bh_setCombatTarget(@Nullable UUID target) {
        this.bh_combatTarget = target;
        this.bh_syncCombatState();
    }

    @Override
    public int bh_getSpookTicks() {
        return this.bh_spookTicks;
    }

    @Override
    public void bh_setSpookTicks(int ticks) {
        this.bh_spookTicks = Math.max(0, ticks);
        this.bh_syncCombatState();
    }

    @Override
    public int bh_getHazardEscapeTicks() {
        return this.bh_hazardEscapeTicks;
    }

    @Override
    public void bh_setHazardEscapeTicks(int ticks) {
        this.bh_hazardEscapeTicks = Math.max(0, ticks);
    }

    @Override
    public @Nullable Herd bh_getHerd() {
        return this.bh_herd;
    }

    @Override
    public void bh_setHerd(@Nullable Herd herd) {
        this.bh_herd = herd;
    }

    @Override
    public @Nullable BreedAbility bh_currentAbility() {
        this.bh_abilities.initialize((AbstractHorse) (Object) this, this);
        return this.bh_abilities.current();
    }

    @Override
    public List<BreedAbility> bh_allAbilities() {
        this.bh_abilities.initialize((AbstractHorse) (Object) this, this);
        return this.bh_abilities.all();
    }

    @Override
    public List<ResourceKey<AbilityType>> bh_activeAbilities() {
        return this.bh_abilities.active((AbstractHorse) (Object) this, this);
    }

    @Override
    public boolean bh_activateAbility(ResourceKey<AbilityType> ability) {
        return this.bh_abilities.activate((AbstractHorse) (Object) this, this, ability);
    }

    @Override
    public int bh_getCombatState() {
        return this.entityData.get(BH_COMBAT);
    }

    @Override
    public int bh_getKickTicks() {
        return this.entityData.get(BH_KICK);
    }

    @Override
    public void bh_setKickTicks(int ticks) {
        bh_push(BH_KICK, Math.max(0, ticks));
    }

    @Override
    public int bh_getBegSide() {
        return this.entityData.get(BH_BEG);
    }

    @Override
    public void bh_setBegSide(int side) {
        bh_push(BH_BEG, side);
    }

    @Override
    public double bh_idleSpeedModifier(double requested) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!this.bh_isOwned() || self.isVehicle() || !bh_idling()) {
            return requested;
        }
        AttributeInstance speed = self.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null || speed.getValue() <= 0.0D) {
            return requested;
        }
        double ceiling = Math.min(requested * speed.getBaseValue(), BH_IDLE_TROT_SPEED);
        return Math.min(requested, ceiling / speed.getValue());
    }

    private boolean bh_idling() {
        return this.goalSelector.getRunningGoals().anyMatch(running ->
                running.getFlags().contains(Goal.Flag.MOVE) && (running.getGoal() instanceof RandomStrollGoal
                        || running.getGoal() instanceof TemptGoal
                        || running.getGoal() instanceof FollowParentGoal
                        || running.getGoal() instanceof BreedGoal
                        || running.getGoal() instanceof HorseWanderBoundsGoal));
    }

    @Override
    public float bh_getBegTilt(float partialTick) {
        return Mth.lerp(partialTick, this.bh_begTiltO, this.bh_begTilt) * this.bh_begLean;
    }

    @Override
    public int bh_getJumpCue() {
        return this.bh_jumpCue;
    }

    @Override
    public void bh_cueJump() {
        this.bh_jumpCue++;
    }

    @Unique
    private void bh_syncCombatState() {
        int next = this.bh_spookTicks > 0 ? 2 : this.bh_combatTarget != null ? 1 : 0;
        if (this.entityData.get(BH_COMBAT) != next) {
            bh_push(BH_COMBAT, next);
        }
    }

    @Override
    public int bh_getGear() {
        return ((AbstractHorse) (Object) this).level().isClientSide()
                ? this.entityData.get(BH_GEAR)
                : bh_gear;
    }

    @Override
    public void bh_setGear(int gear) {
        this.bh_gear = Mth.clamp(gear, 0, BhGears.TOP_GEAR);
        bh_push(BH_GEAR, this.bh_gear);
    }

    @Override
    public Vec3 bh_getKnownMovement() {
        return this.bh_moved;
    }

    @Override
    public int bh_getStompTicks() {
        return this.entityData.get(BH_STOMP);
    }

    @Override
    public void bh_setStompTicks(int ticks) {
        bh_push(BH_STOMP, Math.max(0, ticks));
    }

    @Override
    public int bh_getSurge() {
        return bh_getAbilitySurge(bh_channel);
    }

    @Override
    public void bh_setSurge(int packed) {
        bh_setAbilitySurge(bh_channel, packed);
    }

    @Override
    public void bh_setSurgeChannel(int slot) {
        bh_channel = slot;
    }

    @Unique
    private static EntityDataAccessor<Integer> bh_surgeKey(int slot) {
        return switch (slot) {
            case 0 -> BH_SURGE;
            case 1 -> BH_SURGE_1;
            case 2 -> BH_SURGE_2;
            case 3 -> BH_SURGE_3;
            default -> throw new IllegalArgumentException("Ability surge slot out of range: " + slot);
        };
    }

    @Override
    public int bh_getAbilitySurge(int slot) {
        return this.entityData.get(bh_surgeKey(slot));
    }

    @Override
    public void bh_setAbilitySurge(int slot, int packed) {
        EntityDataAccessor<Integer> key = bh_surgeKey(slot);
        if (this.entityData.get(key) != packed) {
            bh_push(key, packed);
        }
    }

    @Override
    public int bh_getPerkSurge() {
        return this.entityData.get(BH_PERK);
    }

    @Override
    public void bh_setPerkSurge(int packed) {
        if (this.entityData.get(BH_PERK) != packed) {
            bh_push(BH_PERK, packed);
        }
    }

    @Override
    public int bh_getPulse() {
        return this.entityData.get(BH_PULSE);
    }

    @Override
    public void bh_setPulse(int packed) {
        if (bh_channel > 0) {
            int phase = BhSurge.phase(bh_getAbilitySurge(bh_channel));
            if (phase == BhSurge.IDLE || phase == BhSurge.PULSE) bh_setAbilitySurge(bh_channel, packed);
            return;
        }
        if (this.entityData.get(BH_PULSE) != packed) {
            bh_push(BH_PULSE, packed);
        }
    }

    @Override
    public int bh_getCharge() {
        return this.entityData.get(BH_CHARGE);
    }

    @Override
    public void bh_setCharge(int fill) {
        if (this.entityData.get(BH_CHARGE) != fill) {
            bh_push(BH_CHARGE, fill);
        }
    }

    @Override
    public boolean bh_isFreeLook() {
        return this.entityData.get(BH_FREE_LOOK);
    }

    @Override
    public void bh_setFreeLook(boolean freeLook) {
        if (this.entityData.get(BH_FREE_LOOK) != freeLook) {
            bh_push(BH_FREE_LOOK, freeLook);
        }
    }

    @Override
    public int bh_getGaitGear() {
        return this.entityData.get(BH_GAIT_GEAR);
    }

    @Override
    public void bh_setGaitGear(int gear) {
        bh_push(BH_GAIT_GEAR, Mth.clamp(gear, 0, BhGears.TOP_GEAR));
    }

    @Inject(method = "getRiddenSpeed", at = @At("RETURN"), cancellable = true)
    private void bh_applyGearSpeed(
            Player rider,
            CallbackInfoReturnable<Float> cir) {
        if (!bh_ours()) return;
        cir.setReturnValue(BhGears.riddenSpeed(bh_gear, cir.getReturnValueF()));
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void bh_hearthShoeHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (HearthShoes.shrugsOff(this, source)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void bh_neighWhenHurt(
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!cir.getReturnValueZ()
                || !(self instanceof Horse)
                || self.getRandom().nextFloat() >= BH_HURT_NEIGH_CHANCE) {
            return;
        }
        self.level().playSound(null, self.getX(), self.getY(), self.getZ(),
                ModSounds.HORSE_NEIGH, self.getSoundSource(), 1.0F, 1.0F);
    }


    @ModifyConstant(method = "aiStep", constant = @Constant(intValue = 300))
    private int bh_grazeLessOften(int vanillaInterval) {
        return bh_ours() ? BH_GRAZE_ROLL_INTERVAL : vanillaInterval;
    }

    @Redirect(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;"
                            + "canEatGrass()Z"))
    private boolean bh_gateGrazing(AbstractHorse horse) {
        if (!horse.canEatGrass()) {
            return false;
        }
        if (!bh_ours()) {
            return true;
        }
        if (this.bh_mayGraze(horse)) {
            return true;
        }
        if (horse.isEating()) {
            horse.setEating(false);
            this.eatingCounter = 0;
        }
        return false;
    }

    @Unique
    private boolean bh_mayGraze(AbstractHorse horse) {
        if (horse.isVehicle() || horse.tickCount < this.bh_grazeBlockedUntilTick
                || this.bh_herd != null && this.bh_herd.moving()) {
            return false;
        }
        if (!this.bh_isOwned()) {
            return true;
        }
        ResourceKey<CommandType> command = this.bh_getCommand();
        return command.equals(BhContent.COMMAND_WANDER.key()) || command.equals(BhContent.COMMAND_STAY.key());
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void bh_stopGrazingWhenHurt(
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            AbstractHorse self = (AbstractHorse) (Object) this;
            this.bh_grazeBlockedUntilTick = self.tickCount + BH_GRAZE_HURT_COOLDOWN_TICKS;
            this.bh_combat.onHurt(self, this, source);
            if (bh_ours() && !self.isVehicle() && source.is(BH_FLEES_BLOCK) && BhFeature.HAZARD_ESCAPE.on()) {
                this.bh_hazardEscapeTicks = BH_HAZARD_ESCAPE_TICKS;
                // a horse rearing at the pain cannot move, and would rear again at each new hurt
                this.bh_clearStanding();
            }
            if (this.bh_herd != null && source.getEntity() instanceof LivingEntity threat
                    && self.level() instanceof ServerLevel server && this.bh_herd.bolt(server, threat.position())) {
                this.bh_setSpookTicks(0);
            }
        }
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void bh_loseBondWhenOwnerHits(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!cir.getReturnValueZ() || !bh_ours() || self.level().isClientSide()) return;
        if (source.getEntity() instanceof Player player && player.getUUID().equals(this.bh_getOwner())
                && !self.hasPassenger(player)) {
            Bonding.hitByOwner(this);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void bh_tick(CallbackInfo ci) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (BhVanillaHorseSwap.trySwap(self) || HorseTracker.discardIfStale(self)) {
            return;
        }
        if (!self.level().isClientSide() && bh_tuneGen != Tuning.generation()) {
            bh_tuneGen = Tuning.generation();
            bh_applyBondAttributes();
        }
        if (self.level().isClientSide()) {
            int side = this.entityData.get(BH_BEG);
            if (side != 0) this.bh_begLean = side;
            this.bh_begTiltO = this.bh_begTilt;
            this.bh_begTilt += ((side != 0 ? 1.0F : 0.0F) - this.bh_begTilt) * 0.2F;
        }
        Vec3 now = self.position();
        this.bh_moved = this.bh_lastPos == null ? Vec3.ZERO : now.subtract(this.bh_lastPos);
        this.bh_lastPos = now;
        for (HorseFeature feature : this.bh_features()) {
            feature.tick(self, this);
        }
    }

    @Unique
    private void bh_clearGearWhenUnridden(AbstractHorse self) {
        if (self.getControllingPassenger() == null) {
            if (bh_gear != 0) {
                bh_setGear(0);
                bh_setGaitGear(0);
            }
            bh_setFreeLook(false);
            for (int slot = 0; slot < BhSurge.ABILITY_SLOTS; slot++) {
                bh_setAbilitySurge(slot, 0);
            }
            bh_setPerkSurge(0);
            bh_setPulse(0);
            bh_setCharge(BhSurge.HIDDEN);
        }
    }

    @Inject(method = "isFood", at = @At("RETURN"), cancellable = true)
    private void bh_breedingFoodIsFood(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (bh_ours() && this.bh_getBreed().isZombie() && BhAbility.ZOMBIE_RATIONS.on() && stack.is(Items.ROTTEN_FLESH)) {
            cir.setReturnValue(true);
            return;
        }
        if (!cir.getReturnValueZ() && bh_ours() && (BhConfig.breedingFood(stack) || stack.is(BH_SNACKS))) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "handleEating", at = @At("HEAD"))
    private void bh_noteLoveBeforeEating(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        this.bh_lovedBeforeEating = this.isInLove();
        this.bh_eats++;
    }

    @Override
    public int bh_eatCount() {
        return this.bh_eats;
    }

    @Override
    public InteractionResult bh_afterOtherFeed(Player player, Item food, int eatsBefore, InteractionResult res) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (this.bh_eats != eatsBefore || !bh_ours() || self.level().isClientSide()) return res;
        if (this.bh_getBreed().isUndead() || this.bh_getBreed().isMule()) return res;
        ItemStack fed = new ItemStack(food);
        if (!BhConfig.breedingFood(fed) || !self.isTamed() || this.getAge() != 0 || this.isInLove()) return res;
        this.setInLove(player);
        if (!this.isInLove() || res.consumesAction()) return res;
        ItemStack held = player.getMainHandItem().is(food) ? player.getMainHandItem() : player.getOffhandItem();
        if (held.is(food) && !player.getAbilities().instabuild) {
            held.shrink(1);
        }
        this.eating();
        this.gameEvent(GameEvent.EAT);
        return InteractionResult.SUCCESS;
    }

    @Inject(method = "handleEating", at = @At("RETURN"), cancellable = true)
    private void bh_eatSnack(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!bh_ours()) return;
        boolean flesh = bh_getBreed().isZombie() && BhAbility.ZOMBIE_RATIONS.on() && stack.is(Items.ROTTEN_FLESH);
        if (cir.getReturnValueZ() || !flesh && !stack.is(BH_SNACKS)) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        FoodProperties food = stack.getItem().getFoodProperties();
        int heal = Math.max(2, food == null ? 0 : food.getNutrition());
        boolean ate = flesh;
        if (flesh && !self.level().isClientSide()) {
            icy.betterhorses.net.feature.breed.RottenRations.feed(self, this);
        }
        if (self.getHealth() < self.getMaxHealth()) {
            self.heal(heal);
            ate = true;
        }
        if (self.isBaby()) {
            self.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                    self.getRandomX(1.0D), self.getRandomY() + 0.5D, self.getRandomZ(1.0D), 0.0D, 0.0D, 0.0D);
            if (!self.level().isClientSide()) {
                self.ageUp(heal * 20);
            }
            ate = true;
        }
        if ((ate || !self.isTamed()) && self.getTemper() < self.getMaxTemper() && !self.level().isClientSide()) {
            self.modifyTemper(3);
            ate = true;
        }
        if (ate) {
            this.eating();
            this.gameEvent(GameEvent.EAT);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "handleEating", at = @At("RETURN"), cancellable = true)
    private void bh_breedFromConfiguredFood(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!bh_ours() || self.level().isClientSide()) return;
        if (bh_getBreed().isUndead() || bh_getBreed().isMule()) return;
        if (!BhConfig.breedingFood(stack)) {
            if (!this.bh_lovedBeforeEating && this.isInLove()) {
                this.resetLove();
            }
            return;
        }
        if (!self.isTamed() || this.getAge() != 0 || this.isInLove()) return;
        this.setInLove(player);
        if (!cir.getReturnValueZ()) {
            this.eating();
            this.gameEvent(GameEvent.EAT);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "fedFood", at = @At("HEAD"), cancellable = true)
    private void bh_markGoldenAppleFeed(Player player, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        this.bh_fedGoldenAppleThisTick = false;
        if (!self.level().isClientSide() && self.isTamed() && self.getAge() > 0
                && (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE))) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        this.bh_fedGoldenAppleThisTick = stack.is(Items.GOLDEN_APPLE);
    }

    @Inject(method = "fedFood", at = @At("RETURN"))
    private void bh_rewardGoldenAppleBond(Player player, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (!bh_ours()) return;
        try {
            AbstractHorse self = (AbstractHorse) (Object) this;
            if (!this.bh_fedGoldenAppleThisTick || self.level().isClientSide() || !cir.getReturnValue().consumesAction()) {
                return;
            }

            if (player.getUUID().equals(this.bh_getOwner())) {
                bh_bonding.fedGapple(self, this);
            }
        } finally {
            this.bh_fedGoldenAppleThisTick = false;
        }
    }

    @Inject(method = "fedFood", at = @At("HEAD"))
    private void bh_noteTreat(Player player, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        this.bh_feedingTreat = bh_ours() && !self.level().isClientSide()
                && player.getUUID().equals(this.bh_getOwner()) && bh_bonding.isTreat(self, stack);
    }

    @Inject(method = "fedFood", at = @At("RETURN"), cancellable = true)
    private void bh_eatTreat(Player player, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (!this.bh_feedingTreat) return;
        this.bh_feedingTreat = false;
        if (!cir.getReturnValue().consumesAction()) {
            this.eating();
            this.gameEvent(GameEvent.EAT);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
        bh_bonding.fedTreat((AbstractHorse) (Object) this, this);
    }

    @Inject(method = "doPlayerRide", at = @At("HEAD"), cancellable = true)
    private void bh_gateOwnerOnlyMount(Player player, CallbackInfo ci) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self.level().isClientSide() || !BhConfig.horseExclusivityEnabled()) return;
        if (this.bh_maySaddleUp(player.getUUID())) return;
        if (BhHorseInteraction.riderMayLeadPillion(self, this)) return;
        self.playSound(SoundEvents.HORSE_ANGRY, 1.0F, 1.0F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable(this.bh_getBreed().noun("message.icys-better-horses.not_owner")));
        }
        if (player.getVehicle() == self) {
            player.stopRiding();
        }
        ci.cancel();
    }

    @Inject(
            method = "doPlayerRide",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;setStanding(Z)V",
                    shift = At.Shift.AFTER),
            cancellable = true)
    private void bh_rotateHorseInsteadOfPlayer(Player player, CallbackInfo ci) {
        if (BhHorseInteraction.rotateHorseInsteadOfPlayer((AbstractHorse) (Object) this, this, player)) {
            ci.cancel();
        }
    }

    @Inject(method = "getDismountLocationForPassenger", at = @At("HEAD"), cancellable = true)
    private void bh_dismountWhereRiderLooks(LivingEntity passenger, CallbackInfoReturnable<Vec3> cir) {
        Vec3 spot = this.getDismountLocationInDirection(
                getCollisionHorizontalEscapeVector(this.getBbWidth(), passenger.getBbWidth(), passenger.getYRot()),
                passenger);
        if (spot != null) {
            cir.setReturnValue(spot);
        }
    }

    @Inject(method = "tameWithName", at = @At("HEAD"), cancellable = true)
    private void bh_refuseOverBondLimit(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self.level().isClientSide() || player.getUUID().equals(this.bh_getOwner())
                || !icy.betterhorses.net.HorseTracker.atBondLimit(player.getUUID())) {
            return;
        }
        self.ejectPassengers();
        self.makeMad();
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable(icy.betterhorses.net.HorseManagement.MSG_BOND_LIMIT));
        }
        cir.setReturnValue(false);
    }

    @Inject(method = "tameWithName", at = @At("RETURN"))
    private void bh_claimHorseOnTame(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!cir.getReturnValueZ() || self.level().isClientSide() || player.getUUID().equals(this.bh_getOwner())) {
            return;
        }

        this.bh_setOwner(player.getUUID());
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable(this.bh_getBreed().noun("message.icys-better-horses.claimed")));
            BhCriteria.fire(serverPlayer, BhCriteria.OWN_HORSE);
            BhCriteria.fireBreed(serverPlayer, this.bh_getBreed());
            BhCriteria.fireOwnedHorseCount(serverPlayer);
            BhStamps.award(serverPlayer, this.bh_getBreed(), BhStamps.TAMED);
        }
    }

    @Inject(method = "openCustomInventoryScreen", at = @At("HEAD"), cancellable = true)
    private void bh_blockNonOwnerInventoryAccess(Player player, CallbackInfo ci) {
        if (!bh_ours()) return;
        if (BhHorseInteraction.blockNonOwnerInventoryAccess((AbstractHorse) (Object) this, this, player)) {
            ci.cancel();
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void bh_geldHorse(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!bh_ours()) return;
        InteractionResult result = BhHorseInteraction.geld((AbstractHorse) (Object) this, this, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void bh_brushHorse(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!bh_ours() || !player.getItemInHand(hand).is(Items.BRUSH)) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!self.isTamed()) return;
        if (!self.level().isClientSide() && self.level().getGameTime() >= bh_brushReadyAt) {
            BhHorseTraits.grantBond(this, 1);
            bh_brushReadyAt = self.level().getGameTime() + BH_BRUSH_COOLDOWN;
            self.playSound(SoundEvents.BRUSH_GENERIC, 0.4F, 1.0F);
        }
        cir.setReturnValue(InteractionResult.sidedSuccess(self.level().isClientSide()));
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void bh_equipGearFromHand(
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir) {
        if (!bh_ours()) return;
        InteractionResult result = BhHorseInteraction.equipGearFromHand(
                (AbstractHorse) (Object) this, this, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void bh_allowSecondPlayerRider(
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!self.isVehicle()
                || self.isBaby()
                || self.hasPassenger(player)
                || self.getPassengers().size() >= BhHorseSteering.bh_seatCount(this)) {
            return;
        }

        ItemStack heldItem = player.getItemInHand(hand);
        if (self.isTamed() && !heldItem.isEmpty() && self.isFood(heldItem)) {
            InteractionResult fed = self.fedFood(player, heldItem);
            if (fed.consumesAction()) {
                cir.setReturnValue(fed);
                return;
            }
        }

        InteractionResult animalResult = super.mobInteract(player, hand);
        if (animalResult.consumesAction()) {
            cir.setReturnValue(animalResult);
            return;
        }

        if (self.isTamed() && player.isSecondaryUseActive()) {
            self.openCustomInventoryScreen(player);
            cir.setReturnValue((self.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
            return;
        }

        if (!heldItem.isEmpty()) {
            InteractionResult heldItemResult = heldItem.interactLivingEntity(player, self, hand);
            if (heldItemResult.consumesAction()) {
                cir.setReturnValue(heldItemResult);
                return;
            }
        }

        if (!BhConfig.multiRidingEnabled()) {
            return;
        }

        this.doPlayerRide(player);
        cir.setReturnValue((self.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void bh_adjustFallDamage(float distance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        icy.betterhorses.net.feature.breed.Earthshaker.land(self, this, distance);
        BhHorseInteraction.StabilizerLanding landing =
                BhHorseInteraction.stabilizerLanding(self, this, distance);
        if (landing == BhHorseInteraction.StabilizerLanding.ABSORBED) {
            cir.setReturnValue(false);
            return;
        }

        double waiver = ArchetypePerks.fallDamageWaiver(BhBreedData.of(this.bh_getBreedKey()).archetype());
        if (waiver > 0.0D && distance < waiver) {
            if (distance > 1.0D) {
                self.playSound(SoundEvents.HORSE_LAND, 0.4F, 1.0F);
            }
            if (distance > self.getMaxFallDistance()) {
                BhSurge.pulsePerk(this, ArchetypePerks.FALL_BADGE);
            }
            cir.setReturnValue(false);
            return;
        }

        if (landing == BhHorseInteraction.StabilizerLanding.PASS_THROUGH) {
            return;
        }

        if (!this.bh_hasHoovesGear()) {
            return;
        }

        if (distance > 1.0D) {
            self.playSound(SoundEvents.HORSE_LAND, 0.4F, 1.0F);
        }

        int reducedDamage = this.calculateFallDamage(distance,
                damageMultiplier * BH_HOOVES_FALL_DAMAGE_MULTIPLIER * HoofEnchants.fallScale(this));
        if (reducedDamage <= 0) {
            cir.setReturnValue(false);
            return;
        }

        self.hurt(source, reducedDamage);
        if (self.isVehicle()) {
            for (Entity passenger : self.getIndirectPassengers()) {
                passenger.hurt(source, reducedDamage);
            }
        }

        this.playBlockFallSound();
        cir.setReturnValue(true);
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void bh_dropGearAndChest(CallbackInfo ci) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!(self.level() instanceof ServerLevel level)) return;
        HorseCartEntity.strand(self);
        bh_dropCartChest();
        bh_dropCartPlough();
        BhHorseStorage.dropContainerContents(self, level, bh_gearContainer);
        BhHorseStorage.dropContainerContents(self, level, bh_bannerContainer);
        BhHorseStorage.dropContainerContents(self, level, bh_chestContainer);
        bh_syncGearFlags();
        bh_syncBanner();
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void bh_onRegisterGoals(CallbackInfo ci) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        goalSelector.addGoal(1, new HorseEscapeHazardGoal(self));
        goalSelector.addGoal(1, new SpookGoal(self));
        goalSelector.addGoal(1, icy.betterhorses.net.goal.WildWaryGoal.armed(self));
        goalSelector.addGoal(2, icy.betterhorses.net.goal.WildWaryGoal.wary(self));
        goalSelector.addGoal(2, new DefendOwnerGoal(self));
        goalSelector.addGoal(3, new HorseStayGoal(self));
        goalSelector.addGoal(3, new HorseFollowOwnerGoal(self));
        goalSelector.addGoal(3, new HorseReturnHomeGoal(self));
        goalSelector.addGoal(3, new HorseWanderBoundsGoal(self));
        goalSelector.addGoal(4, new icy.betterhorses.net.feature.breed.FieldHand.TendGoal(self));
        goalSelector.addGoal(4, new icy.betterhorses.net.feature.breed.MiniatureCompanion.FetchGoal(self));
        goalSelector.addGoal(5, new HorseBegGoal(self));
        goalSelector.addGoal(5, new HerdGoal(self, false));
        goalSelector.addGoal(3, new HerdGoal(self, true));
    }

    @Shadow private float standAnimO;

    @Unique private static final TagKey<Item> BH_SNACKS = TagKey.create(Registries.ITEM,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "horse_snacks"));

    @Inject(method = "positionRider(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V", at = @At("TAIL"))
    private void bh_offsetSecondPassenger(Entity passenger, Entity.MoveFunction move, CallbackInfo ci) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!self.hasPassenger(passenger)) return;
        if (this.bh_hasCartGear()) {
            BhRiderSeat.publish(self.getId(), Vec3.ZERO);
            Vec3 seat = HorseCartEntity.benchSeatOffset(
                    self, BhHorseSteering.benchSeatIndex(self, passenger));
            move.accept(passenger, self.getX() + seat.x,
                    self.getY() + seat.y - BhRiderSeat.seatDrop(passenger),
                    self.getZ() + seat.z);
            return;
        }
        float yaw = self.yBodyRot * Mth.DEG_TO_RAD;
        double rear = 0.7D * this.standAnimO * BhRiderSeat.REAR_CAMERA_FOLLOW;
        Vec3 shift = new Vec3(rear * Mth.sin(yaw),
                0.15D * this.standAnimO * BhRiderSeat.REAR_CAMERA_FOLLOW + BhRiderSeat.seatLift(self),
                -rear * Mth.cos(yaw));
        BhRiderSeat.publish(self.getId(), shift);
        double height = self.getPassengersRidingOffset();
        height += self instanceof BhBreedHorse
                ? -BhRiderSeat.seatDrop(passenger)
                : passenger.getMyRidingOffset();
        Vec3 seat = self.position().add(shift).add(0.0D, height, 0.0D);
        Vec3 offset = BhHorseSteering.multiRiderOffset(self, passenger);
        if (offset != null) seat = seat.add(offset);
        move.accept(passenger, seat.x, seat.y, seat.z);
    }

    @Inject(method = "getRiddenRotation", at = @At("HEAD"), cancellable = true)
    private void bh_allowMountedFreeCamera(LivingEntity rider, CallbackInfoReturnable<Vec2> cir) {
        if (!bh_ours()) return;
        if (!(rider instanceof Player player)) {
            return;
        }

        AbstractHorse self = (AbstractHorse) (Object) this;

        Vec2 rotation = BhHorseSteering.riddenRotation(self, this, player);
        if (rotation != null) {
            cir.setReturnValue(rotation);
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (!bh_ours()) return super.canAddPassenger(passenger);
        return BhHorseSteering.canAddPassenger((AbstractHorse) (Object) this, this, passenger);
    }


    @Inject(method = "getControllingPassenger", at = @At("RETURN"), cancellable = true)
    private void bh_keepPlayerAtTheReins(CallbackInfoReturnable<LivingEntity> cir) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (cir.getReturnValue() != null
                || !this.bh_hasCartGear()
                || !self.isSaddled()) {
            return;
        }

        for (Entity passenger : self.getPassengers()) {
            if (passenger instanceof Player player) {
                cir.setReturnValue(player);
                return;
            }
        }
    }

    @Unique
    private void bh_applyBondAttributes() {
        BhHorseTraits.applyBondAttributes((AbstractHorse) (Object) this, bh_bond);
    }

    @Unique
    private boolean bh_hasHoovesGear() {
        return BhConfig.hoovesEnabled() && this.bh_hasGear(GearSlot.HOOVES);
    }

    @Unique
    private void bh_dropChestContents() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel)) return;
        BhHorseStorage.dropContainerContents(self, serverLevel, bh_chestContainer);
    }

    @Unique
    private void bh_syncGearFlags() {
        if (((AbstractHorse) (Object) this).level().isClientSide()) {
            return;
        }
        int flags = 0;
        for (GearSlot slot : GearSlot.values()) {
            if (slot.accepts(this.bh_gearContainer.getItem(slot.ordinal()))
                    && !this.bh_gearContainer.getItem(slot.ordinal()).isEmpty()) {
                flags |= 1 << slot.ordinal();
            }
        }

        bh_push(BH_GEAR_FLAGS, flags);
        boolean hasCart = this.bh_gearContainer.getItem(GearSlot.STABILIZER.ordinal()).is(ModItems.HORSE_CART);
        bh_push(BH_CART, hasCart);
        DyeColor carpet = GearSlot.carpetColor(this.bh_gearContainer.getItem(GearSlot.CARPET.ordinal()));
        bh_push(BH_CARPET, carpet == null ? -1 : carpet.getId());
        bh_syncCartType();
        bh_push(BH_ENDER_CHEST,
                this.bh_gearContainer.getItem(GearSlot.CHEST.ordinal()).is(Items.ENDER_CHEST));
        bh_push(BH_UPGRADED_SADDLE,
                this.inventory != null && this.inventory.getItem(0).is(ModItems.UPGRADED_SADDLE));
        this.entityData.set(BH_BARDING,
                this.inventory != null
                        ? this.inventory.getItem(AbstractHorse.INV_SLOT_ARMOR)
                        : ItemStack.EMPTY);
        this.bh_syncStabilizerCharge();
    }

    @Override
    public float bh_getStabilizerCharge() {
        return this.entityData.get(BH_STABILIZER_CHARGE) / 1000.0F;
    }

    @Override
    public void bh_syncStabilizerCharge() {
        ItemStack harness = this.bh_gearContainer.getItem(GearSlot.STABILIZER.ordinal());
        int charge = 0;
        if (harness.is(ModItems.HORSE_STABILIZER)) {
            int usable = harness.getMaxDamage() - 1;
            charge = usable <= 0 ? 0 : Math.max(0, usable - harness.getDamageValue()) * 1000 / usable;
        }
        bh_push(BH_STABILIZER_CHARGE, charge);
    }

    @Override
    public boolean bh_hasEnderChestGear() {
        return this.entityData.get(BH_ENDER_CHEST);
    }

    @Override
    public boolean bh_hasCartGear() {
        return this.entityData.get(BH_CART);
    }

    @Override
    public @Nullable DyeColor bh_getCarpet() {
        int id = this.entityData.get(BH_CARPET);
        return id < 0 ? null : DyeColor.byId(id);
    }

    @Override
    public void bh_ridePlayer(Player player) {
        this.doPlayerRide(player);
    }

    @Override
    public void bh_clearStanding() {
        ((AbstractHorse) (Object) this).setStanding(false);
        this.standCounter = 0;
    }

    @Redirect(
            method = "handleStartJump(I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;"
                            + "standIfPossible()V"))
    private void bh_noRearOnStartJump(AbstractHorse horse) {
        if (!bh_ours()) horse.standIfPossible();
    }

    @Inject(method = "standIfPossible", at = @At("HEAD"), cancellable = true)
    private void bh_noRearInMidair(CallbackInfo ci) {
        if (!bh_ours()) return;
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!self.onGround()
                || this.bh_herd != null && this.bh_herd.moving()
                || (self.hurtTime > 0
                    && ArchetypePerks.suppressesRear(BhBreedData.of(this.bh_getBreedKey()).archetype()))) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "onPlayerJump(I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;"
                            + "standIfPossible()V"))
    private void bh_noRearOnPlayerJump(AbstractHorse horse) {
        if (!bh_ours()) horse.standIfPossible();
    }

    @Inject(method = "executeRidersJump", at = @At("TAIL"))
    private void bh_cueRiderJump(float scale, Vec3 input, CallbackInfo ci) {
        if (bh_ours() && ((AbstractHorse) (Object) this).level().isClientSide()) {
            this.bh_jumpCue++;
        }
    }

    @Inject(method = "handleStartJump", at = @At("TAIL"))
    private void bh_shareJump(int power, CallbackInfo ci) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (!bh_ours() || self.level().isClientSide()) return;
        BhNetworking.sendToTracking(self, new HorseJumpPayload(self.getId()));
        bh_bonding.startJump(self, power);
    }

    @Unique
    private void bh_afterLoad() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        for (HorseFeature feature : this.bh_features()) {
            feature.onLoad(self, this);
        }
    }

    @Unique
    private void bh_afterInventoryChange() {
        AbstractHorse self = (AbstractHorse) (Object) this;
        for (HorseFeature feature : this.bh_features()) {
            feature.onInventoryChanged(self, this);
        }
    }
}
