package icy.betterhorses.net.client.render;

import icy.betterhorses.net.IcysBetterHorses;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public final class PrzewalskiStabilizerGeoModel extends GeoModel<HorseStabilizerAnimatable> {

    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "st_przewalski");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/horse/przewalski/stabilizer.png");
    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "st");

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
