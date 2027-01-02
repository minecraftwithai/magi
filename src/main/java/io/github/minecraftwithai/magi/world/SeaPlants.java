package io.github.minecraftwithai.magi.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A chunk beside, made before this one, may have planted here: when the ground goes down, what grew on it goes too. */
public final class SeaPlants {
    private SeaPlants() {
    }

    /** From the bottom to the top, because each part of a plant holds the next one. */
    public static void clearLoose(WorldGenLevel level, int x, int z, int from, int to) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = from; y <= to; y++) {
            BlockState here = level.getBlockState(pos.set(x, y, z));
            if (!here.is(Blocks.WATER) && here.getFluidState().is(FluidTags.WATER) && here.getCollisionShape(level, pos).isEmpty() && !here.canSurvive(level, pos)) {
                level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }
}
