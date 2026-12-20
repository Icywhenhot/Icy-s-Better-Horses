package icy.betterhorses.net.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.client.render.CowboyGearRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At("HEAD"))
    private void bh_clothes(PoseStack pose, MultiBufferSource buffer, LivingEntity entity, EquipmentSlot slot,
                            int light, HumanoidModel<?> model, float swing, float amount, float partialTick,
                            float age, float yaw, float pitch, CallbackInfo ci) {
        var layer = (HumanoidArmorLayer<?, ?, ?>) (Object) this;
        CowboyGearRenderer.INSTANCE.render(pose, buffer, entity.getItemBySlot(slot), light, layer.getParentModel());
    }
}
