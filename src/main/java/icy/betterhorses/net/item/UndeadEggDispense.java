package icy.betterhorses.net.item;

import com.mojang.serialization.MapCodec;
import icy.betterhorses.net.IcysBetterHorses;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;

public final class UndeadEggDispense implements DispenseBehavior {

    private static final Identifier ID = Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "undead_spawn_egg");
    static final ResourceKey<List<DispenseBehavior>> KEY = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, ID);
    private static final MapCodec<UndeadEggDispense> CODEC = MapCodec.unit(new UndeadEggDispense());

    private UndeadEggDispense() {}

    public static void register() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, ID, CODEC);
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack) {
        if (!(stack.getItem() instanceof UndeadEggItem egg)) {
            return DispenseResult.failure();
        }
        Direction face = source.state().getValue(DispenserBlock.FACING);
        if (egg.roll(stack, source.level().getRandom()).spawn(source.level(), stack, null, source.pos().relative(face),
                EntitySpawnReason.DISPENSER, face != Direction.UP, false) == null) {
            return DispenseResult.failure();
        }
        stack.shrink(1);
        source.level().gameEvent(null, GameEvent.ENTITY_PLACE, source.pos());
        return DispenseResult.success(stack);
    }

    @Override
    public MapCodec<UndeadEggDispense> codec() {
        return CODEC;
    }
}
