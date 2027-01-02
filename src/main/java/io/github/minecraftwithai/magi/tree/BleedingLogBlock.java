package io.github.minecraftwithai.magi.tree;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The log of the blood willow. Where its sap was taken, it comes back after about a day. */
public final class BleedingLogBlock extends StrippableBlock {
    public static final BooleanProperty TAPPED = BooleanProperty.create("tapped");
    /** One in so many random ticks, which come about every 68 seconds. */
    private static final int SLOWNESS = 18;

    private final Supplier<? extends Block> full;

    public BleedingLogBlock(Supplier<? extends Block> stripped, Supplier<? extends Block> full, Properties properties) {
        super(stripped, properties);
        this.full = full;
        registerDefaultState(defaultBlockState().setValue(TAPPED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TAPPED);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(TAPPED);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(SLOWNESS) == 0) {
            fill(state, level, pos);
        }
    }

    public void fill(BlockState state, ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, full.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS)));
    }
}
