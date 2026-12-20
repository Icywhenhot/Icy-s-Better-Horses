package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class GiganteusHarnessGeometry {

    public static final int TEXTURE_WIDTH = 128;
    public static final int TEXTURE_HEIGHT = 128;

    private GiganteusHarnessGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition p_body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -7.0F, -14.0F, 14.0F, 14.0F, 29.0F, new CubeDeformation(0.3000F))
                        .texOffs(23, 44).addBox(7.0F, -2.7500F, -3.0F, 2.0F, 5.0F, 4.0F, new CubeDeformation(0.0500F))
                        .texOffs(36, 44).addBox(-9.0F, -2.7500F, -3.0F, 2.0F, 5.0F, 4.0F, new CubeDeformation(0.0500F)),
                PartPose.offset(0.0F, -6.0F, 1.0F));

        PartDefinition p_neck2 = p_body.addOrReplaceChild(
                "neck2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -5.0F, -13.0F));

        PartDefinition p_head2 = p_neck2.addOrReplaceChild(
                "head2",
                CubeListBuilder.create()
                        .texOffs(87, 0).addBox(-4.0F, -9.0F, -5.0F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.3000F)),
                PartPose.offset(0.0F, -9.0F, -2.0F));

        p_head2.addOrReplaceChild(
                "blinker_left",
                CubeListBuilder.create()
                        .texOffs(49, 44).addBox(1.0F, -2.6667F, -3.0F, 0.0F, 4.0F, 3.0F, new CubeDeformation(0.0000F)),
                PartPose.offsetAndRotation(3.4000F, -5.0833F, -1.2500F, 0.0F, -0.4363F, 0.0F));

        p_head2.addOrReplaceChild(
                "blinker_right",
                CubeListBuilder.create()
                        .texOffs(56, 44).addBox(-1.0F, -2.6667F, -3.0F, 0.0F, 4.0F, 3.0F, new CubeDeformation(0.0000F)),
                PartPose.offsetAndRotation(-3.4000F, -5.0833F, -1.2500F, 0.0F, 0.4363F, 0.0F));

        PartDefinition p_snout2 = p_head2.addOrReplaceChild(
                "snout2",
                CubeListBuilder.create()
                        .texOffs(0, 44).addBox(-2.0F, -1.0F, -6.0F, 4.0F, 9.0F, 7.0F, new CubeDeformation(0.3000F)),
                PartPose.offset(0.0F, -8.0F, -5.0F));

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
