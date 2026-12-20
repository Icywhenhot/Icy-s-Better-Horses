package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class WranglerGeometry {

    private WranglerGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 2).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(64, 0).addBox(-6.5F, -8.5F, -4.5F, 13.0F, 1.0F, 9.0F)
                        .texOffs(64, 10).addBox(-3.5F, -14.5F, -2.5F, 7.0F, 6.0F, 5.0F, new CubeDeformation(0.1F))
                        .texOffs(88, 10).addBox(-3.5F, -14.5F, -2.5F, 7.0F, 6.0F, 5.0F)
                        .texOffs(64, 21).addBox(-6.5F, -12.5F, -4.5F, 13.0F, 5.0F, 9.0F, new CubeDeformation(0.01F))
                        .texOffs(0, 88).addBox(-9.0F, -8.5F, -9.0F, 18.0F, 1.0F, 18.0F)
                        .texOffs(0, 107).addBox(-9.0F, -9.5F, -9.0F, 18.0F, 1.0F, 1.0F)
                        .texOffs(0, 107).addBox(-9.0F, -9.5F, 8.0F, 18.0F, 1.0F, 1.0F)
                        .texOffs(38, 107).addBox(8.0F, -9.5F, -8.0F, 1.0F, 1.0F, 16.0F)
                        .texOffs(38, 107).mirror().addBox(-9.0F, -9.5F, -8.0F, 1.0F, 1.0F, 16.0F).mirror(false)
                        .texOffs(72, 88).addBox(-3.5F, -11.5F, -3.5F, 7.0F, 3.0F, 7.0F)
                        .texOffs(100, 88).addBox(-2.5F, -13.5F, -2.5F, 5.0F, 2.0F, 5.0F)
                        .texOffs(72, 98).addBox(-3.5F, -9.5F, -3.5F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
                        .texOffs(0, 64).addBox(-8.5F, -0.5F, -4.5F, 17.0F, 12.0F, 9.0F)
                        .texOffs(64, 35).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.25F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(44, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(-6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(44, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F).mirror(false),
                PartPose.offset(6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(64, 47).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F))
                        .texOffs(84, 47).addBox(-0.5F, 10.0F, 2.0F, 1.0F, 1.0F, 1.0F)
                        .texOffs(88, 47).addBox(0.0F, 9.0F, 3.0F, 0.0F, 3.0F, 3.0F)
                        .texOffs(64, 64).addBox(-3.0F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                        .texOffs(64, 74).addBox(-3.0F, 10.0F, -3.5F, 5.0F, 2.0F, 1.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F).mirror(false)
                        .texOffs(64, 47).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F)).mirror(false)
                        .texOffs(84, 47).mirror().addBox(-0.5F, 10.0F, 2.0F, 1.0F, 1.0F, 1.0F).mirror(false)
                        .texOffs(88, 47).mirror().addBox(0.0F, 9.0F, 3.0F, 0.0F, 3.0F, 3.0F).mirror(false)
                        .texOffs(64, 64).mirror().addBox(-2.0F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F).mirror(false)
                        .texOffs(64, 74).mirror().addBox(-2.0F, 10.0F, -3.5F, 5.0F, 2.0F, 1.0F).mirror(false),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
