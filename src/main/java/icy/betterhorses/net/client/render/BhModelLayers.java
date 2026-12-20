package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

import java.util.function.Function;

public final class BhModelLayers {

    public static final ModelLayerLocation BANDIT = layer("bandit", "main");
    public static final ModelLayerLocation WRANGLER = layer("wrangler", "main");
    public static final ModelLayerLocation PONCHO = layer("poncho", "main");
    public static final ModelLayerLocation CHAPS = layer("chaps", "main");
    public static final ModelLayerLocation COWBOY_BOOTS = layer("cowboy_boots", "main");
    public static final ModelLayerLocation LARGE_UNDEAD_HORSE = layer("large_undead_horse", "main");
    public static final ModelLayerLocation MEDIUM_UNDEAD_HORSE = layer("medium_undead_horse", "main");
    public static final ModelLayerLocation SMALL_UNDEAD_HORSE = layer("small_undead_horse", "main");

    public static final ModelLayerLocation ICELANDIC_HORSE = layer("icelandic_horse", "main");
    public static final ModelLayerLocation ICELANDIC_HORSE_BABY = layer("icelandic_horse", "baby");
    public static final ModelLayerLocation ICELANDIC_SADDLE = layer("icelandic_horse", "saddle");
    public static final ModelLayerLocation ICELANDIC_SADDLE_BABY = layer("icelandic_horse", "saddle_baby");
    public static final ModelLayerLocation ICELANDIC_CARPET = layer("icelandic_horse", "carpet");
    public static final ModelLayerLocation ICELANDIC_CARPET_BABY = layer("icelandic_horse", "carpet_baby");
    public static final ModelLayerLocation ICELANDIC_ARMOR = layer("icelandic_horse", "armor");
    public static final ModelLayerLocation ICELANDIC_ARMOR_BABY = layer("icelandic_horse", "armor_baby");
    public static final ModelLayerLocation ICELANDIC_CHEST = layer("icelandic_horse", "chest");
    public static final ModelLayerLocation ICELANDIC_CHEST_BABY = layer("icelandic_horse", "chest_baby");

    public static final ModelLayerLocation FRIESIAN_HORSE = layer("friesian_horse", "main");
    public static final ModelLayerLocation FRIESIAN_HORSE_BABY = layer("friesian_horse", "baby");
    public static final ModelLayerLocation FRIESIAN_SADDLE = layer("friesian_horse", "saddle");
    public static final ModelLayerLocation FRIESIAN_SADDLE_BABY = layer("friesian_horse", "saddle_baby");
    public static final ModelLayerLocation FRIESIAN_CARPET = layer("friesian_horse", "carpet");
    public static final ModelLayerLocation FRIESIAN_CARPET_BABY = layer("friesian_horse", "carpet_baby");
    public static final ModelLayerLocation FRIESIAN_ARMOR = layer("friesian_horse", "armor");
    public static final ModelLayerLocation FRIESIAN_ARMOR_BABY = layer("friesian_horse", "armor_baby");
    public static final ModelLayerLocation FRIESIAN_CHEST = layer("friesian_horse", "chest");
    public static final ModelLayerLocation FRIESIAN_CHEST_BABY = layer("friesian_horse", "chest_baby");

    public static final ModelLayerLocation SMALL_HORSE = layer("small_horse", "main");
    public static final ModelLayerLocation SMALL_HORSE_BABY = layer("small_horse", "baby");
    public static final ModelLayerLocation SMALL_SADDLE = layer("small_horse", "saddle");
    public static final ModelLayerLocation SMALL_SADDLE_BABY = layer("small_horse", "saddle_baby");
    public static final ModelLayerLocation SMALL_CARPET = layer("small_horse", "carpet");
    public static final ModelLayerLocation SMALL_CARPET_BABY = layer("small_horse", "carpet_baby");
    public static final ModelLayerLocation SMALL_ARMOR = layer("small_horse", "armor");
    public static final ModelLayerLocation SMALL_ARMOR_BABY = layer("small_horse", "armor_baby");
    public static final ModelLayerLocation SMALL_CHEST = layer("small_horse", "chest");
    public static final ModelLayerLocation SMALL_CHEST_BABY = layer("small_horse", "chest_baby");

