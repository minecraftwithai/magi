package io.github.minecraftwithai.magi.triangle;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Crystals grow on its sides, as on that of the amethyst. */
public final class BuddingCrystalBlock extends AmethystBlock {
    private static final int SLOWNESS = 5;

    /** From the smallest to the one that is grown. */
    private final List<Supplier<? extends Block>> sizes;

    public BuddingCrystalBlock(List<Supplier<? extends Block>> sizes, Properties properties) {
        super(properties);
        this.sizes = sizes;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(SLOWNESS) == 0) {
            grow(level, pos, Direction.getRandom(random));
        }
    }

    /** @return if there was place for it */
    public boolean grow(ServerLevel level, BlockPos pos, Direction side) {
        BlockPos at = pos.relative(side);
        BlockState here = level.getBlockState(at);
        int next = -1;
        if (BuddingAmethystBlock.canClusterGrowAtState(here)) {
            next = 0;
        }
        for (int i = 0; i < sizes.size() - 1; i++) {
            if (here.is(sizes.get(i).get()) && here.getValue(AmethystClusterBlock.FACING) == side) {
                next = i + 1;
            }
        }
        if (next < 0) {
            return false;
        }
        level.setBlockAndUpdate(at, sizes.get(next).get().defaultBlockState().setValue(AmethystClusterBlock.FACING, side)
                .setValue(AmethystClusterBlock.WATERLOGGED, here.getFluidState().getType() == Fluids.WATER));
        return true;
    }
}
