package icy.betterhorses.net.client.render;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.inventory.GearSlot;
import icy.betterhorses.net.registry.BhContent;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.function.Function;

public class BhHorseRenderer<T extends BhBreedHorse> extends AbstractHorseRenderer<T, BhHorseRenderState, BhHorseModel> {

    private final Function<ModelLayerLocation, BhHorseModel> tackModels;

    protected BhHorseRenderer(EntityRendererProvider.Context context,
                              BhHorseModel adultModel,
                              BhHorseModel babyModel,
                              Function<ModelLayerLocation, BhHorseModel> models,
                              ModelLayerLocation saddle,
                              ModelLayerLocation saddleBaby,
                              ModelLayerLocation carpet,
                              ModelLayerLocation carpetBaby,
                              ModelLayerLocation armor,
                              ModelLayerLocation armorBaby,
                              ModelLayerLocation chest,
                              ModelLayerLocation chestBaby,
                              BhTackTextures textures) {
        super(context, adultModel, babyModel);
        this.tackModels = models;

        this.addLayer(new HoofDustLayer<>(this));

        this.addLayer(BhTackLayer.<BhHorseRenderState, BhHorseModel>forItem(this,
                models.apply(saddle), models.apply(saddleBaby),
                state -> state.carpet == null ? state.saddle : null,
                textures::saddle));

        this.addLayer(new BhTackLayer<>(this, models.apply(carpet), models.apply(carpetBaby),
                state -> state.carpet == null ? null
                        : state.carpetTexture != null ? state.carpetTexture : textures.carpet(state.carpet)));

        this.addLayer(BhTackLayer.<BhHorseRenderState, BhHorseModel>forArmor(this,
                models.apply(armor), models.apply(armorBaby), textures, null));
        for (BhNeckPlates plates : BhNeckPlates.values()) {
            BhHorseModel plated = models.apply(plates.layer(armor));
            this.addLayer(BhTackLayer.<BhHorseRenderState, BhHorseModel>forArmor(this,
                    plated, plated, textures, plates));
        }

        this.addLayer(new BhTackLayer<>(this, models.apply(chest), models.apply(chestBaby),
                state -> {
                    IBhEquineStabilizerState bhState = (IBhEquineStabilizerState) (Object) state;
                    return bhState.bh_hasChestGear() ? textures.chest(bhState.bh_hasEnderChestGear()) : null;
                }));
    }

    protected void addHorseshoes(ModelLayerLocation body) {
        BhHorseshoes shoes = BhHorseshoes.of(body);
        BhHorseModel model = tackModels.apply(shoes.layer());
        this.addLayer(new BhTackLayer<>(this, model, model, state -> state.horseshoes ? shoes.texture() : null));
    }

    @Override
    public BhHorseRenderState createRenderState() {
        return new BhHorseRenderState();
    }

    @Override
    public void extractRenderState(T entity, BhHorseRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);

        state.onGround = entity.onGround();
        state.horseshoes = !entity.isBaby() && BhConfig.hoovesEnabled()
                && IHorseData.of(entity).bh_hasGear(GearSlot.HOOVES);
        state.isPassenger = entity.isPassenger();
        state.coatTexture = BhNamedCoats.coat(entity);
        state.hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;

        state.bodyYaw = entity.getYRot();
        state.healthFraction = entity.getMaxHealth() > 0.0F
                ? Mth.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0F, 1.0F)
                : 1.0F;

        state.phaseOffset = (entity.getId() * 0.6180339887F % 1.0F) * Mth.TWO_PI;

        state.commandedToStay =
                IHorseData.of(entity).bh_getCommand().equals(BhContent.COMMAND_STAY.key());

        state.entityId = BhEquineGait.renderId(entity.getId());

        gaitPose(entity, state);
        BhEquineGait.advanceFor(entity, state);
    }

    protected void gaitPose(T entity, BhHorseRenderState state) {
    }

    @Override
    public Identifier getTextureLocation(BhHorseRenderState state) {
        return state.coatTexture;
    }
}
