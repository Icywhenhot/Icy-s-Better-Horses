package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.anim.BonePose;
import icy.betterhorses.net.client.render.rig.RigAssets;
import icy.betterhorses.net.client.render.rig.RigModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class HorseStabilizerRenderer {

    private static final ResourceLocation ANIMATION = id("st");

    private final ResourceLocation model;
    private final ResourceLocation texture;

    private HorseStabilizerRenderer(ResourceLocation model, ResourceLocation texture) {
        this.model = model;
        this.texture = texture;
    }

    public static HorseStabilizerRenderer generic() {
        return new HorseStabilizerRenderer(id("st"), id("textures/entity/horse_stabilizer.png"));
    }

    public static HorseStabilizerRenderer breed(String breed) {
        return new HorseStabilizerRenderer(id("st_" + breed), id("textures/entity/horse/" + breed + "/stabilizer.png"));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path);
    }

    public void render(HorseStabilizerAnimatable animatable, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        RigModel rig = RigAssets.model(this.model);
        if (rig == null) {
            return;
        }
        float opacity = BhMountedHorseVisibility.currentOpacity();
        int color = BhMountedHorseVisibility.applyOpacity(0xFFFFFFFF, opacity);

        BonePose pose = rig.newPose();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null) {
            float partial = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
            animatable.animate(minecraft.level.getGameTime() + partial, 0.0F, partial == 1,
                    RigAssets.clips(ANIMATION)::get, pose);
        }
        if (!animatable.isActive()) {
            pose.hide("wingsL");
            pose.hide("wingsL2");
        }

        RenderType renderType = opacity < 1.0F
                ? RenderType.entityTranslucent(this.texture)
                : RenderType.entityCutout(this.texture);
        rig.render(poseStack, buffers.getBuffer(renderType), pose, packedLight, OverlayTexture.NO_OVERLAY, color);
    }
}
