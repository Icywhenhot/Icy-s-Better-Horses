package icy.betterhorses.net.client;

import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class HatIcons {

    public static final ModelResourceLocation COWBOY_HAT = icon("cowboy_hat_icon");
    public static final ModelResourceLocation COWBOY_HAT_DYED = icon("cowboy_hat_icon_dyed");
    public static final ModelResourceLocation SOMBRERO = icon("sombrero_icon");

    private HatIcons() {
    }

    private static ModelResourceLocation icon(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "item/" + name));
    }

    public static BakedModel swap(ItemStack stack, BakedModel model) {
        ModelResourceLocation id = stack.is(ModItems.COWBOY_HAT) ? stack.has(DataComponents.DYED_COLOR) ? COWBOY_HAT_DYED : COWBOY_HAT : stack.is(ModItems.SOMBRERO) ? SOMBRERO : null;
        return id == null ? model : Minecraft.getInstance().getModelManager().getModel(id);
    }
}
