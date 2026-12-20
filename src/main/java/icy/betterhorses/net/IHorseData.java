package icy.betterhorses.net;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.feature.Bonding;
import icy.betterhorses.net.feature.Herd;
import icy.betterhorses.net.inventory.GearSlot;
import icy.betterhorses.net.registry.BreedType;
import icy.betterhorses.net.registry.CommandType;
import icy.betterhorses.net.registry.GenderType;
import icy.betterhorses.net.registry.SpeciesType;

import java.util.UUID;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public interface IHorseData {
    @Nullable UUID bh_getOwner();
    void bh_setOwner(@Nullable UUID owner);

    ResourceKey<CommandType> bh_getCommand();
    void bh_setCommand(ResourceKey<CommandType> command);

    @Nullable BlockPos bh_getHome();
    void bh_setHome(@Nullable BlockPos pos);
    @Nullable ResourceKey<Level> bh_getHomeDimension();

    @Nullable BlockPos bh_getWanderCenter();
    void bh_setWanderCenter(@Nullable BlockPos pos);

    int bh_getBond();
    void bh_setBond(int level);

    int bh_getGeneration();
    void bh_setGeneration(int generation);

    UUID bh_getIdentity();
    void bh_setIdentity(UUID identity);

    boolean bh_hasReceivedNameTagBond();
    void bh_setReceivedNameTagBond(boolean received);

    ResourceKey<GenderType> bh_getGender();
    void bh_setGender(ResourceKey<GenderType> gender);

    boolean bh_isGelded();
    void bh_setGelded(boolean gelded);

    HorseBreed bh_getBreed();
    void bh_setBreed(HorseBreed breed);

    @Nullable ResourceKey<BreedType> bh_getBreedKey();
    void bh_setBreedKey(@Nullable ResourceKey<BreedType> breed);
    ResourceKey<SpeciesType> bh_getSpecies();
    void bh_setSpecies(ResourceKey<SpeciesType> species);

    boolean bh_isMixedBreed();
    void bh_setMixedBreed(boolean mixed);

    HorseStabilizerState bh_getStabilizerState();
    void bh_setStabilizerState(HorseStabilizerState state);
    int bh_getGearFlags();

    int bh_eatCount();

    net.minecraft.nbt.CompoundTag bh_persistentData();

    InteractionResult bh_afterOtherFeed(Player player, Item food, int eatsBefore, InteractionResult res);

    int bh_getDepthStrider();
    void bh_setDepthStrider(int lvl);

    default boolean bh_isOwned() {
        return bh_getOwner() != null;
    }

    default boolean bh_maySaddleUp(@Nullable UUID playerId) {
        UUID owner = bh_getOwner();
        if (owner == null) return true;
        return owner.equals(playerId) || (playerId != null && HorseTracker.isTrusted(owner, playerId));
    }

    default boolean bh_mayHandle(@Nullable UUID playerId) {
        return bh_maySaddleUp(playerId);
    }

    int bh_getGear();
    void bh_setGear(int gear);

    Vec3 bh_getKnownMovement();

    @Nullable UUID bh_getCombatTarget();
    void bh_setCombatTarget(@Nullable UUID target);
    int bh_getSpookTicks();
    void bh_setSpookTicks(int ticks);
    int bh_getHazardEscapeTicks();
    void bh_setHazardEscapeTicks(int ticks);
    @Nullable Herd bh_getHerd();
    void bh_setHerd(@Nullable Herd herd);
    int bh_getCombatState();
    int bh_getKickTicks();
    int bh_getJumpCue();
    void bh_cueJump();
    void bh_setKickTicks(int ticks);
    int bh_getBegSide();
    void bh_setBegSide(int side);

    double bh_idleSpeedModifier(double requested);
    float bh_getBegTilt(float partialTick);

    default int bh_getChestRows() {
        if (bh_hasEnderChestGear()) {
            return 3;
        }
        BhBreedData breed = BhBreedData.of(bh_getBreedKey());
        int rows = breed.rowsAt(BhHorseTraits.bondTier(bh_getBond()));
        if (BhAbility.GIGANTEUS_BROAD_BACK.tier(this, icy.betterhorses.net.registry.BhContent.GIGANTEUS.key()) >= 1) {
            rows = Math.max(rows, breed.chestRows() + 1);
        }
        return rows;
    }

    int bh_getGaitGear();
    void bh_setGaitGear(int gear);

    boolean bh_isFreeLook();
    void bh_setFreeLook(boolean freeLook);

    int bh_getStompTicks();
    void bh_setStompTicks(int ticks);

    int bh_getSurge();
    void bh_setSurge(int packed);
    void bh_setSurgeChannel(int slot);

    int bh_getAbilitySurge(int slot);
    void bh_setAbilitySurge(int slot, int packed);

    int bh_getPerkSurge();
    void bh_setPerkSurge(int packed);

    int bh_getPulse();

    void bh_setPulse(int packed);

    int bh_getCharge();
    void bh_setCharge(int fill);

    default boolean bh_hasGear(GearSlot slot) {
        return (bh_getGearFlags() & (1 << slot.ordinal())) != 0;
    }

    boolean bh_hasCartGear();

    @Nullable DyeColor bh_getCarpet();

    int bh_getBondRemainder();

    void bh_setBondRemainder(int value);

    Bonding bh_bonding();

    String bh_getShownTreat();

    void bh_showTreat(String id);

    long bh_getRescueReadyAt();

    void bh_setRescueReadyAt(long value);

    long bh_getNpcLockUntil();

    void bh_setNpcLockUntil(long until);

    void bh_onRemoved();

    @Nullable UUID bh_getCartId();

    void bh_setCartId(@Nullable UUID id);

    default boolean bh_hasStabilizerItem() {
        return this instanceof Horse
                && bh_hasGear(GearSlot.STABILIZER) && !bh_hasCartGear()
                && bh_getStabilizerCharge() > 0.0F;
    }

    float bh_getStabilizerCharge();

    void bh_syncStabilizerCharge();

    @Nullable HorseCartEntity bh_getCartEntity();

    void bh_bindCartEntity(HorseCartEntity cart);

    default boolean bh_mayPullCart() {
        ResourceKey<BreedType> key = bh_getBreedKey();
        BreedType type = key == null ? null : icy.betterhorses.net.registry.BhRegistries.breedTypeRegistry().get(key.location());
        return type == null || type.pullsCarts();
    }

    default boolean bh_mayUseLargeCart() {
        ResourceKey<BreedType> breedKey = bh_getBreedKey();
        return breedKey != null && (BhBreedData.of(breedKey).archetype().allowsLargeCart()
                || BhAbility.GIGANTEUS_CART.tier(this, icy.betterhorses.net.registry.BhContent.GIGANTEUS.key()) >= 0);
    }

    CartType bh_getCartType();

    void bh_syncCartType();

    boolean bh_hasCartChest();

    ItemStack bh_getCartChestItem();

    void bh_setCartChest(ItemStack chest);

    SimpleContainer bh_getCartChestContainer();

    void bh_dropCartChest();

    boolean bh_hasCartPlough();

    ItemStack bh_getCartPlough();

    void bh_setCartPlough(ItemStack hoe);

    void bh_dropCartPlough();

    void bh_ridePlayer(Player player);

    void bh_clearStanding();

    boolean bh_hasUpgradedSaddle();

    void bh_equipUpgradedSaddle(ItemStack saddle);

    ItemStack bh_getBarding();

    SimpleContainer bh_getGearContainer();

    SimpleContainer bh_getBannerContainer();

    ItemStack bh_getBanner();

    SimpleContainer bh_getChestContainer();

    boolean bh_hasChestGear();

    boolean bh_hasEnderChestGear();

    void bh_onChestGearRemoved(ItemStack previousChestGear);

    void bh_onUpgradedSaddleRemoved(ItemStack previousSaddle);

    boolean bh_hasAnyEquipment();

    void bh_disown();

    static IHorseData of(AbstractHorse horse) {
        return (IHorseData) horse;
    }
}
