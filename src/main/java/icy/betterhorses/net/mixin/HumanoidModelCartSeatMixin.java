package icy.betterhorses.net.mixin;

import icy.betterhorses.net.client.render.IBhRiderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelCartSeatMixin {

    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void bh_sitOnBench(HumanoidRenderState state, CallbackInfo ci) {
        if (!state.isPassenger || ((IBhRiderState) state).bh_getCartShift() == null) {
            return;
        }
        rightLeg.xRot = -1.5707964F;
        rightLeg.yRot = 0.06F;
        rightLeg.zRot = 0.0F;
        leftLeg.xRot = -1.5707964F;
        leftLeg.yRot = -0.06F;
        leftLeg.zRot = 0.0F;
    }
}
