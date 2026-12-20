package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public final class CowboyGearRenderer implements ArmorRenderer {

    private static final String[] PARTS = {"body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private final ModelPart poncho = CowboyGearGeometry.createPoncho().bakeRoot();
    private final ModelPart chaps = CowboyGearGeometry.createChaps().bakeRoot();
    private final ModelPart boots = CowboyGearGeometry.createCowboyBoots().bakeRoot();

    public static void register() {
        ArmorRenderer.register(new CowboyGearRenderer(), ModItems.PONCHO, ModItems.CHAPS, ModItems.COWBOY_BOOTS);
    }

    private CowboyGearRenderer() {
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "textures/entity/cowboy_gear/" + name + ".png");
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, ItemStack stack, LivingEntity entity,
                       EquipmentSlot slot, int light, HumanoidModel<LivingEntity> model) {
        if (stack.is(ModItems.PONCHO)) {
            String color = stack.getOrDefault(ModItems.PONCHO_COLOR, DyeColor.RED).getSerializedName();
            draw(poncho, "poncho_" + color, false, -1, light, model, poseStack, buffer);
        } else if (stack.is(ModItems.CHAPS)) {
            draw(chaps, "chaps", false, dyed(stack, CowboyGearGeometry.CHAPS_UNDYED), light, model, poseStack, buffer);
        } else if (stack.is(ModItems.COWBOY_BOOTS)) {
            draw(boots, "cowboy_boots", true, dyed(stack, CowboyGearGeometry.COWBOY_BOOTS_UNDYED), light, model, poseStack, buffer);
        }
    }

    private static int dyed(ItemStack stack, int undyed) {
        return 0xFF000000 | DyedItemColor.getOrDefault(stack, undyed);
    }

    private static void draw(ModelPart gear, String name, boolean overlay, int color, int light,
                             HumanoidModel<LivingEntity> model, PoseStack poseStack, MultiBufferSource buffer) {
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
            piece.render(poseStack, buffer.getBuffer(RenderType.armorCutoutNoCull(tex(name))), light, OverlayTexture.NO_OVERLAY, color);
            if (overlay) {
                piece.render(poseStack, buffer.getBuffer(RenderType.armorCutoutNoCull(tex(name + "_overlay"))), light,
                        OverlayTexture.NO_OVERLAY, -1);
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static ModelPart wearerPart(HumanoidModel<LivingEntity> model, String part) {
        return switch (part) {
            case "right_arm" -> model.rightArm;
            case "left_arm" -> model.leftArm;
            case "right_leg" -> model.rightLeg;
            case "left_leg" -> model.leftLeg;
            default -> model.body;
        };
    }
}
