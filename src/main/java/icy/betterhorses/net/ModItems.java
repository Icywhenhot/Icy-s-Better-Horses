package icy.betterhorses.net;

import icy.betterhorses.net.item.BhSpawnEggItem;
import icy.lib.GuideBookItem;
import icy.betterhorses.net.item.UndeadEggItem;
import icy.betterhorses.net.item.ClothingItem;
import icy.betterhorses.net.item.DyeableClothingItem;
import icy.betterhorses.net.item.Poncho;
import icy.betterhorses.net.item.PonchoDyeRecipe;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import icy.betterhorses.net.item.HorseCartItem;
import icy.betterhorses.net.item.UpgradedSaddleItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class ModItems {

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, IcysBetterHorses.RESOURCE_NAMESPACE);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, IcysBetterHorses.RESOURCE_NAMESPACE);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, IcysBetterHorses.RESOURCE_NAMESPACE);

    public static final RegistryObject<UpgradedSaddleItem> UPGRADED_SADDLE = ITEMS.register(
            "upgraded_saddle",
            () -> new UpgradedSaddleItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> HORSE_HOOVES = ITEMS.register(
            "horse_hooves_gear",
            () -> new Item(new Item.Properties().stacksTo(1)) {
                @Override
                public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
                    return enchantment == Enchantments.FROST_WALKER
                            || enchantment == Enchantments.FALL_PROTECTION
                            || enchantment == Enchantments.SOUL_SPEED
                            || enchantment == Enchantments.DEPTH_STRIDER
                            || enchantment == Enchantments.FIRE_ASPECT
                            || enchantment == Enchantments.KNOCKBACK
                            || enchantment == ModEnchantments.MOMENTUM.get();
                }
            });
    public static final RegistryObject<Item> HORSE_MEDKIT = ITEMS.register(
            "horse_medkit_gear",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CANISTER = ITEMS.register(
            "canister",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> HORSE_STABILIZER = ITEMS.register(
            "horse_stabilizer_gear",
            () -> new Item(new Item.Properties().durability(2400)) {
                @Override
                public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
                    return repairCandidate.is(CANISTER.get());
                }

                @Override
                public boolean isRepairable(ItemStack stack) {
                    return false;
                }
            });
    public static final RegistryObject<Item> HORSE_CART = ITEMS.register(
            "horse_cart_gear",
            () -> new HorseCartItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WHEEL = ITEMS.register(
            "wheel",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STABLE_HANDBOOK = ITEMS.register(
            "stable_handbook",
            () -> new GuideBookItem(new Item.Properties(),
                    new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook")));

    public static final RegistryObject<Item> ICELANDIC_HORSE_SPAWN_EGG = ITEMS.register(
            "icelandic_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.ICELANDIC_HORSE, 0xB49A80, 0xEEE3D1, new Item.Properties()));
    public static final RegistryObject<Item> FRIESIAN_HORSE_SPAWN_EGG = ITEMS.register(
            "friesian_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.FRIESIAN_HORSE, 0x252525, 0x151515, new Item.Properties()));
    public static final RegistryObject<Item> GIGANTEUS_HORSE_SPAWN_EGG = ITEMS.register(
            "giganteus_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.GIGANTEUS_HORSE, 0xC29A64, 0x3B2E24, new Item.Properties()));
    public static final RegistryObject<Item> PRZEWALSKI_HORSE_SPAWN_EGG = ITEMS.register(
            "przewalski_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.PRZEWALSKI_HORSE, 0xD8B07A, 0x2F241C, new Item.Properties()));
    public static final RegistryObject<Item> TARPAN_HORSE_SPAWN_EGG = ITEMS.register(
            "tarpan_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.TARPAN_HORSE, 0x8C8580, 0x24201D, new Item.Properties()));
    public static final RegistryObject<Item> HAFLINGER_HORSE_SPAWN_EGG = ITEMS.register(
            "haflinger_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.HAFLINGER_HORSE, 0xC78A43, 0xEBD0A4, new Item.Properties()));
    public static final RegistryObject<Item> APPALOOSA_HORSE_SPAWN_EGG = ITEMS.register(
            "appaloosa_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.APPALOOSA_HORSE, 0xA88A69, 0xE8E1D7, new Item.Properties()));
    public static final RegistryObject<Item> THOROUGHBRED_HORSE_SPAWN_EGG = ITEMS.register(
            "thoroughbred_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.THOROUGHBRED_HORSE, 0x69452F, 0x211713, new Item.Properties()));
    public static final RegistryObject<Item> AMERICAN_PAINT_HORSE_SPAWN_EGG = ITEMS.register(
            "american_paint_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.AMERICAN_PAINT_HORSE, 0xF1EDE4, 0x553A2C, new Item.Properties()));
    public static final RegistryObject<Item> ANDALUSIAN_HORSE_SPAWN_EGG = ITEMS.register(
            "andalusian_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.ANDALUSIAN_HORSE, 0xA9A9A9, 0x555555, new Item.Properties()));
    public static final RegistryObject<Item> MUSTANG_HORSE_SPAWN_EGG = ITEMS.register(
            "mustang_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.MUSTANG_HORSE, 0x8B674B, 0x35261D, new Item.Properties()));
    public static final RegistryObject<Item> QUARTER_HORSE_SPAWN_EGG = ITEMS.register(
            "quarter_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.QUARTER_HORSE, 0xB5783F, 0xE8C58E, new Item.Properties()));
    public static final RegistryObject<Item> ARABIAN_HORSE_SPAWN_EGG = ITEMS.register(
            "arabian_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.ARABIAN_HORSE, 0xD6D1C9, 0x77716C, new Item.Properties()));
    public static final RegistryObject<Item> MORGAN_HORSE_SPAWN_EGG = ITEMS.register(
            "morgan_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.MORGAN_HORSE, 0x6B3D24, 0x21130D, new Item.Properties()));
    public static final RegistryObject<Item> PERCHERON_HORSE_SPAWN_EGG = ITEMS.register(
            "percheron_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.PERCHERON_HORSE, 0xB6B6B6, 0x555555, new Item.Properties()));
    public static final RegistryObject<Item> SHIRE_HORSE_SPAWN_EGG = ITEMS.register(
            "shire_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.SHIRE_HORSE, 0x3D322C, 0xE9E2D6, new Item.Properties()));
    public static final RegistryObject<Item> BELGIAN_HORSE_SPAWN_EGG = ITEMS.register(
            "belgian_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.BELGIAN_HORSE, 0xB8793F, 0xE7C393, new Item.Properties()));
    public static final RegistryObject<Item> CLYDESDALE_HORSE_SPAWN_EGG = ITEMS.register(
            "clydesdale_horse_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.CLYDESDALE_HORSE, 0x6E4937, 0xF2EFE8, new Item.Properties()));

    public static final RegistryObject<Item> ANDALUSIAN_DONKEY_SPAWN_EGG = ITEMS.register("andalusian_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.ANDALUSIAN_DONKEY, 0x776F63, 0x4A4441, new Item.Properties()));
    public static final RegistryObject<Item> ASINARA_DONKEY_SPAWN_EGG = ITEMS.register("asinara_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.ASINARA_DONKEY, 0xDBD0B5, 0x857664, new Item.Properties()));
    public static final RegistryObject<Item> MAMMOTH_DONKEY_SPAWN_EGG = ITEMS.register("mammoth_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.MAMMOTH_DONKEY, 0xB19886, 0x4A302C, new Item.Properties()));
    public static final RegistryObject<Item> MINIATURE_DONKEY_SPAWN_EGG = ITEMS.register("miniature_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.MINIATURE_DONKEY, 0x8F8E86, 0x615657, new Item.Properties()));
    public static final RegistryObject<Item> PEGA_DONKEY_SPAWN_EGG = ITEMS.register("pega_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.PEGA_DONKEY, 0x949596, 0x383631, new Item.Properties()));
    public static final RegistryObject<Item> POITOU_DONKEY_SPAWN_EGG = ITEMS.register("poitou_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.POITOU_DONKEY, 0x694E47, 0x433332, new Item.Properties()));
    public static final RegistryObject<Item> ZAMORANO_DONKEY_SPAWN_EGG = ITEMS.register("zamorano_donkey_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.ZAMORANO_DONKEY, 0x614740, 0x412E2B, new Item.Properties()));
    public static final RegistryObject<Item> SKELETON_HORSE_SPAWN_EGG = ITEMS.register("skeleton_horse_spawn_egg",
            () -> new BhSpawnEggItem(() -> EntityType.SKELETON_HORSE, 0xE8E4D4, 0x6D6B61, new Item.Properties()));
    public static final RegistryObject<Item> ZOMBIE_HORSE_SPAWN_EGG = ITEMS.register("zombie_horse_spawn_egg",
            () -> new BhSpawnEggItem(() -> EntityType.ZOMBIE_HORSE, 0x526339, 0x2C3424, new Item.Properties()));
    public static final RegistryObject<Item> STRAY_HORSE_SPAWN_EGG = ITEMS.register("stray_horse_spawn_egg",
            () -> new UndeadEggItem(ModEntities.STRAYS, 0xC9D4D2, 0x3E5656, new Item.Properties()));
    public static final RegistryObject<Item> SCULK_HORSE_SPAWN_EGG = ITEMS.register("sculk_horse_spawn_egg",
            () -> new UndeadEggItem(ModEntities.SCULKS, 0x0C3B45, 0x2BD9E6, new Item.Properties()));
    public static final RegistryObject<Item> HUSK_HORSE_SPAWN_EGG = ITEMS.register("husk_horse_spawn_egg",
            () -> new UndeadEggItem(ModEntities.HUSKS, 0x9C8B63, 0x584631, new Item.Properties()));
    public static final RegistryObject<Item> DROWNED_HORSE_SPAWN_EGG = ITEMS.register("drowned_horse_spawn_egg",
            () -> new UndeadEggItem(ModEntities.DROWNEDS, 0x5AA39A, 0x2B4F46, new Item.Properties()));

    public static final RegistryObject<Item> COWBOY_HAT = ITEMS.register("cowboy_hat",
            () -> new DyeableClothingItem(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_GENERIC, 0x402D21));
    public static final RegistryObject<Item> SOMBRERO = ITEMS.register("sombrero",
            () -> new ClothingItem(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_GENERIC));
    public static final RegistryObject<Item> PONCHO = ITEMS.register("poncho", Poncho::new);
    public static final RegistryObject<Item> CHAPS = ITEMS.register("chaps",
            () -> new DyeableClothingItem(EquipmentSlot.LEGS, SoundEvents.ARMOR_EQUIP_LEATHER, 0xCC8A4B));
    public static final RegistryObject<Item> COWBOY_BOOTS = ITEMS.register("cowboy_boots",
            () -> new DyeableClothingItem(EquipmentSlot.FEET, SoundEvents.ARMOR_EQUIP_LEATHER, 0x3F3731));
    public static final RegistryObject<Item> SADDLE_RACK = ITEMS.register("saddle_rack",
            () -> new BlockItem(ModBlocks.SADDLE_RACK.get(), new Item.Properties()));
    public static final RegistryObject<Item> BILL_OF_SALE = ITEMS.register("bill_of_sale",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BANDIT_SPAWN_EGG = ITEMS.register("bandit_spawn_egg",
            () -> new BhSpawnEggItem(ModEntities.BANDIT, 0x373735, 0xE2AC71, new Item.Properties()));

    public static final RegistryObject<RecipeSerializer<PonchoDyeRecipe>> PONCHO_DYE = RECIPES.register("poncho_dye",
            () -> new SimpleCraftingRecipeSerializer<>(PonchoDyeRecipe::new));

    public static final List<RegistryObject<Item>> BREED_SPAWN_EGGS = List.of(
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
            SKELETON_HORSE_SPAWN_EGG,
            ZOMBIE_HORSE_SPAWN_EGG,
            STRAY_HORSE_SPAWN_EGG,
            SCULK_HORSE_SPAWN_EGG,
            HUSK_HORSE_SPAWN_EGG,
            DROWNED_HORSE_SPAWN_EGG);

    public static final RegistryObject<CreativeModeTab> STABLE_SUPPLIES_TAB = TABS.register("stable_supplies", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.icys-better-horses.stable_supplies"))
                    .icon(() -> UPGRADED_SADDLE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(UPGRADED_SADDLE.get());
                        output.accept(HORSE_HOOVES.get());
                        output.accept(HORSE_MEDKIT.get());
                        output.accept(CANISTER.get());
                        output.accept(HORSE_STABILIZER.get());
                        output.accept(WHEEL.get());
                        output.accept(HORSE_CART.get());
                        output.accept(STABLE_HANDBOOK.get());
                        BREED_SPAWN_EGGS.forEach(egg -> output.accept(egg.get()));
                        output.accept(SADDLE_RACK.get());
                        output.accept(COWBOY_HAT.get());
                        output.accept(SOMBRERO.get());
                        output.accept(PONCHO.get());
                        output.accept(CHAPS.get());
                        output.accept(COWBOY_BOOTS.get());
                        output.accept(BANDIT_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        RECIPES.register(modEventBus);
    }

    private ModItems() {}
}
