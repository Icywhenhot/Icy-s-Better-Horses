package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.Wrangler;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class WranglerRenderer extends MobRenderer<Villager, WranglerModel> {

    private static final ResourceLocation PLAINS = tex("plains");
    private static final Map<VillagerType, ResourceLocation> BIOMES = Map.of(
            VillagerType.DESERT, tex("desert"),
            VillagerType.JUNGLE, tex("jungle"),
            VillagerType.SAVANNA, tex("savanna"),
            VillagerType.SNOW, tex("snow"),
            VillagerType.SWAMP, tex("swamp"),
            VillagerType.TAIGA, tex("taiga"));
    private static final ResourceLocation BOOTS = tex("wrangler_boots");
    private static final int BROWN_BOOTS = 0x673E28;
    private static final int BLACK_BOOTS = 0x403731;

    private static @Nullable WranglerRenderer instance;

    public static void create(EntityRendererProvider.Context context) {
        instance = new WranglerRenderer(context);
    }

    public static @Nullable WranglerRenderer get() {
        return instance;
    }

    public static boolean shows(Entity entity) {
        return instance != null && entity instanceof Villager villager && !villager.isBaby() && Wrangler.isWrangler(villager);
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/wrangler/" + name + ".png");
    }

    private WranglerRenderer(EntityRendererProvider.Context context) {
        super(context, new WranglerModel(context.bakeLayer(BhModelLayers.WRANGLER)), 0.5F);
        this.addLayer(new Boots(this));
        this.addLayer(new HeldItem(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(Villager villager) {
        return BIOMES.getOrDefault(villager.getVillagerData().getType(), PLAINS);
    }

    private static final class Boots extends RenderLayer<Villager, WranglerModel> {

        Boots(RenderLayerParent<Villager, WranglerModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int light, Villager villager, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (villager.isInvisible()) {
                return;
            }
            VillagerType type = villager.getVillagerData().getType();
            int color = type == VillagerType.SNOW || type == VillagerType.TAIGA || type == VillagerType.SWAMP ? BLACK_BOOTS : BROWN_BOOTS;
            renderColoredCutoutModel(getParentModel(), BOOTS, poseStack, buffer, light, villager,
                    (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
        }
    }

    private static final class HeldItem extends RenderLayer<Villager, WranglerModel> {

        private final ItemInHandRenderer items;

        HeldItem(RenderLayerParent<Villager, WranglerModel> parent, ItemInHandRenderer items) {
            super(parent);
            this.items = items;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int light, Villager villager, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack held = villager.getMainHandItem();
            if (held.isEmpty()) {
                return;
            }
            poseStack.pushPose();
            getParentModel().translateToHand(poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(0.0F, 2.0F / 16.0F, -7.0F / 16.0F);
            items.renderItem(villager, held, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, poseStack, buffer, light);
            poseStack.popPose();
        }
    }
}
