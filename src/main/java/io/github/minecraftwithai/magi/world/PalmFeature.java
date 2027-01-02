package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.tree.HangingCoconutBlock;
import io.github.minecraftwithai.magi.tree.PalmFrondBlock;
import io.github.minecraftwithai.magi.tree.PalmTrunkBlock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A coconut palm, with the trunk crooked to any side. */
public final class PalmFeature extends Feature<NoneFeatureConfiguration> {
    private static final int UPDATE = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE;
    /** How far, in pixels, each piece of the trunk is from the foot. The last one is in the middle of a block again. */
    private static final List<int[]> BENDS = List.of(new int[] {0, 3, 8, 13, 16}, new int[] {0, 1, 4, 9, 14, 16}, new int[] {0, 1, 3, 7, 11, 15, 16},
            new int[] {0, 0, 2, 5, 9, 13, 16, 16});
    private static final int PIXELS = 16;
    private static final int COCONUTS = 3;
    /** With less than these leaves it would not look like a palm. */
    private static final int LEAVES = 5;

    public PalmFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos foot = context.origin();
        BlockState ground = level.getBlockState(foot.below());
        if (!ground.is(BlockTags.SAND) && !ground.is(BlockTags.DIRT)) {
            return false;
        }
        RandomSource random = context.random();
        for (int[] bend : Util.toShuffledList(BENDS.stream(), random)) {
            for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
                if (grow(level, foot, bend, side, random)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean grow(WorldGenLevel level, BlockPos foot, int[] bend, Direction side, RandomSource random) {
        BlockState piece = MagiWoods.COCONUT_TRUNK.get().defaultBlockState().setValue(PalmTrunkBlock.FACING, side);
        Map<BlockPos, BlockState> trunk = new LinkedHashMap<>();
        BlockPos top = foot;
        for (int y = 0; y < bend.length; y++) {
            int far = bend[y] + PalmTrunkBlock.MIDDLE;
            top = foot.above(y).relative(side, far / PIXELS);
            trunk.put(top, piece.setValue(PalmTrunkBlock.SHIFT, far % PIXELS).setValue(PalmTrunkBlock.FOOT, y == 0));
        }
        BlockPos crown = top.above();
        if (!isFree(level, crown) || !trunk.keySet().stream().allMatch(pos -> isFree(level, pos))) {
            return false;
        }
        Map<BlockPos, BlockState> leaves = new LinkedHashMap<>();
        for (int turn = 0; turn < PalmFrondBlock.TURNS; turn++) {
            BlockPos leaf = PalmFrondBlock.from(crown, turn);
            if (isFree(level, leaf)) {
                leaves.put(leaf, MagiWoods.COCONUT_FROND.get().defaultBlockState().setValue(PalmFrondBlock.TURN, turn));
            }
        }
        if (leaves.size() < LEAVES) {
            return false;
        }
        trunk.forEach((pos, state) -> level.setBlock(pos, state, UPDATE));
        level.setBlock(crown, MagiWoods.COCONUT_CROWN.get().defaultBlockState(), UPDATE);
        leaves.forEach((pos, state) -> level.setBlock(pos, state, UPDATE));
        for (Direction beside : Direction.Plane.HORIZONTAL.shuffledCopy(random).subList(0, COCONUTS)) {
            BlockPos pos = top.relative(beside);
            if (isFree(level, pos)) {
                level.setBlock(pos, MagiWoods.HANGING_COCONUT.get().defaultBlockState().setValue(HangingCoconutBlock.FACING, beside.getOpposite())
                        .setValue(HangingCoconutBlock.AGE, random.nextInt(4) == 0 ? 1 : HangingCoconutBlock.RIPE), UPDATE);
            }
        }
        return true;
    }

    private static boolean isFree(WorldGenLevel level, BlockPos pos) {
        BlockState here = level.getBlockState(pos);
        return !level.isOutsideBuildHeight(pos) && (here.isAir() || here.is(BlockTags.LEAVES) || here.canBeReplaced() && here.getFluidState().isEmpty());
    }
}
