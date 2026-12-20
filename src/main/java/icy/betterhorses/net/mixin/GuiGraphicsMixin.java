package icy.betterhorses.net.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import icy.betterhorses.net.client.HatIcons;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @ModifyVariable(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V",
            at = @At("STORE"), ordinal = 0)
    private BakedModel bh_flatHat(BakedModel model, @Nullable LivingEntity entity, @Nullable Level level, ItemStack stack) {
        return HatIcons.swap(stack, model);
    }
}
