package icy.betterhorses.net;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface IForSale {

    @Nullable UUID bh_getSeller();

    void bh_setSeller(@Nullable UUID seller);
}
