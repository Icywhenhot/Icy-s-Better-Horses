package icy.betterhorses.net;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.entity.monster.Enemy;
import icy.betterhorses.net.feature.Bonding;
import net.minecraft.world.item.ItemStack;
import icy.betterhorses.net.feature.breed.Ironclad;
import icy.betterhorses.net.network.BreedDataPayload;
import icy.betterhorses.net.network.TuningPayload;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.network.ConfigSyncPayload;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.network.HorseManageResultPayload;
import icy.betterhorses.net.network.HorseRosterEntry;
import icy.betterhorses.net.network.HorseRosterSyncPayload;
import icy.betterhorses.net.network.TrustSyncPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.CommandType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import icy.betterhorses.net.registry.BhRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public final class IcysBetterHorses implements ModInitializer {

    public static final String MOD_ID = "icys_better_horses";
    public static final String RESOURCE_NAMESPACE = "icys-better-horses";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final float COMMAND_ANSWER_CHANCE = 0.5F;
    private static final int WHISTLE_COOLDOWN_TICKS = 32;
    private static final Map<UUID, Integer> lastWhistle = new HashMap<>();
    private static final int DISENGAGE_TICKS = 60;
    private static final double CART_REACH = 12.0D;
    private static final double DEFLECT_BOUNCE = 0.5D;

    private final List<AbstractHorse> staleHorses = new ArrayList<>();
    private final List<AbstractHorse> pendingReleases = new ArrayList<>();

    @Override
    public void onInitialize() {
        BhConfig.load();
        BhStamps.init();
        ModBlocks.register();
        ModEntities.register();
        Wrangler.register();
        ModItems.register();
        ModEnchantments.register();
        ModMenus.register();
        ModSounds.register();
        BhAttributes.register();
        ModEntities.registerAttributes();
        BhRegistries.register();
        BhContent.register();
        BhCriteria.register();
        BhContent.logSummary();
        BhBreedData.initializeBuiltIns();
        BhHorseSpawnRules.installSpawnPlacementOverride();
        BhBiomeSpawns.register();
        BhNetworking.registerServer();

        ServerLifecycleEvents.SERVER_STARTED.register(this::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> onServerStopping());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> onServerStopped());
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        ServerEntityEvents.ENTITY_LOAD.register(this::onEntityJoinLevel);
        ServerEntityEvents.ENTITY_UNLOAD.register(this::onEntityLeaveLevel);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onPlayerJoin(handler.getPlayer()));
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(this::onDatapackSync);
        CommandRegistrationCallback.EVENT.register(BhCommands::register);
        Tuning.register();
        BhBreedLoader.register();
        ServerLivingEntityEvents.AFTER_DEATH.register(IcysBetterHorses::onLivingDeath);
        icy.betterhorses.net.hook.BhLivingEvents.register();
        bh_registerSpawnEggDispensers();

        LOGGER.info("Icy's Better Horses initialized.");
    }

    private static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer player && !(entity instanceof AbstractHorse)) {
            bondOverKill(player, entity);
        }
        if (!(entity instanceof AbstractHorse horse) || !(horse.level() instanceof ServerLevel level)) {
            return;
        }
        UUID ownerId = IHorseData.of(horse).bh_getOwner();
        if (ownerId == null) {
            return;
        }
        if (source.getEntity() instanceof ServerPlayer killer && killer.getUUID().equals(ownerId)) {
            BhCriteria.fire(killer, BhCriteria.KILL_OWN_HORSE);
        }
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
        if (owner != null && BhFeature.HORSE_DEATH_MESSAGE.on() && level.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
            owner.sendSystemMessage(horse.getCombatTracker().getDeathMessage());
        }
    }

    private static void bondOverKill(ServerPlayer player, LivingEntity victim) {
        UUID id = player.getUUID();
        if (victim instanceof Enemy && player.getVehicle() instanceof AbstractHorse mount
                && BhHorseKind.managed(mount) && id.equals(IHorseData.of(mount).bh_getOwner())) {
            IHorseData.of(mount).bh_bonding().mountedKill(mount, IHorseData.of(mount));
        }
        for (AbstractHorse horse : HorseTracker.getAll()) {
            IHorseData data = IHorseData.of(horse);
            if (horse.level() == victim.level() && horse.isAlive() && horse.getLastHurtByMob() == victim
                    && horse.tickCount - horse.getLastHurtByMobTimestamp() <= Bonding.SAVE_WINDOW
                    && id.equals(data.bh_getOwner())) {
                data.bh_bonding().saved(horse, data);
            }
        }
    }

    private static void bh_registerSpawnEggDispensers() {
        DispenseItemBehavior behavior = new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource blockSource, ItemStack stack) {
                if (!(stack.getItem() instanceof SpawnEggItem eggItem)) {
                    return stack;
                }
                Direction facing = blockSource.getBlockState().getValue(DispenserBlock.FACING);
                BlockPos pos = blockSource.getPos().relative(facing);
                EntityType<?> type = eggItem.getType(new CompoundTag());
                type.spawn(blockSource.getLevel(), stack, null, pos, MobSpawnType.DISPENSER, true, false);
                stack.shrink(1);
                return stack;
            }
        };
        for (Item egg : ModItems.BREED_SPAWN_EGGS) {
            DispenserBlock.registerBehavior(egg, behavior);
        }
        DispenserBlock.registerBehavior(ModItems.BANDIT_SPAWN_EGG, behavior);
    }

    private void onServerStarted(MinecraftServer server) {
        HorseTracker.attach(server);
    }

    private void onServerStopping() {
        HorseTracker.recordLoadedPositions();
    }

    private void onServerStopped() {
        staleHorses.clear();
        pendingReleases.clear();
        BhTwinWatch.reset();
        HorseTracker.detach();
    }

    private void onEntityJoinLevel(Entity entity, Level level) {
        if (level.isClientSide()) {
            return;
        }
        if (entity instanceof LightningBolt bolt && level instanceof ServerLevel serverLevel) {
            BhHorseCombatAlert.startle(serverLevel, bolt.position());
            return;
        }
        if (entity instanceof AbstractHorse horse && ((IHorseData) horse).bh_isOwned()) {
            if (HorseTracker.isStale(horse)) {
                staleHorses.add(horse);
            } else if (HorseTracker.consumePendingDisown(horse.getUUID())) {
                pendingReleases.add(horse);
            } else {
                HorseTracker.register(horse);
            }
        }
    }

    private void onPlayerJoin(ServerPlayer player) {
        sendTrustList(player);
        BhNetworking.sendToPlayer(player, new ConfigSyncPayload(
                BhConfig.disabledFeatures(),
                BhConfig.classAbilitiesEnabled(),
                BhConfig.breedAbilitiesEnabled(),
                BhConfig.disabledAbilities(),
                BhConfig.tuning(),
                BhConfig.breedingFoods()));
        BhNetworking.sendToPlayer(player, TuningPayload.current());
        BhNetworking.sendToPlayer(player, BreedDataPayload.current());
    }

    private void onDatapackSync(ServerPlayer player, boolean joined) {
        if (joined) return;
        BhNetworking.sendToPlayer(player, TuningPayload.current());
        BhNetworking.sendToPlayer(player, BreedDataPayload.current());
    }

    private void applyPendingReleases() {
        if (pendingReleases.isEmpty()) return;
        for (AbstractHorse horse : pendingReleases) {
            if (!horse.isRemoved()) {
                LOGGER.info("[manage] releasing horse {} disowned while unloaded", horse.getUUID());
                IHorseData.of(horse).bh_disown();
            }
        }
        pendingReleases.clear();
    }

    private void discardStaleHorses() {
        if (staleHorses.isEmpty()) return;
        for (AbstractHorse stale : staleHorses) {
            if (!stale.isRemoved()) {
                LOGGER.info("[whistle] discarding stale horse copy {} on load (generation {} < {})",
                        stale.getUUID(),
                        IHorseData.of(stale).bh_getGeneration(),
                        HorseTracker.getGeneration(stale.getUUID()));
                stale.discard();
            }
        }
        staleHorses.clear();
    }

    private void onEntityLeaveLevel(Entity entity, ServerLevel level) {
        if (entity instanceof AbstractHorse horse) {
            HorseTracker.unregister(horse);
        }
        if (entity instanceof HorseCartEntity cart) {
            cart.onUnload(level);
        }
    }

    public static boolean bh_deflectProjectile(Projectile projectile, EntityHitResult hit) {
        Entity struck = hit.getEntity();
        AbstractHorse mount = null;
        if (struck instanceof AbstractHorse horse) {
            mount = horse;
        } else if (struck instanceof Player && struck.getVehicle() instanceof AbstractHorse ridden) {
            mount = ridden;
        }
        if (mount == null || !Ironclad.deflectsProjectiles(IHorseData.of(mount))) {
            return false;
        }

        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-DEFLECT_BOUNCE));
        projectile.setYRot(projectile.getYRot() + 180.0F);
        projectile.yRotO += 180.0F;
        projectile.hurtMarked = true;
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setPierceLevel((byte) 0);
        }
        if (!mount.level().isClientSide()) {
            BhSurge.pulse(IHorseData.of(mount), 0, 1);
        }
        return true;
    }

    private void onServerTick(MinecraftServer server) {
        BhTuning tuning = BhConfig.tuning();
        if (tuning.bondAmount() > 0 && server.getTickCount() % tuning.bondIntervalTicks() == 0) {
            growHorseBond(server, tuning.bondAmount());
        }
        HorseTracker.tick(server.getTickCount());
        BhTwinWatch.tick(server, server.getTickCount());
        BhUndeadSpawns.tick(server);
        discardStaleHorses();
        applyPendingReleases();
    }

    public static float bh_mountedBreakSpeed(Player player, float original) {
        if (player.getVehicle() instanceof AbstractHorse) {
            return original * 3.75F;
        }
        return original;
    }

    public static void handleRadialCommand(ServerPlayer player, int horseId, ResourceKey<CommandType> command) {
        handleRadialCommand(player, horseId, command, "");
    }

    public static void handleRadialCommand(ServerPlayer player, int horseId,
                                          ResourceKey<CommandType> command, String abilityId) {
        if (command == null) return;
        CommandType type = BhRegistries.commandTypeRegistry().get(command.location());
        if (type == null) return;
        AbstractHorse horse = findCommandHorse(player, horseId, 12.0);
        if (horse == null) {
            return;
        }

        if (type.custom()) {
            if (type.execute(horse, player)) playCommandAnswer(horse);
            return;
        }
        IHorseData data = (IHorseData) horse;
        if (command.equals(BhContent.COMMAND_ABILITY.key())) {
            IHorseAbilityHost host = (IHorseAbilityHost) horse;
            if (!abilityId.isEmpty()) {
                ResourceLocation id = ResourceLocation.tryParse(abilityId);
                if (id == null || !host.bh_activateAbility(ResourceKey.create(BhRegistries.ABILITY_TYPES, id))) return;
            } else {
                var active = host.bh_activeAbilities();
                if (active.isEmpty() || !host.bh_activateAbility(active.get(0))) return;
            }
            playCommandAnswer(horse);
            return;
        }
        if (command.equals(BhContent.COMMAND_SET_HOME.key())) {
            data.bh_setHome(horse.blockPosition());
            data.bh_setCommand(BhContent.COMMAND_STAY.key());
            player.sendSystemMessage(Component.translatable("message.icys-better-horses.home_set"));
            BhCriteria.fire(player, BhCriteria.SET_HOME);
        } else {
            if (command.equals(BhContent.COMMAND_WANDER.key())) {
                data.bh_setWanderCenter(horse.blockPosition());
            }
            data.bh_setCommand(command);
        }

        playCommandAnswer(horse);
    }

    private static void playCommandAnswer(AbstractHorse horse) {
        if (horse.getRandom().nextFloat() >= COMMAND_ANSWER_CHANCE) {
            return;
        }
        SoundEvent sound = horse.getRandom().nextBoolean()
                ? ModSounds.HORSE_NEIGH
                : ModSounds.HORSE_SNORT;
        horse.level().playSound(
                null, horse.getX(), horse.getY(), horse.getZ(),
                sound, horse.getSoundSource(), 1.0F, 1.0F);
    }

    public static void sendTrustList(ServerPlayer player) {
        BhNetworking.sendToPlayer(player,
                new TrustSyncPayload(HorseTracker.getTrustingOwners(player.getUUID())));
    }

    public static void handleRecall(ServerPlayer player) {
        UUID ownerId = player.getUUID();
        boolean any = false;
        for (AbstractHorse horse : HorseTracker.getAll()) {
            IHorseData data = IHorseData.of(horse);
            if (!ownerId.equals(data.bh_getOwner()) || data.bh_getCombatState() == 0) {
                continue;
            }
            data.bh_setCombatTarget(null);
            data.bh_setSpookTicks(DISENGAGE_TICKS);
            any = true;
        }
        if (any && whistleReady(player)) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CALL_WHISTLE, player.getSoundSource(), 1.0F, 1.0F);
        }
    }

    public static void sendRoster(ServerPlayer player) {
        List<HorseRosterEntry> roster = HorseManagement.buildRoster(player);
        BhNetworking.sendToPlayer(player, new HorseRosterSyncPayload(roster));
        if (!roster.isEmpty()) {
            BhCriteria.fire(player, BhCriteria.OWN_HORSE);
            BhCriteria.fire(player, BhCriteria.HORSE_COUNT, roster.size());
            for (HorseRosterEntry entry : roster) {
                HorseBreed breed = HorseBreed.byId(entry.breedId());
                BhCriteria.fireBreed(player, breed);
                BhStamps.award(player, breed, BhStamps.TAMED);
            }
        }
    }

    public static void handleManageAction(ServerPlayer player, UUID horseId, HorseManageAction action) {
        if (action != HorseManageAction.DISOWN && !BhFeature.HORSE_MANAGEMENT.on()) {
            return;
        }
        HorseManagement.Outcome outcome = switch (action) {
            case WHISTLE -> HorseManagement.whistle(player, horseId);
            case SEND_HOME -> HorseManagement.sendHome(player, horseId);
            case DISOWN -> HorseManagement.disown(player, horseId);
            case SET_ACTIVE -> HorseManagement.setActive(player, horseId);
            case REVIVE -> HorseManagement.revive(player, horseId);
            case FORGET -> HorseManagement.forget(player, horseId);
        };

        BhNetworking.sendToPlayer(player, new HorseManageResultPayload(
                horseId, action.ordinal(), outcome.ok(), HorseManagement.wording(horseId, outcome.messageKey())));
        if (outcome.ok()) {
            if (action == HorseManageAction.WHISTLE) {
                playWhistle(player);
            }
            sendRoster(player);
        }
    }

    public static void handleGearShift(ServerPlayer player, int horseId, int gear, int gaitGear) {
        if (!(player.level().getEntity(horseId) instanceof AbstractHorse horse)
                || horse.getControllingPassenger() != player) {
            return;
        }
        IHorseData.of(horse).bh_setGear(gear);
        IHorseData.of(horse).bh_setGaitGear(gaitGear);
    }

    public static void handleFreeLook(ServerPlayer player, int horseId, boolean freeLook) {
        if (!(player.level().getEntity(horseId) instanceof AbstractHorse horse)
                || horse.getControllingPassenger() != player) {
            return;
        }
        IHorseData.of(horse).bh_setFreeLook(freeLook);
    }

    public static void handleRear(ServerPlayer player, int horseId) {
        AbstractHorse horse = findCommandHorse(player, horseId, 12.0);
        if (horse == null || horse.isStanding()) {
            return;
        }
        if (horse.getControllingPassenger() != null && horse.getControllingPassenger() != player) {
            return;
        }
        horse.standIfPossible();
        if (horse.isStanding() && BhFeature.REAR_NEIGH.on()) {
            horse.playSound(ModSounds.HORSE_NEIGH, 1.0F, 1.0F);
        }
    }

    public static void handleOpenCart(ServerPlayer player, int targetId) {
        Entity target = player.level().getEntity(targetId);
        if (target == null || player.distanceToSqr(target) > CART_REACH * CART_REACH) {
            return;
        }
        HorseCartEntity cart = target instanceof HorseCartEntity found ? found
                : target instanceof AbstractHorse horse && IHorseData.of(horse).bh_hasCartGear()
                ? IHorseData.of(horse).bh_getCartEntity()
                : null;
        if (cart != null) {
            cart.openMenu(player);
        }
    }

    private static boolean whistleReady(ServerPlayer player) {
        int now = player.level().getServer().getTickCount();
        Integer last = lastWhistle.get(player.getUUID());
        if (last != null && now - last >= 0 && now - last < WHISTLE_COOLDOWN_TICKS) return false;
        lastWhistle.put(player.getUUID(), now);
        return true;
    }

    private static void playWhistle(ServerPlayer player) {
        if (!whistleReady(player)) return;
        player.level().playSound(
                null, player.getX(), player.getY(), player.getZ(),
                ModSounds.CALL_WHISTLE, SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    public static void handleCallHorse(ServerPlayer player) {
        if (!(player.getVehicle() instanceof AbstractHorse)) {
            playWhistle(player);
        }

        HorseManagement.callNearestHorse(player);
    }

    private static void growHorseBond(MinecraftServer server, int amount) {
        for (AbstractHorse horse : HorseTracker.getAll()) {
            IHorseData data = (IHorseData) horse;
            if (data.bh_getBond() >= 100) {
                continue;
            }

            UUID ownerId = data.bh_getOwner();
            if (ownerId == null) {
                continue;
            }

            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            if (owner == null || owner.level() != horse.level() || horse.distanceToSqr(owner) >= 100.0) {
                continue;
            }

            BhHorseTraits.grantBond(data, amount);
        }
    }

    private static AbstractHorse findCommandHorse(ServerPlayer player, int horseId, double radius) {
        ServerLevel serverLevel = (ServerLevel) player.level();
        if (!(serverLevel.getEntity(horseId) instanceof AbstractHorse horse)
                || !BhHorseKind.managed(horse) || !horse.isTamed()) {
            return null;
        }
        if (horse.distanceToSqr(player) > radius * radius) {
            return null;
        }

        if (!IHorseData.of(horse).bh_mayHandle(player.getUUID())) {
            return null;
        }
        return horse;
    }
}
