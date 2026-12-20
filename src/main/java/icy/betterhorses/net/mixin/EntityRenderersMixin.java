package icy.betterhorses.net.mixin;

import icy.betterhorses.net.client.render.WranglerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(EntityRenderers.class)
public abstract class EntityRenderersMixin {

    @Inject(method = "createEntityRenderers", at = @At("HEAD"))
    private static void bh_createWrangler(EntityRendererProvider.Context context,
                                          CallbackInfoReturnable<Map<EntityType<?>, EntityRenderer<?, ?>>> cir) {
        WranglerRenderer.create(context);
    }
}
