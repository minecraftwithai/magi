package io.github.minecraftwithai.magi.haunted;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Looks at who put it there. */
public final class GravestoneBlock extends HorizontalDirectionalBlock {
    private static final int WIDTH = 16;

    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    /** @param boxes as it looks to the north, each one from where to where */
    public GravestoneBlock(Properties properties, double[]... boxes) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
        for (Direction side : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            for (double[] box : boxes) {
                shape = Shapes.or(shape, turned(side, box));
            }
            shapes.put(side, shape);
        }
    }

    private static VoxelShape turned(Direction side, double[] b) {
        return switch (side) {
            case EAST -> box(WIDTH - b[5], b[1], b[0], WIDTH - b[2], b[4], b[3]);
            case SOUTH -> box(WIDTH - b[3], b[1], WIDTH - b[5], WIDTH - b[0], b[4], WIDTH - b[2]);
            case WEST -> box(b[2], b[1], WIDTH - b[3], b[5], b[4], WIDTH - b[0]);
            default -> box(b[0], b[1], b[2], b[3], b[4], b[5]);
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }
}
