package icy.betterhorses.net;

import icy.betterhorses.net.item.HearthlightBlock;
import icy.betterhorses.net.item.SaddleRackBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, IcysBetterHorses.RESOURCE_NAMESPACE);

    public static final RegistryObject<HearthlightBlock> HEARTHLIGHT = BLOCKS.register("hearthlight", () ->
            new HearthlightBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .noOcclusion()
                    .noLootTable()
                    .lightLevel(state -> 10)));

    public static final RegistryObject<SaddleRackBlock> SADDLE_RACK = BLOCKS.register("saddle_rack", () ->
            new SaddleRackBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private ModBlocks() {}
}
