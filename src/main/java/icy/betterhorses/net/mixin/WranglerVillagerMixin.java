package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import icy.betterhorses.net.IWranglerYard;
import icy.betterhorses.net.Wrangler;
import icy.betterhorses.net.WranglerRider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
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
                && next.getProfession() != Wrangler.PROFESSION) {
            Wrangler.release(self, level);
        }
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void bh_rideOrFight(CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        ServerLevel level = (ServerLevel) self.level();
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
    private void bh_saveYard(CompoundTag output, CallbackInfo ci) {
        if (!bh_yard.isEmpty()) {
            BlockPos.CODEC.listOf().encodeStart(NbtOps.INSTANCE, List.copyOf(bh_yard)).result().ifPresent(tag -> output.put("BH_Yard", tag));
        }
        if (bh_lastRestock != 0L) {
            output.putLong("BH_LastRestock", bh_lastRestock);
        }
        if (bh_stockSite != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, bh_stockSite).result().ifPresent(tag -> output.put("BH_StockSite", tag));
        }
        WranglerRider.saveHand((Villager) (Object) this, output);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_loadYard(CompoundTag input, CallbackInfo ci) {
        bh_yard.clear();
        BlockPos.CODEC.listOf().parse(NbtOps.INSTANCE, input.getList("BH_Yard", Tag.TAG_INT_ARRAY)).result().ifPresent(bh_yard::addAll);
        bh_lastRestock = input.getLong("BH_LastRestock");
        bh_stockSite = GlobalPos.CODEC.parse(NbtOps.INSTANCE, input.getCompound("BH_StockSite")).result().orElse(null);
        WranglerRider.restoreHand((Villager) (Object) this, input);
    }
}
