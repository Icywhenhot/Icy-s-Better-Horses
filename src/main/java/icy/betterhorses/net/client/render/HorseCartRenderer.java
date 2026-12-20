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
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class HorseCartRenderer extends EntityRenderer<HorseCartEntity, HorseCartRenderer.CartState> {

    private static final String PLOW_BONE = "plow";
    private static final String PROP_BONE = "bone3";

    public static final class CartState extends EntityRenderState {
        CartType type = CartType.BUGGY;
        @Nullable RigModel model;
        @Nullable BonePose pose;
        @Nullable HorseCartEntity cart;
        float yaw;
        float tilt;
        boolean shaking;
        boolean sleeping;
        boolean hiddenFromPlayer;
        int color = 0xFFFFFFFF;
    }

    public HorseCartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public CartState createRenderState() {
        return new CartState();
    }

    @Override
    public void extractRenderState(HorseCartEntity entity, CartState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        CartType type = entity.type();

        state.type = type;
        state.cart = entity;
        state.shaking = entity.isFullyFrozen();
        state.sleeping = entity.getPose() == Pose.SLEEPING;
        state.hiddenFromPlayer = entity.isInvisible() && (player == null || entity.isInvisibleTo(player));
        state.color = entity.isInvisible() && player != null && !entity.isInvisibleTo(player)
                ? ARGB.color(Mth.ceil(ARGB.alpha(0xFFFFFFFF) * 38 / 255f), 0xFFFFFFFF)
                : 0xFFFFFFFF;

        float yaw = entity.getVisualRotationYInDegrees();
        if (entity.getVehicle() instanceof LivingEntity vehicle) {
            yaw = -Mth.rotLerp(partialTick, vehicle.yBodyRotO, vehicle.yBodyRot);
            float clamped = Math.clamp(Mth.wrapDegrees(yaw), -85, 85);
            if (Math.abs(clamped) > 50) {
                yaw += clamped * 0.2f;
            }
        }
        state.yaw = yaw;

        RigModel model = RigAssets.model(type.model());
        state.model = model;
        state.pose = null;
        if (model != null) {
            BonePose pose = model.newPose();
            if (minecraft.level != null && player != null) {
                Map<String, Clip> clips = RigAssets.clips(type.animation());
                entity.animate(minecraft.level.getGameTime() + partialTick, partialTick,
                        minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false) == 1, clips::get, pose);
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
            state.pose = pose;
        }

        state.tilt = entity.renderTilt(partialTick);

        Vec3 glued = entity.gluedRenderPosition(partialTick);
        if (glued != null) {
            state.x = glued.x;
            state.y = glued.y;
            state.z = glued.z;
            state.yaw = entity.gluedRenderYaw(partialTick);
        }
    }

    @Override
    public void submit(CartState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        RigModel model = state.model;
        BonePose pose = state.pose;
        RenderType renderType = renderType(state);
        if (model != null && pose != null) {
            poseStack.pushPose();
            float yaw = state.yaw;
            if (state.shaking) {
                yaw += (float) (Math.cos(state.ageInTicks * 3.25d) * Math.PI * 0.4d);
            }
            if (!state.sleeping) {
                poseStack.rotateDegrees(Axis.YP, 180f - yaw);
            }
            poseStack.rotateDegrees(Axis.XP, state.tilt);
            poseStack.translate(0, 0.01f, 0);

            if (renderType != null) {
                HorseCartEntity cart = state.cart;
                CartType type = state.type;
                int light = state.lightCoords;
                int color = state.color;
                collector.submitCustomGeometry(poseStack, renderType, (matrices, consumer) -> {
                    if (cart != null) {
                        recordBed(cart, type, pose);
                    }
                    PoseStack local = new PoseStack();
                    local.last().pose().set(matrices.pose());
                    local.last().normal().set(matrices.normal());
                    model.render(local, consumer, pose, light, OverlayTexture.NO_OVERLAY, color);
                });
            }
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }

    private static void coachBones(HorseCartEntity cart, BonePose pose) {
        pose.hide(cart.fitted(HorseCartEntity.FIT_BED) ? "bench_back" : "bed");
        pose.tint("bed_blanket", CommonColors.TEXTURE_TINT_COLORS.pick(cart.bedColor()));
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

    private static @Nullable RenderType renderType(CartState state) {
        if (!state.isInvisible) {
            return state.type.translucent()
                    ? RenderTypes.entityTranslucent(state.type.texture())
                    : RenderTypes.entityCutout(state.type.texture());
        }
        if (!state.hiddenFromPlayer) {
            return RenderTypes.entityTranslucentCull(state.type.texture());
        }
        return state.appearsGlowing() ? RenderTypes.outline(state.type.texture()) : null;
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
