package icy.betterhorses.net;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface IForSale {

    @Nullable UUID bh_getSeller();

    void bh_setSeller(@Nullable UUID seller);

    int bh_saleGeneration();

    void bh_setSaleGeneration(int generation);

    @Nullable BlockPos bh_getPen();

    void bh_setPen(BlockPos pen);

    boolean bh_billSold();

    void bh_setBillSold(boolean sold);
}
