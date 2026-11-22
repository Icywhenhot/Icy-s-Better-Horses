package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IHorseData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class DepthStriderMixin {

    @Inject(method = "getDepthStrider", at = @At("RETURN"), cancellable = true)
    private static void bh_shoeDepthStrider(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (entity instanceof AbstractHorse horse && entity instanceof IHorseData data) {
            int lvl = data.bh_getDepthStrider();
            if (lvl > cir.getReturnValueI()) {
                cir.setReturnValue(lvl);
            }
        }
    }
}
