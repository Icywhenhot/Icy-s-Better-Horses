package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.registry.BreedType;
import icy.betterhorses.net.registry.StabilizerBody;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import java.util.EnumMap;
import java.util.Map;

public final class HorseStabilizerLayer<T extends AbstractHorse, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private record Variant(HorseStabilizerRenderer renderer, double feetY, double zOffset) {}

    private static final Variant GENERIC = new Variant(
            HorseStabilizerRenderer.generic(), 1.35D, -1.0D / 16.0D);

    private static final Variant ICELANDIC = new Variant(
            HorseStabilizerRenderer.breed("icelandic"), 24.0D / 16.0D, 0.0D);

    private static final Variant FRIESIAN = new Variant(
            HorseStabilizerRenderer.breed("friesian"), 24.0D / 16.0D, 0.0D);

    private static final Variant MEDIUM = new Variant(
            HorseStabilizerRenderer.breed("medium"), 24.0D / 16.0D, 0.0D);

    private static final Variant SMALL = new Variant(
            HorseStabilizerRenderer.breed("small"), 24.0D / 16.0D, 0.0D);

    private static final Variant HAFLINGER = new Variant(
            HorseStabilizerRenderer.breed("haflinger"), 24.0D / 16.0D, 0.0D);

    private static final Variant PERCHERON = new Variant(
            HorseStabilizerRenderer.breed("percheron"), 24.0D / 16.0D, 0.0D);

    private static final Variant SHIRE = new Variant(
            HorseStabilizerRenderer.breed("shire"), 24.0D / 16.0D, 0.0D);

    private static final Variant BELGIAN = new Variant(
            HorseStabilizerRenderer.breed("belgian"), 24.0D / 16.0D, 0.0D);

    private static final Map<StabilizerBody, Variant> BY_BODY = new EnumMap<>(Map.of(
            StabilizerBody.ICELANDIC, ICELANDIC,
            StabilizerBody.FRIESIAN, FRIESIAN,
            StabilizerBody.MEDIUM, MEDIUM,
            StabilizerBody.SMALL, SMALL,
            StabilizerBody.HAFLINGER, HAFLINGER,
            StabilizerBody.PERCHERON, PERCHERON,
            StabilizerBody.SHIRE, SHIRE,
            StabilizerBody.BELGIAN, BELGIAN));

    static {
        BY_BODY.put(StabilizerBody.GIGANTEUS, new Variant(
                HorseStabilizerRenderer.breed("giganteus"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.PRZEWALSKI, new Variant(
                HorseStabilizerRenderer.breed("przewalski"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.TARPAN, new Variant(
                HorseStabilizerRenderer.breed("tarpan"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.ANDALUSIAN_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("andalusian_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.ASINARA_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("asinara_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.MAMMOTH_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("mammoth_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.MINIATURE_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("miniature_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.PEGA_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("pega_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.POITOU_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("poitou_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.ZAMORANO_DONKEY, new Variant(
                HorseStabilizerRenderer.breed("zamorano_donkey"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.MULE, new Variant(
                HorseStabilizerRenderer.breed("mule"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.SMALL_MULE, new Variant(
                HorseStabilizerRenderer.breed("small_mule"), 24.0D / 16.0D, 0.0D));
        BY_BODY.put(StabilizerBody.LARGE_MULE, new Variant(
                HorseStabilizerRenderer.breed("large_mule"), 24.0D / 16.0D, 0.0D));
    }

    private static Variant variantFor(IHorseData data) {
        ResourceKey<BreedType> breedKey = data.bh_getBreedKey();
        if (breedKey == null) {
            return GENERIC;
        }
        BreedType breed = BhRegistries.breedTypeRegistry().getValue(breedKey.location());
        return breed != null ? BY_BODY.getOrDefault(breed.stabilizerBody(), GENERIC) : GENERIC;
    }

    private static final float MODEL_ROLL_DEGREES = 180.0F;

    public HorseStabilizerLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !(entity instanceof IHorseData data) || !data.bh_hasStabilizerItem()) {
            return;
        }

        if (BhMountedHorseVisibility.currentOpacity() <= 0.01F) {
            return;
        }

        M model = this.getParentModel();
        if (!(model instanceof BhHorseModelAccess access)) {
            return;
        }
        ModelPart body = access.bh_getBody();

        HorseStabilizerAnimatable animatable = HorseStabilizerAnimatable.get(entity);
        animatable.syncFromHorse(entity, data.bh_getStabilizerState());

        Variant variant = variantFor(data);

        float restX = body.x;
        float restY = body.y;
        float restZ = body.z;
        if (model instanceof BhHorseModel<?> breed) {
            BhHorseModel.Rest rest = breed.bhBodyRest();
            restX = rest.x();
            restY = rest.y();
            restZ = rest.z();
        }

        poseStack.pushPose();
        if (model instanceof BhHorseModel<?> breed) {
            breed.root().translateAndRotate(poseStack);
        }
        body.translateAndRotate(poseStack);
        poseStack.translate(
                -restX / 16.0F,
                variant.feetY() - restY / 16.0D,
                -restZ / 16.0F + variant.zOffset());
        poseStack.mulPose(Axis.ZP.rotationDegrees(MODEL_ROLL_DEGREES));

        variant.renderer().render(animatable, poseStack, bufferSource, packedLight);

        poseStack.popPose();
    }
}
