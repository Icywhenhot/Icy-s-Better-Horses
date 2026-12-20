package icy.betterhorses.net.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class UpgradedSaddleItem extends Item {
    public UpgradedSaddleItem(Properties properties) {
        super(properties);
        DispenserBlock.registerBehavior(this, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                BlockPos front = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                List<AbstractHorse> horses = source.level().getEntitiesOfClass(AbstractHorse.class, new AABB(front),
                        horse -> horse.isSaddleable() && !horse.isSaddled());
                if (horses.isEmpty()) {
                    return super.execute(source, stack);
                }
                horses.getFirst().equipSaddle(stack.split(1), SoundSource.BLOCKS);
                return stack;
            }
        });
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AbstractHorse horse)) return InteractionResult.PASS;
        if (!horse.isTamed() || horse.isBaby() || !horse.isSaddleable() || horse.isSaddled()) {
            return InteractionResult.PASS;
        }

        if (!player.level().isClientSide()) {
            horse.equipSaddle(stack.copyWithCount(1), SoundSource.NEUTRAL);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return player.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
}
