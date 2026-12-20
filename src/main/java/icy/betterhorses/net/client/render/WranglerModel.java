package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Items;

public class WranglerModel extends HierarchicalModel<Villager> {

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public WranglerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Villager villager, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        if (villager.getUnhappyCounter() > 0) {
            head.zRot = 0.3F * Mth.sin(0.45F * ageInTicks);
            head.xRot = 0.4F;
        }
        float swing = limbSwing * 0.6662F;
        rightLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount * 0.5F;
        leftLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount * 0.5F;
        rightArm.xRot = Mth.cos(swing + Mth.PI) * limbSwingAmount * 0.5F;
        leftArm.xRot = Mth.cos(swing) * limbSwingAmount * 0.5F;
        if (!villager.getMainHandItem().isEmpty()) {
            rightArm.xRot = rightArm.xRot * 0.5F - 0.35F;
        }
        if (riding) {
            rightLeg.xRot = -1.4137F;
            rightLeg.yRot = 0.3142F;
            leftLeg.xRot = -1.4137F;
            leftLeg.yRot = -0.3142F;
        }
        if (villager.getMainHandItem().is(Items.CROSSBOW)) {
            rightArm.xRot = -1.4F + head.xRot;
            rightArm.yRot = -0.3F + head.yRot;
            leftArm.xRot = -1.4F + head.xRot;
            leftArm.yRot = 0.6F + head.yRot;
        }
    }

    public void translateToHand(PoseStack poseStack) {
        root.translateAndRotate(poseStack);
        rightArm.translateAndRotate(poseStack);
    }
}
