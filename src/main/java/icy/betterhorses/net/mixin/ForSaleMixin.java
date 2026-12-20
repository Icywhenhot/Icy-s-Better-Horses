package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IForSale;
import icy.betterhorses.net.Wrangler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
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
    @Unique
    private int bh_saleGeneration;
    @Unique
    private @Nullable BlockPos bh_pen;
    @Unique
    private boolean bh_billSold;

    @Override
    public @Nullable UUID bh_getSeller() {
        return bh_seller;
    }

    @Override
    public void bh_setSeller(@Nullable UUID seller) {
        bh_seller = seller;
        if (seller == null) {
            bh_pen = null;
        }
    }

    @Override
    public int bh_saleGeneration() {
        return bh_saleGeneration;
    }

    @Override
    public void bh_setSaleGeneration(int generation) {
        bh_saleGeneration = generation;
    }

    @Override
    public @Nullable BlockPos bh_getPen() {
        return bh_pen;
    }

    @Override
    public void bh_setPen(BlockPos pen) {
        bh_pen = pen.immutable();
    }

    @Override
    public boolean bh_billSold() {
        return bh_billSold;
    }

    @Override
    public void bh_setBillSold(boolean sold) {
        bh_billSold = sold;
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void bh_checkSale(CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if ((bh_seller != null || bh_billSold) && horse.tickCount % 20 == 0 && horse.level() instanceof ServerLevel level) {
            Wrangler.checkSale(horse, level);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_saveSeller(ValueOutput output, CallbackInfo ci) {
        if (bh_seller != null) {
            output.store("BH_Seller", UUIDUtil.CODEC, bh_seller);
            output.putInt("BH_SaleGeneration", bh_saleGeneration);
            if (bh_pen != null) {
                output.store("BH_Pen", BlockPos.CODEC, bh_pen);
            }
        }
        if (bh_billSold) {
            output.putBoolean("BH_BillSold", true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_loadSeller(ValueInput input, CallbackInfo ci) {
        bh_seller = input.read("BH_Seller", UUIDUtil.CODEC).orElse(null);
        bh_saleGeneration = input.getIntOr("BH_SaleGeneration", 0);
        bh_pen = input.read("BH_Pen", BlockPos.CODEC).orElse(null);
        bh_billSold = input.getBooleanOr("BH_BillSold", false);
    }
}