    public static final ModelLayerLocation GIGANTEUS_HORSE = layer("giganteus_horse", "main");
    public static final ModelLayerLocation GIGANTEUS_HORSE_BABY = layer("giganteus_horse", "baby");
    public static final ModelLayerLocation GIGANTEUS_SADDLE = layer("giganteus_horse", "saddle");
    public static final ModelLayerLocation GIGANTEUS_SADDLE_BABY = layer("giganteus_horse", "saddle_baby");
    public static final ModelLayerLocation GIGANTEUS_CARPET = layer("giganteus_horse", "carpet");
    public static final ModelLayerLocation GIGANTEUS_CARPET_BABY = layer("giganteus_horse", "carpet_baby");
    public static final ModelLayerLocation GIGANTEUS_ARMOR = layer("giganteus_horse", "armor");
    public static final ModelLayerLocation GIGANTEUS_ARMOR_BABY = layer("giganteus_horse", "armor_baby");
    public static final ModelLayerLocation GIGANTEUS_CHEST = layer("giganteus_horse", "chest");
    public static final ModelLayerLocation GIGANTEUS_CHEST_BABY = layer("giganteus_horse", "chest_baby");
    public static final ModelLayerLocation PRZEWALSKI_HORSE = layer("przewalski_horse", "main");
    public static final ModelLayerLocation PRZEWALSKI_HORSE_BABY = layer("przewalski_horse", "baby");
    public static final ModelLayerLocation PRZEWALSKI_SADDLE = layer("przewalski_horse", "saddle");
    public static final ModelLayerLocation PRZEWALSKI_SADDLE_BABY = layer("przewalski_horse", "saddle_baby");
    public static final ModelLayerLocation PRZEWALSKI_CARPET = layer("przewalski_horse", "carpet");
    public static final ModelLayerLocation PRZEWALSKI_CARPET_BABY = layer("przewalski_horse", "carpet_baby");
    public static final ModelLayerLocation PRZEWALSKI_ARMOR = layer("przewalski_horse", "armor");
    public static final ModelLayerLocation PRZEWALSKI_ARMOR_BABY = layer("przewalski_horse", "armor_baby");
    public static final ModelLayerLocation PRZEWALSKI_CHEST = layer("przewalski_horse", "chest");
    public static final ModelLayerLocation PRZEWALSKI_CHEST_BABY = layer("przewalski_horse", "chest_baby");
    public static final ModelLayerLocation TARPAN_HORSE = layer("tarpan_horse", "main");
    public static final ModelLayerLocation TARPAN_HORSE_BABY = layer("tarpan_horse", "baby");
    public static final ModelLayerLocation TARPAN_SADDLE = layer("tarpan_horse", "saddle");
    public static final ModelLayerLocation TARPAN_SADDLE_BABY = layer("tarpan_horse", "saddle_baby");
    public static final ModelLayerLocation TARPAN_CARPET = layer("tarpan_horse", "carpet");
    public static final ModelLayerLocation TARPAN_CARPET_BABY = layer("tarpan_horse", "carpet_baby");
    public static final ModelLayerLocation TARPAN_ARMOR = layer("tarpan_horse", "armor");
    public static final ModelLayerLocation TARPAN_ARMOR_BABY = layer("tarpan_horse", "armor_baby");
    public static final ModelLayerLocation TARPAN_CHEST = layer("tarpan_horse", "chest");
    public static final ModelLayerLocation TARPAN_CHEST_BABY = layer("tarpan_horse", "chest_baby");
    public static final ModelLayerLocation HAFLINGER_HORSE = layer("haflinger_horse", "main");
    public static final ModelLayerLocation HAFLINGER_HORSE_BABY = layer("haflinger_horse", "baby");
    public static final ModelLayerLocation HAFLINGER_SADDLE = layer("haflinger_horse", "saddle");
    public static final ModelLayerLocation HAFLINGER_SADDLE_BABY = layer("haflinger_horse", "saddle_baby");
    public static final ModelLayerLocation HAFLINGER_CARPET = layer("haflinger_horse", "carpet");
    public static final ModelLayerLocation HAFLINGER_CARPET_BABY = layer("haflinger_horse", "carpet_baby");
    public static final ModelLayerLocation HAFLINGER_ARMOR = layer("haflinger_horse", "armor");
    public static final ModelLayerLocation HAFLINGER_ARMOR_BABY = layer("haflinger_horse", "armor_baby");
    public static final ModelLayerLocation HAFLINGER_CHEST = layer("haflinger_horse", "chest");
    public static final ModelLayerLocation HAFLINGER_CHEST_BABY = layer("haflinger_horse", "chest_baby");

