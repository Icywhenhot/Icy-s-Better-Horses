package icy.betterhorses.net.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int bh_getLeftPos();

    @Accessor("topPos")
    int bh_getTopPos();

    @Accessor("imageWidth")
    int bh_getImageWidth();

    @Mutable
    @Accessor("imageHeight")
    void bh_setImageHeight(int value);
}
