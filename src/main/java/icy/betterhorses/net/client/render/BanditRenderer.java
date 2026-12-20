package icy.betterhorses.net.client.render;

import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.entity.Bandit;
import icy.betterhorses.net.entity.BanditLook;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;

public class BanditRenderer extends IllagerRenderer<Bandit, BanditRenderer.State> {

    private static final Identifier[] LOOKS = new Identifier[BanditLook.values().length];

    static {
        for (BanditLook look : BanditLook.values()) {
            LOOKS[look.ordinal()] = tex(look.texture);
        }
    }

    public BanditRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerModel<>(context.bakeLayer(BhModelLayers.BANDIT)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/bandit/" + name + ".png");
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Bandit bandit, State state, float partialTicks) {
        super.extractRenderState(bandit, state, partialTicks);
        state.look = bandit.look().ordinal();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return LOOKS[Math.clamp(state.look, 0, LOOKS.length - 1)];
    }

    public static class State extends IllagerRenderState {
        public int look;
    }
}
