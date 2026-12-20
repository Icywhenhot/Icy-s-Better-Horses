package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.item.Poncho;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeableLeatherItem;

public final class CowboyGearRenderer {

    private static final String[] PARTS = {"body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private static final ModelPart PONCHO = CowboyGearGeometry.createPoncho().bakeRoot();
    private static final ModelPart CHAPS = CowboyGearGeometry.createChaps().bakeRoot();
    private static final ModelPart BOOTS = CowboyGearGeometry.createCowboyBoots().bakeRoot();

    private CowboyGearRenderer() {
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/cowboy_gear/" + name + ".png");
    }

    public static boolean render(PoseStack poseStack, MultiBufferSource buffer, ItemStack stack, int light, HumanoidModel<?> model) {
        if (stack.is(ModItems.PONCHO.get())) {
            String color = Poncho.color(stack).getSerializedName();
            draw(PONCHO, "poncho_" + color, false, -1, light, model, poseStack, buffer);
        } else if (stack.is(ModItems.CHAPS.get())) {
            draw(CHAPS, "chaps", false, dyed(stack), light, model, poseStack, buffer);
        } else if (stack.is(ModItems.COWBOY_BOOTS.get())) {
            draw(BOOTS, "cowboy_boots", true, dyed(stack), light, model, poseStack, buffer);
        } else {
            return false;
        }
        return true;
    }

    private static int dyed(ItemStack stack) {
        return ((DyeableLeatherItem) stack.getItem()).getColor(stack);
    }

    private static void draw(ModelPart gear, String name, boolean overlay, int color, int light,
                             HumanoidModel<?> model, PoseStack poseStack, MultiBufferSource buffer) {
        poseStack.pushPose();
        if (model.young) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0F, 1.5F, 0.0F);
        }
        for (String part : PARTS) {
            if (!gear.hasChild(part)) {
                continue;
            }
            poseStack.pushPose();
            wearerPart(model, part).translateAndRotate(poseStack);
            ModelPart piece = gear.getChild(part);
            piece.render(poseStack, buffer.getBuffer(RenderType.armorCutoutNoCull(tex(name))), light, OverlayTexture.NO_OVERLAY,
                    (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
            if (overlay) {
                piece.render(poseStack, buffer.getBuffer(RenderType.armorCutoutNoCull(tex(name + "_overlay"))), light,
                        OverlayTexture.NO_OVERLAY);
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static ModelPart wearerPart(HumanoidModel<?> model, String part) {
        return switch (part) {
            case "right_arm" -> model.rightArm;
            case "left_arm" -> model.leftArm;
            case "right_leg" -> model.rightLeg;
            case "left_leg" -> model.leftLeg;
            default -> model.body;
        };
    }
}
