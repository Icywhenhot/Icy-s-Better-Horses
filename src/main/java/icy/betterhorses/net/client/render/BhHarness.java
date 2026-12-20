package icy.betterhorses.net.client.render;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public enum BhHarness {
    ICELANDIC("icelandic", BhModelLayers.ICELANDIC_HORSE, IcelandicHarnessGeometry::createBodyLayer),
    FRIESIAN("friesian", BhModelLayers.FRIESIAN_HORSE, FriesianHarnessGeometry::createBodyLayer),
    SMALL("small", BhModelLayers.SMALL_HORSE, SmallHarnessGeometry::createBodyLayer),
    HAFLINGER("haflinger", BhModelLayers.HAFLINGER_HORSE, HaflingerHarnessGeometry::createBodyLayer),
    MEDIUM("medium", BhModelLayers.MEDIUM_HORSE, MediumHarnessGeometry::createBodyLayer),
    PERCHERON("percheron", BhModelLayers.PERCHERON_HORSE, PercheronHarnessGeometry::createBodyLayer),
    SHIRE("shire", BhModelLayers.SHIRE_HORSE, ShireHarnessGeometry::createBodyLayer),
    BELGIAN("belgian", BhModelLayers.BELGIAN_HORSE, BelgianHarnessGeometry::createBodyLayer),
    CLYDESDALE("clydesdale", BhModelLayers.CLYDESDALE_HORSE, ClydesdaleHarnessGeometry::createBodyLayer),
    SMALL_UNDEAD("small_undead", BhModelLayers.SMALL_UNDEAD_HORSE, SmallUndeadHarnessGeometry::createBodyLayer),
    MEDIUM_UNDEAD("medium_undead", BhModelLayers.MEDIUM_UNDEAD_HORSE, MediumUndeadHarnessGeometry::createBodyLayer),
    LARGE_UNDEAD("large_undead", BhModelLayers.LARGE_UNDEAD_HORSE, LargeUndeadHarnessGeometry::createBodyLayer),
    ANDALUSIAN_DONKEY("andalusian_donkey", BhModelLayers.ANDALUSIAN_DONKEY, AndalusianDonkeyHarnessGeometry::createBodyLayer),
    ASINARA_DONKEY("asinara_donkey", BhModelLayers.ASINARA_DONKEY, AsinaraDonkeyHarnessGeometry::createBodyLayer),
    MAMMOTH_DONKEY("mammoth_donkey", BhModelLayers.MAMMOTH_DONKEY, MammothDonkeyHarnessGeometry::createBodyLayer),
    PEGA_DONKEY("pega_donkey", BhModelLayers.PEGA_DONKEY, PegaDonkeyHarnessGeometry::createBodyLayer),
    POITOU_DONKEY("poitou_donkey", BhModelLayers.POITOU_DONKEY, PoitouDonkeyHarnessGeometry::createBodyLayer),
    ZAMORANO_DONKEY("zamorano_donkey", BhModelLayers.ZAMORANO_DONKEY, ZamoranoDonkeyHarnessGeometry::createBodyLayer),
    SMALL_MULE("small_mule", BhModelLayers.SMALL_MULE, SmallMuleHarnessGeometry::createBodyLayer),
    MULE("mule", BhModelLayers.MULE, MuleHarnessGeometry::createBodyLayer),
    LARGE_MULE("large_mule", BhModelLayers.LARGE_MULE, LargeMuleHarnessGeometry::createBodyLayer),
    GIGANTEUS("giganteus", BhModelLayers.GIGANTEUS_HORSE, GiganteusHarnessGeometry::createBodyLayer),
    PRZEWALSKI("przewalski", BhModelLayers.PRZEWALSKI_HORSE, PrzewalskiHarnessGeometry::createBodyLayer),
    TARPAN("tarpan", BhModelLayers.TARPAN_HORSE, TarpanHarnessGeometry::createBodyLayer);

    private final ModelLayerLocation body;
    private final ModelLayerLocation layer;
    private final ResourceLocation texture;
    private final Supplier<LayerDefinition> geometry;

    BhHarness(String folder, ModelLayerLocation body, Supplier<LayerDefinition> geometry) {
        this.body = body;
        this.layer = new ModelLayerLocation(body.getModel(), "harness");
        this.texture = ResourceLocation.fromNamespaceAndPath("icys-better-horses", "textures/entity/horse/" + folder + "/harness.png");
        this.geometry = geometry;
    }

    public ModelLayerLocation layer() {
        return layer;
    }

    public ResourceLocation texture() {
        return texture;
    }

    public static @Nullable BhHarness of(ModelLayerLocation body) {
        for (BhHarness s : values()) {
            if (s.body.equals(body)) return s;
        }
        return null;
    }

    static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (BhHarness s : values()) {
            event.registerLayerDefinition(s.layer, s.geometry::get);
        }
    }
}