    public static final ModelLayerLocation MEDIUM_HORSE = layer("medium_horse", "main");
    public static final ModelLayerLocation MEDIUM_HORSE_BABY = layer("medium_horse", "baby");
    public static final ModelLayerLocation APPALOOSA_HORSE = layer("appaloosa_horse", "main");
    public static final ModelLayerLocation MEDIUM_SADDLE = layer("medium_horse", "saddle");
    public static final ModelLayerLocation MEDIUM_SADDLE_BABY = layer("medium_horse", "saddle_baby");
    public static final ModelLayerLocation MEDIUM_CARPET = layer("medium_horse", "carpet");
    public static final ModelLayerLocation MEDIUM_CARPET_BABY = layer("medium_horse", "carpet_baby");
    public static final ModelLayerLocation MEDIUM_ARMOR = layer("medium_horse", "armor");
    public static final ModelLayerLocation MEDIUM_ARMOR_BABY = layer("medium_horse", "armor_baby");
    public static final ModelLayerLocation MEDIUM_CHEST = layer("medium_horse", "chest");
    public static final ModelLayerLocation MEDIUM_CHEST_BABY = layer("medium_horse", "chest_baby");

    public static final ModelLayerLocation PERCHERON_HORSE = layer("percheron_horse", "main");
    public static final ModelLayerLocation PERCHERON_HORSE_BABY = layer("percheron_horse", "baby");
    public static final ModelLayerLocation PERCHERON_SADDLE = layer("percheron_horse", "saddle");
    public static final ModelLayerLocation PERCHERON_SADDLE_BABY = layer("percheron_horse", "saddle_baby");
    public static final ModelLayerLocation PERCHERON_CARPET = layer("percheron_horse", "carpet");
    public static final ModelLayerLocation PERCHERON_CARPET_BABY = layer("percheron_horse", "carpet_baby");
    public static final ModelLayerLocation PERCHERON_ARMOR = layer("percheron_horse", "armor");
    public static final ModelLayerLocation PERCHERON_ARMOR_BABY = layer("percheron_horse", "armor_baby");
    public static final ModelLayerLocation PERCHERON_CHEST = layer("percheron_horse", "chest");
    public static final ModelLayerLocation PERCHERON_CHEST_BABY = layer("percheron_horse", "chest_baby");

    public static final ModelLayerLocation SHIRE_HORSE = layer("shire_horse", "main");
    public static final ModelLayerLocation SHIRE_HORSE_BABY = layer("shire_horse", "baby");
    public static final ModelLayerLocation SHIRE_SADDLE = layer("shire_horse", "saddle");
    public static final ModelLayerLocation SHIRE_SADDLE_BABY = layer("shire_horse", "saddle_baby");
    public static final ModelLayerLocation SHIRE_CARPET = layer("shire_horse", "carpet");
    public static final ModelLayerLocation SHIRE_CARPET_BABY = layer("shire_horse", "carpet_baby");
    public static final ModelLayerLocation SHIRE_ARMOR = layer("shire_horse", "armor");
    public static final ModelLayerLocation SHIRE_ARMOR_BABY = layer("shire_horse", "armor_baby");
    public static final ModelLayerLocation SHIRE_CHEST = layer("shire_horse", "chest");
    public static final ModelLayerLocation SHIRE_CHEST_BABY = layer("shire_horse", "chest_baby");

    public static final ModelLayerLocation BELGIAN_HORSE = layer("belgian_horse", "main");
    public static final ModelLayerLocation BELGIAN_HORSE_BABY = layer("belgian_horse", "baby");
    public static final ModelLayerLocation BELGIAN_SADDLE = layer("belgian_horse", "saddle");
    public static final ModelLayerLocation BELGIAN_SADDLE_BABY = layer("belgian_horse", "saddle_baby");
    public static final ModelLayerLocation BELGIAN_CARPET = layer("belgian_horse", "carpet");
    public static final ModelLayerLocation BELGIAN_CARPET_BABY = layer("belgian_horse", "carpet_baby");
    public static final ModelLayerLocation BELGIAN_ARMOR = layer("belgian_horse", "armor");
    public static final ModelLayerLocation BELGIAN_ARMOR_BABY = layer("belgian_horse", "armor_baby");
    public static final ModelLayerLocation BELGIAN_CHEST = layer("belgian_horse", "chest");
    public static final ModelLayerLocation BELGIAN_CHEST_BABY = layer("belgian_horse", "chest_baby");

    public static final ModelLayerLocation CLYDESDALE_HORSE = layer("clydesdale_horse", "main");
    public static final ModelLayerLocation CLYDESDALE_HORSE_BABY = layer("clydesdale_horse", "baby");

    private BhModelLayers() {}

