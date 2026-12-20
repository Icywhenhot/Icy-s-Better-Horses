package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BanditGeometry {

    public static final int TEXTURE_WIDTH = 128;
    public static final int TEXTURE_HEIGHT = 128;

    private BanditGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(28, 25).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(77, 0).addBox(-4.5F, -10.6F, -4.0F, 9.0F, 11.0F, 8.0F, new CubeDeformation(0.11F))
                        .texOffs(0, 116).addBox(-4.5F, -7.6F, -4.1F, 9.0F, 5.0F, 1.0F, new CubeDeformation(0.1F))
                        .texOffs(0, 41).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 3.0F, 9.0F)
                        .texOffs(32, 59).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(40, 59).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F))
                        .texOffs(28, 13).addBox(-6.5F, -8.5F, -4.5F, 13.0F, 1.0F, 9.0F)
                        .texOffs(0, 90).addBox(-6.5F, -12.5F, -4.5F, 13.0F, 5.0F, 9.0F, new CubeDeformation(0.01F))
                        .texOffs(44, 0).addBox(-3.5F, -14.5F, -2.5F, 7.0F, 6.0F, 5.0F, new CubeDeformation(0.1F))
                        .texOffs(77, 47).addBox(-3.5F, -14.5F, -2.5F, 7.0F, 6.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(36, 41).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
                        .texOffs(0, 13).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 53).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(79, 85).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 53).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).mirror(false)
                        .texOffs(79, 85).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.1F)).mirror(false),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(39, 73).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.1F))
                        .texOffs(16, 53).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(64, 104).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 8.0F, 6.0F, new CubeDeformation(0.1F)),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(16, 53).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F).mirror(false)
                        .texOffs(39, 73).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.1F)).mirror(false)
                        .texOffs(88, 104).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 8.0F, 6.0F, new CubeDeformation(0.1F)),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("nose", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.ZERO)
                .addOrReplaceChild("left_shoulder", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
