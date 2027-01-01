package io.github.minecraftwithai.magi.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** A plant that goes one stage ahead for each night in the light of a green campfire. */
public interface NightGrower {
    void growAtNight(ServerLevel level, BlockPos pos, BlockState state);
}
