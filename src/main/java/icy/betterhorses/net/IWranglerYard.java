package icy.betterhorses.net;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IWranglerYard {

    List<BlockPos> bh_yard();

    long bh_lastRestock();

    void bh_setLastRestock(long time);

    @Nullable GlobalPos bh_stockSite();

    void bh_setStockSite(@Nullable GlobalPos site);
}
