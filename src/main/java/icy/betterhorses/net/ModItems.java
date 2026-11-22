package icy.betterhorses.net;

import icy.betterhorses.net.item.BhSpawnEggItem;
import icy.betterhorses.net.item.UndeadEggItem;
import icy.betterhorses.net.item.HorseCartItem;
import icy.betterhorses.net.item.UpgradedSaddleItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ModItems {

    private static <T extends Item> T item(String path, T value) {
        return Registry.register(BuiltInRegistries.ITEM,
                new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, path), value);
    }

    public static final UpgradedSaddleItem UPGRADED_SADDLE = item(
            "upgraded_saddle", new UpgradedSaddleItem(new Item.Properties().stacksTo(1)));
    public static final Item HORSE_HOOVES = item(
            "horse_hooves_gear", new Item(new Item.Properties().stacksTo(1)));
    public static final Item HORSE_MEDKIT = item(
            "horse_medkit_gear", new Item(new Item.Properties().stacksTo(1)));
    public static final Item CANISTER = item(
            "canister", new Item(new Item.Properties()));
    public static final Item HORSE_STABILIZER = item(
            "horse_stabilizer_gear", new Item(new Item.Properties().durability(2400)) {
                @Override
                public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
                    return repairCandidate.is(CANISTER);
                }
            });
    public static final Item HORSE_CART = item(
            "horse_cart_gear", new HorseCartItem(new Item.Properties().stacksTo(1)));
    public static final Item WHEEL = item(
            "wheel", new Item(new Item.Properties()));

    public static final Item ICELANDIC_HORSE_SPAWN_EGG = item("icelandic_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.ICELANDIC_HORSE, 0xB49A80, 0xEEE3D1, new Item.Properties()));
    public static final Item FRIESIAN_HORSE_SPAWN_EGG = item("friesian_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.FRIESIAN_HORSE, 0x252525, 0x151515, new Item.Properties()));
    public static final Item GIGANTEUS_HORSE_SPAWN_EGG = item("giganteus_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.GIGANTEUS_HORSE, 0xC29A64, 0x3B2E24, new Item.Properties()));
    public static final Item PRZEWALSKI_HORSE_SPAWN_EGG = item("przewalski_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.PRZEWALSKI_HORSE, 0xD8B07A, 0x2F241C, new Item.Properties()));
    public static final Item TARPAN_HORSE_SPAWN_EGG = item("tarpan_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.TARPAN_HORSE, 0x8C8580, 0x24201D, new Item.Properties()));
    public static final Item HAFLINGER_HORSE_SPAWN_EGG = item("haflinger_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.HAFLINGER_HORSE, 0xC78A43, 0xEBD0A4, new Item.Properties()));
    public static final Item APPALOOSA_HORSE_SPAWN_EGG = item("appaloosa_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.APPALOOSA_HORSE, 0xA88A69, 0xE8E1D7, new Item.Properties()));
    public static final Item THOROUGHBRED_HORSE_SPAWN_EGG = item("thoroughbred_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.THOROUGHBRED_HORSE, 0x69452F, 0x211713, new Item.Properties()));
    public static final Item AMERICAN_PAINT_HORSE_SPAWN_EGG = item("american_paint_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.AMERICAN_PAINT_HORSE, 0xF1EDE4, 0x553A2C, new Item.Properties()));
    public static final Item ANDALUSIAN_HORSE_SPAWN_EGG = item("andalusian_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.ANDALUSIAN_HORSE, 0xA9A9A9, 0x555555, new Item.Properties()));
    public static final Item MUSTANG_HORSE_SPAWN_EGG = item("mustang_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.MUSTANG_HORSE, 0x8B674B, 0x35261D, new Item.Properties()));
    public static final Item QUARTER_HORSE_SPAWN_EGG = item("quarter_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.QUARTER_HORSE, 0xB5783F, 0xE8C58E, new Item.Properties()));
    public static final Item ARABIAN_HORSE_SPAWN_EGG = item("arabian_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.ARABIAN_HORSE, 0xD6D1C9, 0x77716C, new Item.Properties()));
    public static final Item MORGAN_HORSE_SPAWN_EGG = item("morgan_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.MORGAN_HORSE, 0x6B3D24, 0x21130D, new Item.Properties()));
    public static final Item PERCHERON_HORSE_SPAWN_EGG = item("percheron_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.PERCHERON_HORSE, 0xB6B6B6, 0x555555, new Item.Properties()));
    public static final Item SHIRE_HORSE_SPAWN_EGG = item("shire_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.SHIRE_HORSE, 0x3D322C, 0xE9E2D6, new Item.Properties()));
    public static final Item BELGIAN_HORSE_SPAWN_EGG = item("belgian_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.BELGIAN_HORSE, 0xB8793F, 0xE7C393, new Item.Properties()));
    public static final Item CLYDESDALE_HORSE_SPAWN_EGG = item("clydesdale_horse_spawn_egg",
            new BhSpawnEggItem(ModEntities.CLYDESDALE_HORSE, 0x6E4937, 0xF2EFE8, new Item.Properties()));
    public static final Item ANDALUSIAN_DONKEY_SPAWN_EGG = item("andalusian_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.ANDALUSIAN_DONKEY, 0x776F63, 0x4A4441, new Item.Properties()));
    public static final Item ASINARA_DONKEY_SPAWN_EGG = item("asinara_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.ASINARA_DONKEY, 0xDBD0B5, 0x857664, new Item.Properties()));
    public static final Item MAMMOTH_DONKEY_SPAWN_EGG = item("mammoth_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.MAMMOTH_DONKEY, 0xB19886, 0x4A302C, new Item.Properties()));
    public static final Item MINIATURE_DONKEY_SPAWN_EGG = item("miniature_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.MINIATURE_DONKEY, 0x8F8E86, 0x615657, new Item.Properties()));
    public static final Item PEGA_DONKEY_SPAWN_EGG = item("pega_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.PEGA_DONKEY, 0x949596, 0x383631, new Item.Properties()));
    public static final Item POITOU_DONKEY_SPAWN_EGG = item("poitou_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.POITOU_DONKEY, 0x694E47, 0x433332, new Item.Properties()));
    public static final Item ZAMORANO_DONKEY_SPAWN_EGG = item("zamorano_donkey_spawn_egg",
            new BhSpawnEggItem(ModEntities.ZAMORANO_DONKEY, 0x614740, 0x412E2B, new Item.Properties()));
    public static final Item STRAY_HORSE_SPAWN_EGG = item("stray_horse_spawn_egg",
            new UndeadEggItem(ModEntities.STRAYS, 0xC9D4D2, 0x3E5656, new Item.Properties()));
    public static final Item SCULK_HORSE_SPAWN_EGG = item("sculk_horse_spawn_egg",
            new UndeadEggItem(ModEntities.SCULKS, 0x0C3B45, 0x2BD9E6, new Item.Properties()));
    public static final Item HUSK_HORSE_SPAWN_EGG = item("husk_horse_spawn_egg",
            new UndeadEggItem(ModEntities.HUSKS, 0x9C8B63, 0x584631, new Item.Properties()));
    public static final Item DROWNED_HORSE_SPAWN_EGG = item("drowned_horse_spawn_egg",
            new UndeadEggItem(ModEntities.DROWNEDS, 0x5AA39A, 0x2B4F46, new Item.Properties()));

    public static final List<Item> BREED_SPAWN_EGGS = List.of(
            ICELANDIC_HORSE_SPAWN_EGG,
            FRIESIAN_HORSE_SPAWN_EGG,
            HAFLINGER_HORSE_SPAWN_EGG,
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
            ANDALUSIAN_DONKEY_SPAWN_EGG,
            ASINARA_DONKEY_SPAWN_EGG,
            MAMMOTH_DONKEY_SPAWN_EGG,
            MINIATURE_DONKEY_SPAWN_EGG,
            PEGA_DONKEY_SPAWN_EGG,
            POITOU_DONKEY_SPAWN_EGG,
            ZAMORANO_DONKEY_SPAWN_EGG,
            STRAY_HORSE_SPAWN_EGG,
            SCULK_HORSE_SPAWN_EGG,
            HUSK_HORSE_SPAWN_EGG,
            DROWNED_HORSE_SPAWN_EGG);

    public static final CreativeModeTab STABLE_SUPPLIES_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_supplies"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.icys-better-horses.stable_supplies"))
                    .icon(() -> UPGRADED_SADDLE.getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        BuiltInRegistries.ITEM.getOptional(new ResourceLocation(
                                        IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"))
                                .filter(item -> item != Items.AIR)
                                .ifPresent(output::accept);
                        output.accept(UPGRADED_SADDLE);
                        output.accept(HORSE_HOOVES);
                        output.accept(HORSE_MEDKIT);
                        output.accept(CANISTER);
                        output.accept(HORSE_STABILIZER);
                        output.accept(WHEEL);
                        output.accept(HORSE_CART);
                        BREED_SPAWN_EGGS.forEach(output::accept);
                        BREED_SPAWN_EGGS.forEach(output::accept);
                    })
                    .build());

    public static void register() {}

    private ModItems() {}
}
