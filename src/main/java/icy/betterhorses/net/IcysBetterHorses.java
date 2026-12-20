package icy.betterhorses.net;

import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraft.world.item.ItemStack;
import icy.betterhorses.net.feature.breed.Ironclad;
import icy.betterhorses.net.feature.breed.FieldHand;
import icy.betterhorses.net.feature.breed.SculkHush;
import icy.betterhorses.net.feature.breed.RottenRations;
import icy.betterhorses.net.feature.breed.FrostCharge;
import icy.betterhorses.net.feature.breed.DrownedLungs;
import icy.betterhorses.net.feature.breed.DrownedRider;
import icy.betterhorses.net.network.BreedDataPayload;
import icy.betterhorses.net.network.TuningPayload;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.network.ConfigSyncPayload;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.network.HorseManageResultPayload;
import icy.betterhorses.net.network.HorseRosterEntry;
import icy.betterhorses.net.network.HorseRosterSyncPayload;
import icy.betterhorses.net.network.TrustSyncPayload;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.CommandType;
import net.minecraft.resources.ResourceLocation;
import icy.betterhorses.net.registry.BhRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import icy.betterhorses.net.feature.Bonding;
import net.minecraft.world.entity.monster.Creeper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.MinecraftForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

@Mod(IcysBetterHorses.MOD_ID)
public final class IcysBetterHorses {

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