    public static final ModelLayerLocation ANDALUSIAN_DONKEY = layer("andalusian_donkey", "main");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_BABY = layer("andalusian_donkey", "baby");
    public static final ModelLayerLocation ASINARA_DONKEY = layer("asinara_donkey", "main");
    public static final ModelLayerLocation ASINARA_DONKEY_BABY = layer("asinara_donkey", "baby");
    public static final ModelLayerLocation MAMMOTH_DONKEY = layer("mammoth_donkey", "main");
    public static final ModelLayerLocation MAMMOTH_DONKEY_BABY = layer("mammoth_donkey", "baby");
    public static final ModelLayerLocation MINIATURE_DONKEY = layer("miniature_donkey", "main");
    public static final ModelLayerLocation MINIATURE_DONKEY_BABY = layer("miniature_donkey", "baby");
    public static final ModelLayerLocation PEGA_DONKEY = layer("pega_donkey", "main");
    public static final ModelLayerLocation PEGA_DONKEY_BABY = layer("pega_donkey", "baby");
    public static final ModelLayerLocation POITOU_DONKEY = layer("poitou_donkey", "main");
    public static final ModelLayerLocation POITOU_DONKEY_BABY = layer("poitou_donkey", "baby");
    public static final ModelLayerLocation ZAMORANO_DONKEY = layer("zamorano_donkey", "main");
    public static final ModelLayerLocation ZAMORANO_DONKEY_BABY = layer("zamorano_donkey", "baby");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_SADDLE = layer("andalusian_donkey", "saddle");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_SADDLE_BABY = layer("andalusian_donkey", "saddle_baby");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_CARPET = layer("andalusian_donkey", "carpet");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_CARPET_BABY = layer("andalusian_donkey", "carpet_baby");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_ARMOR = layer("andalusian_donkey", "armor");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_ARMOR_BABY = layer("andalusian_donkey", "armor_baby");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_CHEST = layer("andalusian_donkey", "chest");
    public static final ModelLayerLocation ANDALUSIAN_DONKEY_CHEST_BABY = layer("andalusian_donkey", "chest_baby");
    public static final ModelLayerLocation ASINARA_DONKEY_SADDLE = layer("asinara_donkey", "saddle");
    public static final ModelLayerLocation ASINARA_DONKEY_SADDLE_BABY = layer("asinara_donkey", "saddle_baby");
    public static final ModelLayerLocation ASINARA_DONKEY_CARPET = layer("asinara_donkey", "carpet");
    public static final ModelLayerLocation ASINARA_DONKEY_CARPET_BABY = layer("asinara_donkey", "carpet_baby");
    public static final ModelLayerLocation ASINARA_DONKEY_ARMOR = layer("asinara_donkey", "armor");
    public static final ModelLayerLocation ASINARA_DONKEY_ARMOR_BABY = layer("asinara_donkey", "armor_baby");
    public static final ModelLayerLocation ASINARA_DONKEY_CHEST = layer("asinara_donkey", "chest");
    public static final ModelLayerLocation ASINARA_DONKEY_CHEST_BABY = layer("asinara_donkey", "chest_baby");
    public static final ModelLayerLocation MAMMOTH_DONKEY_SADDLE = layer("mammoth_donkey", "saddle");
    public static final ModelLayerLocation MAMMOTH_DONKEY_SADDLE_BABY = layer("mammoth_donkey", "saddle_baby");
    public static final ModelLayerLocation MAMMOTH_DONKEY_CARPET = layer("mammoth_donkey", "carpet");
    public static final ModelLayerLocation MAMMOTH_DONKEY_CARPET_BABY = layer("mammoth_donkey", "carpet_baby");
    public static final ModelLayerLocation MAMMOTH_DONKEY_ARMOR = layer("mammoth_donkey", "armor");
    public static final ModelLayerLocation MAMMOTH_DONKEY_ARMOR_BABY = layer("mammoth_donkey", "armor_baby");
    public static final ModelLayerLocation MAMMOTH_DONKEY_CHEST = layer("mammoth_donkey", "chest");
    public static final ModelLayerLocation MAMMOTH_DONKEY_CHEST_BABY = layer("mammoth_donkey", "chest_baby");
    public static final ModelLayerLocation MINIATURE_DONKEY_SADDLE = layer("miniature_donkey", "saddle");
    public static final ModelLayerLocation MINIATURE_DONKEY_SADDLE_BABY = layer("miniature_donkey", "saddle_baby");
    public static final ModelLayerLocation MINIATURE_DONKEY_CARPET = layer("miniature_donkey", "carpet");
    public static final ModelLayerLocation MINIATURE_DONKEY_CARPET_BABY = layer("miniature_donkey", "carpet_baby");
    public static final ModelLayerLocation MINIATURE_DONKEY_ARMOR = layer("miniature_donkey", "armor");
    public static final ModelLayerLocation MINIATURE_DONKEY_ARMOR_BABY = layer("miniature_donkey", "armor_baby");
    public static final ModelLayerLocation MINIATURE_DONKEY_CHEST = layer("miniature_donkey", "chest");
    public static final ModelLayerLocation MINIATURE_DONKEY_CHEST_BABY = layer("miniature_donkey", "chest_baby");
    public static final ModelLayerLocation PEGA_DONKEY_SADDLE = layer("pega_donkey", "saddle");
    public static final ModelLayerLocation PEGA_DONKEY_SADDLE_BABY = layer("pega_donkey", "saddle_baby");
    public static final ModelLayerLocation PEGA_DONKEY_CARPET = layer("pega_donkey", "carpet");
    public static final ModelLayerLocation PEGA_DONKEY_CARPET_BABY = layer("pega_donkey", "carpet_baby");
    public static final ModelLayerLocation PEGA_DONKEY_ARMOR = layer("pega_donkey", "armor");
    public static final ModelLayerLocation PEGA_DONKEY_ARMOR_BABY = layer("pega_donkey", "armor_baby");
    public static final ModelLayerLocation PEGA_DONKEY_CHEST = layer("pega_donkey", "chest");
    public static final ModelLayerLocation PEGA_DONKEY_CHEST_BABY = layer("pega_donkey", "chest_baby");
    public static final ModelLayerLocation POITOU_DONKEY_SADDLE = layer("poitou_donkey", "saddle");
    public static final ModelLayerLocation POITOU_DONKEY_SADDLE_BABY = layer("poitou_donkey", "saddle_baby");
    public static final ModelLayerLocation POITOU_DONKEY_CARPET = layer("poitou_donkey", "carpet");
    public static final ModelLayerLocation POITOU_DONKEY_CARPET_BABY = layer("poitou_donkey", "carpet_baby");
    public static final ModelLayerLocation POITOU_DONKEY_ARMOR = layer("poitou_donkey", "armor");
    public static final ModelLayerLocation POITOU_DONKEY_ARMOR_BABY = layer("poitou_donkey", "armor_baby");
    public static final ModelLayerLocation POITOU_DONKEY_CHEST = layer("poitou_donkey", "chest");
    public static final ModelLayerLocation POITOU_DONKEY_CHEST_BABY = layer("poitou_donkey", "chest_baby");
    public static final ModelLayerLocation ZAMORANO_DONKEY_SADDLE = layer("zamorano_donkey", "saddle");
    public static final ModelLayerLocation ZAMORANO_DONKEY_SADDLE_BABY = layer("zamorano_donkey", "saddle_baby");
    public static final ModelLayerLocation ZAMORANO_DONKEY_CARPET = layer("zamorano_donkey", "carpet");
    public static final ModelLayerLocation ZAMORANO_DONKEY_CARPET_BABY = layer("zamorano_donkey", "carpet_baby");
    public static final ModelLayerLocation ZAMORANO_DONKEY_ARMOR = layer("zamorano_donkey", "armor");
    public static final ModelLayerLocation ZAMORANO_DONKEY_ARMOR_BABY = layer("zamorano_donkey", "armor_baby");
    public static final ModelLayerLocation ZAMORANO_DONKEY_CHEST = layer("zamorano_donkey", "chest");
    public static final ModelLayerLocation ZAMORANO_DONKEY_CHEST_BABY = layer("zamorano_donkey", "chest_baby");

