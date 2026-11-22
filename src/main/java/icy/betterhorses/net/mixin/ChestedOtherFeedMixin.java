package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IHorseData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractChestedHorse.class)
public abstract class ChestedOtherFeedMixin {

    @Unique private Item bh_fedItem;
    @Unique private int bh_eatsBefore;

    @Inject(method = "mobInteract", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/horse/AbstractChestedHorse;fedFood(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult;"))
    private void bh_beforeFeed(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        this.bh_fedItem = player.getItemInHand(hand).getItem();
        this.bh_eatsBefore = ((IHorseData) this).bh_eatCount();
    }

    @Inject(method = "mobInteract", at = @At("RETURN"), cancellable = true)
    private void bh_afterFeed(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Item food = this.bh_fedItem;
        if (food == null) {
            return;
        }
        this.bh_fedItem = null;
        InteractionResult res = cir.getReturnValue();
        InteractionResult out = ((IHorseData) this).bh_afterOtherFeed(player, food, this.bh_eatsBefore, res);
        if (out != res) {
            cir.setReturnValue(out);
        }
    }
}
