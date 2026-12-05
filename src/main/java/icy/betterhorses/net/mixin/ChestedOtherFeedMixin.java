package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.IHorseData;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractChestedHorse.class)
public abstract class ChestedOtherFeedMixin {

    @WrapOperation(method = "mobInteract", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/equine/AbstractChestedHorse;fedFood(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult bh_feedAfterOthers(AbstractChestedHorse horse, Player player, ItemStack stack,
                                                        Operation<InteractionResult> original) {
        IHorseData data = IHorseData.of(horse);
        int eats = data.bh_eatCount();
        Item food = stack.getItem();
        InteractionResult res = original.call(horse, player, stack);
        return data.bh_afterOtherFeed(player, food, eats, res);
    }
}
