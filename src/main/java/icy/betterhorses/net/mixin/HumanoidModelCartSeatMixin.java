package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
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

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void bh_sitOnBench(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                               float netHeadYaw, float headPitch, CallbackInfo ci) {
        boolean bench = entity.getVehicle() instanceof HorseCartEntity
                || entity.getVehicle() instanceof AbstractHorse horse && IHorseData.of(horse).bh_hasCartGear();
        if (!bench) {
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
