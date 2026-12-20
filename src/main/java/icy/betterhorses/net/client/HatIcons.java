package icy.betterhorses.net.client;

import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class HatIcons {

    public static final ResourceLocation COWBOY_HAT = icon("cowboy_hat_icon");
    public static final ResourceLocation SOMBRERO = icon("sombrero_icon");

    private HatIcons() {
    }

    private static ResourceLocation icon(String name) {
        return ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "item/" + name);
    }

    public static BakedModel swap(ItemStack stack, BakedModel model) {
        ResourceLocation id = stack.is(ModItems.COWBOY_HAT) ? COWBOY_HAT : stack.is(ModItems.SOMBRERO) ? SOMBRERO : null;
        return id == null ? model : Minecraft.getInstance().getModelManager().getModel(id);
    }
}
