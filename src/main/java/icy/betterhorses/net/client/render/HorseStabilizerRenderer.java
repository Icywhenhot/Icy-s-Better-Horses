package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.anim.BonePose;
import icy.betterhorses.net.client.render.rig.RigAssets;
import icy.betterhorses.net.client.render.rig.RigModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public final class HorseStabilizerRenderer {

    private static final Identifier ANIMATION = id("st");

    private final Identifier model;
    private final Identifier texture;

    private HorseStabilizerRenderer(Identifier model, Identifier texture) {
        this.model = model;
        this.texture = texture;
    }

    public static HorseStabilizerRenderer generic() {
        return new HorseStabilizerRenderer(id("st"), id("textures/entity/horse_stabilizer.png"));
    }

    public static HorseStabilizerRenderer breed(String breed) {
        return new HorseStabilizerRenderer(id("st_" + breed), id("textures/entity/horse/" + breed + "/stabilizer.png"));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path);
    }

    public void submit(HorseStabilizerAnimatable animatable, PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        RigModel rig = RigAssets.model(this.model);
        if (rig == null) {
            return;
        }
        float opacity = BhRenderContext.currentOpacity();
        int color = BhMountedHorseVisibility.applyOpacity(0xFFFFFFFF, opacity);

        BonePose pose = rig.newPose();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null) {
            float partial = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            animatable.animate(minecraft.level.getGameTime() + partial, 0.0F, partial == 1,
                    RigAssets.clips(ANIMATION)::get, pose);
        }
        if (!animatable.isActive()) {
            pose.hide("wingsL");
            pose.hide("wingsL2");
        }

        RenderType renderType = opacity < 1.0F
                ? RenderTypes.entityTranslucent(this.texture)
                : RenderTypes.entityCutout(this.texture);
        collector.submitCustomGeometry(poseStack, renderType, (matrices, consumer) -> {
            PoseStack local = new PoseStack();
            local.last().pose().set(matrices.pose());
            local.last().normal().set(matrices.normal());
            rig.render(local, consumer, pose, packedLight, OverlayTexture.NO_OVERLAY, color);
        });
    }
}