    public static final ModelLayerLocation MULE = layer("mule", "main");
    public static final ModelLayerLocation MULE_SADDLE = layer("mule", "saddle");
    public static final ModelLayerLocation MULE_SADDLE_BABY = layer("mule", "saddle_baby");
    public static final ModelLayerLocation MULE_CARPET = layer("mule", "carpet");
    public static final ModelLayerLocation MULE_CARPET_BABY = layer("mule", "carpet_baby");
    public static final ModelLayerLocation MULE_ARMOR = layer("mule", "armor");
    public static final ModelLayerLocation MULE_ARMOR_BABY = layer("mule", "armor_baby");
    public static final ModelLayerLocation MULE_CHEST = layer("mule", "chest");
    public static final ModelLayerLocation MULE_CHEST_BABY = layer("mule", "chest_baby");
    public static final ModelLayerLocation MULE_BABY = layer("mule", "baby");

    public static final ModelLayerLocation SMALL_MULE = layer("small_mule", "main");
    public static final ModelLayerLocation SMALL_MULE_SADDLE = layer("small_mule", "saddle");
    public static final ModelLayerLocation SMALL_MULE_SADDLE_BABY = layer("small_mule", "saddle_baby");
    public static final ModelLayerLocation SMALL_MULE_CARPET = layer("small_mule", "carpet");
    public static final ModelLayerLocation SMALL_MULE_CARPET_BABY = layer("small_mule", "carpet_baby");
    public static final ModelLayerLocation SMALL_MULE_ARMOR = layer("small_mule", "armor");
    public static final ModelLayerLocation SMALL_MULE_ARMOR_BABY = layer("small_mule", "armor_baby");
    public static final ModelLayerLocation SMALL_MULE_CHEST = layer("small_mule", "chest");
    public static final ModelLayerLocation SMALL_MULE_CHEST_BABY = layer("small_mule", "chest_baby");

