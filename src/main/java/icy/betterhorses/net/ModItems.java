package icy.betterhorses.net;

import icy.betterhorses.net.item.UpgradedSaddleItem;
import icy.lib.GuideBookItem;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import icy.betterhorses.net.item.HorseCartItem;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import icy.betterhorses.net.item.UndeadEggItem;
import net.minecraft.sounds.SoundEvents;
import java.util.List;
import java.util.Map;

public final class ModItems {

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final Item UPGRADED_SADDLE = register("upgraded_saddle",
            new UpgradedSaddleItem(itemProperties("upgraded_saddle")
                    .stacksTo(1)
                    .component(DataComponents.EQUIPPABLE, Equippable.saddle())));

    public static final Item HORSE_HOOVES = register("horse_hooves_gear",
            new Item(itemProperties("horse_hooves_gear").stacksTo(1).enchantable(15)));

    public static final Item HORSE_MEDKIT = register("horse_medkit_gear",
            new Item(itemProperties("horse_medkit_gear").stacksTo(1)));

    public static final Item CANISTER = register("canister",
            new Item(itemProperties("canister")));

    public static final Item HORSE_STABILIZER = register("horse_stabilizer_gear",
            new Item(itemProperties("horse_stabilizer_gear").durability(2400).repairable(CANISTER)));

    public static final Item HORSE_CART = register("horse_cart_gear",
            new HorseCartItem(itemProperties("horse_cart_gear").stacksTo(1)));

    public static final Item WHEEL = register("wheel",
            new Item(itemProperties("wheel")));

