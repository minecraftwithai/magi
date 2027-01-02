package io.github.minecraftwithai.magi.triangle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** One of its two halves. Each one looks to the other. */
public final class HammockBlock extends SeaPieceBlock {
    public HammockBlock(Properties properties) {
        super(box(1.5, 6, 0, 14.5, 10, 16), properties);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction side = context.getHorizontalDirection();
        BlockPos other = context.getClickedPos().relative(side);
        boolean fits = context.getLevel().getBlockState(other).canBeReplaced(context) && context.getLevel().getWorldBorder().isWithinBounds(other);
        return fits ? defaultBlockState().setValue(FACING, side).setValue(WATERLOGGED, isWet(context, context.getClickedPos())) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity who, ItemStack stack) {
        if (!level.isClientSide) {
            Direction side = state.getValue(FACING);
            BlockPos other = pos.relative(side);
            level.setBlock(other, state.setValue(FACING, side.getOpposite()).setValue(WATERLOGGED, level.isWaterAt(other)), UPDATE_ALL);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        boolean alone = side == state.getValue(FACING) && !(other.is(this) && other.getValue(FACING) == side.getOpposite());
        BlockState left = state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        return alone ? left : super.updateShape(state, side, other, level, pos, otherPos);
    }
}
