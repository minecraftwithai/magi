package io.github.minecraftwithai.magi.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Grows beside the water, up to three high, as the sugar cane of the game. */
public final class MailReedBlock extends Block implements NightGrower {
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    public static final int TALLEST = 3;
    private static final int SLOWNESS = 12;
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 16, 14);

    public MailReedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TIP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(TIP, !context.getLevel().getBlockState(context.getClickedPos().above()).is(this));
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos ground = pos.below();
        BlockState under = level.getBlockState(ground);
        if (under.is(this)) {
            return true;
        }
        return (under.is(BlockTags.SAND) || under.is(BlockTags.DIRT))
                && Direction.Plane.HORIZONTAL.stream().anyMatch(side -> level.getFluidState(ground.relative(side)).is(FluidTags.WATER));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (!canSurvive(state, level, pos)) {
            // A tick later, as the sugar cane: a tall one falls from the bottom to the top.
            level.scheduleTick(pos, this, 1);
        }
        return side == Direction.UP ? state.setValue(TIP, !other.is(this)) : state;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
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
        if (state.getValue(TIP) && level.isEmptyBlock(pos.above()) && !level.getBlockState(pos.below(TALLEST - 1)).is(this)) {
            level.setBlockAndUpdate(pos.above(), defaultBlockState());
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
