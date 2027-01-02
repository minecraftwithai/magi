package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.plant.NightGrower;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The top of a palm, where the leaves come out of. It falls with the trunk, and the leaves fall with it. */
public final class PalmCrownBlock extends Block implements NightGrower, PalmPart {
    private static final int SLOWNESS = 20;
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 10, 13);

    public PalmCrownBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return PalmTrunkBlock.isStraight(level.getBlockState(pos.below()));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState after, boolean moved) {
        if (!after.is(this)) {
            for (int turn = 0; turn < PalmFrondBlock.TURNS; turn++) {
                BlockPos frond = PalmFrondBlock.from(pos, turn);
                BlockState there = level.getBlockState(frond);
                if (there.getBlock() instanceof PalmFrondBlock && there.getValue(PalmFrondBlock.TURN) == turn) {
                    level.destroyBlock(frond, true);
                }
            }
        }
        super.onRemove(state, level, pos, after, moved);
    }

    /** Other coconuts grow where there were some. */
    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(SLOWNESS) == 0) {
            growAtNight(level, pos, state);
        }
    }

    @Override
    public void growAtNight(ServerLevel level, BlockPos pos, BlockState state) {
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
        BlockPos beside = pos.below().relative(side);
        BlockState coconut = MagiWoods.HANGING_COCONUT.get().defaultBlockState().setValue(HangingCoconutBlock.FACING, side.getOpposite());
        if (level.isEmptyBlock(beside) && coconut.canSurvive(level, beside)) {
            level.setBlockAndUpdate(beside, coconut);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(MagiWoods.SETS.get(Timber.COCONUT).sapling().get());
    }
}
