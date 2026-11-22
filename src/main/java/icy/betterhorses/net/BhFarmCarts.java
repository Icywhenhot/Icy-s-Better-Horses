package icy.betterhorses.net;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.neoforged.fml.ModList;
import net.satisfy.farm_and_charm.core.entity.AbstractCartEntity;
import net.satisfy.farm_and_charm.core.util.CartWorldData;

public final class BhFarmCarts {

    private static final boolean LOADED = ModList.get().isLoaded("farm_and_charm");

    private BhFarmCarts() {}

    public static boolean hitched(AbstractHorse horse) {
        return LOADED && !horse.level().isClientSide() && Carts.pulledBy(horse) != null;
    }

    public static void tick(AbstractHorse horse, IHorseData data) {
        if (LOADED && data.bh_hasCartGear() && !horse.level().isClientSide()) {
            Carts.unhook(horse);
        }
    }

    private static final class Carts {

        static AbstractCartEntity pulledBy(Entity horse) {
            AbstractCartEntity cart = CartWorldData.get(horse.level()).getCartPulledBy(horse);
            return cart != null && cart.isAlive() && cart.getPulling() == horse ? cart : null;
        }

        static void unhook(Entity horse) {
            AbstractCartEntity cart = pulledBy(horse);
            if (cart != null) {
                cart.setPulling(null);
            }
        }
    }
}
