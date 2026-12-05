package icy.betterhorses.net;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.fabricmc.loader.api.FabricLoader;
import net.satisfy.farm_and_charm.core.entity.AbstractCartEntity;
import net.satisfy.farm_and_charm.core.entity.ai.ApproachFeedingTroughGoal;
import net.satisfy.farm_and_charm.core.entity.ai.ApproachWaterTroughGoal;
import net.satisfy.farm_and_charm.core.util.CartWorldData;

public final class BhFarmCharm {

    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("farm_and_charm");

    private BhFarmCharm() {}

    public static boolean hitched(AbstractHorse horse) {
        return LOADED && !horse.level().isClientSide() && Carts.pulledBy(horse) != null;
    }

    public static void tick(AbstractHorse horse, IHorseData data) {
        if (LOADED && data.bh_hasCartGear() && !horse.level().isClientSide()) {
            Carts.unhook(horse);
        }
    }

    public static boolean isTroughGoal(MoveToBlockGoal goal) {
        return LOADED && Carts.isTroughGoal(goal);
    }

    private static final class Carts {
        static boolean isTroughGoal(MoveToBlockGoal goal) {
            return goal instanceof ApproachFeedingTroughGoal || goal instanceof ApproachWaterTroughGoal;
        }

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
