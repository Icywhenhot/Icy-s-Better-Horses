package icy.betterhorses.net.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jetbrains.annotations.Nullable;

public final class CowboyGearRenderer {

    private static final String[] PARTS = {"body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private final ModelPart poncho;
    private final ModelPart chaps;
    private final ModelPart boots;

    private static @Nullable CowboyGearRenderer shown;

    public static void register(EntityRenderersEvent.AddLayers event) {
        shown = new CowboyGearRenderer(event.getContext());
    }

    public static boolean draws(ItemStack stack) {
        return stack.is(ModItems.PONCHO) || stack.is(ModItems.CHAPS) || stack.is(ModItems.COWBOY_BOOTS);
    }

    public static @Nullable CowboyGearRenderer get() {
        return shown;
    }

    private CowboyGearRenderer(EntityRendererProvider.Context context) {
        this.poncho = context.bakeLayer(BhModelLayers.PONCHO);
        this.chaps = context.bakeLayer(BhModelLayers.CHAPS);
        this.boots = context.bakeLayer(BhModelLayers.COWBOY_BOOTS);
    }

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "textures/entity/cowboy_gear/" + name + ".png");
    }

    public void render(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, HumanoidRenderState state,
                       int light, HumanoidModel<HumanoidRenderState> model) {
        if (stack.is(ModItems.PONCHO)) {
            String color = stack.getOrDefault(ModItems.PONCHO_COLOR, DyeColor.RED).getSerializedName();
            draw(poncho, "poncho_" + color, false, -1, state, light, model, poseStack, collector);
        } else if (stack.is(ModItems.CHAPS)) {
            draw(chaps, "chaps", false, dyed(stack, CowboyGearGeometry.CHAPS_UNDYED), state, light, model, poseStack, collector);
        } else if (stack.is(ModItems.COWBOY_BOOTS)) {
            draw(boots, "cowboy_boots", true, dyed(stack, CowboyGearGeometry.COWBOY_BOOTS_UNDYED), state, light, model, poseStack, collector);
        }
    }

    private static int dyed(ItemStack stack, int undyed) {
        return 0xFF000000 | DyedItemColor.getOrDefault(stack, undyed);
    }

    private static void draw(ModelPart gear, String name, boolean overlay, int color, HumanoidRenderState state,
                             int light, HumanoidModel<HumanoidRenderState> model, PoseStack poseStack, SubmitNodeCollector collector) {
        for (String part : PARTS) {
            if (!gear.hasChild(part)) {
                continue;
            }
            ModelPart on = wearerPart(model, part);
            poseStack.pushPose();
            model.root().translateAndRotate(poseStack);
            on.translateAndRotate(poseStack);
            ModelPart piece = gear.getChild(part);
            collector.submitModelPart(piece, poseStack, RenderTypes.armorCutoutNoCull(tex(name)), light, OverlayTexture.NO_OVERLAY,
                    null, false, false, color, null, state.outlineColor);
            if (overlay) {
                collector.submitModelPart(piece, poseStack, RenderTypes.armorCutoutNoCull(tex(name + "_overlay")), light,
                        OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
            }
            poseStack.popPose();
        }
    }

    private static ModelPart wearerPart(HumanoidModel<HumanoidRenderState> model, String part) {
        return switch (part) {
            case "right_arm" -> model.rightArm;
            case "left_arm" -> model.leftArm;
            case "right_leg" -> model.rightLeg;
            case "left_leg" -> model.leftLeg;
            default -> model.body;
        };
    }
}
