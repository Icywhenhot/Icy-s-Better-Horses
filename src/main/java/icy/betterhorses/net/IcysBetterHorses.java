package icy.betterhorses.net;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.InteractionResult;
import icy.betterhorses.net.feature.breed.FarmCompanion;
import icy.betterhorses.net.feature.breed.FieldHand;
import icy.betterhorses.net.feature.breed.MammothWorker;
import icy.betterhorses.net.feature.breed.ThickHide;
import icy.betterhorses.net.feature.breed.DrownedRider;
import icy.betterhorses.net.feature.breed.RottenRations;
import icy.betterhorses.net.feature.breed.DrownedLungs;
import icy.betterhorses.net.feature.breed.FrostCharge;
import icy.betterhorses.net.feature.breed.SculkHush;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import icy.betterhorses.net.feature.Bonding;
import icy.betterhorses.net.network.BhRearPayload;
import icy.betterhorses.net.network.BhChargePayload;
import icy.betterhorses.net.feature.HorseCombat;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.network.CartMenuPayload;
import icy.betterhorses.net.network.BhFreeLookPayload;
import icy.betterhorses.net.network.CallHorsePayload;
import icy.betterhorses.net.network.HorseRecallPayload;
import icy.betterhorses.net.network.HorseGearPayload;
import icy.betterhorses.net.network.HorseManagePayload;
import icy.betterhorses.net.network.HorseManageResultPayload;
import icy.betterhorses.net.network.HorseChargeShakePayload;
import icy.betterhorses.net.network.HorseJumpPayload;
import icy.betterhorses.net.network.HorseRosterSyncPayload;
import icy.betterhorses.net.network.OpenHorseRosterPayload;
import icy.betterhorses.net.network.RadialCommandPayload;
import icy.betterhorses.net.network.BreedDataPayload;
import icy.betterhorses.net.network.TuningPayload;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.network.ConfigSyncPayload;
import icy.betterhorses.net.network.TrustSyncPayload;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.registry.CommandType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import icy.betterhorses.net.network.HorseRosterEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;

@Mod(IcysBetterHorses.MOD_ID)
public class IcysBetterHorses {

    public static final String MOD_ID = "icys_better_horses";
    public static final String RESOURCE_NAMESPACE = "icys-better-horses";

    private static final double CART_REACH = 12.0D;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final float COMMAND_ANSWER_CHANCE = 0.5F;
    private static final int WHISTLE_COOLDOWN_TICKS = 32;
    private static final Map<UUID, Integer> lastWhistle = new HashMap<>();

    private final List<AbstractHorse> staleHorses = new ArrayList<>();
    private final List<AbstractHorse> pendingReleases = new ArrayList<>();

