package icy.betterhorses.net;

import com.google.common.collect.ImmutableSet;
import net.minecraft.ChatFormatting;
import icy.betterhorses.net.tuning.Tune;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.datafixers.util.Pair;
import icy.betterhorses.net.mixin.StructureTemplatePoolAccessor;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.RandomSource;
import icy.betterhorses.net.registry.BhBreeds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class Wrangler {

    public static final ResourceKey<PoiType> POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id("wrangler"));
    public static final ResourceKey<VillagerProfession> PROFESSION = ResourceKey.create(Registries.VILLAGER_PROFESSION, id("wrangler"));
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
    private static final int MAX_YARD = 6;
    private static final String BILL_HORSE = "BH_Horse";
    private static final String HOUSE = "village/plains/houses/wrangler_house";
    private static final String DESERT_HOUSE = "village/desert/houses/wrangler_house";
    private static final String SAVANNA_HOUSE = "village/savanna/houses/wrangler_house";
    private static final double SPEED_FACTOR = 43.2D;
    private static final String PEN_KEY = "for_sale";

    private Wrangler() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, path);
    }

    public static void register() {
        PoiHelper.register(POI.identifier(), 1, 1, ModBlocks.SADDLE_RACK);
        Int2ObjectMap<ResourceKey<TradeSet>> trades = new Int2ObjectOpenHashMap<>();
        for (int lvl = 1; lvl <= 5; lvl++) {
            trades.put(lvl, ResourceKey.create(Registries.TRADE_SET, id("wrangler/level_" + lvl)));
        }
        Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, PROFESSION, new VillagerProfession(
                Component.translatable("entity.icys-better-horses.villager.wrangler"),
                poi -> poi.is(POI), poi -> poi.is(POI), ImmutableSet.of(), ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_LEATHERWORKER, trades));
        ServerLifecycleEvents.SERVER_STARTING.register(Wrangler::addToVillages);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (taken > 0.0F) {
                annoy(entity, source, GossipType.MINOR_NEGATIVE);
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            annoy(entity, source, GossipType.MAJOR_NEGATIVE);
            if (entity instanceof Villager villager && entity.level() instanceof ServerLevel level) {
                release(villager, level);
            }
        });
    }

    private static void addToVillages(MinecraftServer server) {
        int weight = HOUSE_WEIGHT.ticks();
        if (weight <= 0) {
            return;
        }
        addHouse(server, "village/plains/houses", HOUSE, "mossify_10_percent", weight);
        addHouse(server, "village/desert/houses", DESERT_HOUSE, "empty", weight);
        addHouse(server, "village/savanna/houses", SAVANNA_HOUSE, "empty", weight);
    }

    private static void addHouse(MinecraftServer server, String poolId, String path, String processor, int weight) {
        Registry<StructureTemplatePool> pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        Registry<StructureProcessorList> processors = server.registryAccess().lookupOrThrow(Registries.PROCESSOR_LIST);
        StructureTemplatePool pool = pools.getValue(Identifier.withDefaultNamespace(poolId));
        if (pool == null) {
            return;
        }
        StructureTemplatePoolAccessor access = (StructureTemplatePoolAccessor) pool;
        String location = IcysBetterHorses.MOD_ID + ":" + path;
        for (Pair<StructurePoolElement, Integer> entry : access.bh_rawTemplates()) {
            if (entry.getFirst().toString().contains(location)) {
                return;
            }
        }
        Holder<StructureProcessorList> procs = processors.getOrThrow(
                ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.withDefaultNamespace(processor)));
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
        return villager.getVillagerData().profession().is(PROFESSION);
    }

    public static void tick(Villager villager, ServerLevel level) {
        IWranglerYard yard = (IWranglerYard) villager;
        if (!isWrangler(villager)) {
            if (!yard.bh_yard().isEmpty()) {
                release(villager, level);
            }
            return;
        }
        long now = level.getGameTime();
        for (AbstractHorse horse : level.getEntitiesOfClass(AbstractHorse.class, villager.getBoundingBox().inflate(CLAIM_RADIUS),
                h -> h.entityTags().contains(STOCK_TAG))) {
            horse.removeTag(STOCK_TAG);
            if (horse.isTamed() || seller(horse) != null) {
                continue;
            }
            BlockPos spot = horse.blockPosition();
            AbstractHorse rolled = roll(villager, level, spot);
            if (rolled != null) {
                horse.discard();
                level.addFreshEntity(rolled);
            } else {
                sell(villager, horse);
            }
            remember(yard, spot);
            if (yard.bh_lastRestock() == 0L) {
                yard.bh_setLastRestock(now);
            }
        }
        List<AbstractHorse> stock = stock(villager, level);
        for (AbstractHorse horse : stock) {
            if (!WranglerRider.busy(horse)) {
                WranglerRider.settle(horse);
                corral(horse);
            }
        }
        syncOffers(villager, stock);
        syncOutfit(villager);
        restock(villager, yard, stock, level, now);
    }

    private static void remember(IWranglerYard yard, BlockPos pos) {
        for (BlockPos spot : yard.bh_yard()) {
            if (spot.distSqr(pos) < 9.0D) {
                return;
            }
        }
        if (yard.bh_yard().size() < MAX_YARD) {
            yard.bh_yard().add(pos.immutable());
        }
    }

    static List<AbstractHorse> stock(Villager villager, ServerLevel level) {
        UUID me = villager.getUUID();
        return level.getEntitiesOfClass(AbstractHorse.class, villager.getBoundingBox().inflate(STOCK_RADIUS),
                h -> h.isAlive() && me.equals(seller(h)));
    }

    private static void release(Villager villager, ServerLevel level) {
        for (AbstractHorse horse : stock(villager, level)) {
            ((IForSale) horse).bh_setSeller(null);
            free(horse);
        }
        ((IWranglerYard) villager).bh_yard().clear();
        villager.getOffers().removeIf(offer -> billHorse(offer.getResult()) != null);
    }

    private static void syncOffers(Villager villager, List<AbstractHorse> stock) {
        MerchantOffers offers = villager.getOffers();
        Set<UUID> forSale = new HashSet<>();
        for (AbstractHorse horse : stock) {
            forSale.add(horse.getUUID());
        }
        offers.removeIf(offer -> {
            UUID horse = billHorse(offer.getResult());
            return horse != null && !forSale.contains(horse);
        });
        Set<UUID> offered = new HashSet<>();
        for (MerchantOffer offer : offers) {
            UUID horse = billHorse(offer.getResult());
            if (horse != null) {
                offered.add(horse);
            }
        }
        for (AbstractHorse horse : stock) {
            if (!offered.contains(horse.getUUID())) {
                offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, price(horse)), bill(horse), 1, 10, 0.05F));
            }
        }
    }

    private static void syncOutfit(Villager villager) {
        MerchantOffers offers = villager.getOffers();
        int lvl = villager.getVillagerData().level();
        outfit(offers, lvl, 2, ModItems.COWBOY_BOOTS, 6);
        outfit(offers, lvl, 3, ModItems.CHAPS, 9);
        outfit(offers, lvl, 3, ModItems.COWBOY_HAT, 12);
        ItemStack poncho = new ItemStack(ModItems.PONCHO);
        poncho.set(ModItems.PONCHO_COLOR, ponchoFor(villager.getVillagerData().type()));
        outfit(offers, lvl, 4, poncho, 12);
    }

    private static DyeColor ponchoFor(Holder<VillagerType> type) {
        if (type.is(VillagerType.DESERT)) return DyeColor.BROWN;
        if (type.is(VillagerType.SAVANNA)) return DyeColor.YELLOW;
        if (type.is(VillagerType.TAIGA)) return DyeColor.LIGHT_BLUE;
        if (type.is(VillagerType.SNOW)) return DyeColor.WHITE;
        if (type.is(VillagerType.JUNGLE)) return DyeColor.GREEN;
        if (type.is(VillagerType.SWAMP)) return DyeColor.PURPLE;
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
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, price), sold, 3, 10, 0.05F));
    }

    private static void restock(Villager villager, IWranglerYard yard, List<AbstractHorse> stock, ServerLevel level, long now) {
        if (yard.bh_yard().isEmpty() || stock.size() >= yard.bh_yard().size()
                || now - yard.bh_lastRestock() < Math.round(RESTOCK_DAYS.get() * 24000.0D)) {
            return;
        }
        for (BlockPos spot : yard.bh_yard()) {
            boolean taken = false;
            for (AbstractHorse horse : stock) {
                if (horse.blockPosition().distSqr(spot) < 9.0D) {
                    taken = true;
                    break;
                }
            }
            if (taken) {
                continue;
            }
            AbstractHorse horse = roll(villager, level, spot);
            if (horse != null) {
                level.addFreshEntity(horse);
                yard.bh_setLastRestock(now);
                return;
            }
        }
    }

    private static @Nullable AbstractHorse roll(Villager villager, ServerLevel level, BlockPos spot) {
        RandomSource random = villager.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            EntityType<? extends AbstractHorse> type = kindFor(level, spot, random);
            AbstractHorse horse = type == null ? null : type.create(level, EntitySpawnReason.NATURAL);
            if (horse == null) {
                continue;
            }
            horse.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(horse)) {
                horse.discard();
                continue;
            }
            horse.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), EntitySpawnReason.NATURAL, new AgeableMob.AgeableMobGroupData(false));
            sell(villager, horse);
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
        return ModEntities.MULES.get(random.nextInt(ModEntities.MULES.size()));
    }

    private static void sell(Villager villager, AbstractHorse horse) {
        ((IForSale) horse).bh_setSeller(villager.getUUID());
        groom(horse, quality(villager));
        corral(horse);
    }

    private static double quality(Villager villager) {
        double novice = QUALITY.get();
        double master = Math.max(novice, MASTER_QUALITY.get());
        int lvl = Math.clamp(villager.getVillagerData().level(), 1, 5);
        return novice + (master - novice) * (lvl - 1) / 4.0D;
    }

    private static double fraction(double value, double[] range) {
        double span = range[1] - range[0];
        return span <= 1.0E-6D ? 0.5D : Math.clamp((value - range[0]) / span, 0.0D, 1.0D);
    }

    public static int price(AbstractHorse horse) {
        BhBreedData data = BhBreedData.of(IHorseData.of(horse).bh_getBreedKey());
        double quality = (fraction(horse.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), data.speedRange())
                + fraction(horse.getAttributeBaseValue(Attributes.JUMP_STRENGTH), data.jumpRange())
                + fraction(horse.getAttributeBaseValue(Attributes.MAX_HEALTH), data.healthRange())) / 3.0D;
        double floor = QUALITY.get();
        double band = floor >= 1.0D ? 1.0D : Math.clamp((quality - floor) / (1.0D - floor), 0.0D, 1.0D);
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

    private static void setBase(AbstractHorse horse, Holder<Attribute> attr, double[] range, double floor) {
        AttributeInstance inst = horse.getAttribute(attr);
        if (inst == null) {
            return;
        }
        double pick = floor + (1.0D - floor) * horse.getRandom().nextDouble();
        inst.setBaseValue(range[0] + (range[1] - range[0]) * pick);
    }

    static void corral(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, Attributes.STEP_HEIGHT, BhHorseAttributes.Source.ABILITY, PEN_KEY);
        double over = horse.getAttributeValue(Attributes.STEP_HEIGHT) - PEN_STEP.get();
        if (over > 0.0D) {
            BhHorseAttributes.apply(horse, Attributes.STEP_HEIGHT, BhHorseAttributes.Source.ABILITY, PEN_KEY,
                    -over, AttributeModifier.Operation.ADD_VALUE);
        }
    }

    private static void free(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, Attributes.STEP_HEIGHT, BhHorseAttributes.Source.ABILITY, PEN_KEY);
    }

    public static ItemStack bill(AbstractHorse horse) {
        ItemStack stack = new ItemStack(ModItems.BILL_OF_SALE);
        CompoundTag tag = new CompoundTag();
        tag.putString(BILL_HORSE, horse.getUUID().toString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        String speed = String.format(Locale.ROOT, "%.1f", horse.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) * SPEED_FACTOR);
        String jump = String.format(Locale.ROOT, "%.1f", BhJumpHeight.blocks(horse.getAttributeBaseValue(Attributes.JUMP_STRENGTH)));
        String health = String.format(Locale.ROOT, "%.0f", horse.getAttributeBaseValue(Attributes.MAX_HEALTH));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
                horse.getType().getDescription().copy().withStyle(ChatFormatting.GRAY),
                Component.translatable("item.icys-better-horses.bill_of_sale.stats", speed, jump, health)
                        .withStyle(ChatFormatting.DARK_GRAY))));
        return stack;
    }

    public static @Nullable UUID billHorse(ItemStack stack) {
        if (!stack.is(ModItems.BILL_OF_SALE)) {
            return null;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        String raw = data.copyTag().getStringOr(BILL_HORSE, "");
        try {
            return raw.isEmpty() ? null : UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static InteractionResult interact(AbstractHorse horse, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        UUID billed = billHorse(held);
        String noun = IHorseData.of(horse).bh_getBreed().noun("message.icys-better-horses.wrangler_owned");
        if (billed == null) {
            player.sendOverlayMessage(Component.translatable(noun));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (!billed.equals(horse.getUUID())) {
            player.sendOverlayMessage(Component.translatable("message.icys-better-horses.wrong_bill"));
            return InteractionResult.SUCCESS_SERVER;
        }
        UUID seller = seller(horse);
        ((IForSale) horse).bh_setSeller(null);
        if (!horse.tameWithName(player) || !horse.isTamed()) {
            ((IForSale) horse).bh_setSeller(seller);
            return InteractionResult.SUCCESS_SERVER;
        }
        free(horse);
        held.consume(1, player);
        horse.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.0F);
        return InteractionResult.SUCCESS_SERVER;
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
