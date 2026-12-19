package icy.betterhorses.net.mixin;

import icy.betterhorses.net.HorseInventoryLayoutAccess;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.client.BhSlotFlash;
import icy.betterhorses.net.client.RiderPanel;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Unique private static final int BH_SADDLE_SLOT = 0;

    @Shadow public abstract AbstractContainerMenu getMenu();

    @Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V",
            at = @At("HEAD"), cancellable = true)
    private void bh_refuseLockedSlot(
            @Nullable SlotWidget widget, int slotId, int mouseButton, ContainerInput input, CallbackInfo ci) {
        if (!(this.getMenu() instanceof HorseInventoryLayoutAccess layoutAccess)) {
            return;
        }

        int gearStartIndex = layoutAccess.bh_getGearStartIndex();
        boolean cartSlot = gearStartIndex >= 0 && slotId == gearStartIndex + GearSlot.STABILIZER.ordinal();

        if (cartSlot && layoutAccess.bh_isCartSlotLocked()) {
            bh_refuse(slotId, "message.icys-better-horses.cart_chest_locked");
            ci.cancel();
            return;
        }
        if (slotId == BH_SADDLE_SLOT && layoutAccess.bh_isSaddleSlotLocked()) {
            bh_refuse(slotId, "message.icys-better-horses.saddle_cart_attached");
            ci.cancel();
            return;
        }
        if (slotId >= 0 && slotId == layoutAccess.bh_getBannerSlotIndex() && layoutAccess.bh_isBannerSlotLocked()
                && widget != null && !widget.slot().hasItem()) {
            AbstractHorse mount = layoutAccess.bh_mount();
            String key = "message.icys-better-horses.banner_needs_armor";
            bh_refuse(slotId, mount == null ? key : IHorseData.of(mount).bh_getBreed().noun(key));
            ci.cancel();
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void bh_riderPanelKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (RiderPanel.onKey((Screen) (Object) this, event)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private static void bh_refuse(int slotId, String messageKey) {
        BhSlotFlash.trigger(slotId);
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            player.sendSystemMessage(Component.translatable(messageKey));
        }
    }
}
