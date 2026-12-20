package icy.betterhorses.net.inventory;

import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;

public class CoachCraftingMenu extends CraftingMenu {

    private static final double REACH_SQR = 12.0D * 12.0D;

    private final HorseCartEntity cart;

    public CoachCraftingMenu(int containerId, Inventory inventory, HorseCartEntity cart) {
        super(containerId, inventory, ContainerLevelAccess.create(cart.level(), cart.blockPosition()));
        this.cart = cart;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.cart.isAlive() && this.cart.fitted(HorseCartEntity.FIT_CRAFTING)
                && player.distanceToSqr(this.cart) < REACH_SQR;
    }
}
