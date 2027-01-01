package io.github.minecraftwithai.magi.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.minecraftwithai.magi.world.FallenLogFeature.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/** A trunk that fell long ago: it lies on the ground, with some moss over it. */
public final class FallenLogFeature extends Feature<Config> {
    private static final int UPDATE = 2;

    /** @param moss of each block of it, from 0 to 1 */
    public record Config(BlockStateProvider log, IntProvider length, float moss) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(config -> config.group(
                BlockStateProvider.CODEC.fieldOf("log").forGetter(Config::log),
                IntProvider.codec(2, 12).fieldOf("length").forGetter(Config::length),
                Codec.floatRange(0, 1).fieldOf("moss").forGetter(Config::moss)).apply(config, Config::new));
    }

    public FallenLogFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Direction along = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int length = context.config().length().sample(random);
        BlockPos start = context.origin();
        for (int i = 0; i < length; i++) {
            if (!lies(level, start.relative(along, i))) {
                return false;
            }
        }
        BlockState log = context.config().log().getState(random, start);
        if (log.hasProperty(RotatedPillarBlock.AXIS)) {
            log = log.setValue(RotatedPillarBlock.AXIS, along.getAxis());
        }
        for (int i = 0; i < length; i++) {
            BlockPos pos = start.relative(along, i);
            level.setBlock(pos, log, UPDATE);
            // The grass does not live under a trunk.
            if (level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
                level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), UPDATE);
            }
            if (level.isEmptyBlock(pos.above()) && random.nextFloat() < context.config().moss()) {
                level.setBlock(pos.above(), Blocks.MOSS_CARPET.defaultBlockState(), UPDATE);
            }
        }
        return true;
    }

    private static boolean lies(WorldGenLevel level, BlockPos pos) {
        BlockState here = level.getBlockState(pos);
        return (here.isAir() || here.canBeReplaced() && here.getFluidState().isEmpty()) && level.getBlockState(pos.below()).is(BlockTags.DIRT);
    }
}
