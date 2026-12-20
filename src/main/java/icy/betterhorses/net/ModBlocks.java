package icy.betterhorses.net;

import icy.betterhorses.net.item.HearthlightBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {

    public static final HearthlightBlock HEARTHLIGHT = Registry.register(
            BuiltInRegistries.BLOCK,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "hearthlight"),
            new HearthlightBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .noOcclusion()
                    .noLootTable()
                    .lightLevel(state -> 10)));

    public static final icy.betterhorses.net.item.SaddleRackBlock SADDLE_RACK = Registry.register(
            BuiltInRegistries.BLOCK,
            new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "saddle_rack"),
            new icy.betterhorses.net.item.SaddleRackBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));

    public static void register() {}

    private ModBlocks() {}
}
