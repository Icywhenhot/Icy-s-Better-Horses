package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.IWranglerYard;
import icy.betterhorses.net.Wrangler;
import icy.betterhorses.net.WranglerRider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Villager.class)
public abstract class WranglerVillagerMixin implements IWranglerYard {

    @Unique
    private final List<BlockPos> bh_yard = new ArrayList<>();
    @Unique
    private long bh_lastRestock;
    @Unique
    private @Nullable GlobalPos bh_stockSite;

    @Override
    public List<BlockPos> bh_yard() {
        return bh_yard;
    }

    @Override
    public long bh_lastRestock() {
        return bh_lastRestock;
    }

    @Override
    public void bh_setLastRestock(long time) {
        bh_lastRestock = time;
    }

    @Override
    public @Nullable GlobalPos bh_stockSite() {
        return bh_stockSite;
    }

    @Override
    public void bh_setStockSite(@Nullable GlobalPos site) {
        bh_stockSite = site;
    }

    @Inject(method = "setVillagerData", at = @At("HEAD"))
    private void bh_releaseStock(VillagerData next, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        if (self.level() instanceof ServerLevel level && Wrangler.isWrangler(self)
                && !next.profession().is(Wrangler.PROFESSION)) {
            Wrangler.release(self, level);
        }
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void bh_rideOrFight(ServerLevel level, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        if (self.tickCount % 100 == 0) {
            Wrangler.tick(self, level);
        }
        if (WranglerRider.tick(self, level)) {
            ci.cancel();
        }
    }

    @Inject(method = "startTrading", at = @At("HEAD"))
    private void bh_refreshStock(Player player, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        if (Wrangler.isWrangler(self) && self.level() instanceof ServerLevel level) {
            Wrangler.refreshOffers(self, level);
        }
    }

    @Inject(method = "rewardTradeXp", at = @At("HEAD"))
    private void bh_reserveStock(MerchantOffer offer, CallbackInfo ci) {
        Wrangler.reserve((Villager) (Object) this, offer);
    }

    @WrapOperation(method = {"restock", "catchUpDemand"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/trading/MerchantOffer;resetUses()V"))
    private void bh_keepSoldBills(MerchantOffer offer, Operation<Void> original) {
        if (Wrangler.billHorse(offer.getResult()) == null) {
            original.call(offer);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_saveYard(ValueOutput output, CallbackInfo ci) {
        if (!bh_yard.isEmpty()) {
            output.store("BH_Yard", BlockPos.CODEC.listOf(), List.copyOf(bh_yard));
        }
        if (bh_lastRestock != 0L) {
            output.putLong("BH_LastRestock", bh_lastRestock);
        }
        if (bh_stockSite != null) {
            output.store("BH_StockSite", GlobalPos.CODEC, bh_stockSite);
        }
        WranglerRider.saveHand((Villager) (Object) this, output);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_loadYard(ValueInput input, CallbackInfo ci) {
        bh_yard.clear();
        input.read("BH_Yard", BlockPos.CODEC.listOf()).ifPresent(bh_yard::addAll);
        bh_lastRestock = input.getLongOr("BH_LastRestock", 0L);
        bh_stockSite = input.read("BH_StockSite", GlobalPos.CODEC).orElse(null);
        WranglerRider.restoreHand((Villager) (Object) this, input);
    }
}
