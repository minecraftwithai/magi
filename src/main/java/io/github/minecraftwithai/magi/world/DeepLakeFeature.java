package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.beast.LakeMonster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A large and deep lake, with a sunken boat at the bottom and the monster that guards it. Only where the land is almost flat. */
public final class DeepLakeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int UPDATE = 2;
    /** The land can only be changed up to one chunk away. */
    private static final int WIDEST = 14;
    private static final int DEEPEST = 10;
    private static final int UNEVEN = 4;
    /** How much of it, from its side to its middle, is the way down to the water. */
    private static final float SHORE = 0.3f;

    public DeepLakeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        // From the middle of the chunk it reaches the same to all sides.
        BlockPos middle = new BlockPos((context.origin().getX() & ~15) + 8, 0, (context.origin().getZ() & ~15) + 8);
        if (Lands.isInClearing(level, middle, 16)) {
            return false;
        }
        float[] waves = {random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, 1.5f + random.nextFloat(), 1 + random.nextFloat()};
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = -WIDEST; x <= WIDEST; x++) {
            for (int z = -WIDEST; z <= WIDEST; z++) {
                if (inside(x, z, waves) > 0) {
                    BlockPos top = new BlockPos(middle.getX() + x, ground(level, middle.getX() + x, middle.getZ() + z), middle.getZ() + z);
                    if (!level.getFluidState(top).isEmpty()) {
                        return false;
                    }
                    lowest = Math.min(lowest, top.getY());
                    highest = Math.max(highest, top.getY());
                }
            }
        }
        if (highest - lowest > UNEVEN) {
            return false;
        }
        int surface = lowest;
        for (int x = -WIDEST; x <= WIDEST; x++) {
            for (int z = -WIDEST; z <= WIDEST; z++) {
                float deep = inside(x, z, waves);
                int over = ground(level, middle.getX() + x, middle.getZ() + z) - surface;
                if (deep > 0 && over > 0 && deep < SHORE && over * (1 - deep / SHORE) >= 0.5f) {
                    lower(level, new BlockPos(middle.getX() + x, surface + over, middle.getZ() + z), surface + Math.round(over * (1 - deep / SHORE)));
                } else if (deep > 0) {
                    dig(level, random, middle.getX() + x, middle.getZ() + z, surface, 1 + Math.round((DEEPEST - 1) * Mth.sqrt(Math.min(1, deep * 1.3f))));
                }
            }
        }
        SunkenBoat.place(level, random, middle.atY(surface - DEEPEST + 1));
        LakeMonster monster = MagiEntities.LAKE_MONSTER.get().create(level.getLevel());
        monster.moveTo(middle.getX() + 0.5, surface - 5.5, middle.getZ() + 0.5, random.nextFloat() * 360, 0);
        monster.finalizeSpawn(level, level.getCurrentDifficultyAt(monster.blockPosition()), MobSpawnType.STRUCTURE, null, null);
        level.addFreshEntityWithPassengers(monster);
        return true;
    }

    /** 1 in the middle of it, 0 at its side and less than that outside. */
    private static float inside(int x, int z, float[] waves) {
        double turn = Mth.atan2(z, x);
        double far = WIDEST - 2.6 + Math.sin(turn * 2 + waves[0]) * waves[2] * 0.6 + Math.sin(turn * 3 + waves[1]) * waves[3] * 0.5;
        return (float) (1 - Math.sqrt(x * x + z * z) / far);
    }

    private static int ground(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
    }

    private static void dig(WorldGenLevel level, RandomSource random, int x, int z, int surface, int deep) {
        MutableBlockPos pos = new MutableBlockPos(x, ground(level, x, z), z);
        for (; pos.getY() > surface; pos.move(Direction.DOWN)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE);
        }
        for (int i = 0; i < deep; i++, pos.move(Direction.DOWN)) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), UPDATE);
            if (i == 0) {
                // The land under a cliff is not always there.
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    hold(level, pos.relative(side), deep);
                }
            }
        }
        BlockState bottom = switch (random.nextInt(6)) {
            case 0 -> Blocks.CLAY.defaultBlockState();
            case 1 -> Blocks.MOSS_BLOCK.defaultBlockState();
            case 2 -> Blocks.DIRT.defaultBlockState();
            default -> Blocks.GRAVEL.defaultBlockState();
        };
        level.setBlock(pos, bottom, UPDATE);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), UPDATE);
    }

    private static void lower(WorldGenLevel level, BlockPos top, int height) {
        BlockState grass = level.getBlockState(top);
        MutableBlockPos pos = top.mutable();
        for (; pos.getY() > height; pos.move(Direction.DOWN)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE);
        }
        level.setBlock(pos, grass, UPDATE);
    }

    /** What would let the water out is closed; later this may also become water. */
    private static void hold(WorldGenLevel level, BlockPos from, int deep) {
        for (int i = 0; i <= deep; i++) {
            BlockPos pos = from.below(i);
            BlockState there = level.getBlockState(pos);
            if (!there.is(Blocks.WATER) && !there.canOcclude()) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), UPDATE);
            }
        }
    }
}
