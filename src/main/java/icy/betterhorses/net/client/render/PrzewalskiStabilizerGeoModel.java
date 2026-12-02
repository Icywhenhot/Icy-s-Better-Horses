package icy.betterhorses.net.client.render;

import icy.betterhorses.net.IcysBetterHorses;
import net.minecraft.resources.Identifier;
import icy.lib.gecko.model.GeoModel;
import icy.lib.gecko.renderer.base.GeoRenderState;

public final class PrzewalskiStabilizerGeoModel extends GeoModel<HorseStabilizerAnimatable> {

    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "st_przewalski");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            IcysBetterHorses.MOD_ID, "textures/entity/horse/przewalski/stabilizer.png");
    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "st");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(HorseStabilizerAnimatable animatable) {
        return ANIMATION;
    }
}
