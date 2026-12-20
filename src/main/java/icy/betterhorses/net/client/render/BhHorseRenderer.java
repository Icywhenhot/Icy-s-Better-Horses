package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.api.HoofStepEvent;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeableLeatherItem;

import java.util.function.Function;

public class BhHorseRenderer<T extends BhBreedHorse> extends MobRenderer<T, BhHorseModel<T>> {

    private final BhHorseModel<T> adultModel;
    private final BhHorseModel<T> babyModel;
    private Function<ModelLayerLocation, BhHorseModel<T>> tackModels;
    private final Matrix4f originInverse = new Matrix4f();
    private final Vector3f[] hooves = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};

    public BhHorseRenderer(EntityRendererProvider.Context context,
                           BhHorseModel<T> adultModel,
                           BhHorseModel<T> babyModel) {
        super(context, adultModel, 0.75F);
        this.adultModel = adultModel;
        this.babyModel = babyModel;
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                               float limbSwing, float limbSwingAmount, float partialTick,
                               float ageInTicks, float netHeadYaw, float headPitch) {
                kickHoofDust(entity, poseStack, partialTick);
            }
        });
    }

    protected BhHorseRenderer(EntityRendererProvider.Context context,
                              BhHorseModel<T> adultModel,
                              BhHorseModel<T> babyModel,
                              Function<ModelLayerLocation, BhHorseModel<T>> models,
                              ModelLayerLocation saddle,
                              ModelLayerLocation saddleBaby,
                              ModelLayerLocation carpet,
                              ModelLayerLocation carpetBaby,
                              ModelLayerLocation armor,
                              ModelLayerLocation armorBaby,
                              ModelLayerLocation chest,
                              ModelLayerLocation chestBaby,
                              BhTackTextures textures) {
        this(context, adultModel, babyModel);
        this.tackModels = models;
        addLayer(new BhTackLayer<>(this, models.apply(saddle), models.apply(saddleBaby), entity ->
                entity.isSaddled() && carpetOf(entity) == null && !harnessed(entity)
                        ? textures.saddle(IHorseData.of(entity).bh_hasUpgradedSaddle())
                        : null));
        addLayer(new BhTackLayer<>(this, models.apply(carpet), models.apply(carpetBaby), entity -> {
            DyeColor color = carpetOf(entity);
            if (color == null) {
                return null;
            }
            ResourceLocation breedCarpet = BhBreedCarpets.carpet(entity, color);
            return breedCarpet != null ? breedCarpet : textures.carpet(color);
        }));
        addLayer(new BhTackLayer<>(this, models.apply(armor), models.apply(armorBaby), entity -> {
            ItemStack stack = barding(entity);
            return stack.isEmpty() || BhNeckPlates.of(stack) != null ? null : textures.armor(stack);
        }, BhHorseRenderer::armorTint));
        for (BhNeckPlates plates : BhNeckPlates.values()) {
            BhHorseModel<T> plated = models.apply(plates.layer(armor));
            addLayer(new BhTackLayer<>(this, plated, plated, entity -> {
                ItemStack stack = barding(entity);
                return BhNeckPlates.of(stack) == plates ? textures.armor(stack) : null;
            }, BhHorseRenderer::armorTint));
        }
        addLayer(new BhTackLayer<>(this, models.apply(chest), models.apply(chestBaby), entity -> {
            IHorseData data = IHorseData.of(entity);
            return data.bh_hasGear(GearSlot.CHEST) ? textures.chest(data.bh_hasEnderChestGear()) : null;
        }));
        addLayer(new HorseStabilizerLayer<>(this));
        addLayer(hasSterling() ? new BhSterlingBannerLayer<>(this) : new BhBannerLayer<>(this));
        if (ModList.get().isLoaded("caverns_and_chasms")) {
            addLayer(new BhUnicornHornLayer<>(this));
        }
    }

    protected void addHorseshoes(ModelLayerLocation body) {
        BhHorseshoes shoes = BhHorseshoes.of(body);
        BhHorseModel<T> model = tackModels.apply(shoes.layer());
        addLayer(new BhTackLayer<>(this, model, model, entity ->
                !entity.isBaby() && BhConfig.hoovesEnabled() && IHorseData.of(entity).bh_hasGear(GearSlot.HOOVES)
                        ? shoes.texture()
                        : null));
        BhHarness harness = BhHarness.of(body);
        if (harness == null) {
            return;
        }
        BhHorseModel<T> harnessModel = tackModels.apply(harness.layer());
        addLayer(new BhTackLayer<>(this, harnessModel, harnessModel, entity -> harnessed(entity) ? harness.texture() : null));
    }

    private static int armorTint(BhBreedHorse entity) {
        ItemStack stack = barding(entity);
        if (!(stack.getItem() instanceof DyeableLeatherItem dyed)) {
            return -1;
        }
        if (dyed.hasCustomColor(stack)) {
            return 0xFF000000 | dyed.getColor(stack);
        }
        return stack.is(Items.LEATHER_HORSE_ARMOR) ? 0xFF000000 | UNDYED_BARDING : -1;
    }

    private static boolean harnessed(BhBreedHorse entity) {
        return !entity.isBaby() && (IHorseData.of(entity).bh_hasCartGear() || HorseCartEntity.isPartner(entity));
    }

    private static boolean hasSterling() {
        if (!ModList.get().isLoaded("galosphere")) return false;
        try {
            Class.forName("net.orcinus.galosphere.api.SterlingAttachable", false, BhHorseRenderer.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static int armorTint(AbstractHorse horse) {
        ItemStack stack = barding(horse);
        if (!(stack.getItem() instanceof DyeableLeatherItem dyed)) {
            return -1;
        }
        if (dyed.hasCustomColor(stack)) {
            return 0xFF000000 | dyed.getColor(stack);
        }
        return stack.is(Items.LEATHER_HORSE_ARMOR) ? 0xFF000000 | UNDYED_BARDING : -1;
    }

    private static @Nullable DyeColor carpetOf(BhBreedHorse entity) {
        IHorseData data = IHorseData.of(entity);
        return entity.isSaddled() && data.bh_hasUpgradedSaddle() ? data.bh_getCarpet() : null;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        model = entity.isBaby() ? babyModel : adultModel;
        originInverse.set(poseStack.last().pose()).invert();
        HorseCartEntity cart = HorseCartEntity.clientCoachOfPartner(entity);
        AbstractHorse lead = cart == null ? null : cart.boundHorse();
        if (lead != null) {
            renderBeside(lead, entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        } else {
            super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        }
        BhCartReins.render(entity, partialTick, poseStack, buffer);
    }

    private void renderBeside(AbstractHorse lead, T partner, float entityYaw, float partialTick,
                              PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float body = partner.yBodyRot;
        float bodyOld = partner.yBodyRotO;
        float head = partner.yHeadRot;
        float headOld = partner.yHeadRotO;
        partner.yBodyRot = lead.yBodyRot;
        partner.yBodyRotO = lead.yBodyRotO;
        partner.yHeadRot = lead.yBodyRot + head - body;
        partner.yHeadRotO = lead.yBodyRotO + headOld - bodyOld;
        try {
            super.render(partner, entityYaw, partialTick, poseStack, buffer, packedLight);
        } finally {
            partner.yBodyRot = body;
            partner.yBodyRotO = bodyOld;
            partner.yHeadRot = head;
            partner.yHeadRotO = headOld;
        }
    }

    private void kickHoofDust(T entity, PoseStack poseStack, float partialTick) {
        Level level = entity.level();
        int id = BhHorseRenderState.renderId(entity.getId());
        if (id != entity.getId() || level.getEntity(id) != entity || entity.isInWater()) return;
        PoseStack local = new PoseStack();
        local.last().pose().set(originInverse).mul(poseStack.last().pose());
        getModel().bhHoofBottoms(local, hooves);
        boolean[] lifted = BhHorseRenderState.forEntity(id).hoofLifted;
        double x = Mth.lerp(partialTick, entity.xo, entity.getX());
        double y = Mth.lerp(partialTick, entity.yo, entity.getY());
        double z = Mth.lerp(partialTick, entity.zo, entity.getZ());
        RandomSource random = level.getRandom();
        for (int i = 0; i < hooves.length; i++) {
            Vector3f hoof = hooves[i];
            if (hoof.y > HOOF_LIFT) {
                lifted[i] = true;
                continue;
            }
            if (!lifted[i] || hoof.y > HOOF_CONTACT) continue;
            lifted[i] = false;
            double hx = x + hoof.x;
            double hz = z + hoof.z;
            BlockPos pos = BlockPos.containing(hx, y - 0.2, hz);
            BlockState ground = level.getBlockState(pos);
            if (ground.getRenderShape() == RenderShape.INVISIBLE) continue;
            HoofStepEvent step = new HoofStepEvent(entity, i, new Vec3(hx, y, hz), ground, ParticleTypes.POOF);
            if (MinecraftForge.EVENT_BUS.post(step) || !BhConfig.ownFeature(BhFeature.HOOF_DUST)) continue;
            for (int n = 0; n < HOOF_DUST; n++) {
                level.addParticle(step.particle(), hx, y + 0.05, hz,
                        random.nextGaussian() * HOOF_DUST_SPREAD, HOOF_DUST_SPREAD,
                        random.nextGaussian() * HOOF_DUST_SPREAD);
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return BhNamedCoats.coat(entity);
    }

    private static final float HOOF_LIFT = 0.08F;
    private static final float HOOF_CONTACT = 0.03F;
    private static final int HOOF_DUST = 3;
    private static final double HOOF_DUST_SPREAD = 0.02;

    private static final int UNDYED_BARDING = 0xBB744F;

    private static ItemStack barding(AbstractHorse horse) {
        return IHorseData.of(horse).bh_getBarding();
    }
}
