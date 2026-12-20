package icy.betterhorses.net;

import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.entity.BhBreedDonkey;
import icy.betterhorses.net.entity.BhBreedMule;
import icy.betterhorses.net.entity.BhUndeadHorse;
import icy.betterhorses.net.registry.BhContent;
import java.util.List;
import icy.betterhorses.net.entity.MediumHorse;
import icy.betterhorses.net.entity.SmallHorse;
import icy.betterhorses.net.entity.IcelandicHorse;
import icy.betterhorses.net.entity.Bandit;
import icy.betterhorses.net.entity.FriesianHorse;
import icy.betterhorses.net.entity.GiganteusHorse;
import icy.betterhorses.net.entity.HaflingerHorse;
import icy.betterhorses.net.entity.PrzewalskiHorse;
import icy.betterhorses.net.entity.TarpanHorse;
import icy.betterhorses.net.entity.PercheronHorse;
import icy.betterhorses.net.entity.ShireHorse;
import icy.betterhorses.net.entity.BelgianHorse;
import icy.betterhorses.net.entity.ClydesdaleHorse;
import icy.betterhorses.net.entity.AppaloosaHorse;
import icy.betterhorses.net.entity.ThoroughbredHorse;
import icy.betterhorses.net.entity.AmericanPaintHorse;
import icy.betterhorses.net.entity.AndalusianHorse;
import icy.betterhorses.net.entity.MustangHorse;
import icy.betterhorses.net.entity.QuarterHorse;
import icy.betterhorses.net.entity.ArabianHorse;
import icy.betterhorses.net.entity.MorganHorse;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.registry.BreedType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.MobCategory;
import org.jetbrains.annotations.Nullable;

public final class ModEntities {

    public static final EntityType<HorseCartEntity> HORSE_CART = register(
            "horse_cart",
            EntityType.Builder.<HorseCartEntity>of(HorseCartEntity::new, MobCategory.MISC)
                    .sized(HorseCartEntity.WIDTH, HorseCartEntity.HEIGHT)
                    .clientTrackingRange(11)
                    .updateInterval(1));

