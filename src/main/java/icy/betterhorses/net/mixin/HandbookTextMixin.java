package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import icy.betterhorses.net.IcysBetterHorses;
import icy.lib.client.book.BookScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = BookScreen.class, remap = false)
public abstract class HandbookTextMixin extends Screen {
    @Unique private static final Identifier HANDBOOK = Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook");

    @Shadow @Final Identifier id;
    @Shadow abstract float textWidth(String key, float scale);
    @Shadow abstract int lineRoom(int h, float scale);

    @Shadow
    private List<FormattedCharSequence> wrap(String key, int width, int[] notch, float scale) {
        throw new AssertionError();
    }

    @Unique private final Map<String, Float> bh_textScales = new HashMap<>();

    protected HandbookTextMixin(Component title) {
        super(title);
    }

    @WrapMethod(method = "text(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ljava/lang/String;IIIILjava/lang/String;Ljava/lang/String;Ljava/lang/Integer;FZ[I)V")
    private void bh_fitHandbookText(GuiGraphicsExtractor g, String key, int x, int y, int w, int h, String align,
                                    String valign, Integer color, float scale, boolean bent, int[] notch,
                                    Operation<Void> original) {
        float fit = scale;
        if (HANDBOOK.equals(id) && w > 0 && h > 0) {
            String slot = key + "|" + w + "|" + h + "|" + scale + "|" + Arrays.toString(notch);
            fit = bh_textScales.computeIfAbsent(slot, k -> bh_fitScale(key, w, h, scale, notch));
        }
        original.call(g, key, x, y, w, h, align, valign, color, fit, bent, notch);
    }

    @Unique
    private float bh_fitScale(String key, int w, int h, float scale, int[] notch) {
        int width = font.width(Component.translatable(key));
        if (width == 0) return scale;

        float full = scale > 0f ? scale : textWidth(key, scale) / width;
        if (bh_fits(key, w, h, full, notch)) return scale;

        float lo = 0f;
        float hi = full;
        for (int i = 0; i < 9; i++) {
            float mid = (lo + hi) / 2f;
            if (bh_fits(key, w, h, mid, notch)) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return lo > 0f ? lo : scale;
    }

    @Unique
    private boolean bh_fits(String key, int w, int h, float scale, int[] notch) {
        List<FormattedCharSequence> lines = wrap(key, Math.round(w / scale), notch, scale);
        if (lines.size() > lineRoom(h, scale)) return false;

        for (int i = 0; i < lines.size(); i++) {
            float room = notch != null && i < notch[2] ? w - notch[0] - notch[1] : w;
            if (font.width(lines.get(i)) * scale > room) return false;
        }
        return true;
    }

    @Inject(method = "reloaded", at = @At("HEAD"))
    private void bh_clearHandbookTextSizes(CallbackInfo ci) {
        bh_textScales.clear();
    }
}
