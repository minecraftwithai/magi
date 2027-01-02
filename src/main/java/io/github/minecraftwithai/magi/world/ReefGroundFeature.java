package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.MagiWorld;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The ground of the reef, one chunk at a time: sand, and much higher than that of the sea around it, with some islets. Around a
 * place of the mod it stays as deep as it was, and goes down to the ground of a sunken one.
 */
public final class ReefGroundFeature extends Feature<NoneFeatureConfiguration> {
    /** Under the level of the sea: the floor, how much it goes up and down, and the top of an islet. */
    private static final double FLOOR = -9;
    private static final double WAVES = 4;
    private static final double ISLET = 2.4;
    /** Of the noise: where an islet begins, and how fast it goes up. */
    private static final double SHORE = 0.35;
    private static final double SLOPE = 34;
    private static final double WIDE = 70;
    /** Higher than this the ground is of the land, with its grass. */
    private static final int DUNE = 3;
    private static final int SAND = 4;
    private static final int SANDSTONE = 3;
    private static final int HOLLOW = 24;
    private static final int[] RINGS = {5, 10};
    private static final int DEEP_AROUND = 14;

    public ReefGroundFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int minX = context.origin().getX() & ~15;
        int minZ = context.origin().getZ() & ~15;
        int sea = level.getSeaLevel();
        boolean found = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                if (isReef(level, x, z)) {
                    column(level, x, z, sea, context.random());
                    found = true;
                }
            }
        }
        return found;
    }

    private static boolean isReef(WorldGenLevel level, int x, int z) {
        return level.getBiome(new BlockPos(x, level.getSeaLevel(), z)).is(MagiWorld.TIDE_REEF);
    }

    private static void column(WorldGenLevel level, int x, int z, int sea, RandomSource random) {
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        if (floor > sea + DUNE) {
            return;
        }
        ChunkAccess chunk = level.getChunk(x >> 4, z >> 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int around = Lands.floorAround(level, x, z);
        int lowest = Math.min(floor, around);
        for (; floor > lowest; floor--) {
            put(level, chunk, pos.set(x, floor - 1, z), floor <= sea ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        int top = Math.max(floor, (int) Math.round(Mth.lerp(inside(level, x, z), floor, sea + wanted(x, z))));
        int sand = SAND + random.nextInt(2);
        // The heights count the first block over the ground.
        int last = Math.min(floor, top - sand - SANDSTONE) - 1;
        // The game digs under the land beside a place, and leaves a roof over it.
        int deepest = around == Integer.MAX_VALUE ? last : top - HOLLOW;
        for (int y = top - 1; y >= deepest; y--) {
            pos.set(x, y, z);
            BlockState here = level.getBlockState(pos);
            boolean hollow = deepest < last && here.is(Blocks.WATER);
            if (y < floor && !isGround(here) && !hollow || y < last && !hollow) {
                break;
            }
            boolean held = y >= top - sand && level.getBlockState(pos.below()).isSolid() || y > floor;
            BlockState piece = y >= top - sand && held ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
            put(level, chunk, pos, piece);
        }
        SeaPlants.clearLoose(level, x, z, top, sea);
    }

    private static void put(WorldGenLevel level, ChunkAccess chunk, BlockPos pos, BlockState piece) {
        level.setBlock(pos, piece, Block.UPDATE_CLIENTS);
        // The game has already closed these two, and what grows here asks them.
        for (Heightmap.Types type : List.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG)) {
            chunk.getOrCreateHeightmapUnprimed(type).update(pos.getX() & 15, pos.getY(), pos.getZ() & 15, piece);
        }
    }

    private static boolean isGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CLAY) || state.is(Blocks.SANDSTONE);
    }

    /** From the level of the sea. */
    private static double wanted(int x, int z) {
        double waves = Biome.BIOME_INFO_NOISE.getValue(x / 24.0, z / 24.0, false) * WAVES;
        double islet = Biome.BIOME_INFO_NOISE.getValue(x / WIDE + 1000, z / WIDE - 1000, false);
        return Math.min(ISLET, FLOOR + waves + Math.max(0, islet - SHORE) * SLOPE);
    }

    /** From 0, beside another biome or a place of the mod, to 1, well inside the reef. */
    private static double inside(WorldGenLevel level, int x, int z) {
        int in = 0;
        int all = 0;
        for (int ring : RINGS) {
            for (int i = 0; i < 8; i++) {
                double turn = i * Math.PI / 4;
                all++;
                if (isReef(level, x + (int) Math.round(Math.cos(turn) * ring), z + (int) Math.round(Math.sin(turn) * ring))) {
                    in++;
                }
            }
        }
        double share = Math.max(0, (double) in / all * 2 - 1);
        return share * (1 - Lands.nearClearing(level, new BlockPos(x, 0, z), DEEP_AROUND));
    }
}