    public static final EntityType<IcelandicHorse> ICELANDIC_HORSE = register(
            "icelandic_horse",
            EntityType.Builder.<IcelandicHorse>of(IcelandicHorse::new, MobCategory.CREATURE)
                    .sized(IcelandicHorse.WIDTH, IcelandicHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<FriesianHorse> FRIESIAN_HORSE = register(
            "friesian_horse",
            EntityType.Builder.<FriesianHorse>of(FriesianHorse::new, MobCategory.CREATURE)
                    .sized(FriesianHorse.WIDTH, FriesianHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<HaflingerHorse> HAFLINGER_HORSE = register(
            "haflinger_horse",
            EntityType.Builder.<HaflingerHorse>of(HaflingerHorse::new, MobCategory.CREATURE)
                    .sized(HaflingerHorse.WIDTH, HaflingerHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<GiganteusHorse> GIGANTEUS_HORSE = register(
            "giganteus_horse",
            EntityType.Builder.<GiganteusHorse>of(GiganteusHorse::new, MobCategory.CREATURE)
                    .sized(GiganteusHorse.WIDTH, GiganteusHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<PrzewalskiHorse> PRZEWALSKI_HORSE = register(
            "przewalski_horse",
            EntityType.Builder.<PrzewalskiHorse>of(PrzewalskiHorse::new, MobCategory.CREATURE)
                    .sized(PrzewalskiHorse.WIDTH, PrzewalskiHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<TarpanHorse> TARPAN_HORSE = register(
            "tarpan_horse",
            EntityType.Builder.<TarpanHorse>of(TarpanHorse::new, MobCategory.CREATURE)
                    .sized(TarpanHorse.WIDTH, TarpanHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<PercheronHorse> PERCHERON_HORSE = register(
            "percheron_horse",
            EntityType.Builder.<PercheronHorse>of(PercheronHorse::new, MobCategory.CREATURE)
                    .sized(PercheronHorse.WIDTH, PercheronHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<ShireHorse> SHIRE_HORSE = register(
            "shire_horse",
            EntityType.Builder.<ShireHorse>of(ShireHorse::new, MobCategory.CREATURE)
                    .sized(ShireHorse.WIDTH, ShireHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<BelgianHorse> BELGIAN_HORSE = register(
            "belgian_horse",
            EntityType.Builder.<BelgianHorse>of(BelgianHorse::new, MobCategory.CREATURE)
                    .sized(BelgianHorse.WIDTH, BelgianHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<ClydesdaleHorse> CLYDESDALE_HORSE = register(
            "clydesdale_horse",
            EntityType.Builder.<ClydesdaleHorse>of(ClydesdaleHorse::new, MobCategory.CREATURE)
                    .sized(ClydesdaleHorse.WIDTH, ClydesdaleHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<AppaloosaHorse> APPALOOSA_HORSE = register(
            "appaloosa_horse",
            EntityType.Builder.<AppaloosaHorse>of(AppaloosaHorse::new, MobCategory.CREATURE)
                    .sized(MediumHorse.WIDTH, MediumHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<ThoroughbredHorse> THOROUGHBRED_HORSE = register(
            "thoroughbred_horse",
            EntityType.Builder.<ThoroughbredHorse>of(ThoroughbredHorse::new, MobCategory.CREATURE)
                    .sized(MediumHorse.WIDTH, MediumHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<AmericanPaintHorse> AMERICAN_PAINT_HORSE = register(
            "american_paint_horse",
            EntityType.Builder.<AmericanPaintHorse>of(AmericanPaintHorse::new, MobCategory.CREATURE)
                    .sized(MediumHorse.WIDTH, MediumHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<AndalusianHorse> ANDALUSIAN_HORSE = register(
            "andalusian_horse",
            EntityType.Builder.<AndalusianHorse>of(AndalusianHorse::new, MobCategory.CREATURE)
                    .sized(MediumHorse.WIDTH, MediumHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<MustangHorse> MUSTANG_HORSE = register(
            "mustang_horse",
            EntityType.Builder.<MustangHorse>of(MustangHorse::new, MobCategory.CREATURE)
                    .sized(MediumHorse.WIDTH, MediumHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<QuarterHorse> QUARTER_HORSE = register(
            "quarter_horse",
            EntityType.Builder.<QuarterHorse>of(QuarterHorse::new, MobCategory.CREATURE)
                    .sized(MediumHorse.WIDTH, MediumHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<ArabianHorse> ARABIAN_HORSE = register(
            "arabian_horse",
            EntityType.Builder.<ArabianHorse>of(ArabianHorse::new, MobCategory.CREATURE)
                    .sized(SmallHorse.WIDTH, SmallHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<MorganHorse> MORGAN_HORSE = register(
            "morgan_horse",
            EntityType.Builder.<MorganHorse>of(MorganHorse::new, MobCategory.CREATURE)
                    .sized(SmallHorse.WIDTH, SmallHorse.HEIGHT)
                    .clientTrackingRange(10));

    public static final EntityType<BhBreedDonkey> ANDALUSIAN_DONKEY =
            registerDonkey("andalusian_donkey", BhContent.ANDALUSIAN_DONKEY, 1.3964844F, 1.5F);
    public static final EntityType<BhBreedDonkey> ASINARA_DONKEY =
            registerDonkey("asinara_donkey", BhContent.ASINARA_DONKEY, 1.2F, 1.3125F);
    public static final EntityType<BhBreedDonkey> MAMMOTH_DONKEY =
            registerDonkey("mammoth_donkey", BhContent.MAMMOTH_DONKEY, 1.3964844F, 1.6875F);
    public static final EntityType<BhBreedDonkey> MINIATURE_DONKEY =
            registerDonkey("miniature_donkey", BhContent.MINIATURE_DONKEY, 0.9F, 1.0625F);
    public static final EntityType<BhBreedDonkey> PEGA_DONKEY =
            registerDonkey("pega_donkey", BhContent.PEGA_DONKEY, 1.3964844F, 1.625F);
    public static final EntityType<BhBreedDonkey> POITOU_DONKEY =
            registerDonkey("poitou_donkey", BhContent.POITOU_DONKEY, 1.3964844F, 1.6875F);
    public static final EntityType<BhBreedDonkey> ZAMORANO_DONKEY =
            registerDonkey("zamorano_donkey", BhContent.ZAMORANO_DONKEY, 1.3964844F, 1.375F);

    public static final List<EntityType<BhBreedDonkey>> DONKEYS = List.of(ANDALUSIAN_DONKEY, ASINARA_DONKEY,
            MAMMOTH_DONKEY, MINIATURE_DONKEY, PEGA_DONKEY, POITOU_DONKEY, ZAMORANO_DONKEY);

    public static final EntityType<BhUndeadHorse> LARGE_SKELETON_HORSE =
            registerUndead("large_skeleton_horse", BhContent.LARGE_SKELETON_HORSE, true, PercheronHorse.WIDTH, PercheronHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> MEDIUM_SKELETON_HORSE =
            registerUndead("medium_skeleton_horse", BhContent.MEDIUM_SKELETON_HORSE, true, MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> SMALL_SKELETON_HORSE =
            registerUndead("small_skeleton_horse", BhContent.SMALL_SKELETON_HORSE, true, SmallHorse.WIDTH, SmallHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> LARGE_ZOMBIE_HORSE =
            registerUndead("large_zombie_horse", BhContent.LARGE_ZOMBIE_HORSE, false, PercheronHorse.WIDTH, PercheronHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> MEDIUM_ZOMBIE_HORSE =
            registerUndead("medium_zombie_horse", BhContent.MEDIUM_ZOMBIE_HORSE, false, MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> SMALL_ZOMBIE_HORSE =
            registerUndead("small_zombie_horse", BhContent.SMALL_ZOMBIE_HORSE, false, SmallHorse.WIDTH, SmallHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> LARGE_STRAY_HORSE =
            registerUndead("large_stray_horse", BhContent.LARGE_STRAY_HORSE, true, PercheronHorse.WIDTH, PercheronHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> MEDIUM_STRAY_HORSE =
            registerUndead("medium_stray_horse", BhContent.MEDIUM_STRAY_HORSE, true, MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> SMALL_STRAY_HORSE =
            registerUndead("small_stray_horse", BhContent.SMALL_STRAY_HORSE, true, SmallHorse.WIDTH, SmallHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> LARGE_SCULK_HORSE =
            registerUndead("large_sculk_horse", BhContent.LARGE_SCULK_HORSE, true, PercheronHorse.WIDTH, PercheronHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> MEDIUM_SCULK_HORSE =
            registerUndead("medium_sculk_horse", BhContent.MEDIUM_SCULK_HORSE, true, MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> SMALL_SCULK_HORSE =
            registerUndead("small_sculk_horse", BhContent.SMALL_SCULK_HORSE, true, SmallHorse.WIDTH, SmallHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> LARGE_HUSK_HORSE =
            registerUndead("large_husk_horse", BhContent.LARGE_HUSK_HORSE, false, PercheronHorse.WIDTH, PercheronHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> MEDIUM_HUSK_HORSE =
            registerUndead("medium_husk_horse", BhContent.MEDIUM_HUSK_HORSE, false, MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> SMALL_HUSK_HORSE =
            registerUndead("small_husk_horse", BhContent.SMALL_HUSK_HORSE, false, SmallHorse.WIDTH, SmallHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> LARGE_DROWNED_HORSE =
            registerUndead("large_drowned_horse", BhContent.LARGE_DROWNED_HORSE, false, PercheronHorse.WIDTH, PercheronHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> MEDIUM_DROWNED_HORSE =
            registerUndead("medium_drowned_horse", BhContent.MEDIUM_DROWNED_HORSE, false, MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhUndeadHorse> SMALL_DROWNED_HORSE =
            registerUndead("small_drowned_horse", BhContent.SMALL_DROWNED_HORSE, false, SmallHorse.WIDTH, SmallHorse.HEIGHT);

    public static final EntityType<BhBreedMule> SMALL_MULE = registerMule("small_mule", BhContent.SMALL_MULE,
            SmallHorse.WIDTH, SmallHorse.HEIGHT);
    public static final EntityType<BhBreedMule> MEDIUM_MULE = registerMule("medium_mule", BhContent.MEDIUM_MULE,
            MediumHorse.WIDTH, MediumHorse.HEIGHT);
    public static final EntityType<BhBreedMule> LARGE_MULE = registerMule("large_mule", BhContent.LARGE_MULE,
            PercheronHorse.WIDTH, PercheronHorse.HEIGHT);

    public static final List<EntityType<BhBreedMule>> MULES = List.of(SMALL_MULE, MEDIUM_MULE, LARGE_MULE);

    public static final EntityType<Bandit> BANDIT = register("bandit",
            EntityType.Builder.<Bandit>of(Bandit::new, MobCategory.MONSTER)
                    .canSpawnFarFromPlayer()
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8));

    public static final List<EntityType<BhUndeadHorse>> SKELETONS =
            List.of(LARGE_SKELETON_HORSE, MEDIUM_SKELETON_HORSE, SMALL_SKELETON_HORSE);
    public static final List<EntityType<BhUndeadHorse>> ZOMBIES =
            List.of(LARGE_ZOMBIE_HORSE, MEDIUM_ZOMBIE_HORSE, SMALL_ZOMBIE_HORSE);
    public static final List<EntityType<BhUndeadHorse>> STRAYS =
            List.of(LARGE_STRAY_HORSE, MEDIUM_STRAY_HORSE, SMALL_STRAY_HORSE);
    public static final List<EntityType<BhUndeadHorse>> SCULKS =
            List.of(LARGE_SCULK_HORSE, MEDIUM_SCULK_HORSE, SMALL_SCULK_HORSE);
    public static final List<EntityType<BhUndeadHorse>> HUSKS =
            List.of(LARGE_HUSK_HORSE, MEDIUM_HUSK_HORSE, SMALL_HUSK_HORSE);
    public static final List<EntityType<BhUndeadHorse>> DROWNEDS =
            List.of(LARGE_DROWNED_HORSE, MEDIUM_DROWNED_HORSE, SMALL_DROWNED_HORSE);

    public static @Nullable EntityType<? extends BhBreedHorse> forBreed(ResourceKey<BreedType> breedKey) {
        BreedType type = BhRegistries.breedTypeRegistry().get(breedKey.location());
        if (type == null) {
            return null;
        }
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(type.entityType().location());
        @SuppressWarnings("unchecked")
        EntityType<? extends BhBreedHorse> result = (EntityType<? extends BhBreedHorse>) entityType;
        return result;
    }

    public static void register() {}

    public static void registerAttributes() {
        registerBreed(ICELANDIC_HORSE, IcelandicHorse.createAttributes());
        registerBreed(FRIESIAN_HORSE, FriesianHorse.createAttributes());
        registerBreed(HAFLINGER_HORSE, HaflingerHorse.createAttributes());
        registerBreed(GIGANTEUS_HORSE, GiganteusHorse.createAttributes());
        registerBreed(PRZEWALSKI_HORSE, PrzewalskiHorse.createAttributes());
        registerBreed(TARPAN_HORSE, TarpanHorse.createAttributes());
        registerBreed(PERCHERON_HORSE, PercheronHorse.createAttributes());
        registerBreed(SHIRE_HORSE, ShireHorse.createAttributes());
        registerBreed(BELGIAN_HORSE, BelgianHorse.createAttributes());
        registerBreed(CLYDESDALE_HORSE, ClydesdaleHorse.createAttributes());
        registerBreed(APPALOOSA_HORSE, AppaloosaHorse.createAttributes());
        registerBreed(THOROUGHBRED_HORSE, ThoroughbredHorse.createAttributes());
        registerBreed(AMERICAN_PAINT_HORSE, AmericanPaintHorse.createAttributes());
        registerBreed(ANDALUSIAN_HORSE, AndalusianHorse.createAttributes());
        registerBreed(MUSTANG_HORSE, MustangHorse.createAttributes());
        registerBreed(QUARTER_HORSE, QuarterHorse.createAttributes());
        registerBreed(ARABIAN_HORSE, ArabianHorse.createAttributes());
        registerBreed(MORGAN_HORSE, MorganHorse.createAttributes());
        DONKEYS.forEach(type -> registerBreed(type, BhBreedDonkey.createAttributes()));
        MULES.forEach(type -> registerBreed(type, BhBreedMule.createAttributes()));
        registerBreed(BANDIT, Bandit.createAttributes());
        for (var group : List.of(SKELETONS, STRAYS, SCULKS)) {
            group.forEach(type -> registerBreed(type, BhUndeadHorse.createAttributes(true)));
        }
        for (var group : List.of(ZOMBIES, HUSKS, DROWNEDS)) {
            group.forEach(type -> registerBreed(type, BhUndeadHorse.createAttributes(false)));
        }
    }

    private static EntityType<BhBreedDonkey> registerDonkey(
            String path, Holder.Reference<BreedType> breed, float width, float height) {
        return register(path, EntityType.Builder.<BhBreedDonkey>of(
                        (type, level) -> new BhBreedDonkey(type, level, breed.key()), MobCategory.CREATURE)
                .sized(width, height).clientTrackingRange(10));
    }

    private static EntityType<BhBreedMule> registerMule(
            String path, Holder.Reference<BreedType> breed, float width, float height) {
        return register(path, EntityType.Builder.<BhBreedMule>of(
                        (type, level) -> new BhBreedMule(type, level, breed.key()), MobCategory.CREATURE)
                .sized(width, height).clientTrackingRange(10));
    }

    private static EntityType<BhUndeadHorse> registerUndead(
            String path, Holder.Reference<BreedType> breed, boolean skeleton, float width, float height) {
        return register(path, EntityType.Builder.<BhUndeadHorse>of(
                        (type, level) -> new BhUndeadHorse(type, level, breed.key(), skeleton), MobCategory.CREATURE)
                .sized(width, height).clientTrackingRange(10));
    }

    private static void registerBreed(
            EntityType<? extends LivingEntity> type, AttributeSupplier.Builder builder) {
        FabricDefaultAttributeRegistry.register(type, builder);
    }

    private static <T extends Entity> EntityType<T> register(
            String path, EntityType.Builder<T> builder) {
        ResourceLocation id = new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, path);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(id.toString()));
    }

    private ModEntities() {}
}
