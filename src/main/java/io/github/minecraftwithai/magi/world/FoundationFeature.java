package io.github.minecraftwithai.magi.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** The caves are dug without knowing what will stand over them: this gives the clearings their ground back. */
public final class FoundationFeature extends Feature<NoneFeatureConfiguration> {
    private static final int UPDATE = 2;
    private static final int DEEPEST = 24;
    private static final int DIRT = 3;

    public FoundationFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        boolean any = false;
        for (BoundingBox box : Lands.clearings(level, context.origin())) {
            for (int x = Math.max(box.minX(), chunk.getMinBlockX()); x <= Math.min(box.maxX(), chunk.getMaxBlockX()); x++) {
                for (int z = Math.max(box.minZ(), chunk.getMinBlockZ()); z <= Math.min(box.maxZ(), chunk.getMaxBlockZ()); z++) {
                    any |= hold(level, new BlockPos(x, box.minY(), z));
                }
            }
        }
        return any;
    }

    private static boolean hold(WorldGenLevel level, BlockPos floor) {
        // A path and the water of a pond also need it, but not a flower.
        if (level.getBlockState(floor).getCollisionShape(level, floor).isEmpty() && level.getFluidState(floor).isEmpty()) {
            return false;
        }
        MutableBlockPos pos = floor.mutable().move(Direction.DOWN);
        int deep = 0;
        for (; deep < DEEPEST && !level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP); deep++, pos.move(Direction.DOWN)) {
            BlockState fill = deep < DIRT ? Blocks.DIRT.defaultBlockState() : pos.getY() < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState();
            level.setBlock(pos, fill, UPDATE);
        }
        return deep > 0;
    }
}
