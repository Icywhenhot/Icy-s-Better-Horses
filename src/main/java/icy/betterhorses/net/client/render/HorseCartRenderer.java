package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import icy.betterhorses.net.anim.BonePose;
import icy.betterhorses.net.anim.Clip;
import icy.betterhorses.net.client.render.rig.RigAssets;
import icy.betterhorses.net.client.render.rig.RigModel;
import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class HorseCartRenderer extends EntityRenderer<HorseCartEntity> {

    private static final String PLOW_BONE = "plow";
    private static final String PROP_BONE = "bone3";
    private static final int SPECTATOR_COLOR = (Mth.ceil(255 * 38 / 255f) << 24) | 0xFFFFFF;

    public HorseCartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(HorseCartEntity entity) {
        return entity.type().texture();
    }

    @Override
    public void render(HorseCartEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        CartType type = entity.type();

        float yaw = entity.getVisualRotationYInDegrees();
        if (entity.getVehicle() instanceof LivingEntity vehicle) {
            yaw = -Mth.rotLerp(partialTick, vehicle.yBodyRotO, vehicle.yBodyRot);
            float clamped = Mth.clamp(Mth.wrapDegrees(yaw), -85, 85);
            if (Math.abs(clamped) > 50) {
                yaw += clamped * 0.2f;
            }
        }

        poseStack.pushPose();
        Vec3 glued = entity.gluedRenderPosition(partialTick);
        if (glued != null) {
            Vec3 normal = entity.getPosition(partialTick);
            poseStack.translate(glued.x - normal.x, glued.y - normal.y, glued.z - normal.z);
            yaw = entity.gluedRenderYaw(partialTick);
        }

        RigModel model = RigAssets.model(type.model());
        if (model != null) {
            BonePose pose = model.newPose();
            if (minecraft.level != null && player != null) {
                Map<String, Clip> clips = RigAssets.clips(type.animation());
                entity.animate(minecraft.level.getGameTime() + partialTick, partialTick,
                        minecraft.getFrameTime() == 1, clips::get, pose);
            }
            if (!entity.hasChest()) {
                pose.hide(type.chestBone());
            }
            if (!entity.isPlaced()) {
                pose.hide(PROP_BONE);
            }
            if (!entity.hasPlough()) {
                pose.hide(PLOW_BONE);
            }
            if (type.isCoach()) {
                coachBones(entity, pose);
            }
            for (int i = 0; i < type.parts().size(); i++) {
                if (entity.partHidden(i)) {
                    pose.hide(type.parts().get(i).bone());
                }
            }

            boolean hiddenFromPlayer = entity.isInvisible() && (player == null || entity.isInvisibleTo(player));
            int color = entity.isInvisible() && player != null && !entity.isInvisibleTo(player)
                    ? SPECTATOR_COLOR
                    : 0xFFFFFFFF;
            RenderType renderType = renderType(entity, type, hiddenFromPlayer, minecraft);

            poseStack.pushPose();
            float spin = yaw;
            if (entity.isFullyFrozen()) {
                spin += (float) (Math.cos((entity.tickCount + partialTick) * 3.25d) * Math.PI * 0.4d);
            }
            if (entity.getPose() != Pose.SLEEPING) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180f - spin));
            }
            poseStack.mulPose(Axis.XP.rotationDegrees(entity.renderTilt(partialTick)));
            poseStack.translate(0, 0.01f, 0);
            if (renderType != null) {
                recordBed(entity, type, pose);
                model.render(poseStack, buffers.getBuffer(renderType), pose, light, OverlayTexture.NO_OVERLAY, color);
            }
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffers, light);
        poseStack.popPose();
    }

    private static int blanket(DyeColor color) {
        float[] rgb = color.getTextureDiffuseColors();
        return FastColor.ARGB32.color(255, Math.round(rgb[0] * 255.0F), Math.round(rgb[1] * 255.0F), Math.round(rgb[2] * 255.0F));
    }

    private static void coachBones(HorseCartEntity cart, BonePose pose) {
        pose.hide(cart.fitted(HorseCartEntity.FIT_BED) ? "bench_back" : "bed");
        pose.tint("bed_blanket", blanket(cart.bedColor()));
        if (!Stagecoach.frontBench(cart)) {
            pose.hide("bench_front");
        }
        if (!cart.hasChest()) {
            pose.hide("drawer_right");
            pose.hide("drawer_frame");
        } else {
            pose.hide("drawer_panel");
        }
        boolean lit = cart.fitted(HorseCartEntity.FIT_FURNACE_LIT);
        if (!cart.fitted(HorseCartEntity.FIT_LEFT_CHEST)) {
            pose.hide("chest");
        }
        if (!cart.fitted(HorseCartEntity.FIT_FURNACE) || lit) {
            pose.hide("furnace");
        }
        if (!cart.fitted(HorseCartEntity.FIT_FURNACE) || !lit) {
            pose.hide("furnace_lit");
        }
        if (!cart.fitted(HorseCartEntity.FIT_RIGHT_CHEST)) {
            pose.hide("chest_right");
        }
        if (!cart.fitted(HorseCartEntity.FIT_CRAFTING)) {
            pose.hide("crafting_table");
        }
    }

    private static @Nullable RenderType renderType(HorseCartEntity entity, CartType type, boolean hiddenFromPlayer, Minecraft minecraft) {
        if (!entity.isInvisible()) {
            return type.translucent() ? RenderType.entityTranslucent(type.texture()) : RenderType.entityCutout(type.texture());
        }
        if (!hiddenFromPlayer) {
            return RenderType.itemEntityTranslucentCull(type.texture());
        }
        return minecraft.shouldEntityAppearGlowing(entity) ? RenderType.outline(type.texture()) : null;
    }

    private static void recordBed(HorseCartEntity cart, CartType type, BonePose pose) {
        float bounce = 0.0F;
        float rock = 0.0F;
        BonePose.Bone body = pose.bone("cart");
        if (body != null) {
            bounce = body.get(Clip.POSITION, 1);
        }
        BonePose.Bone bed = pose.bone(type.bedBone());
        if (bed != null) {
            bounce += bed.get(Clip.POSITION, 1);
            rock = bed.get(Clip.ROTATION, 0);
        }
        cart.recordBed(bounce / 16.0F, (float) Math.toDegrees(rock));
    }
}
