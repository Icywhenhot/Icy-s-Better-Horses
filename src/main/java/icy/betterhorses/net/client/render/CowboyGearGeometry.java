package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class CowboyGearGeometry {

    public static final int CHAPS_UNDYED = 0xCC8A4B;
    public static final int COWBOY_BOOTS_UNDYED = 0x3F3731;

    private CowboyGearGeometry() {}

    public static LayerDefinition createPoncho() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -0.5F, -4.5F, 9.0F, 12.0F, 9.0F)
                        .texOffs(0, 21).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);
        root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-3.5F, -2.5F, -4.5F, 4.0F, 12.0F, 9.0F),
                PartPose.ZERO);
        root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(36, 0).mirror().addBox(-0.5F, -2.5F, -4.5F, 4.0F, 12.0F, 9.0F).mirror(false),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createChaps() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.1F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F)),
                PartPose.ZERO);
        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-1.9F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F)).mirror(false),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createCowboyBoots() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.1F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                        .texOffs(0, 9).addBox(-3.1F, 10.0F, -3.5F, 5.0F, 2.0F, 1.0F)
                        .texOffs(24, 0).addBox(-0.6F, 9.0F, 3.0F, 0.0F, 3.0F, 3.0F)
                        .texOffs(20, 0).addBox(-1.1F, 10.0F, 2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.ZERO);
        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-1.9F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F).mirror(false)
                        .texOffs(0, 9).mirror().addBox(-1.9F, 10.0F, -3.5F, 5.0F, 2.0F, 1.0F).mirror(false)
                        .texOffs(20, 0).mirror().addBox(0.1F, 10.0F, 2.0F, 1.0F, 1.0F, 1.0F).mirror(false)
                        .texOffs(24, 0).mirror().addBox(0.6F, 9.0F, 3.0F, 0.0F, 3.0F, 3.0F).mirror(false),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
