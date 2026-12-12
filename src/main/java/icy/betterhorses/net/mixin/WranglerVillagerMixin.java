package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IWranglerYard;
import icy.betterhorses.net.Wrangler;
import icy.betterhorses.net.WranglerRider;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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

    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void bh_rideOrFight(ServerLevel level, CallbackInfo ci) {
        if (WranglerRider.tick((Villager) (Object) this, level)) {
            ci.cancel();
        }
    }

    @Inject(method = "customServerAiStep", at = @At("TAIL"))
    private void bh_tendYard(ServerLevel level, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        if (self.tickCount % 100 == 0) {
            Wrangler.tick(self, level);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_saveYard(ValueOutput output, CallbackInfo ci) {
        if (!bh_yard.isEmpty()) {
            output.store("BH_Yard", BlockPos.CODEC.listOf(), List.copyOf(bh_yard));
            output.putLong("BH_LastRestock", bh_lastRestock);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_loadYard(ValueInput input, CallbackInfo ci) {
        bh_yard.clear();
        input.read("BH_Yard", BlockPos.CODEC.listOf()).ifPresent(bh_yard::addAll);
        bh_lastRestock = input.getLongOr("BH_LastRestock", 0L);
    }
}
