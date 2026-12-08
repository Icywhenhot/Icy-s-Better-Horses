package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IForSale;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(AbstractHorse.class)
public abstract class ForSaleMixin implements IForSale {

    @Unique
    private @Nullable UUID bh_seller;

    @Override
    public @Nullable UUID bh_getSeller() {
        return bh_seller;
    }

    @Override
    public void bh_setSeller(@Nullable UUID seller) {
        bh_seller = seller;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_saveSeller(ValueOutput output, CallbackInfo ci) {
        if (bh_seller != null) {
            output.store("BH_Seller", UUIDUtil.CODEC, bh_seller);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_loadSeller(ValueInput input, CallbackInfo ci) {
        bh_seller = input.read("BH_Seller", UUIDUtil.CODEC).orElse(null);
    }
}