    public IcysBetterHorses(IEventBus modEventBus, ModContainer modContainer) {
        BhConfig.load();
        BhStamps.init();
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (BhBookmark.click(event.getEntity(), event.getTarget(), event.getHand())) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
            }
        });
        modEventBus.addListener(ModBlocks::register);
        modEventBus.addListener(Wrangler::register);
        Wrangler.listen();
        modEventBus.addListener(ModEntities::register);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModItems::register);
        modEventBus.addListener(ModSounds::register);
        modEventBus.addListener(ModMenus::register);
        modEventBus.addListener(BhHorseAttachments::register);
        modEventBus.addListener(BhStamps::register);
        modEventBus.addListener(BhBiomeSpawns::register);
        modEventBus.addListener(BhCriteria::register);
        modEventBus.addListener(this::registerPackets);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(BhRegistries::onNewRegistry);
        BhContent.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        BhEventHooks.register();
        NeoForge.EVENT_BUS.addListener(Tuning::register);
        NeoForge.EVENT_BUS.addListener(BhBreedLoader::register);
        NeoForge.EVENT_BUS.addListener(FarmCompanion::onBabySpawn);
        NeoForge.EVENT_BUS.addListener(FarmCompanion::onAnimalTick);
        NeoForge.EVENT_BUS.addListener(FieldHand::onTrample);
        NeoForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.HorseCombat::ignite);
        NeoForge.EVENT_BUS.addListener(this::donkeyDamage);
        NeoForge.EVENT_BUS.addListener(this::donkeyKnockback);
        NeoForge.EVENT_BUS.addListener(DrownedRider::breathe);
        NeoForge.EVENT_BUS.addListener(RottenRations::damage);
        NeoForge.EVENT_BUS.addListener(RottenRations::hit);
        NeoForge.EVENT_BUS.addListener(FrostCharge::hit);
        NeoForge.EVENT_BUS.addListener(SculkHush::hit);
        NeoForge.EVENT_BUS.addListener(DrownedLungs::breathe);
        NeoForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.breed.Sidestep::attack);
        NeoForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.breed.Fury::hurt);
        NeoForge.EVENT_BUS.addListener(BhCommands::register);
        NeoForge.EVENT_BUS.addListener(this::onPlayerJoin);
        NeoForge.EVENT_BUS.addListener(this::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(this::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(this::onEntityLeave);
        NeoForge.EVENT_BUS.addListener(this::onDetonate);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(this::onServerStopping);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
        LOGGER.info("Icy's Better Horses initialized.");
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(BhContent::logSummary);
        event.enqueueWork(BhBreedData::initializeBuiltIns);
        event.enqueueWork(ModItems::registerEggDispensing);
    }

    private void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("5");
        registrar.playToServer(RadialCommandPayload.TYPE, new RadialCommandPayload.StreamCodec(), (payload, context) ->
                handleRadialCommand((ServerPlayer) context.player(), payload.horseId(),
                        bh_parseCommand(payload.commandId()), payload.abilityId()));
        registrar.playToServer(CallHorsePayload.TYPE, new CallHorsePayload.StreamCodec(), (payload, context) ->
                handleCallHorse((ServerPlayer) context.player()));
        registrar.playToServer(HorseRecallPayload.TYPE, new HorseRecallPayload.StreamCodec(), (payload, context) ->
                handleRecall((ServerPlayer) context.player()));
        registrar.playToServer(OpenHorseRosterPayload.TYPE, new OpenHorseRosterPayload.StreamCodec(), (payload, context) -> {
            if (BhFeature.HORSE_MANAGEMENT.on()) sendRoster((ServerPlayer) context.player());
        });
        registrar.playToServer(HorseManagePayload.TYPE, new HorseManagePayload.StreamCodec(), (payload, context) ->
                handleManageAction((ServerPlayer) context.player(), payload.horseId(), HorseManageAction.fromId(payload.actionOrdinal())));
        registrar.playToServer(HorseGearPayload.TYPE, new HorseGearPayload.StreamCodec(), (payload, context) ->
                handleGearShift((ServerPlayer) context.player(), payload.horseId(), payload.gear(), payload.gaitGear()));
        registrar.playToServer(BhFreeLookPayload.TYPE, new BhFreeLookPayload.StreamCodec(), (payload, context) ->
                handleFreeLook((ServerPlayer) context.player(), payload.horseId(), payload.freeLook()));
        registrar.playToServer(BhRearPayload.TYPE, new BhRearPayload.StreamCodec(), (payload, context) ->
                handleRear((ServerPlayer) context.player(), payload.horseId()));
        registrar.playToServer(CartMenuPayload.TYPE, new CartMenuPayload.StreamCodec(), (payload, context) ->
                handleOpenCart((ServerPlayer) context.player(), payload.targetId()));
        registrar.playToServer(BhChargePayload.TYPE, new BhChargePayload.StreamCodec(), (payload, context) ->
                HorseCombat.riderCharge(context.player().getUUID(), payload.on()));
        registrar.playToClient(HorseRosterSyncPayload.TYPE, new HorseRosterSyncPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveHorseRoster(payload)));
        registrar.playToClient(HorseManageResultPayload.TYPE, new HorseManageResultPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveManageResult(payload)));
        registrar.playToClient(TrustSyncPayload.TYPE, new TrustSyncPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveTrust(payload)));
        registrar.playToClient(ConfigSyncPayload.TYPE, new ConfigSyncPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveConfig(payload)));
        registrar.playToClient(TuningPayload.TYPE, new TuningPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveTuning(payload)));
        registrar.playToClient(BreedDataPayload.TYPE, new BreedDataPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveBreeds(payload)));
        registrar.playToClient(HorseChargeShakePayload.TYPE, new HorseChargeShakePayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveChargeShake(payload)));
        registrar.playToClient(HorseJumpPayload.TYPE, new HorseJumpPayload.StreamCodec(),
                (payload, context) -> context.enqueueWork(() -> IcysBetterHorsesClient.receiveJump(payload)));
    }

    private static ResourceKey<CommandType> bh_parseCommand(String raw) {
        ResourceLocation loc = ResourceLocation.tryParse(raw);
        return loc != null
                ? ResourceKey.create(BhRegistries.COMMAND_TYPES, loc)
                : null;
    }

    private void donkeyDamage(LivingIncomingDamageEvent event) {
        event.setAmount(event.getAmount() * ThickHide.damageScale(event.getEntity(), event.getSource())
                * MammothWorker.resistanceScale(event.getEntity()));
    }

    private void donkeyKnockback(LivingKnockBackEvent event) {
        if (MammothWorker.braced(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    public static void sendTrustList(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new TrustSyncPayload(HorseTracker.getTrustingOwners(player.getUUID())));
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                EntityType.HORSE,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BhHorseSpawnRules::checkHorseSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        for (EntityType<? extends AbstractHorse> wild : List.of(ModEntities.GIGANTEUS_HORSE,
                ModEntities.PRZEWALSKI_HORSE, ModEntities.TARPAN_HORSE)) {
            HorseBreed breed = wild == ModEntities.GIGANTEUS_HORSE ? HorseBreed.GIGANTEUS
                    : wild == ModEntities.TARPAN_HORSE ? HorseBreed.TARPAN : HorseBreed.PRZEWALSKI;
            event.register(wild, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> (breed.spawns()
                            || reason != net.minecraft.world.entity.MobSpawnType.NATURAL && reason != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION)
                            && BhHorseSpawnRules.checkHorseGroundRules(level, reason, pos),
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    private static void sendRoster(ServerPlayer player) {
        List<HorseRosterEntry> roster = HorseManagement.buildRoster(player);
        PacketDistributor.sendToPlayer(player, new HorseRosterSyncPayload(roster));
        if (!roster.isEmpty()) {
            BhCriteria.fire(player, BhCriteria.OWN_HORSE);
            BhCriteria.fire(player, BhCriteria.HORSE_COUNT, roster.size());
            for (HorseRosterEntry entry : roster) {
                ResourceLocation breedId = ResourceLocation.tryParse(entry.breedId());
                HorseBreed breed = HorseBreed.byId(breedId != null ? breedId.getPath() : entry.breedId());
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

        PacketDistributor.sendToPlayer(player,
                new HorseManageResultPayload(horseId, action.ordinal(), outcome.ok(),
                        HorseManagement.wording(horseId, outcome.messageKey())));
        if (outcome.ok()) {
            if (action == HorseManageAction.WHISTLE) {
                playWhistle(player);
            }
            sendRoster(player);
        }
    }

    private static final int DISENGAGE_TICKS = 60;

    public static void handleRadialCommand(ServerPlayer player, int horseId, ResourceKey<CommandType> command) {
        handleRadialCommand(player, horseId, command, "");
    }

    public static void handleRadialCommand(ServerPlayer player, int horseId,
                                          ResourceKey<CommandType> command, String abilityId) {
        if (command == null) return;
        CommandType type = BhRegistries.commandTypeRegistry().get(command.location());
        if (type == null) return;
        AbstractHorse horse = findCommandHorse(player, horseId, 12.0);
        if (horse == null) return;

        if (type.custom()) {
            if (type.execute(horse, player)) playCommandAnswer(horse);
            return;
        }
        IHorseData data = IHorseData.of(horse);
        if (command.equals(BhContent.COMMAND_ABILITY.getKey())) {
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
        if (command.equals(BhContent.COMMAND_SET_HOME.getKey())) {
            data.bh_setHome(horse.blockPosition());
            data.bh_setCommand(BhContent.COMMAND_STAY.getKey());
            player.sendSystemMessage(Component.translatable("message.icys-better-horses.home_set"));
            BhCriteria.fire(player, BhCriteria.SET_HOME);
        } else {
            if (command.equals(BhContent.COMMAND_WANDER.getKey())) {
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
        if (!IHorseData.of(horse).bh_getBreed().neighs()) {
            horse.playAmbientSound();
            return;
        }
        SoundEvent sound = horse.getRandom().nextBoolean()
                ? ModSounds.HORSE_NEIGH
                : ModSounds.HORSE_SNORT;
        horse.level().playSound(
                null, horse.getX(), horse.getY(), horse.getZ(),
                sound, horse.getSoundSource(), 1.0F, 1.0F);
    }

    private void handleRecall(ServerPlayer player) {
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

    private void handleCallHorse(ServerPlayer player) {
        if (!(player.getVehicle() instanceof AbstractHorse)) {
            playWhistle(player);
        }

        HorseManagement.callNearestHorse(player);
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
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSounds.CALL_WHISTLE,
                SoundSource.PLAYERS,
                0.5F,
                1.0F);
    }

    private void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        sendTrustList(player);
        PacketDistributor.sendToPlayer(player, new ConfigSyncPayload(
                BhConfig.disabledFeatures(),
                BhConfig.classAbilitiesEnabled(),
                BhConfig.breedAbilitiesEnabled(),
                BhConfig.disabledAbilities(),
                BhConfig.tuning(),
                BhConfig.breedingFoods()));
        PacketDistributor.sendToPlayer(player, TuningPayload.current());
        PacketDistributor.sendToPlayer(player, BreedDataPayload.current());
    }

    private void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) return;
        TuningPayload tuning = TuningPayload.current();
        BreedDataPayload breeds = BreedDataPayload.current();
        event.getRelevantPlayers().forEach(player -> {
            PacketDistributor.sendToPlayer(player, tuning);
            PacketDistributor.sendToPlayer(player, breeds);
        });
    }

    private void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof LightningBolt bolt && !event.loadedFromDisk()
                && event.getLevel() instanceof ServerLevel level) {
            BhHorseCombatAlert.startle(level, bolt.position());
            return;
        }
        if (event.getEntity() instanceof AbstractHorse horse && IHorseData.of(horse).bh_isOwned()) {
            if (HorseTracker.consumePendingDisown(horse.getUUID())) {
                pendingReleases.add(horse);
            } else if (HorseTracker.isStale(horse)) {
                staleHorses.add(horse);
            } else {
                HorseTracker.register(horse);
            }
        }
    }

    private void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && !(event.getEntity() instanceof AbstractHorse)) {
            bondOverKill(player, event.getEntity());
        }
        if (!(event.getEntity() instanceof AbstractHorse horse) || !(horse.level() instanceof ServerLevel level)) {
            return;
        }
        UUID ownerId = IHorseData.of(horse).bh_getOwner();
        if (ownerId == null) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer killer && killer.getUUID().equals(ownerId)) {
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

    private void onDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level
                && event.getExplosion().getDirectSourceEntity() instanceof Creeper) {
            BhHorseCombatAlert.startle(level, event.getExplosion().center());
        }
    }

    private void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof HorseCartEntity cart) {
            cart.onUnload(level);
        }
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof AbstractHorse horse) {
            HorseTracker.unregister(horse);
        }
    }

    private void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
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

    private void onServerStarted(ServerStartedEvent event) {
        HorseTracker.attach(event.getServer());
    }

    private void onServerStopping(ServerStoppingEvent event) {
        HorseTracker.recordLoadedPositions();
    }

    private void onServerStopped(ServerStoppedEvent event) {
        staleHorses.clear();
        pendingReleases.clear();
        BhTwinWatch.reset();
        HorseTracker.detach();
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

    private void growHorseBond(MinecraftServer server, int amount) {
        for (AbstractHorse horse : HorseTracker.getAll()) {
            IHorseData data = IHorseData.of(horse);
            if (data.bh_getBond() >= 100) continue;

            UUID ownerId = data.bh_getOwner();
            if (ownerId == null) continue;

            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            if (owner == null || owner.level() != horse.level() || horse.distanceToSqr(owner) >= 100.0) {
                continue;
            }

            BhHorseTraits.grantBond(data, amount);
        }
    }

    private void handleGearShift(ServerPlayer player, int horseId, int gear, int gaitGear) {
        if (!(player.level().getEntity(horseId) instanceof AbstractHorse horse)
                || horse.getControllingPassenger() != player) {
            return;
        }
        IHorseData.of(horse).bh_setGear(gear);
        IHorseData.of(horse).bh_setGaitGear(gaitGear);
    }

    private void handleFreeLook(ServerPlayer player, int horseId, boolean freeLook) {
        if (!(player.level().getEntity(horseId) instanceof AbstractHorse horse)
                || horse.getControllingPassenger() != player) {
            return;
        }
        IHorseData.of(horse).bh_setFreeLook(freeLook);
    }

    private void handleOpenCart(ServerPlayer player, int targetId) {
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

    private void handleRear(ServerPlayer player, int horseId) {
        AbstractHorse horse = findCommandHorse(player, horseId, 12.0);
        if (horse == null || horse.isStanding()) {
            return;
        }
        if (horse.getControllingPassenger() != null && horse.getControllingPassenger() != player) {
            return;
        }
        if (horse.getControllingPassenger() == player && horse.isInWater()) {
            HorseBreed kind = IHorseData.of(horse).bh_getBreed();
            if (kind.isSkeleton()) {
                ((IHorseAbilityHost) horse).bh_activateAbility(BhContent.DROWNED_RIDER.getKey());
                return;
            }
            if (kind.isDrowned()) {
                ((IHorseAbilityHost) horse).bh_activateAbility(BhContent.DROWNED_LUNGS.getKey());
                return;
            }
        }
        horse.standIfPossible();
        if (horse.isStanding() && BhFeature.REAR_NEIGH.on() && IHorseData.of(horse).bh_getBreed().neighs()) {
            horse.playSound(ModSounds.HORSE_NEIGH, 1.0F, 1.0F);
        }
    }

    private static AbstractHorse findCommandHorse(ServerPlayer player, int horseId, double radius) {
        ServerLevel serverLevel = (ServerLevel) player.level();
        if (!(serverLevel.getEntity(horseId) instanceof AbstractHorse horse) || !BhHorseKind.managed(horse)) {
            return null;
        }
        if (!horse.isTamed()) {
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
