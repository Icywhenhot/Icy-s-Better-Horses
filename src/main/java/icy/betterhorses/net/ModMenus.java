package icy.betterhorses.net;

import icy.betterhorses.net.inventory.CartMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class ModMenus {

    public static final MenuType<CartMenu> CART = IMenuTypeExtension.create(
            (containerId, inventory, buf) -> new CartMenu(containerId, inventory, CartMenu.Opening.CODEC.decode(buf)));

    private ModMenus() {}

    public static void init() {}

    public static void register(RegisterEvent event) {
        event.register(
                Registries.MENU,
                Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "cart"),
                () -> CART);
    }
}
