package icy.betterhorses.net;

import net.minecraft.core.BlockPos;

import java.util.List;

public interface IWranglerYard {

    List<BlockPos> bh_yard();

    long bh_lastRestock();

    void bh_setLastRestock(long time);
}
