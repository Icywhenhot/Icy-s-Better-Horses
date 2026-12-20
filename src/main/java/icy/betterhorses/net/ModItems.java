package icy.betterhorses.net;

import icy.betterhorses.net.item.UpgradedSaddleItem;
import icy.lib.GuideBookItem;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import icy.betterhorses.net.item.ClothingItem;
import icy.betterhorses.net.item.HorseCartItem;
import icy.betterhorses.net.item.PonchoDyeRecipe;
import icy.betterhorses.net.item.UndeadEggItem;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import net.minecraft.sounds.SoundEvents;
import java.util.List;
import java.util.Map;

public final class ModItems {

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final Item UPGRADED_SADDLE = register("upgraded_saddle",
            new UpgradedSaddleItem(itemProperties("upgraded_saddle")
                    .stacksTo(1)));

    public static final Item HORSE_HOOVES = register("horse_hooves_gear",
            new Item(itemProperties("horse_hooves_gear").stacksTo(1)));

    public static final Item HORSE_MEDKIT = register("horse_medkit_gear",
            new Item(itemProperties("horse_medkit_gear").stacksTo(1)));

    public static final Item CANISTER = register("canister",
            new Item(itemProperties("canister")));

    public static final Item HORSE_STABILIZER = register("horse_stabilizer_gear",
            new Item(itemProperties("horse_stabilizer_gear").durability(2400)) {
                @Override
                public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
                    return repairCandidate.is(CANISTER);
                }
            });

    public static final Item HORSE_CART = register("horse_cart_gear",
            new HorseCartItem(itemProperties("horse_cart_gear").stacksTo(1)));

    public static final Item WHEEL = register("wheel",
            new Item(itemProperties("wheel")));

    public static final Item STABLE_HANDBOOK = register("stable_handbook",
            new GuideBookItem(itemProperties("stable_handbook"),
                    ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook")));

    public static final Item ICELANDIC_HORSE_SPAWN_EGG = register("icelandic_horse_spawn_egg",
            new SpawnEggItem(ModEntities.ICELANDIC_HORSE, 0xB49A80, 0xEEE3D1,
                    itemProperties("icelandic_horse_spawn_egg")));

    public static final Item FRIESIAN_HORSE_SPAWN_EGG = register("friesian_horse_spawn_egg",
            new SpawnEggItem(ModEntities.FRIESIAN_HORSE, 0x252525, 0x151515,
                    itemProperties("friesian_horse_spawn_egg")));

    public static final Item GIGANTEUS_HORSE_SPAWN_EGG = register("giganteus_horse_spawn_egg",
            new SpawnEggItem(ModEntities.GIGANTEUS_HORSE, 0xC29A64, 0x3B2E24,
                    itemProperties("giganteus_horse_spawn_egg")));

    public static final Item PRZEWALSKI_HORSE_SPAWN_EGG = register("przewalski_horse_spawn_egg",
            new SpawnEggItem(ModEntities.PRZEWALSKI_HORSE, 0xD8B07A, 0x2F241C,
                    itemProperties("przewalski_horse_spawn_egg")));

    public static final Item TARPAN_HORSE_SPAWN_EGG = register("tarpan_horse_spawn_egg",
            new SpawnEggItem(ModEntities.TARPAN_HORSE, 0x8C8580, 0x24201D,
                    itemProperties("tarpan_horse_spawn_egg")));

    public static final Item HAFLINGER_HORSE_SPAWN_EGG = register("haflinger_horse_spawn_egg",
            new SpawnEggItem(ModEntities.HAFLINGER_HORSE, 0xC78A43, 0xEBD0A4,
                    itemProperties("haflinger_horse_spawn_egg")));

    public static final Item APPALOOSA_HORSE_SPAWN_EGG = register("appaloosa_horse_spawn_egg",
            new SpawnEggItem(ModEntities.APPALOOSA_HORSE, 0xA88A69, 0xE8E1D7,
                    itemProperties("appaloosa_horse_spawn_egg")));

    public static final Item THOROUGHBRED_HORSE_SPAWN_EGG = register("thoroughbred_horse_spawn_egg",
            new SpawnEggItem(ModEntities.THOROUGHBRED_HORSE, 0x69452F, 0x211713,
                    itemProperties("thoroughbred_horse_spawn_egg")));

    public static final Item AMERICAN_PAINT_HORSE_SPAWN_EGG = register("american_paint_horse_spawn_egg",
            new SpawnEggItem(ModEntities.AMERICAN_PAINT_HORSE, 0xF1EDE4, 0x553A2C,
                    itemProperties("american_paint_horse_spawn_egg")));

    public static final Item ANDALUSIAN_HORSE_SPAWN_EGG = register("andalusian_horse_spawn_egg",
            new SpawnEggItem(ModEntities.ANDALUSIAN_HORSE, 0xA9A9A9, 0x555555,
                    itemProperties("andalusian_horse_spawn_egg")));

    public static final Item MUSTANG_HORSE_SPAWN_EGG = register("mustang_horse_spawn_egg",
            new SpawnEggItem(ModEntities.MUSTANG_HORSE, 0x8B674B, 0x35261D,
                    itemProperties("mustang_horse_spawn_egg")));

    public static final Item QUARTER_HORSE_SPAWN_EGG = register("quarter_horse_spawn_egg",
            new SpawnEggItem(ModEntities.QUARTER_HORSE, 0xB5783F, 0xE8C58E,
                    itemProperties("quarter_horse_spawn_egg")));

    public static final Item ARABIAN_HORSE_SPAWN_EGG = register("arabian_horse_spawn_egg",
            new SpawnEggItem(ModEntities.ARABIAN_HORSE, 0xD6D1C9, 0x77716C,
                    itemProperties("arabian_horse_spawn_egg")));

    public static final Item MORGAN_HORSE_SPAWN_EGG = register("morgan_horse_spawn_egg",
            new SpawnEggItem(ModEntities.MORGAN_HORSE, 0x6B3D24, 0x21130D,
                    itemProperties("morgan_horse_spawn_egg")));

    public static final Item PERCHERON_HORSE_SPAWN_EGG = register("percheron_horse_spawn_egg",
            new SpawnEggItem(ModEntities.PERCHERON_HORSE, 0xB6B6B6, 0x555555,
                    itemProperties("percheron_horse_spawn_egg")));

    public static final Item SHIRE_HORSE_SPAWN_EGG = register("shire_horse_spawn_egg",
            new SpawnEggItem(ModEntities.SHIRE_HORSE, 0x3D322C, 0xE9E2D6,
                    itemProperties("shire_horse_spawn_egg")));

    public static final Item BELGIAN_HORSE_SPAWN_EGG = register("belgian_horse_spawn_egg",
            new SpawnEggItem(ModEntities.BELGIAN_HORSE, 0xB8793F, 0xE7C393,
                    itemProperties("belgian_horse_spawn_egg")));

    public static final Item CLYDESDALE_HORSE_SPAWN_EGG = register("clydesdale_horse_spawn_egg",
            new SpawnEggItem(ModEntities.CLYDESDALE_HORSE, 0x6E4937, 0xF2EFE8,
                    itemProperties("clydesdale_horse_spawn_egg")));

    public static final Item ANDALUSIAN_DONKEY_SPAWN_EGG = register("andalusian_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.ANDALUSIAN_DONKEY, 0x776F63, 0x4A4441,
                    itemProperties("andalusian_donkey_spawn_egg")));

    public static final Item ASINARA_DONKEY_SPAWN_EGG = register("asinara_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.ASINARA_DONKEY, 0xDBD0B5, 0x857664,
                    itemProperties("asinara_donkey_spawn_egg")));

    public static final Item MAMMOTH_DONKEY_SPAWN_EGG = register("mammoth_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.MAMMOTH_DONKEY, 0xB19886, 0x4A302C,
                    itemProperties("mammoth_donkey_spawn_egg")));

    public static final Item MINIATURE_DONKEY_SPAWN_EGG = register("miniature_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.MINIATURE_DONKEY, 0x8F8E86, 0x615657,
                    itemProperties("miniature_donkey_spawn_egg")));

    public static final Item PEGA_DONKEY_SPAWN_EGG = register("pega_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.PEGA_DONKEY, 0x949596, 0x383631,
                    itemProperties("pega_donkey_spawn_egg")));

    public static final Item POITOU_DONKEY_SPAWN_EGG = register("poitou_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.POITOU_DONKEY, 0x694E47, 0x433332,
                    itemProperties("poitou_donkey_spawn_egg")));

    public static final Item ZAMORANO_DONKEY_SPAWN_EGG = register("zamorano_donkey_spawn_egg",
            new SpawnEggItem(ModEntities.ZAMORANO_DONKEY, 0x614740, 0x412E2B,
                    itemProperties("zamorano_donkey_spawn_egg")));

    public static final Item SKELETON_HORSE_SPAWN_EGG = register("skeleton_horse_spawn_egg",
            new SpawnEggItem(EntityType.SKELETON_HORSE, 0xE8E4D4, 0x6D6B61,
                    itemProperties("skeleton_horse_spawn_egg")));

    public static final Item ZOMBIE_HORSE_SPAWN_EGG = register("zombie_horse_spawn_egg",
            new SpawnEggItem(EntityType.ZOMBIE_HORSE, 0x526339, 0x2C3424,
                    itemProperties("zombie_horse_spawn_egg")));

    public static final Item STRAY_HORSE_SPAWN_EGG = register("stray_horse_spawn_egg",
            new UndeadEggItem(ModEntities.STRAYS, 0xC9D4D2, 0x3E5656,
                    itemProperties("stray_horse_spawn_egg")));

    public static final Item SCULK_HORSE_SPAWN_EGG = register("sculk_horse_spawn_egg",
            new UndeadEggItem(ModEntities.SCULKS, 0x0C3B45, 0x2BD9E6,
                    itemProperties("sculk_horse_spawn_egg")));

    public static final Item HUSK_HORSE_SPAWN_EGG = register("husk_horse_spawn_egg",
            new UndeadEggItem(ModEntities.HUSKS, 0x9C8B63, 0x584631,
                    itemProperties("husk_horse_spawn_egg")));

    public static final Item DROWNED_HORSE_SPAWN_EGG = register("drowned_horse_spawn_egg",
            new UndeadEggItem(ModEntities.DROWNEDS, 0x5AA39A, 0x2B4F46,
                    itemProperties("drowned_horse_spawn_egg")));

    public static final List<Item> UNDEAD_VARIANT_EGGS = List.of(
            STRAY_HORSE_SPAWN_EGG,
            SCULK_HORSE_SPAWN_EGG,
            HUSK_HORSE_SPAWN_EGG,
            DROWNED_HORSE_SPAWN_EGG);

    public static final DataComponentType<DyeColor> PONCHO_COLOR =
            DataComponentType.<DyeColor>builder().persistent(DyeColor.CODEC).networkSynchronized(DyeColor.STREAM_CODEC).build();

    public static final RecipeSerializer<PonchoDyeRecipe> PONCHO_DYE = new SimpleCraftingRecipeSerializer<>(PonchoDyeRecipe::new);

    public static final Item COWBOY_HAT = register("cowboy_hat",
            new ClothingItem(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_GENERIC));

    public static final Item SOMBRERO = register("sombrero",
            new ClothingItem(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_GENERIC));

    public static final Item PONCHO = register("poncho", new ClothingItem(EquipmentSlot.CHEST, SoundEvents.ARMOR_EQUIP_LEATHER));

    public static final Item CHAPS = register("chaps", new ClothingItem(EquipmentSlot.LEGS, SoundEvents.ARMOR_EQUIP_LEATHER));

    public static final Item COWBOY_BOOTS = register("cowboy_boots", new ClothingItem(EquipmentSlot.FEET, SoundEvents.ARMOR_EQUIP_LEATHER));

    public static final Item SADDLE_RACK = register("saddle_rack",
            new BlockItem(ModBlocks.SADDLE_RACK, new Item.Properties()));

    public static final Item BILL_OF_SALE = register("bill_of_sale",
            new Item(new Item.Properties().stacksTo(1)));

    public static final Item BANDIT_SPAWN_EGG = register("bandit_spawn_egg",
            new SpawnEggItem(ModEntities.BANDIT, 0x373735, 0xE2AC71,
                    new Item.Properties()));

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

    public static void registerEggDispensing() {
        DispenseItemBehavior spawn = (source, stack) -> {
            Direction face = source.state().getValue(DispenserBlock.FACING);
            EntityType<?> type = ((SpawnEggItem) stack.getItem()).getType(stack);
            try {
                type.spawn(source.level(), stack, null, source.pos().relative(face), MobSpawnType.DISPENSER, face != Direction.UP, false);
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

    public static void register(RegisterEvent event) {
        event.register(Registries.DATA_COMPONENT_TYPE, ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "poncho_color"), () -> PONCHO_COLOR);
        event.register(Registries.RECIPE_SERIALIZER, ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "poncho_dye"), () -> PONCHO_DYE);
        event.register(Registries.ITEM, helper -> ITEMS.forEach((path, item) ->
                helper.register(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path), item)));
        event.register(
                Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_supplies"),
                () -> STABLE_SUPPLIES_TAB);
    }

    private static Item register(String path, Item item) {
        ITEMS.put(path, item);
        return item;
    }

    private static Item.Properties itemProperties(String path) {
        return new Item.Properties();
    }

    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path));
    }

    private ModItems() {}
}
