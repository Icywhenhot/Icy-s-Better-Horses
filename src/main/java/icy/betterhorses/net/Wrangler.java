package icy.betterhorses.net;

import net.minecraft.util.Mth;
import com.google.common.collect.ImmutableSet;
import net.minecraft.ChatFormatting;
import icy.betterhorses.net.tuning.Tune;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.datafixers.util.Pair;
import icy.betterhorses.net.mixin.StructureTemplatePoolAccessor;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import icy.betterhorses.net.item.DyeableClothingItem;
import icy.betterhorses.net.item.Poncho;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.RandomSource;
import icy.betterhorses.net.registry.BhBreeds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Registry;
import net.minecraftforge.common.BasicItemListing;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class Wrangler {

    private static final DeferredRegister<PoiType> POIS = DeferredRegister.create(ForgeRegistries.POI_TYPES, IcysBetterHorses.RESOURCE_NAMESPACE);
    private static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(ForgeRegistries.VILLAGER_PROFESSIONS, IcysBetterHorses.RESOURCE_NAMESPACE);

    public static final ResourceKey<PoiType> POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id("wrangler"));
    public static final VillagerProfession PROFESSION = new VillagerProfession(id("wrangler").toString(),
            poi -> poi.is(POI), poi -> poi.is(POI), ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_LEATHERWORKER);
    public static final String STOCK_TAG = "icys-better-horses.wrangler_stock";

    private static final Tune MIN_PRICE = Tune.of("wrangler", "bill_min_price", 40.0D).within(1.0D, 64.0D);
    private static final Tune MAX_PRICE = Tune.of("wrangler", "bill_max_price", 64.0D).within(1.0D, 64.0D);
    private static final Tune QUALITY = Tune.of("wrangler", "stock_quality", 0.6D).within(0.0D, 1.0D);
    private static final Tune MASTER_QUALITY = Tune.of("wrangler", "master_stock_quality", 0.9D).within(0.0D, 1.0D);
    private static final Tune HORSE_WEIGHT = Tune.of("wrangler", "stock_horse_weight", 2.0D).within(0.0D, 100.0D);
    private static final Tune DONKEY_WEIGHT = Tune.of("wrangler", "stock_donkey_weight", 1.0D).within(0.0D, 100.0D);
    private static final Tune MULE_WEIGHT = Tune.of("wrangler", "stock_mule_weight", 1.0D).within(0.0D, 100.0D);
    private static final Tune PEN_STEP = Tune.of("wrangler", "pen_step_height", 1.0D).within(0.5D, 3.0D);
    private static final Tune HOUSE_WEIGHT = Tune.of("wrangler", "house_weight", 16.0D).within(0.0D, 200.0D);
    private static final Tune RESTOCK_DAYS = Tune.of("wrangler", "restock_days", 2.0D).within(0.05D, 100.0D);

    private static final double CLAIM_RADIUS = 24.0D;
    private static final double STOCK_RADIUS = 48.0D;
    private static final int MIN_YARD = 2;
    private static final int MAX_YARD = 6;
    private static final String BILL_HORSE = "BH_Horse";
    private static final String HOUSE = "village/plains/houses/wrangler_house";
    private static final String DESERT_HOUSE = "village/desert/houses/wrangler_house";
    private static final String SAVANNA_HOUSE = "village/savanna/houses/wrangler_house";
    private static final String TAIGA_HOUSE = "village/taiga/houses/wrangler_house";
    private static final String SNOWY_HOUSE = "village/snowy/houses/wrangler_house";
    private static final double SPEED_FACTOR = 43.2D;
    private static final String PEN_KEY = "for_sale";

    private Wrangler() {}

    private static ResourceLocation id(String path) {
        return new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, path);
    }

    public static void register(IEventBus bus) {
        POIS.register("wrangler", () -> new PoiType(
                Set.copyOf(ModBlocks.SADDLE_RACK.get().getStateDefinition().getPossibleStates()), 1, 1));
        PROFESSIONS.register("wrangler", () -> PROFESSION);
        POIS.register(bus);
        PROFESSIONS.register(bus);
    }

    public static void listen() {
        MinecraftForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
            if (event.getType() == PROFESSION) {
                trades().forEach((lvl, list) -> event.getTrades().get(lvl.intValue()).addAll(List.of(list)));
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> addToVillages(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, Wrangler::onDeath);
        MinecraftForge.EVENT_BUS.addListener((LivingConversionEvent.Post event) -> {
            if (event.getEntity() instanceof Villager villager && villager.level() instanceof ServerLevel level
                    && (isWrangler(villager) || hasYard(villager))) {
                release(villager, level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof AbstractHorse horse) {
                checkSale(horse, level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener(Wrangler::onLeave);
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        annoy(entity, event.getSource(), GossipType.MAJOR_NEGATIVE);
        if (entity instanceof Villager villager && (isWrangler(villager) || hasYard(villager))) {
            release(villager, level);
        }
        if (entity instanceof AbstractHorse horse) {
            if (((IForSale) horse).bh_billSold()) {
                WranglerSales.get(level.getServer()).clear(horse.getUUID());
            }
            UUID seller = seller(horse);
            if (seller != null && HorseManagement.findEntity(level, seller) instanceof Villager villager) {
                closeTrades(villager);
                villager.getOffers().removeIf(offer -> horse.getUUID().equals(billHorse(offer.getResult())));
            }
        }
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (event.getEntity() instanceof AbstractHorse horse && seller(horse) != null
                && horse.getRemovalReason() != null && horse.getRemovalReason().shouldDestroy()) {
            WranglerSales.get(level.getServer()).dropStock(seller(horse), horse.getUUID());
        }
        if (event.getEntity() instanceof Villager villager) {
            if (villager.getRemovalReason() == Entity.RemovalReason.DISCARDED && hasYard(villager)) {
                release(villager, level);
            }
            WranglerRider.stop(villager);
        }
    }

    private static VillagerTrades.ItemListing buys(Item item, int count, int uses, int xp) {
        return new BasicItemListing(new ItemStack(item, count), new ItemStack(Items.EMERALD), uses, xp, 0.05F);
    }

    private static VillagerTrades.ItemListing sells(Item item, int price, int count, int uses, int xp) {
        return new BasicItemListing(price, new ItemStack(item, count), uses, xp, 0.05F);
    }

    private static Int2ObjectMap<VillagerTrades.ItemListing[]> trades() {
        Int2ObjectMap<VillagerTrades.ItemListing[]> trades = new Int2ObjectOpenHashMap<>();
        trades.put(1, new VillagerTrades.ItemListing[]{
                buys(Items.WHEAT, 20, 16, 2),
                buys(Items.CARROT, 22, 16, 2),
                sells(Items.LEAD, 3, 1, 12, 1)});
        trades.put(2, new VillagerTrades.ItemListing[]{
                buys(Items.LEATHER, 6, 16, 10),
                sells(Items.SADDLE, 6, 1, 4, 5),
                sells(ModItems.HORSE_HOOVES.get(), 5, 1, 6, 5),
                sells(Items.HAY_BLOCK, 1, 2, 12, 5)});
        trades.put(3, new VillagerTrades.ItemListing[]{
                sells(ModItems.HORSE_MEDKIT.get(), 8, 1, 4, 10),
                sells(Items.LEATHER_HORSE_ARMOR, 4, 1, 6, 10)});
        trades.put(4, new VillagerTrades.ItemListing[]{
                sells(ModItems.UPGRADED_SADDLE.get(), 16, 1, 3, 15),
                sells(Items.IRON_HORSE_ARMOR, 10, 1, 4, 15),
                sells(Items.GOLDEN_CARROT, 3, 3, 12, 15)});
        trades.put(5, new VillagerTrades.ItemListing[]{
                sells(ModItems.CANISTER.get(), 18, 1, 3, 30),
                sells(ModItems.HORSE_STABILIZER.get(), 28, 1, 2, 30),
                sells(Items.GOLDEN_HORSE_ARMOR, 14, 1, 3, 30)});
        return trades;
    }

    private static void addToVillages(MinecraftServer server) {
        int weight = HOUSE_WEIGHT.ticks();
        if (weight <= 0) {
            return;
        }
        addHouse(server, "village/plains/houses", HOUSE, "mossify_10_percent", weight);
        addHouse(server, "village/desert/houses", DESERT_HOUSE, "empty", weight);
        addHouse(server, "village/savanna/houses", SAVANNA_HOUSE, "empty", weight);
        addHouse(server, "village/taiga/houses", TAIGA_HOUSE, "mossify_10_percent", weight);
        addHouse(server, "village/snowy/houses", SNOWY_HOUSE, "empty", weight);
    }

    private static void addHouse(MinecraftServer server, String poolId, String path, String processor, int weight) {
        Registry<StructureTemplatePool> pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        Registry<StructureProcessorList> processors = server.registryAccess().registryOrThrow(Registries.PROCESSOR_LIST);
        StructureTemplatePool pool = pools.get(new ResourceLocation(poolId));
        if (pool == null) {
            return;
        }
        StructureTemplatePoolAccessor access = (StructureTemplatePoolAccessor) pool;
        String location = IcysBetterHorses.RESOURCE_NAMESPACE + ":" + path;
        for (Pair<StructurePoolElement, Integer> entry : access.bh_rawTemplates()) {
            if (entry.getFirst().toString().contains(location)) {
                return;
            }
        }
        Holder<StructureProcessorList> procs = processors.getHolderOrThrow(
                ResourceKey.create(Registries.PROCESSOR_LIST, new ResourceLocation(processor)));
        StructurePoolElement house = StructurePoolElement.legacy(location, procs).apply(StructureTemplatePool.Projection.RIGID);
        for (int i = 0; i < weight; i++) {
            access.bh_templates().add(house);
        }
        List<Pair<StructurePoolElement, Integer>> raw = new ArrayList<>(access.bh_rawTemplates());
        raw.add(Pair.of(house, weight));
        access.bh_setRawTemplates(raw);
    }

    public static @Nullable UUID seller(AbstractHorse horse) {
        return ((IForSale) horse).bh_getSeller();
    }

    public static boolean isWrangler(Villager villager) {
        return villager.getVillagerData().getProfession() == PROFESSION;
    }

    private static boolean hasYard(Villager villager) {
        IWranglerYard yard = (IWranglerYard) villager;
        return yard.bh_stockSite() != null || !yard.bh_yard().isEmpty() || yard.bh_lastRestock() != 0L;
    }

    private static boolean worksite(Villager villager, ServerLevel level) {
        IWranglerYard yard = (IWranglerYard) villager;
        WranglerSales sales = WranglerSales.get(level.getServer());
        UUID id = villager.getUUID();
        GlobalPos site = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
        GlobalPos previous = yard.bh_stockSite();
        if (previous != null) {
            if (sales.generation(id) != 0 && !sales.hasSite(id)) {
                clearYard(villager);
            } else if (!previous.equals(site)) {
                release(villager, level);
            }
        }
        if (site == null) {
            if (hasYard(villager)) {
                release(villager, level);
            }
            return false;
        }
        ServerLevel work = level.getServer().getLevel(site.dimension());
        if (work == null || work.hasChunkAt(site.pos()) && !work.getBlockState(site.pos()).is(ModBlocks.SADDLE_RACK.get())) {
            if (hasYard(villager)) {
                release(villager, level);
            }
            return false;
        }
        yard.bh_setStockSite(site);
        sales.assign(id, site);
        return work == level;
    }

    public static void tick(Villager villager, ServerLevel level) {
        IWranglerYard yard = (IWranglerYard) villager;
        if (!isWrangler(villager)) {
            if (hasYard(villager)) {
                release(villager, level);
            }
            return;
        }
        if (!worksite(villager, level)) {
            return;
        }
        long now = level.getGameTime();
        if (yard.bh_lastRestock() == 0L) {
            yard.bh_setLastRestock(Math.max(now, 1L));
        }
        for (AbstractHorse horse : level.getEntitiesOfClass(AbstractHorse.class, villager.getBoundingBox().inflate(CLAIM_RADIUS),
                h -> h.getTags().contains(STOCK_TAG))) {
            if (horse.isTamed() || seller(horse) != null || !nearestWrangler(villager, level, horse)) {
                continue;
            }
            BlockPos spot = horse.blockPosition();
            AbstractHorse rolled = roll(villager, level, spot, horse);
            if (rolled != null && level.addFreshEntity(rolled)) {
                horse.discard();
            } else {
                sell(villager, horse, spot);
            }
            horse.removeTag(STOCK_TAG);
            remember(yard, spot);
        }
        List<AbstractHorse> stock = stock(villager, level);
        assignPens(yard, stock);
        for (AbstractHorse horse : stock) {
            if (!WranglerRider.busy(horse) && !((IForSale) horse).bh_billSold()) {
                WranglerRider.settle(horse);
                corral(horse);
            }
        }
        int held = held(villager, level, stock);
        AbstractHorse added = restock(villager, yard, stock, held, level, now);
        if (added != null) {
            stock = new ArrayList<>(stock);
            stock.add(added);
        }
        refreshOffers(villager, stock);
    }

    private static int held(Villager villager, ServerLevel level, List<AbstractHorse> stock) {
        UUID me = villager.getUUID();
        WranglerSales sales = WranglerSales.get(level.getServer());
        for (AbstractHorse horse : stock) {
            if (!((IForSale) horse).bh_billSold()) {
                sales.addStock(me, horse.getUUID());
            }
        }
        Set<UUID> ids = sales.stock(me);
        int held = ids.size();
        for (UUID id : ids) {
            Entity found = HorseManagement.findEntity(level, id);
            if (found != null && (!(found instanceof AbstractHorse horse) || !horse.isAlive()
                    || !me.equals(seller(horse)) || ((IForSale) horse).bh_billSold())) {
                sales.dropStock(me, id);
                held--;
            }
        }
        return held;
    }

    private static void remember(IWranglerYard yard, BlockPos pos) {
        if (yard.bh_yard().size() < MAX_YARD && !yard.bh_yard().contains(pos)) {
            yard.bh_yard().add(pos.immutable());
        }
    }

    private static boolean nearestWrangler(Villager villager, ServerLevel level, AbstractHorse horse) {
        double dist = horse.distanceToSqr(villager);
        return level.getEntitiesOfClass(Villager.class, horse.getBoundingBox().inflate(CLAIM_RADIUS),
                v -> v != villager && v.isAlive() && !v.isBaby() && isWrangler(v)
                        && (horse.distanceToSqr(v) < dist || horse.distanceToSqr(v) == dist
                        && v.getUUID().compareTo(villager.getUUID()) < 0)).isEmpty();
    }

    private static void assignPens(IWranglerYard yard, List<AbstractHorse> stock) {
        Set<BlockPos> used = new HashSet<>();
        for (AbstractHorse horse : stock) {
            BlockPos pen = ((IForSale) horse).bh_getPen();
            if (pen != null) {
                used.add(pen);
            }
        }
        for (AbstractHorse horse : stock) {
            IForSale sale = (IForSale) horse;
            if (sale.bh_getPen() != null) {
                continue;
            }
            BlockPos pen = null;
            for (BlockPos spot : yard.bh_yard()) {
                if (!used.contains(spot) && (pen == null || spot.distSqr(horse.blockPosition()) < pen.distSqr(horse.blockPosition()))) {
                    pen = spot;
                }
            }
            if (pen == null) {
                pen = horse.blockPosition();
                remember(yard, pen);
            }
            sale.bh_setPen(pen);
            used.add(pen);
        }
    }

    static List<AbstractHorse> stock(Villager villager, ServerLevel level) {
        UUID me = villager.getUUID();
        return level.getEntitiesOfClass(AbstractHorse.class, villager.getBoundingBox().inflate(STOCK_RADIUS),
                h -> h.isAlive() && me.equals(seller(h))).stream()
                .filter(h -> checkSale(h, level) && me.equals(seller(h))).toList();
    }

    public static void release(Villager villager, ServerLevel level) {
        releaseStock(villager.getUUID(), level, WranglerSales.get(level.getServer()));
        clearYard(villager);
    }

    public static void rackRemoved(ServerLevel level, BlockPos pos) {
        WranglerSales sales = WranglerSales.get(level.getServer());
        for (UUID seller : sales.at(GlobalPos.of(level.dimension(), pos))) {
            releaseStock(seller, level, sales);
            if (HorseManagement.findEntity(level, seller) instanceof Villager villager) {
                clearYard(villager);
            }
        }
    }

    private static void releaseStock(UUID seller, ServerLevel level, WranglerSales sales) {
        sales.release(seller);
        for (ServerLevel world : level.getServer().getAllLevels()) {
            for (var entity : world.getAllEntities()) {
                if (entity instanceof AbstractHorse horse && seller.equals(seller(horse))) {
                    clearSeller(horse, sales);
                }
            }
        }
    }

    private static void clearYard(Villager villager) {
        WranglerRider.stop(villager);
        IWranglerYard yard = (IWranglerYard) villager;
        yard.bh_yard().clear();
        yard.bh_setStockSite(null);
        yard.bh_setLastRestock(0L);
        closeTrades(villager);
        villager.getOffers().removeIf(offer -> billHorse(offer.getResult()) != null);
    }

    private static void closeTrades(Villager villager) {
        if (villager.getTradingPlayer() instanceof ServerPlayer trader) {
            trader.closeContainer();
        }
    }

    private static void clearSeller(AbstractHorse horse, WranglerSales sales) {
        IForSale sale = (IForSale) horse;
        if (sale.bh_getSeller() != null) {
            sales.dropStock(sale.bh_getSeller(), horse.getUUID());
        }
        if (sales.bought(horse.getUUID())) {
            sale.bh_setBillSold(true);
        }
        WranglerRider.stop(horse);
        sale.bh_setSeller(null);
        free(horse);
    }

    public static boolean checkSale(AbstractHorse horse, ServerLevel level) {
        IForSale sale = (IForSale) horse;
        UUID seller = sale.bh_getSeller();
        if (seller == null && !sale.bh_billSold()) {
            return false;
        }
        WranglerSales sales = WranglerSales.get(level.getServer());
        if (horse.isTamed()) {
            sales.clear(horse.getUUID());
            sale.bh_setBillSold(false);
            clearSeller(horse, sales);
            return false;
        }
        if (seller != null) {
            var holder = HorseManagement.findEntity(level, seller);
            if (sale.bh_saleGeneration() != sales.generation(seller)
                    || holder != null && (!(holder instanceof Villager villager) || !villager.isAlive() || !isWrangler(villager))) {
                clearSeller(horse, sales);
            }
        }
        if (sales.bought(horse.getUUID())) {
            sale.bh_setBillSold(true);
        }
        return sale.bh_getSeller() != null || sale.bh_billSold();
    }

    public static void refreshOffers(Villager villager, ServerLevel level) {
        if (worksite(villager, level)) {
            refreshOffers(villager, stock(villager, level));
        } else {
            syncOutfit(villager);
        }
    }

    public static void reserve(Villager villager, MerchantOffer offer) {
        UUID id = billHorse(offer.getResult());
        if (id == null || !(villager.level() instanceof ServerLevel level)) {
            return;
        }
        if (HorseManagement.findEntity(level, id) instanceof AbstractHorse horse) {
            if (!villager.getUUID().equals(seller(horse)) || horse.isTamed()) {
                return;
            }
            ((IForSale) horse).bh_setBillSold(true);
            WranglerRider.stop(horse);
        }
        WranglerSales sales = WranglerSales.get(level.getServer());
        sales.dropStock(villager.getUUID(), id);
        sales.reserve(id);
    }

    private static void refreshOffers(Villager villager, List<AbstractHorse> stock) {
        MerchantOffers offers = villager.getOffers();
        Player trading = villager.getTradingPlayer();
        int before = offers.size();
        Set<UUID> forSale = new HashSet<>();
        Set<UUID> changed = new HashSet<>();
        for (AbstractHorse horse : stock) {
            if (!((IForSale) horse).bh_billSold()) {
                forSale.add(horse.getUUID());
                if (trading == null && raiseQuality(horse, quality(villager))) {
                    changed.add(horse.getUUID());
                }
            }
        }
        if (trading == null) {
            offers.removeIf(offer -> {
                UUID id = billHorse(offer.getResult());
                return id != null && (!forSale.contains(id) || changed.contains(id) && !offer.isOutOfStock());
            });
        }
        Set<UUID> offered = new HashSet<>();
        for (MerchantOffer offer : offers) {
            UUID horse = billHorse(offer.getResult());
            if (horse != null) {
                offered.add(horse);
            }
        }
        for (AbstractHorse horse : stock) {
            if (forSale.contains(horse.getUUID()) && !offered.contains(horse.getUUID())) {
                offers.add(new MerchantOffer(new ItemStack(Items.EMERALD, price(horse)), bill(horse), 1, 10, 0.05F));
            }
        }
        syncOutfit(villager);
        if (trading != null && offers.size() != before) {
            trading.sendMerchantOffers(trading.containerMenu.containerId, offers, villager.getVillagerData().getLevel(),
                    villager.getVillagerXp(), villager.showProgressBar(), villager.canRestock());
        }
    }

    private static void syncOutfit(Villager villager) {
        MerchantOffers offers = villager.getOffers();
        int lvl = villager.getVillagerData().getLevel();
        outfit(offers, lvl, 2, dyed(ModItems.COWBOY_BOOTS.get(), 0x3F3731), 6);
        outfit(offers, lvl, 3, dyed(ModItems.CHAPS.get(), 0xCC8A4B), 9);
        if (villager.getVillagerData().getType() == VillagerType.SAVANNA) {
            outfit(offers, lvl, 3, ModItems.SOMBRERO.get(), 12);
        } else {
            outfit(offers, lvl, 3, dyed(ModItems.COWBOY_HAT.get(), 0x402D21), 12);
        }
        ItemStack poncho = new ItemStack(ModItems.PONCHO.get());
        Poncho.dye(poncho, ponchoFor(villager.getVillagerData().getType()));
        outfit(offers, lvl, 4, poncho, 12);
    }

    private static ItemStack dyed(Item item, int rgb) {
        return DyeableClothingItem.dyed(new ItemStack(item), rgb);
    }

    private static DyeColor ponchoFor(VillagerType type) {
        if (type == VillagerType.DESERT) return DyeColor.BROWN;
        if (type == VillagerType.SAVANNA) return DyeColor.YELLOW;
        if (type == VillagerType.TAIGA) return DyeColor.LIGHT_BLUE;
        if (type == VillagerType.SNOW) return DyeColor.WHITE;
        if (type == VillagerType.JUNGLE) return DyeColor.GREEN;
        if (type == VillagerType.SWAMP) return DyeColor.PURPLE;
        return DyeColor.RED;
    }

    private static void outfit(MerchantOffers offers, int lvl, int need, Item item, int price) {
        outfit(offers, lvl, need, new ItemStack(item), price);
    }

    private static void outfit(MerchantOffers offers, int lvl, int need, ItemStack sold, int price) {
        if (lvl < need) {
            return;
        }
        for (MerchantOffer offer : offers) {
            if (offer.getResult().is(sold.getItem())) {
                return;
            }
        }
        offers.add(new MerchantOffer(new ItemStack(Items.EMERALD, price), sold, 3, 10, 0.05F));
    }

    private static @Nullable AbstractHorse restock(Villager villager, IWranglerYard yard, List<AbstractHorse> stock, int held,
                                                   ServerLevel level, long now) {
        if (held >= Math.max(MIN_YARD, yard.bh_yard().size())
                || yard.bh_lastRestock() != 0L && now - yard.bh_lastRestock() < Math.round(RESTOCK_DAYS.get() * 24000.0D)) {
            return null;
        }
        Set<BlockPos> used = new HashSet<>();
        for (AbstractHorse horse : stock) {
            if (!((IForSale) horse).bh_billSold()) {
                used.add(((IForSale) horse).bh_getPen());
            }
        }
        for (BlockPos spot : yard.bh_yard()) {
            if (used.contains(spot) || !level.isPositionEntityTicking(spot)) {
                continue;
            }
            if (startCapture(villager, yard, level, spot, now)) {
                return null;
            }
            AbstractHorse horse = roll(villager, level, spot, null);
            if (horse != null && level.addFreshEntity(horse)) {
                yard.bh_setLastRestock(Math.max(now, 1L));
                return horse;
            }
        }
        if (yard.bh_yard().size() < MIN_YARD) {
            var job = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
            if (job != null && job.dimension().equals(level.dimension()) && level.getBlockState(job.pos()).is(ModBlocks.SADDLE_RACK.get())) {
                for (BlockPos spot : BlockPos.withinManhattan(job.pos(), 6, 1, 6)) {
                    if (spot.distSqr(job.pos()) < 9 || spot.distSqr(job.pos()) > 36 || !level.isPositionEntityTicking(spot)
                            || yard.bh_yard().stream().anyMatch(pen -> pen.distSqr(spot) < 9)
                            || !level.getBlockState(spot).isAir() || !level.getBlockState(spot.above()).isAir()
                            || !level.getBlockState(spot.below()).isFaceSturdy(level, spot.below(), Direction.UP)) {
                        continue;
                    }
                    if (startCapture(villager, yard, level, spot, now)) {
                        return null;
                    }
                    AbstractHorse horse = roll(villager, level, spot, null);
                    if (horse != null && level.addFreshEntity(horse)) {
                        remember(yard, spot);
                        yard.bh_setLastRestock(Math.max(now, 1L));
                        return horse;
                    }
                }
            }
        }
        return null;
    }

    private static boolean startCapture(Villager villager, IWranglerYard yard, ServerLevel level, BlockPos pen, long now) {
        if (!WranglerRider.fetchStock(villager, level, pen)) {
            return false;
        }
        yard.bh_setLastRestock(Math.max(now, 1L));
        return true;
    }

    static void finishCapture(Villager villager, ServerLevel level, AbstractHorse horse, BlockPos pen) {
        if (isWrangler(villager) && worksite(villager, level)) {
            sell(villager, horse, pen);
            remember((IWranglerYard) villager, pen);
            refreshOffers(villager, stock(villager, level));
        }
    }

    private static @Nullable AbstractHorse roll(Villager villager, ServerLevel level, BlockPos spot, @Nullable AbstractHorse original) {
        if (original == null && (!level.getWorldBorder().isWithinBounds(spot) || !level.getFluidState(spot).isEmpty())) {
            return null;
        }
        RandomSource random = villager.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            EntityType<? extends AbstractHorse> type = kindFor(level, spot, random);
            AbstractHorse horse = type == null ? null : type.create(level);
            if (horse == null) {
                continue;
            }
            horse.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            AABB box = horse.getBoundingBox();
            if (!level.noCollision(original, box) || original == null && (!level.loadedAndEntityCanStandOn(spot.below(), horse)
                    || !level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive).isEmpty())) {
                horse.discard();
                continue;
            }
            horse.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.NATURAL, new AgeableMob.AgeableMobGroupData(false), null);
            if (!level.noCollision(original, horse.getBoundingBox())) {
                horse.discard();
                continue;
            }
            sell(villager, horse, spot);
            return horse;
        }
        return null;
    }

    private static @Nullable EntityType<? extends AbstractHorse> kindFor(ServerLevel level, BlockPos spot, RandomSource random) {
        double horses = HORSE_WEIGHT.get();
        double donkeys = DONKEY_WEIGHT.get();
        double total = horses + donkeys + MULE_WEIGHT.get();
        double pick = random.nextDouble() * total;
        if (total <= 0.0D || pick < horses) {
            return Bandits.breedFor(level, spot, random);
        }
        if (pick < horses + donkeys) {
            return ModEntities.forBreed(BhBreeds.keyOf(HorseBreed.pickDonkey(level.getBiome(spot), random)));
        }
        return ModEntities.MULES.get(random.nextInt(ModEntities.MULES.size())).get();
    }

    private static void sell(Villager villager, AbstractHorse horse, BlockPos pen) {
        IForSale sale = (IForSale) horse;
        sale.bh_setSeller(villager.getUUID());
        sale.bh_setSaleGeneration(WranglerSales.get(((ServerLevel) villager.level()).getServer()).generation(villager.getUUID()));
        sale.bh_setPen(pen);
        groom(horse, quality(villager));
        corral(horse);
    }

    private static double quality(Villager villager) {
        double novice = QUALITY.get();
        double master = Math.max(novice, MASTER_QUALITY.get());
        int lvl = Mth.clamp(villager.getVillagerData().getLevel(), 1, 5);
        return novice + (master - novice) * (lvl - 1) / 4.0D;
    }

    private static double fraction(double value, double[] range) {
        double span = range[1] - range[0];
        return span <= 1.0E-6D ? 0.5D : Mth.clamp((value - range[0]) / span, 0.0D, 1.0D);
    }

    public static int price(AbstractHorse horse) {
        BhBreedData data = BhBreedData.of(IHorseData.of(horse).bh_getBreedKey());
        double quality = (fraction(horse.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), data.speedRange())
                + fraction(horse.getAttributeBaseValue(Attributes.JUMP_STRENGTH), data.jumpRange())
                + fraction(horse.getAttributeBaseValue(Attributes.MAX_HEALTH), data.healthRange())) / 3.0D;
        double floor = QUALITY.get();
        double band = floor >= 1.0D ? 1.0D : Mth.clamp((quality - floor) / (1.0D - floor), 0.0D, 1.0D);
        double lo = MIN_PRICE.get();
        double hi = Math.max(lo, MAX_PRICE.get());
        return (int) Math.round(lo + (hi - lo) * band);
    }

    private static void groom(AbstractHorse horse, double floor) {
        BhBreedData data = BhBreedData.of(IHorseData.of(horse).bh_getBreedKey());
        setBase(horse, Attributes.MOVEMENT_SPEED, data.speedRange(), floor);
        setBase(horse, Attributes.JUMP_STRENGTH, data.jumpRange(), floor);
        setBase(horse, Attributes.MAX_HEALTH, data.healthRange(), floor);
        horse.setHealth(horse.getMaxHealth());
    }

    private static boolean raiseQuality(AbstractHorse horse, double floor) {
        BhBreedData data = BhBreedData.of(IHorseData.of(horse).bh_getBreedKey());
        boolean speed = raiseBase(horse, Attributes.MOVEMENT_SPEED, data.speedRange(), floor);
        boolean jump = raiseBase(horse, Attributes.JUMP_STRENGTH, data.jumpRange(), floor);
        boolean health = raiseBase(horse, Attributes.MAX_HEALTH, data.healthRange(), floor);
        return speed || jump || health;
    }

    private static boolean raiseBase(AbstractHorse horse, Attribute attr, double[] range, double floor) {
        AttributeInstance inst = horse.getAttribute(attr);
        double min = range[0] + (range[1] - range[0]) * floor;
        if (inst == null || inst.getBaseValue() >= min) {
            return false;
        }
        inst.setBaseValue(min);
        return true;
    }

    private static void setBase(AbstractHorse horse, Attribute attr, double[] range, double floor) {
        AttributeInstance inst = horse.getAttribute(attr);
        if (inst == null) {
            return;
        }
        double pick = floor + (1.0D - floor) * horse.getRandom().nextDouble();
        inst.setBaseValue(range[0] + (range[1] - range[0]) * pick);
    }

    static void corral(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, ForgeMod.STEP_HEIGHT_ADDITION.get(), BhHorseAttributes.Source.ABILITY, PEN_KEY);
        double over = horse.getStepHeight() - PEN_STEP.get();
        if (over > 0.0D) {
            BhHorseAttributes.apply(horse, ForgeMod.STEP_HEIGHT_ADDITION.get(), BhHorseAttributes.Source.ABILITY, PEN_KEY,
                    -over, AttributeModifier.Operation.ADDITION);
        }
    }

    private static void free(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, ForgeMod.STEP_HEIGHT_ADDITION.get(), BhHorseAttributes.Source.ABILITY, PEN_KEY);
    }

    public static ItemStack bill(AbstractHorse horse) {
        ItemStack stack = new ItemStack(ModItems.BILL_OF_SALE.get());
        stack.getOrCreateTag().putString(BILL_HORSE, horse.getUUID().toString());
        String speed = String.format(Locale.ROOT, "%.1f", horse.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) * SPEED_FACTOR);
        String jump = String.format(Locale.ROOT, "%.1f", BhJumpHeight.blocks(horse.getAttributeBaseValue(Attributes.JUMP_STRENGTH)));
        String health = String.format(Locale.ROOT, "%.0f", horse.getAttributeBaseValue(Attributes.MAX_HEALTH));
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(
                horse.getType().getDescription().copy().withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))));
        lore.add(StringTag.valueOf(Component.Serializer.toJson(
                Component.translatable("item.icys-better-horses.bill_of_sale.stats", speed, jump, health)
                        .withStyle(style -> style.withColor(ChatFormatting.DARK_GRAY)))));
        stack.getOrCreateTagElement("display").put("Lore", lore);
        return stack;
    }

    public static @Nullable UUID billHorse(ItemStack stack) {
        if (!stack.is(ModItems.BILL_OF_SALE.get())) {
            return null;
        }
        if (!stack.hasTag()) {
            return null;
        }
        String raw = stack.getTag().getString(BILL_HORSE);
        try {
            return raw.isEmpty() ? null : UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static InteractionResult interact(AbstractHorse horse, Player player, InteractionHand hand) {
        if (!(horse.level() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        UUID billed = billHorse(held);
        if (!checkSale(horse, level) && (horse.isTamed() || !horse.getUUID().equals(billed))) {
            return InteractionResult.PASS;
        }
        String noun = IHorseData.of(horse).bh_getBreed().noun("message.icys-better-horses.wrangler_owned");
        IForSale sale = (IForSale) horse;
        if (billed == null) {
            player.displayClientMessage(Component.translatable(noun), true);
            return InteractionResult.SUCCESS;
        }
        if (!billed.equals(horse.getUUID())) {
            player.displayClientMessage(Component.translatable("message.icys-better-horses.wrong_bill"), true);
            return InteractionResult.SUCCESS;
        }
        if (!horse.tameWithName(player) || !horse.isTamed()) {
            return InteractionResult.SUCCESS;
        }
        WranglerSales sales = WranglerSales.get(level.getServer());
        sales.clear(horse.getUUID());
        sale.bh_setBillSold(false);
        clearSeller(horse, sales);
        held.shrink(player.getAbilities().instabuild ? 0 : 1);
        horse.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.0F);
        if (player instanceof ServerPlayer buyer) {
            BhCriteria.fire(buyer, BhCriteria.BILL_OF_SALE);
        }
        return InteractionResult.SUCCESS;
    }

    public static void hurt(LivingEntity entity, DamageSource source) {
        annoy(entity, source, GossipType.MINOR_NEGATIVE);
    }

    private static void annoy(LivingEntity entity, DamageSource source, GossipType type) {
        if (!(entity instanceof AbstractHorse horse) || !(source.getEntity() instanceof Player player)
                || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        UUID seller = seller(horse);
        if (seller != null && level.getEntity(seller) instanceof Villager villager) {
            villager.getGossips().add(player.getUUID(), type, 25);
        }
    }
}
