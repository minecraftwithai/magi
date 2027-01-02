package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.plant.NightGrower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class MagiSaplingBlock extends SaplingBlock implements NightGrower {
    public MagiSaplingBlock(Timber timber, Properties properties) {
        super(timber.grower(), properties);
    }

    @Override
    public void growAtNight(ServerLevel level, BlockPos pos, BlockState state) {
        advanceTree(level, pos, state, level.random);
    }
}
