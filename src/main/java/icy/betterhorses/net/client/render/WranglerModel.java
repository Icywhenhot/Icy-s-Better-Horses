package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class WranglerModel extends EntityModel<WranglerRenderState> {

    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public WranglerModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    @Override
    public void setupAnim(WranglerRenderState state) {
        super.setupAnim(state);
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        if (state.isUnhappy) {
            head.zRot = 0.3F * Mth.sin((double) (0.45F * state.ageInTicks));
            head.xRot = 0.4F;
        }
        float swing = state.walkAnimationPos * 0.6662F;
        float speed = state.walkAnimationSpeed;
        rightLeg.xRot = Mth.cos((double) swing) * 1.4F * speed * 0.5F;
        leftLeg.xRot = Mth.cos((double) (swing + Mth.PI)) * 1.4F * speed * 0.5F;
        rightArm.xRot = Mth.cos((double) (swing + Mth.PI)) * speed * 0.5F;
        leftArm.xRot = Mth.cos((double) swing) * speed * 0.5F;
        if (!state.heldItem.isEmpty()) {
            rightArm.xRot = rightArm.xRot * 0.5F - 0.35F;
        }
        if (state.riding) {
            rightLeg.xRot = -1.4137F;
            rightLeg.yRot = 0.3142F;
            leftLeg.xRot = -1.4137F;
            leftLeg.yRot = -0.3142F;
        } else {
            rightLeg.yRot = 0.0F;
            leftLeg.yRot = 0.0F;
        }
        if (state.aiming) {
            rightArm.xRot = -1.4F + head.xRot;
            rightArm.yRot = -0.3F + head.yRot;
            leftArm.xRot = -1.4F + head.xRot;
            leftArm.yRot = 0.6F + head.yRot;
        } else {
            rightArm.yRot = 0.0F;
            leftArm.yRot = 0.0F;
        }
    }

    public void translateToHand(PoseStack poseStack) {
        root().translateAndRotate(poseStack);
        rightArm.translateAndRotate(poseStack);
    }
}