    public IcysBetterHorses() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        BhConfig.load();
        BhStamps.init();
        ModBlocks.register(modEventBus);
        ModEntities.register(modEventBus);
        Wrangler.register(modEventBus);
        ModItems.register(modEventBus);
        ModEnchantments.register(modEventBus);
        ModMenus.register(modEventBus);
        ModSounds.register(modEventBus);
        BhNetworking.register();
        BhBiomeSpawns.register(modEventBus);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(BhRegistries::onNewRegistry);
        BhContent.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(ModEntities::registerAttributes);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(DrownedRider::breathe);
        MinecraftForge.EVENT_BUS.addListener(DrownedLungs::breathe);
        MinecraftForge.EVENT_BUS.addListener(FrostCharge::hit);
        MinecraftForge.EVENT_BUS.addListener(RottenRations::damage);
        MinecraftForge.EVENT_BUS.addListener(this::applyThickHide);
        MinecraftForge.EVENT_BUS.addListener(RottenRations::hit);
        MinecraftForge.EVENT_BUS.addListener(SculkHush::hit);
        MinecraftForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.breed.Sidestep::attack);
        MinecraftForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.breed.Fury::hurt);
        BhEventHooks.register();
        Wrangler.listen();
        MinecraftForge.EVENT_BUS.addListener(FieldHand::onTrample);
        MinecraftForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.breed.FarmCompanion::onBabySpawn);
        MinecraftForge.EVENT_BUS.addListener(icy.betterhorses.net.feature.breed.FarmCompanion::onAnimalTick);
        LOGGER.info("Icy's Better Horses initialized.");
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(BhCriteria::register);
        event.enqueueWork(BhContent::logSummary);
        event.enqueueWork(BhBreedData::initializeBuiltIns);
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof Player player && player.level() instanceof ServerLevel level
                && BhSecondChance.intercept(level, player, event.getSource(), event.getAmount())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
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

    @SubscribeEvent
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack harness = event.getLeft();
        ItemStack addition = event.getRight();
        if (!harness.is(ModItems.HORSE_STABILIZER.get()) || addition.isEmpty()) {
            return;
        }
        if (!addition.is(ModItems.CANISTER.get()) || !harness.isDamaged()) {
            event.setCanceled(true);
            return;
        }
        ItemStack refuelled = harness.copy();
        refuelled.setDamageValue(Math.max(0, harness.getDamageValue() - harness.getMaxDamage() * 4 / 5));
        String name = event.getName();
        if (name != null && !name.isBlank() && !name.equals(harness.getHoverName().getString())) {
            refuelled.setHoverName(Component.literal(name));
        }
        event.setOutput(refuelled);
        event.setCost(Math.max(1, harness.getBaseRepairCost() + 1));
        event.setMaterialCost(1);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        HorseTracker.attach(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        HorseTracker.recordLoadedPositions();
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        staleHorses.clear();
        pendingReleases.clear();
        BhTwinWatch.reset();
        HorseTracker.detach();
    }

    private void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(
                EntityType.HORSE,
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BhHorseSpawnRules::checkHorseSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        placeWild(event, ModEntities.GIGANTEUS_HORSE.get(), HorseBreed.GIGANTEUS);
        placeWild(event, ModEntities.PRZEWALSKI_HORSE.get(), HorseBreed.PRZEWALSKI);
        placeWild(event, ModEntities.TARPAN_HORSE.get(), HorseBreed.TARPAN);
    }

    private static void placeWild(SpawnPlacementRegisterEvent event, EntityType<? extends AbstractHorse> wild, HorseBreed breed) {
        event.register(wild, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> (breed.spawns()
                        || reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION)
                        && BhHorseSpawnRules.checkHorseGroundRules(level, reason, pos),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof LightningBolt bolt && !event.loadedFromDisk()
                && event.getLevel() instanceof ServerLevel level) {
            BhHorseCombatAlert.startle(level, bolt.position());
            return;
        }
        if (event.getEntity() instanceof AbstractHorse horse && ((IHorseData) horse).bh_isOwned()) {
            if (HorseTracker.consumePendingDisown(horse.getUUID())) {
                pendingReleases.add(horse);
            } else if (HorseTracker.isStale(horse)) {
                staleHorses.add(horse);
            } else {
                HorseTracker.register(horse);
            }
        }
    }

    @SubscribeEvent
    public void onDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level
                && event.getExplosion().getDirectSourceEntity() instanceof Creeper) {
            BhHorseCombatAlert.startle(level, event.getExplosion().getPosition());
        }
    }

    @SubscribeEvent
    public void onLootingLevel(LootingLevelEvent event) {
        if (event.getDamageSource() == null || !(event.getDamageSource().getEntity() instanceof Player player)
                || !(player.getVehicle() instanceof AbstractHorse horse) || !BhHorseKind.managed(horse)) {
            return;
        }
        IHorseData d = IHorseData.of(horse);
        int tier = BhAbility.PAINT_LOOTING.tier(d, BhContent.AMERICAN_PAINT.getKey());
        if (tier >= 0) {
            event.setLootingLevel(Math.max(event.getLootingLevel(), tier + 1));
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        BhCommands.register(event);
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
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

    @SubscribeEvent
    public void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) return;
        TuningPayload tuning = TuningPayload.current();
        BreedDataPayload breeds = BreedDataPayload.current();
        event.getPlayerList().getPlayers().forEach(player -> {
            BhNetworking.sendToPlayer(player, tuning);
            BhNetworking.sendToPlayer(player, breeds);
        });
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

    @SubscribeEvent
    public void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (event.getEntity() instanceof AbstractHorse horse) {
            HorseTracker.unregister(horse);
        }
        if (event.getEntity() instanceof HorseCartEntity cart) {
            cart.onUnload(level);
        }
    }

    @SubscribeEvent
    public void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) {
            return;
        }
        Entity struck = hit.getEntity();
        AbstractHorse mount = null;
        if (struck instanceof AbstractHorse horse) {
            mount = horse;
        } else if (struck instanceof Player && struck.getVehicle() instanceof AbstractHorse ridden) {
            mount = ridden;
        }
        if (mount == null || !Ironclad.deflectsProjectiles(IHorseData.of(mount))) {
            return;
        }

        Projectile projectile = event.getProjectile();
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-DEFLECT_BOUNCE));
        projectile.setYRot(projectile.getYRot() + 180.0F);
        projectile.yRotO += 180.0F;
        projectile.hurtMarked = true;
        if (!mount.level().isClientSide()) {
            BhSurge.pulse(IHorseData.of(mount), 0, 1);
        }
        event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
    }

    @SubscribeEvent
    public void onAddReloadListener(AddReloadListenerEvent event) {
        Tuning.register(event);
        BhBreedLoader.register(event);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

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

    private void applyThickHide(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        event.setAmount(event.getAmount() * icy.betterhorses.net.feature.breed.ThickHide.damageScale(
                event.getEntity(), event.getSource())
                * icy.betterhorses.net.feature.breed.MammothWorker.resistanceScale(event.getEntity()));
    }

    @SubscribeEvent
    public void onMountedBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntity().getVehicle() instanceof AbstractHorse) {
            event.setNewSpeed(event.getNewSpeed() * 3.75F);
        }
    }

    public static void handleRadialCommand(ServerPlayer player, int horseId, ResourceKey<CommandType> command) {
        handleRadialCommand(player, horseId, command, "");
    }

    public static void handleRadialCommand(ServerPlayer player, int horseId,
                                          ResourceKey<CommandType> command, String abilityId) {
        if (command == null) return;
        CommandType type = BhRegistries.commandTypeRegistry().getValue(command.location());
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
        SoundEvent sound = horse.getRandom().nextBoolean()
                ? ModSounds.HORSE_NEIGH.get()
                : ModSounds.HORSE_SNORT.get();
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
                    ModSounds.CALL_WHISTLE.get(), player.getSoundSource(), 1.0F, 1.0F);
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
            horse.playSound(ModSounds.HORSE_NEIGH.get(), 1.0F, 1.0F);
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
                ModSounds.CALL_WHISTLE.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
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
