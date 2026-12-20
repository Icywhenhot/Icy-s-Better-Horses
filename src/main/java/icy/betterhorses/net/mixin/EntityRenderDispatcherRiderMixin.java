package icy.betterhorses.net.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import icy.betterhorses.net.BhRiderSeat;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.client.render.BhMountedHorseVisibility;
import icy.betterhorses.net.client.render.BhRiderMotion;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import com.llamalad7.mixinextras.sugar.Local;
import icy.betterhorses.net.ICoachSleeper;
import icy.betterhorses.net.entity.BhBreedHorse;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherRiderMixin {

    @Unique private static final float BH_RIDER_FOLLOW = 1.0F;

    @Unique private static final ArrayDeque<Boolean> BH_PUSHED = new ArrayDeque<>();

    @ModifyArgs(method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", ordinal = 0))
    private void bh_partnerKeepsPlace(Args at, @Local(argsOnly = true) Entity entity,
                                      @Local(argsOnly = true, ordinal = 1) float partialTick) {
        HorseCartEntity coach = entity instanceof BhBreedHorse horse ? HorseCartEntity.clientCoachOfPartner(horse) : null;
        AbstractHorse lead = coach == null ? null : coach.boundHorse();
        if (lead == null) {
            return;
        }
        Vec3 shift = lead.getPosition(partialTick)
                .add(coach.partnerOffset(Mth.rotLerp(partialTick, lead.yBodyRotO, lead.yBodyRot)))
                .subtract(entity.getPosition(partialTick));
        at.set(0, at.<Double>get(0) + shift.x);
        at.set(1, at.<Double>get(1) + shift.y);
        at.set(2, at.<Double>get(2) + shift.z);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void bh_offsetRiderToSaddle(Entity rendered, double x, double y, double z, float yaw, float partialTicks,
                                        PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                        CallbackInfo ci) {
        if (!(rendered instanceof LivingEntity entity)) {
            BH_PUSHED.push(Boolean.FALSE);
            return;
        }
        HorseCartEntity coach = entity.hasPose(Pose.SLEEPING) ? ((ICoachSleeper) entity).bh_sleepingCoach() : null;
        if (coach != null) {
            Vec3 spot = coach.renderBed(partialTicks, new Vec3(0.0D, entity.getScale() * 2.0D / 16.0D, 0.0D));
            Vec3 at = entity.getPosition(partialTicks);
            float coachYaw = coach.gluedRenderYaw(partialTicks);
            poseStack.pushPose();
            BH_PUSHED.push(Boolean.TRUE);
            poseStack.translate(spot.x - at.x, spot.y - at.y, spot.z - at.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - coachYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(coach.renderTilt(partialTicks)));
            poseStack.mulPose(Axis.YP.rotationDegrees(coachYaw - 180.0F));
            return;
        }
        HorseCartEntity cart = entity.getVehicle() instanceof HorseCartEntity carrying ? carrying
                : entity.getVehicle() instanceof AbstractHorse puller && IHorseData.of(puller).bh_hasCartGear()
                ? IHorseData.of(puller).bh_getCartEntity() : null;
        if (cart != null && !cart.isRemoved()) {
            Vec3 want = cart.renderSeat(entity, partialTicks);
            Vec3 at = entity.getPosition(partialTicks);
            float cartYaw = cart.gluedRenderYaw(partialTicks);
            float pivot = (float) entity.getVehicleAttachmentPoint(entity.getVehicle()).y;
            poseStack.pushPose();
            BH_PUSHED.push(Boolean.TRUE);
            poseStack.translate(want.x - at.x, want.y - at.y + pivot + cart.bedBounce(), want.z - at.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - cartYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(cart.renderTilt(partialTicks) + cart.bedRock()));
            poseStack.mulPose(Axis.YP.rotationDegrees(cartYaw - 180.0F));
            poseStack.translate(0.0F, -pivot, 0.0F);
            return;
        }
        if (!(entity.getVehicle() instanceof AbstractHorse horse)
                || BhMountedHorseVisibility.getOpacity(horse) <= 0.01F) {
            BH_PUSHED.push(Boolean.FALSE);
            return;
        }

        int horseId = horse.getId();
        BhRiderMotion motion = IHorseData.of(horse).bh_hasCartGear()
                ? BhRiderMotion.NONE
                : BhRiderMotion.get(horseId);
        Vec3 seat = BhRiderSeat.applied(horseId);
        if (motion.isRest() && seat.lengthSqr() == 0.0D) {
            BH_PUSHED.push(Boolean.FALSE);
            return;
        }

        float horseYaw = Mth.rotLerp(partialTicks, horse.yBodyRotO, horse.yBodyRot);
        float rad = horseYaw * Mth.DEG_TO_RAD;
        float cos = Mth.cos(rad);
        float sin = Mth.sin(rad);

        float right = motion.right() * BH_RIDER_FOLLOW;
        float forward = motion.forward() * BH_RIDER_FOLLOW;

        poseStack.pushPose();
        BH_PUSHED.push(Boolean.TRUE);

        poseStack.translate(
                right * -cos + forward * -sin - seat.x,
                motion.up() * BH_RIDER_FOLLOW - seat.y,
                right * -sin + forward * cos - seat.z);

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - horseYaw));
        poseStack.mulPose(Axis.XP.rotation(-motion.pitch() * BH_RIDER_FOLLOW));
        poseStack.mulPose(Axis.ZP.rotation(motion.roll() * BH_RIDER_FOLLOW));
        poseStack.mulPose(Axis.YP.rotationDegrees(horseYaw - 180.0F));
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
                    shift = At.Shift.AFTER))
    private void bh_restoreRiderPose(Entity rendered, double x, double y, double z, float yaw, float partialTicks,
                                     PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                     CallbackInfo ci) {
        if (!BH_PUSHED.isEmpty() && BH_PUSHED.pop()) {
            poseStack.popPose();
        }
    }
}
