package icy.betterhorses.net.client.render;

import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.entity.Bandit;
import icy.betterhorses.net.entity.BanditLook;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class BanditRenderer extends IllagerRenderer<Bandit> {

    private static final ResourceLocation[] LOOKS = new ResourceLocation[BanditLook.values().length];

    static {
        for (BanditLook look : BanditLook.values()) {
            LOOKS[look.ordinal()] = tex(look.texture);
        }
    }

    public BanditRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerModel<>(context.bakeLayer(BhModelLayers.BANDIT)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/bandit/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(Bandit bandit) {
        return LOOKS[bandit.look().ordinal()];
    }
}
