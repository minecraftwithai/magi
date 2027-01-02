package io.github.minecraftwithai.magi.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** A thin piece of a tree: it joins the others of its kind, the trunk they came from, and the block it was put against. */
public final class BranchBlock extends PipeBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final float HALF = 2 / 16f;

    private final TagKey<Block> trunk;

    public BranchBlock(TagKey<Block> trunk, Properties properties) {
        super(HALF, properties);
        this.trunk = trunk;
        BlockState state = defaultBlockState().setValue(WATERLOGGED, false);
        for (Direction side : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, WATERLOGGED);
    }

    public boolean joins(BlockState other) {
        return other.is(this) || other.is(trunk);
    }

    /** With an end to each side that has something of its tree. */
    public BlockState among(BlockGetter level, BlockPos pos) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), joins(level.getBlockState(pos.relative(side))));
        }
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction against = context.getClickedFace().getOpposite();
        BlockState state = among(level, pos).setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        return level.getBlockState(pos.relative(against)).isFaceSturdy(level, pos.relative(against), against.getOpposite())
                ? state.setValue(PROPERTY_BY_DIRECTION.get(against), true) : state;
    }

    /** What it was put against is not of its tree, and holds it for as long as it is there. */
    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        BooleanProperty end = PROPERTY_BY_DIRECTION.get(side);
        return state.setValue(end, joins(other) || state.getValue(end) && other.isFaceSturdy(level, otherPos, side.getOpposite()));
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation turn) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(PROPERTY_BY_DIRECTION.get(turn.rotate(side)), state.getValue(PROPERTY_BY_DIRECTION.get(side)));
        }
        return turned;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(PROPERTY_BY_DIRECTION.get(mirror.mirror(side)), state.getValue(PROPERTY_BY_DIRECTION.get(side)));
        }
        return turned;
    }
}
