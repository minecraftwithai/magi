package io.github.minecraftwithai.magi.tree;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A piece of a thin trunk that is crooked: each one is some pixels to a side of the one below. */
public final class PalmTrunkBlock extends HorizontalDirectionalBlock implements PalmPart {
    /** In pixels, towards where it faces. In the {@link #MIDDLE} it is in the middle of the block. */
    public static final IntegerProperty SHIFT = IntegerProperty.create("shift", 0, 15);
    /** The lowest one, which is thicker. */
    public static final BooleanProperty FOOT = BooleanProperty.create("foot");
    public static final int MIDDLE = 8;
    private static final VoxelShape FOOT_SHAPE = Shapes.or(box(1, 0, 1, 15, 12, 15), box(3, 12, 3, 13, 16, 13));
    private static final Map<Direction, VoxelShape[]> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            VoxelShape[] shapes = new VoxelShape[16];
            for (int shift = 0; shift < shapes.length; shift++) {
                double x = side.getStepX() * (shift - MIDDLE);
                double z = side.getStepZ() * (shift - MIDDLE);
                shapes[shift] = box(3 + x, 0, 3 + z, 13 + x, 16, 13 + z);
            }
            SHAPES.put(side, shapes);
        }
    }

    private final Supplier<? extends ItemLike> log;

    public PalmTrunkBlock(Supplier<? extends ItemLike> log, Properties properties) {
        super(properties);
        this.log = log;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SHIFT, MIDDLE).setValue(FOOT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHIFT, FOOT);
    }

    /** Whether what stands over it, or hangs beside it, finds it in the middle of its block. */
    static boolean isStraight(BlockState state) {
        return state.getBlock() instanceof PalmTrunkBlock && state.getValue(SHIFT) == MIDDLE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FOOT) ? FOOT_SHAPE : SHAPES.get(state.getValue(FACING))[state.getValue(SHIFT)];
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(log.get());
    }
}
