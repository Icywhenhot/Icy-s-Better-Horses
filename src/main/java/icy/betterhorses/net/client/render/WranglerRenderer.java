package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.Wrangler;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class WranglerRenderer extends MobRenderer<Villager, WranglerRenderState, WranglerModel> {

    private static final Identifier PLAINS = tex("plains");
    private static final Map<ResourceKey<VillagerType>, Identifier> BIOMES = Map.of(
            VillagerType.DESERT, tex("desert"),
            VillagerType.JUNGLE, tex("jungle"),
            VillagerType.SAVANNA, tex("savanna"),
            VillagerType.SNOW, tex("snow"),
            VillagerType.SWAMP, tex("swamp"),
            VillagerType.TAIGA, tex("taiga"));
    private static final Identifier BOOTS = tex("wrangler_boots");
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

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/wrangler/" + name + ".png");
    }

    private WranglerRenderer(EntityRendererProvider.Context context) {
        super(context, new WranglerModel(context.bakeLayer(BhModelLayers.WRANGLER)), 0.5F);
        this.addLayer(new Boots(this));
        this.addLayer(new HeldItem(this));
    }

    @Override
    public Identifier getTextureLocation(WranglerRenderState state) {
        return state.texture != null ? state.texture : PLAINS;
    }

    @Override
    public WranglerRenderState createRenderState() {
        return new WranglerRenderState();
    }

    @Override
    public void extractRenderState(Villager villager, WranglerRenderState state, float partialTicks) {
        super.extractRenderState(villager, state, partialTicks);
        this.itemModelResolver.updateForLiving(state.heldItem, villager.getMainHandItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, villager);
        state.isUnhappy = villager.getUnhappyCounter() > 0;
        state.aiming = villager.getMainHandItem().is(Items.CROSSBOW);
        state.riding = villager.isPassenger();
        state.villagerData = villager.getVillagerData();
        Holder<VillagerType> type = state.villagerData.type();
        state.boots = type.is(VillagerType.SNOW) || type.is(VillagerType.TAIGA) || type.is(VillagerType.SWAMP) ? BLACK_BOOTS : BROWN_BOOTS;
        state.texture = type.unwrapKey().map(BIOMES::get).orElse(PLAINS);
    }

    private static final class Boots extends RenderLayer<WranglerRenderState, WranglerModel> {

        Boots(RenderLayerParent<WranglerRenderState, WranglerModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, WranglerRenderState state, float yRot, float xRot) {
            if (state.isInvisible) {
                return;
            }
            renderColoredCutoutModel(getParentModel(), BOOTS, poseStack, collector, light, state, 0xFF000000 | state.boots, 1);
        }
    }

    private static final class HeldItem extends RenderLayer<WranglerRenderState, WranglerModel> {

        HeldItem(RenderLayerParent<WranglerRenderState, WranglerModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, WranglerRenderState state, float yRot, float xRot) {
            if (state.heldItem.isEmpty()) {
                return;
            }
            poseStack.pushPose();
            getParentModel().translateToHand(poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(0.0F, 2.0F / 16.0F, -7.0F / 16.0F);
            state.heldItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
    }
}
