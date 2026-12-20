package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class AsinaraDonkeyHarnessGeometry {

    public static final int TEXTURE_WIDTH = 128;
    public static final int TEXTURE_HEIGHT = 128;

    private AsinaraDonkeyHarnessGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition p_body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -5.0F, -11.0F, 8.0F, 9.0F, 16.0F, new CubeDeformation(0.3000F))
                        .texOffs(89, 0).addBox(4.0F, -2.0F, -5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0500F))
                        .texOffs(98, 0).addBox(-6.0F, -2.0F, -5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0500F)),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        PartDefinition p_neck2 = p_body.addOrReplaceChild(
                "neck2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -2.0F, -7.0F));

        PartDefinition p_head2 = p_neck2.addOrReplaceChild(
                "head2",
                CubeListBuilder.create()
                        .texOffs(49, 0).addBox(-2.5000F, -5.0F, -3.9000F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.3000F)),
                PartPose.offset(0.0F, -8.0F, 0.0F));

        p_head2.addOrReplaceChild(
                "blinker_left",
                CubeListBuilder.create()
                        .texOffs(107, 0).addBox(1.0F, -1.3333F, -2.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0000F)),
                PartPose.offsetAndRotation(1.9000F, -2.9167F, -1.5000F, 0.0F, -0.4363F, 0.0F));

        p_head2.addOrReplaceChild(
                "blinker_right",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-1.0F, -1.3333F, -2.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0000F)),
                PartPose.offsetAndRotation(-1.9000F, -2.9167F, -1.2500F, 0.0F, 0.4363F, 0.0F));

        PartDefinition p_snout2 = p_head2.addOrReplaceChild(
                "snout2",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-1.5000F, -1.0F, -5.0F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.3000F)),
                PartPose.offset(0.0F, -4.0F, -3.9000F));

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
