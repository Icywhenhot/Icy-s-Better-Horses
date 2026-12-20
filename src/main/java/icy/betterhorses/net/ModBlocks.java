package icy.betterhorses.net;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {

    public static final icy.betterhorses.net.item.HearthlightBlock HEARTHLIGHT =
            new icy.betterhorses.net.item.HearthlightBlock(BlockBehaviour.Properties.of()
                    .noCollission().noOcclusion().replaceable().noLootTable().lightLevel(state -> 10));

    public static final icy.betterhorses.net.item.SaddleRackBlock SADDLE_RACK =
            new icy.betterhorses.net.item.SaddleRackBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava());

    public static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            helper.register(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "hearthlight"), HEARTHLIGHT);
            helper.register(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "saddle_rack"), SADDLE_RACK);
        });
    }

    private ModBlocks() {}
}
