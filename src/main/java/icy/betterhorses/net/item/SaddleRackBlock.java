package icy.betterhorses.net.item;

import com.mojang.serialization.MapCodec;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.Wrangler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class SaddleRackBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SaddleRackBlock> CODEC = simpleCodec(SaddleRackBlock::new);
    public static final BooleanProperty WALL = BooleanProperty.create("wall");
    public static final EnumProperty<Hung> SADDLE = EnumProperty.create("saddle", Hung.class);

    private static final VoxelShape STANDING = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final Map<Direction, VoxelShape> MOUNTED = Map.of(
            Direction.NORTH, Block.box(2.0D, 4.0D, 1.0D, 14.0D, 16.0D, 16.0D),
            Direction.SOUTH, Block.box(2.0D, 4.0D, 0.0D, 14.0D, 16.0D, 15.0D),
            Direction.WEST, Block.box(1.0D, 4.0D, 2.0D, 16.0D, 16.0D, 14.0D),
            Direction.EAST, Block.box(0.0D, 4.0D, 2.0D, 15.0D, 16.0D, 14.0D));

    public enum Hung implements StringRepresentable {
        NONE("none"), REGULAR("regular"), UPGRADED("upgraded");

        private final String id;

        Hung(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        Item item() {
            return this == UPGRADED ? ModItems.UPGRADED_SADDLE : Items.SADDLE;
        }
    }

    public SaddleRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WALL, false).setValue(SADDLE, Hung.NONE));
    }

    @Override
    public MapCodec<SaddleRackBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WALL, SADDLE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(WALL) ? MOUNTED.get(state.getValue(FACING)) : STANDING;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        if (face.getAxis().isHorizontal()) {
            BlockState wall = defaultBlockState().setValue(WALL, true).setValue(FACING, face);
            if (wall.canSurvive(level, pos)) {
                return wall;
            }
        }
        BlockState standing = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        return standing.canSurvive(level, pos) ? standing : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(WALL)) {
            Direction facing = state.getValue(FACING);
            BlockPos behind = pos.relative(facing.getOpposite());
            return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
        }
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction toNeighbour, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        Direction support = state.getValue(WALL) ? state.getValue(FACING).getOpposite() : Direction.DOWN;
        return toNeighbour == support && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!next.is(this) && level instanceof ServerLevel server) {
            Wrangler.rackRemoved(server, pos);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        Hung hung = stack.is(ModItems.UPGRADED_SADDLE) ? Hung.UPGRADED : stack.is(Items.SADDLE) ? Hung.REGULAR : Hung.NONE;
        if (hung == Hung.NONE || state.getValue(SADDLE) != Hung.NONE || !stack.getComponentsPatch().isEmpty()) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(SADDLE, hung));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.HORSE_SADDLE, SoundSource.BLOCKS, 0.8F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Hung hung = state.getValue(SADDLE);
        if (hung == Hung.NONE) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(SADDLE, Hung.NONE));
            ItemStack saddle = new ItemStack(hung.item());
            if (!player.getInventory().add(saddle)) {
                player.drop(saddle, false);
            }
            level.playSound(null, pos, SoundEvents.HORSE_SADDLE, SoundSource.BLOCKS, 0.6F, 0.8F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.SUCCESS;
    }
}