    public static final Item STABLE_HANDBOOK = register("stable_handbook",
            new GuideBookItem(itemProperties("stable_handbook"),
                    Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook")));

    public static final Item ICELANDIC_HORSE_SPAWN_EGG = register("icelandic_horse_spawn_egg",
            new SpawnEggItem(itemProperties("icelandic_horse_spawn_egg")
                    .spawnEgg(ModEntities.ICELANDIC_HORSE)));

    public static final Item FRIESIAN_HORSE_SPAWN_EGG = register("friesian_horse_spawn_egg",
            new SpawnEggItem(itemProperties("friesian_horse_spawn_egg")
                    .spawnEgg(ModEntities.FRIESIAN_HORSE)));

    public static final Item GIGANTEUS_HORSE_SPAWN_EGG = register("giganteus_horse_spawn_egg",
            new SpawnEggItem(itemProperties("giganteus_horse_spawn_egg")
                    .spawnEgg(ModEntities.GIGANTEUS_HORSE)));

    public static final Item PRZEWALSKI_HORSE_SPAWN_EGG = register("przewalski_horse_spawn_egg",
            new SpawnEggItem(itemProperties("przewalski_horse_spawn_egg")
                    .spawnEgg(ModEntities.PRZEWALSKI_HORSE)));

    public static final Item TARPAN_HORSE_SPAWN_EGG = register("tarpan_horse_spawn_egg",
            new SpawnEggItem(itemProperties("tarpan_horse_spawn_egg")
                    .spawnEgg(ModEntities.TARPAN_HORSE)));

    public static final Item HAFLINGER_HORSE_SPAWN_EGG = register("haflinger_horse_spawn_egg",
            new SpawnEggItem(itemProperties("haflinger_horse_spawn_egg")
                    .spawnEgg(ModEntities.HAFLINGER_HORSE)));

    public static final Item APPALOOSA_HORSE_SPAWN_EGG = register("appaloosa_horse_spawn_egg",
            new SpawnEggItem(itemProperties("appaloosa_horse_spawn_egg")
                    .spawnEgg(ModEntities.APPALOOSA_HORSE)));

    public static final Item THOROUGHBRED_HORSE_SPAWN_EGG = register("thoroughbred_horse_spawn_egg",
            new SpawnEggItem(itemProperties("thoroughbred_horse_spawn_egg")
                    .spawnEgg(ModEntities.THOROUGHBRED_HORSE)));

    public static final Item AMERICAN_PAINT_HORSE_SPAWN_EGG = register("american_paint_horse_spawn_egg",
            new SpawnEggItem(itemProperties("american_paint_horse_spawn_egg")
                    .spawnEgg(ModEntities.AMERICAN_PAINT_HORSE)));

    public static final Item ANDALUSIAN_HORSE_SPAWN_EGG = register("andalusian_horse_spawn_egg",
            new SpawnEggItem(itemProperties("andalusian_horse_spawn_egg")
                    .spawnEgg(ModEntities.ANDALUSIAN_HORSE)));

    public static final Item MUSTANG_HORSE_SPAWN_EGG = register("mustang_horse_spawn_egg",
            new SpawnEggItem(itemProperties("mustang_horse_spawn_egg")
                    .spawnEgg(ModEntities.MUSTANG_HORSE)));

    public static final Item QUARTER_HORSE_SPAWN_EGG = register("quarter_horse_spawn_egg",
            new SpawnEggItem(itemProperties("quarter_horse_spawn_egg")
                    .spawnEgg(ModEntities.QUARTER_HORSE)));

    public static final Item ARABIAN_HORSE_SPAWN_EGG = register("arabian_horse_spawn_egg",
            new SpawnEggItem(itemProperties("arabian_horse_spawn_egg")
                    .spawnEgg(ModEntities.ARABIAN_HORSE)));

    public static final Item MORGAN_HORSE_SPAWN_EGG = register("morgan_horse_spawn_egg",
            new SpawnEggItem(itemProperties("morgan_horse_spawn_egg")
                    .spawnEgg(ModEntities.MORGAN_HORSE)));

    public static final Item PERCHERON_HORSE_SPAWN_EGG = register("percheron_horse_spawn_egg",
            new SpawnEggItem(itemProperties("percheron_horse_spawn_egg")
                    .spawnEgg(ModEntities.PERCHERON_HORSE)));

    public static final Item SHIRE_HORSE_SPAWN_EGG = register("shire_horse_spawn_egg",
            new SpawnEggItem(itemProperties("shire_horse_spawn_egg")
                    .spawnEgg(ModEntities.SHIRE_HORSE)));

    public static final Item BELGIAN_HORSE_SPAWN_EGG = register("belgian_horse_spawn_egg",
            new SpawnEggItem(itemProperties("belgian_horse_spawn_egg")
                    .spawnEgg(ModEntities.BELGIAN_HORSE)));

    public static final Item CLYDESDALE_HORSE_SPAWN_EGG = register("clydesdale_horse_spawn_egg",
            new SpawnEggItem(itemProperties("clydesdale_horse_spawn_egg")
                    .spawnEgg(ModEntities.CLYDESDALE_HORSE)));

    public static final Item ANDALUSIAN_DONKEY_SPAWN_EGG = register("andalusian_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("andalusian_donkey_spawn_egg")
                    .spawnEgg(ModEntities.ANDALUSIAN_DONKEY)));

    public static final Item ASINARA_DONKEY_SPAWN_EGG = register("asinara_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("asinara_donkey_spawn_egg")
                    .spawnEgg(ModEntities.ASINARA_DONKEY)));