    public static final ModelLayerLocation LARGE_MULE = layer("large_mule", "main");
    public static final ModelLayerLocation LARGE_MULE_SADDLE = layer("large_mule", "saddle");
    public static final ModelLayerLocation LARGE_MULE_SADDLE_BABY = layer("large_mule", "saddle_baby");
    public static final ModelLayerLocation LARGE_MULE_CARPET = layer("large_mule", "carpet");
    public static final ModelLayerLocation LARGE_MULE_CARPET_BABY = layer("large_mule", "carpet_baby");
    public static final ModelLayerLocation LARGE_MULE_ARMOR = layer("large_mule", "armor");
    public static final ModelLayerLocation LARGE_MULE_ARMOR_BABY = layer("large_mule", "armor_baby");
    public static final ModelLayerLocation LARGE_MULE_CHEST = layer("large_mule", "chest");
    public static final ModelLayerLocation LARGE_MULE_CHEST_BABY = layer("large_mule", "chest_baby");

    public static void register() {
        BhHorseshoes.register();
        BhHarness.register();
        EntityModelLayerRegistry.registerModelLayer(BANDIT, BanditGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(WRANGLER, WranglerGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PONCHO, CowboyGearGeometry::createPoncho);
        EntityModelLayerRegistry.registerModelLayer(CHAPS, CowboyGearGeometry::createChaps);
        EntityModelLayerRegistry.registerModelLayer(COWBOY_BOOTS, CowboyGearGeometry::createCowboyBoots);
        EntityModelLayerRegistry.registerModelLayer(LARGE_UNDEAD_HORSE, LargeUndeadHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MEDIUM_UNDEAD_HORSE, MediumUndeadHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_UNDEAD_HORSE, SmallUndeadHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_HORSE, IcelandicHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_HORSE_BABY, IcelandicFoalGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_SADDLE, IcelandicSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_SADDLE_BABY, IcelandicSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_CARPET, IcelandicCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_CARPET_BABY, IcelandicCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_ARMOR, IcelandicArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_ARMOR_BABY, IcelandicArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_CHEST, IcelandicChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                ICELANDIC_CHEST_BABY, IcelandicChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_HORSE, FriesianHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_HORSE_BABY, FriesianFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_SADDLE, FriesianSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_SADDLE_BABY, FriesianSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_CARPET, FriesianCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_CARPET_BABY, FriesianCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_ARMOR, FriesianArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_ARMOR_BABY, FriesianArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_CHEST, FriesianChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                FRIESIAN_CHEST_BABY, FriesianChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                SMALL_HORSE, SmallHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_HORSE_BABY, SmallFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_SADDLE, SmallSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_SADDLE_BABY, SmallSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_CARPET, SmallCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_CARPET_BABY, SmallCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_ARMOR, SmallArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_ARMOR_BABY, SmallArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_CHEST, SmallChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SMALL_CHEST_BABY, SmallChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_HORSE, GiganteusHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_HORSE_BABY, PercheronFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_SADDLE, GiganteusSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_SADDLE_BABY, GiganteusSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_CARPET, GiganteusCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_CARPET_BABY, GiganteusCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_ARMOR, GiganteusArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_ARMOR_BABY, GiganteusArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_CHEST, GiganteusChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                GIGANTEUS_CHEST_BABY, GiganteusChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_HORSE, PrzewalskiHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_HORSE_BABY, SmallFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_SADDLE, PrzewalskiSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_SADDLE_BABY, PrzewalskiSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_CARPET, PrzewalskiCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_CARPET_BABY, PrzewalskiCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_ARMOR, PrzewalskiArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_ARMOR_BABY, PrzewalskiArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_CHEST, PrzewalskiChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PRZEWALSKI_CHEST_BABY, PrzewalskiChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_HORSE, TarpanHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_HORSE_BABY, SmallFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_SADDLE, TarpanSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_SADDLE_BABY, TarpanSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_CARPET, TarpanCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_CARPET_BABY, TarpanCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_ARMOR, TarpanArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_ARMOR_BABY, TarpanArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_CHEST, TarpanChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                TARPAN_CHEST_BABY, TarpanChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_HORSE, HaflingerHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_HORSE_BABY, SmallFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_SADDLE, HaflingerSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_SADDLE_BABY, HaflingerSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_CARPET, HaflingerCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_CARPET_BABY, HaflingerCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_ARMOR, HaflingerArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_ARMOR_BABY, HaflingerArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_CHEST, HaflingerChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                HAFLINGER_CHEST_BABY, HaflingerChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_HORSE, MediumHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                APPALOOSA_HORSE, AppaloosaHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_HORSE_BABY, MediumFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_SADDLE, MediumSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_SADDLE_BABY, MediumSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_CARPET, MediumCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_CARPET_BABY, MediumCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_ARMOR, MediumArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_ARMOR_BABY, MediumArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_CHEST, MediumChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                MEDIUM_CHEST_BABY, MediumChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_HORSE, PercheronHorseGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_HORSE_BABY, PercheronFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_SADDLE, PercheronSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_SADDLE_BABY, PercheronSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_CARPET, PercheronCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_CARPET_BABY, PercheronCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_ARMOR, PercheronArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_ARMOR_BABY, PercheronArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_CHEST, PercheronChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                PERCHERON_CHEST_BABY, PercheronChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_HORSE, ShireHorseGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_HORSE_BABY, PercheronFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_SADDLE, ShireSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_SADDLE_BABY, ShireSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_CARPET, ShireCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_CARPET_BABY, ShireCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_ARMOR, ShireArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_ARMOR_BABY, ShireArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_CHEST, ShireChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                SHIRE_CHEST_BABY, ShireChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_HORSE, BelgianHorseGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_HORSE_BABY, PercheronFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_SADDLE, BelgianSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_SADDLE_BABY, BelgianSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_CARPET, BelgianCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_CARPET_BABY, BelgianCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_ARMOR, BelgianArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_ARMOR_BABY, BelgianArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_CHEST, BelgianChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(
                BELGIAN_CHEST_BABY, BelgianChestGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                CLYDESDALE_HORSE, ClydesdaleHorseGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(
                CLYDESDALE_HORSE_BABY, PercheronFoalGeometry::createBodyLayer);

        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY, AndalusianDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_BABY, SmallDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY, AsinaraDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_BABY, SmallDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY, MammothDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_BABY, LargeDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY, MiniatureDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_BABY, MiniatureDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY, PegaDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_BABY, PegaDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY, PoitouDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_BABY, LargeDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY, ZamoranoDonkeyGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_BABY, LargeDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_SADDLE, AndalusianDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_SADDLE_BABY, AndalusianDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_CARPET, AndalusianDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_CARPET_BABY, AndalusianDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_ARMOR, AndalusianDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_ARMOR_BABY, AndalusianDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_CHEST, AndalusianDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ANDALUSIAN_DONKEY_CHEST_BABY, AndalusianDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_SADDLE, AsinaraDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_SADDLE_BABY, AsinaraDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_CARPET, AsinaraDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_CARPET_BABY, AsinaraDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_ARMOR, AsinaraDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_ARMOR_BABY, AsinaraDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_CHEST, AsinaraDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ASINARA_DONKEY_CHEST_BABY, AsinaraDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_SADDLE, MammothDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_SADDLE_BABY, MammothDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_CARPET, MammothDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_CARPET_BABY, MammothDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_ARMOR, MammothDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_ARMOR_BABY, MammothDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_CHEST, MammothDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MAMMOTH_DONKEY_CHEST_BABY, MammothDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_SADDLE, MiniatureDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_SADDLE_BABY, MiniatureDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_CARPET, MiniatureDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_CARPET_BABY, MiniatureDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_ARMOR, MiniatureDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_ARMOR_BABY, MiniatureDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_CHEST, MiniatureDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MINIATURE_DONKEY_CHEST_BABY, MiniatureDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_SADDLE, PegaDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_SADDLE_BABY, PegaDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_CARPET, PegaDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_CARPET_BABY, PegaDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_ARMOR, PegaDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_ARMOR_BABY, PegaDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_CHEST, PegaDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PEGA_DONKEY_CHEST_BABY, PegaDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_SADDLE, PoitouDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_SADDLE_BABY, PoitouDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_CARPET, PoitouDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_CARPET_BABY, PoitouDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_ARMOR, PoitouDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_ARMOR_BABY, PoitouDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_CHEST, PoitouDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(POITOU_DONKEY_CHEST_BABY, PoitouDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_SADDLE, ZamoranoDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_SADDLE_BABY, ZamoranoDonkeySaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_CARPET, ZamoranoDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_CARPET_BABY, ZamoranoDonkeyCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_ARMOR, ZamoranoDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_ARMOR_BABY, ZamoranoDonkeyArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_CHEST, ZamoranoDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZAMORANO_DONKEY_CHEST_BABY, ZamoranoDonkeyChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE, MuleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_SADDLE, MuleSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_SADDLE_BABY, MuleSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_CARPET, MuleCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_CARPET_BABY, MuleCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_ARMOR, MuleArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_ARMOR_BABY, MuleArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_CHEST, MuleChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_CHEST_BABY, MuleChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MULE_BABY, SmallDonkeyFoalGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE, SmallMuleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_SADDLE, SmallMuleSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_SADDLE_BABY, SmallMuleSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_CARPET, SmallMuleCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_CARPET_BABY, SmallMuleCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_ARMOR, SmallMuleArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_ARMOR_BABY, SmallMuleArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_CHEST, SmallMuleChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SMALL_MULE_CHEST_BABY, SmallMuleChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE, LargeMuleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_SADDLE, LargeMuleSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_SADDLE_BABY, LargeMuleSaddleGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_CARPET, LargeMuleCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_CARPET_BABY, LargeMuleCarpetGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_ARMOR, LargeMuleArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_ARMOR_BABY, LargeMuleArmorGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_CHEST, LargeMuleChestGeometry::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(LARGE_MULE_CHEST_BABY, LargeMuleChestGeometry::createBodyLayer);

        registerPlates(ICELANDIC_ARMOR, IcelandicArmorGeometry::createBodyLayer);
        registerPlates(FRIESIAN_ARMOR, FriesianArmorGeometry::createBodyLayer);
        registerPlates(SMALL_ARMOR, SmallArmorGeometry::createBodyLayer);
        registerPlates(HAFLINGER_ARMOR, HaflingerArmorGeometry::createBodyLayer);
        registerPlates(GIGANTEUS_ARMOR, GiganteusArmorGeometry::createBodyLayer);
        registerPlates(PRZEWALSKI_ARMOR, PrzewalskiArmorGeometry::createBodyLayer);
        registerPlates(TARPAN_ARMOR, TarpanArmorGeometry::createBodyLayer);
        registerPlates(MEDIUM_ARMOR, MediumArmorGeometry::createBodyLayer);
        registerPlates(PERCHERON_ARMOR, PercheronArmorGeometry::createBodyLayer);
        registerPlates(SHIRE_ARMOR, ShireArmorGeometry::createBodyLayer);
        registerPlates(BELGIAN_ARMOR, BelgianArmorGeometry::createBodyLayer);
        registerPlates(ANDALUSIAN_DONKEY_ARMOR, AndalusianDonkeyArmorGeometry::createBodyLayer);
        registerPlates(ASINARA_DONKEY_ARMOR, AsinaraDonkeyArmorGeometry::createBodyLayer);
        registerPlates(MAMMOTH_DONKEY_ARMOR, MammothDonkeyArmorGeometry::createBodyLayer);
        registerPlates(MINIATURE_DONKEY_ARMOR, MiniatureDonkeyArmorGeometry::createBodyLayer);
        registerPlates(PEGA_DONKEY_ARMOR, PegaDonkeyArmorGeometry::createBodyLayer);
        registerPlates(POITOU_DONKEY_ARMOR, PoitouDonkeyArmorGeometry::createBodyLayer);
        registerPlates(ZAMORANO_DONKEY_ARMOR, ZamoranoDonkeyArmorGeometry::createBodyLayer);
        registerPlates(MULE_ARMOR, MuleArmorGeometry::createBodyLayer);
        registerPlates(SMALL_MULE_ARMOR, SmallMuleArmorGeometry::createBodyLayer);
        registerPlates(LARGE_MULE_ARMOR, LargeMuleArmorGeometry::createBodyLayer);
    }

    private static void registerPlates(ModelLayerLocation armor,
                                       Function<BhNeckPlates, LayerDefinition> geometry) {
        for (BhNeckPlates plates : BhNeckPlates.values()) {
            EntityModelLayerRegistry.registerModelLayer(plates.layer(armor), () -> geometry.apply(plates));
        }
    }

    private static ModelLayerLocation layer(String path, String name) {
        return new ModelLayerLocation(
                Identifier.fromNamespaceAndPath("icys-better-horses", path), name);
    }
}
