package icy.betterhorses.net.mixin;

import icy.betterhorses.net.client.render.WranglerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherWranglerMixin {

    @Inject(method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
            at = @At("HEAD"), cancellable = true)
    private void bh_wranglerFor(Entity entity, CallbackInfoReturnable<EntityRenderer<?>> cir) {
        if (WranglerRenderer.shows(entity)) {
            cir.setReturnValue(WranglerRenderer.get());
        }
    }
}