    public static final Item MAMMOTH_DONKEY_SPAWN_EGG = register("mammoth_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("mammoth_donkey_spawn_egg")
                    .spawnEgg(ModEntities.MAMMOTH_DONKEY)));

    public static final Item MINIATURE_DONKEY_SPAWN_EGG = register("miniature_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("miniature_donkey_spawn_egg")
                    .spawnEgg(ModEntities.MINIATURE_DONKEY)));

    public static final Item PEGA_DONKEY_SPAWN_EGG = register("pega_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("pega_donkey_spawn_egg")
                    .spawnEgg(ModEntities.PEGA_DONKEY)));

    public static final Item POITOU_DONKEY_SPAWN_EGG = register("poitou_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("poitou_donkey_spawn_egg")
                    .spawnEgg(ModEntities.POITOU_DONKEY)));

    public static final Item ZAMORANO_DONKEY_SPAWN_EGG = register("zamorano_donkey_spawn_egg",
            new SpawnEggItem(itemProperties("zamorano_donkey_spawn_egg")
                    .spawnEgg(ModEntities.ZAMORANO_DONKEY)));

    public static final Item SKELETON_HORSE_SPAWN_EGG = register("skeleton_horse_spawn_egg",
            new SpawnEggItem(itemProperties("skeleton_horse_spawn_egg")
                    .spawnEgg(EntityTypes.SKELETON_HORSE)));

    public static final Item ZOMBIE_HORSE_SPAWN_EGG = register("zombie_horse_spawn_egg",
            new SpawnEggItem(itemProperties("zombie_horse_spawn_egg")
                    .spawnEgg(EntityTypes.ZOMBIE_HORSE)));

    public static final Item STRAY_HORSE_SPAWN_EGG = register("stray_horse_spawn_egg",
            new UndeadEggItem(ModEntities.STRAYS,
                    itemProperties("stray_horse_spawn_egg")));

    public static final Item SCULK_HORSE_SPAWN_EGG = register("sculk_horse_spawn_egg",
            new UndeadEggItem(ModEntities.SCULKS,
                    itemProperties("sculk_horse_spawn_egg")));

    public static final Item HUSK_HORSE_SPAWN_EGG = register("husk_horse_spawn_egg",
            new UndeadEggItem(ModEntities.HUSKS,
                    itemProperties("husk_horse_spawn_egg")));

    public static final Item DROWNED_HORSE_SPAWN_EGG = register("drowned_horse_spawn_egg",
            new UndeadEggItem(ModEntities.DROWNEDS,
                    itemProperties("drowned_horse_spawn_egg")));

    public static final List<Item> UNDEAD_VARIANT_EGGS = List.of(
            STRAY_HORSE_SPAWN_EGG,
            SCULK_HORSE_SPAWN_EGG,
            HUSK_HORSE_SPAWN_EGG,
            DROWNED_HORSE_SPAWN_EGG);

    public static final DataComponentType<DyeColor> PONCHO_COLOR = DataComponentType.<DyeColor>builder()
            .persistent(DyeColor.CODEC).networkSynchronized(DyeColor.STREAM_CODEC).build();

    public static final Item COWBOY_HAT = register("cowboy_hat",
            new Item(itemProperties("cowboy_hat").stacksTo(1).equippable(EquipmentSlot.HEAD)));

    public static final Item SOMBRERO = register("sombrero",
            new Item(itemProperties("sombrero").stacksTo(1).equippable(EquipmentSlot.HEAD)));

    public static final Item PONCHO = register("poncho", new Item(clothing("poncho", EquipmentSlot.CHEST)));

    public static final Item CHAPS = register("chaps", new Item(clothing("chaps", EquipmentSlot.LEGS)));

    public static final Item COWBOY_BOOTS = register("cowboy_boots", new Item(clothing("cowboy_boots", EquipmentSlot.FEET)));

    public static final Item SADDLE_RACK = register("saddle_rack",
            new BlockItem(ModBlocks.SADDLE_RACK, itemProperties("saddle_rack").useBlockDescriptionPrefix()));

    public static final Item BILL_OF_SALE = register("bill_of_sale",
            new Item(itemProperties("bill_of_sale").stacksTo(1)));

    public static final Item BANDIT_SPAWN_EGG = register("bandit_spawn_egg",
            new SpawnEggItem(itemProperties("bandit_spawn_egg")
                    .spawnEgg(ModEntities.BANDIT)));

    public static final List<Item> BREED_SPAWN_EGGS = List.of(
            ICELANDIC_HORSE_SPAWN_EGG,
            FRIESIAN_HORSE_SPAWN_EGG,
            APPALOOSA_HORSE_SPAWN_EGG,
            THOROUGHBRED_HORSE_SPAWN_EGG,
            AMERICAN_PAINT_HORSE_SPAWN_EGG,
            ANDALUSIAN_HORSE_SPAWN_EGG,
            MUSTANG_HORSE_SPAWN_EGG,
            QUARTER_HORSE_SPAWN_EGG,
            ARABIAN_HORSE_SPAWN_EGG,
            MORGAN_HORSE_SPAWN_EGG,
            PERCHERON_HORSE_SPAWN_EGG,
            SHIRE_HORSE_SPAWN_EGG,
            BELGIAN_HORSE_SPAWN_EGG,
            CLYDESDALE_HORSE_SPAWN_EGG,
            GIGANTEUS_HORSE_SPAWN_EGG,
            PRZEWALSKI_HORSE_SPAWN_EGG,
            TARPAN_HORSE_SPAWN_EGG,
            HAFLINGER_HORSE_SPAWN_EGG,
            ANDALUSIAN_DONKEY_SPAWN_EGG,
            ASINARA_DONKEY_SPAWN_EGG,
            MAMMOTH_DONKEY_SPAWN_EGG,
            MINIATURE_DONKEY_SPAWN_EGG,
            PEGA_DONKEY_SPAWN_EGG,
            POITOU_DONKEY_SPAWN_EGG,
            ZAMORANO_DONKEY_SPAWN_EGG,
            SKELETON_HORSE_SPAWN_EGG,
            ZOMBIE_HORSE_SPAWN_EGG);

    public static final CreativeModeTab STABLE_SUPPLIES_TAB = CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.icys-better-horses.stable_supplies"))
                    .icon(() -> new ItemStack(UPGRADED_SADDLE))
                    .displayItems((parameters, entries) -> {
                        entries.accept(UPGRADED_SADDLE);
                        entries.accept(HORSE_HOOVES);
                        entries.accept(HORSE_MEDKIT);
                        entries.accept(CANISTER);
                        entries.accept(HORSE_STABILIZER);
                        entries.accept(WHEEL);
                        entries.accept(HORSE_CART);
                        entries.accept(STABLE_HANDBOOK);
                        BREED_SPAWN_EGGS.forEach(entries::accept);
                        UNDEAD_VARIANT_EGGS.forEach(entries::accept);
                        entries.accept(SADDLE_RACK);
                        entries.accept(COWBOY_HAT);
                        entries.accept(SOMBRERO);
                        entries.accept(PONCHO);
                        entries.accept(CHAPS);
                        entries.accept(COWBOY_BOOTS);
                        entries.accept(BANDIT_SPAWN_EGG);
                    })
                    .build();

    public static void register(RegisterEvent event) {
        event.register(Registries.DATA_COMPONENT_TYPE,
                Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "poncho_color"), () -> PONCHO_COLOR);
        event.register(Registries.ITEM, helper -> ITEMS.forEach((path, item) ->
                helper.register(Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path), item)));
        event.register(
                Registries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_supplies"),
                () -> STABLE_SUPPLIES_TAB);
    }

    public static void registerEggDispensing() {
        DispenseItemBehavior spawn = (source, stack) -> {
            Direction face = source.state().getValue(DispenserBlock.FACING);
            EntityType<?> type = stack.getItem() instanceof UndeadEggItem undead
                    ? undead.roll(stack, source.level().getRandom()) : SpawnEggItem.getType(stack);
            if (type == null) {
                return stack;
            }
            try {
                type.spawn(source.level(), stack, null, source.pos().relative(face), EntitySpawnReason.DISPENSER, face != Direction.UP, false);
            } catch (Exception e) {
                IcysBetterHorses.LOGGER.error("egg dispense failed at {}", source.pos(), e);
                return ItemStack.EMPTY;
            }
            stack.shrink(1);
            source.level().gameEvent(GameEvent.ENTITY_PLACE, source.pos(), GameEvent.Context.of(source.state()));
            return stack;
        };
        BREED_SPAWN_EGGS.forEach(egg -> DispenserBlock.registerBehavior(egg, spawn));
        UNDEAD_VARIANT_EGGS.forEach(egg -> DispenserBlock.registerBehavior(egg, spawn));
        DispenserBlock.registerBehavior(BANDIT_SPAWN_EGG, spawn);
    }

    public static void init() {
    }

    private static Item register(String path, Item item) {
        ITEMS.put(path, item);
        return item;
    }

    private static Item.Properties clothing(String path, EquipmentSlot slot) {
        return itemProperties(path).stacksTo(1)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(slot).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).build());
    }

    private static Item.Properties itemProperties(String path) {
        return new Item.Properties().setId(itemKey(path));
    }

    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path));
    }

    private ModItems() {}
}
