package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.plant.NightGrower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class MagiSaplingBlock extends SaplingBlock implements NightGrower {
    private final boolean likesSand;

    public MagiSaplingBlock(Timber timber, Properties properties) {
        super(timber.grower(), properties);
        likesSand = timber == Timber.COCONUT;
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return likesSand && ground.is(BlockTags.SAND) || super.mayPlaceOn(ground, level, pos);
    }

    @Override
    public void growAtNight(ServerLevel level, BlockPos pos, BlockState state) {
        advanceTree(level, pos, state, level.random);
    }
}
