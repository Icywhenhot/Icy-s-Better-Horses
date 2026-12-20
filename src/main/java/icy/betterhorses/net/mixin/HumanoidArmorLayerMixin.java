package icy.betterhorses.net.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.client.render.CowboyGearRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

    private HumanoidArmorLayerMixin(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings("unchecked")
    private void bh_cowboyGear(PoseStack pose, SubmitNodeCollector collector, ItemStack stack, EquipmentSlot slot,
                               int light, S state, CallbackInfo ci) {
        CowboyGearRenderer gear = CowboyGearRenderer.get();
        if (gear != null && CowboyGearRenderer.draws(stack)) {
            gear.render(pose, collector, stack, state, light, (HumanoidModel<HumanoidRenderState>) getParentModel());
            ci.cancel();
        }
    }
}
