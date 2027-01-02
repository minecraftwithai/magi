package io.github.minecraftwithai.magi.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hangs from the leaves or from the bottom of a block, and grows down. The last one of each is its tip. */
public final class HangingPlantBlock extends Block implements NightGrower {
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    public static final int LONGEST = 5;
    private static final int SLOWNESS = 6;
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape END = box(2, 4, 2, 14, 16, 14);

    public HangingPlantBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TIP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(TIP, !context.getLevel().getBlockState(context.getClickedPos().below()).is(this));
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return above.is(this) || above.is(BlockTags.LEAVES) || above.isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (side == Direction.UP && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return side == Direction.DOWN ? state.setValue(TIP, !other.is(this)) : state;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(TIP);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(SLOWNESS) == 0) {
            growAtNight(level, pos, state);
        }
    }

    @Override
    public void growAtNight(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(TIP) && level.isEmptyBlock(pos.below()) && !level.getBlockState(pos.above(LONGEST - 1)).is(this)) {
            level.setBlockAndUpdate(pos.below(), defaultBlockState());
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(TIP) ? END : SHAPE;
    }
}
