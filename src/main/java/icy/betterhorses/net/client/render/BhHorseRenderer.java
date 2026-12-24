package icy.betterhorses.net.client.render;

import icy.betterhorses.net.BhConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.function.Function;

public class BhHorseRenderer<T extends BhBreedHorse> extends MobRenderer<T, BhHorseModel<T>> {

    private final BhHorseModel<T> adultModel;
    private final BhHorseModel<T> babyModel;
    private Function<ModelLayerLocation, BhHorseModel<T>> tackModels;

    public BhHorseRenderer(EntityRendererProvider.Context context,
                           BhHorseModel<T> adultModel,
                           BhHorseModel<T> babyModel) {
        super(context, adultModel, 0.75F);
        this.adultModel = adultModel;
        this.babyModel = babyModel;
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
            ItemStack stack = entity.getBodyArmorItem();
            return stack.isEmpty() || BhNeckPlates.of(stack) != null ? null : textures.armor(stack);
        }, BhHorseRenderer::armorTint));
        for (BhNeckPlates plates : BhNeckPlates.values()) {
            BhHorseModel<T> plated = models.apply(plates.layer(armor));
            addLayer(new BhTackLayer<>(this, plated, plated, entity -> {
                ItemStack stack = entity.getBodyArmorItem();
                return BhNeckPlates.of(stack) == plates ? textures.armor(stack) : null;
            }, BhHorseRenderer::armorTint));
        }
        addLayer(new BhTackLayer<>(this, models.apply(chest), models.apply(chestBaby), entity -> {
            IHorseData data = IHorseData.of(entity);
            return data.bh_hasGear(GearSlot.CHEST) ? textures.chest(data.bh_hasEnderChestGear()) : null;
        }));
        addLayer(new HorseStabilizerLayer<>(this));
        addLayer(ModList.get().isLoaded("galosphere") ? new BhSterlingBannerLayer<>(this) : new BhBannerLayer<>(this));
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

    private static boolean harnessed(BhBreedHorse entity) {
        return !entity.isBaby() && (IHorseData.of(entity).bh_hasCartGear() || HorseCartEntity.isPartner(entity));
    }

    private static int armorTint(BhBreedHorse entity) {
        ItemStack stack = entity.getBodyArmorItem();
        if (stack.is(Items.LEATHER_HORSE_ARMOR)) {
            return 0xFF000000 | DyedItemColor.getOrDefault(stack, 0xBB744F);
        }
        DyedItemColor dye = stack.get(DataComponents.DYED_COLOR);
        return dye == null ? -1 : 0xFF000000 | dye.rgb();
    }

    private static @Nullable DyeColor carpetOf(BhBreedHorse entity) {
        IHorseData data = IHorseData.of(entity);
        return entity.isSaddled() && data.bh_hasUpgradedSaddle() ? data.bh_getCarpet() : null;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        model = entity.isBaby() ? babyModel : adultModel;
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

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return BhNamedCoats.coat(entity);
    }
}
