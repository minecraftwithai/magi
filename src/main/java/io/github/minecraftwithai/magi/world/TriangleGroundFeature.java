package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.MagiWorld;
import java.util.List;
import net.minecraft.core.BlockPos;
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
 * The ground of the Triangle, one chunk at a time: deep and grey, of gravel, sand and dark stone, with a rock that comes out of the
 * water here and there. Where its ship is, the ground is flat.
 */
public final class TriangleGroundFeature extends Feature<NoneFeatureConfiguration> {
    /** Under the level of the sea. The ship counts on it. */
    static final int FLOOR = -34;
    private static final double WAVES = 4;
    private static final double TOP = 3.4;
    /** Of the noise: where a rock begins, and how fast it goes up. */
    private static final double SHORE = 0.66;
    private static final double SLOPE = 210;
    private static final double WIDE = 60;
    private static final int FLAT_AROUND = 20;
    /** Under the ground nothing is hollow until here. */
    private static final int THICK = 5;
    private static final int[] RINGS = {5, 10};

    public TriangleGroundFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int minX = context.origin().getX() & ~15;
        int minZ = context.origin().getZ() & ~15;
        boolean found = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                if (isTriangle(level, x, z)) {
                    column(level, x, z, context.random());
                    found = true;
                }
            }
        }
        return found;
    }

    private static boolean isTriangle(WorldGenLevel level, int x, int z) {
        return level.getBiome(new BlockPos(x, level.getSeaLevel(), z)).is(MagiWorld.BERMUDA_TRIANGLE);
    }

    private static void column(WorldGenLevel level, int x, int z, RandomSource random) {
        int sea = level.getSeaLevel();
        ChunkAccess chunk = level.getChunk(x >> 4, z >> 4);
        // The heights count the first block over the ground.
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        int top = (int) Math.round(Mth.lerp(inside(level, x, z), floor, sea + wanted(level, x, z)));
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = floor - 1; y >= top; y--) {
            put(level, chunk, pos.set(x, y, z), y < sea ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        boolean rock = top > sea + FLOOR + WAVES * 2;
        for (int y = top - 1; y >= Math.min(floor, top) - THICK; y--) {
            pos.set(x, y, z);
            BlockState here = level.getBlockState(pos);
            if (y >= top - 3 || y >= floor || !here.isSolid()) {
                put(level, chunk, pos, rock ? rock(random) : y >= top - 3 ? ground(x, z, random) : y < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState());
            }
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

    /** In stains, and none of them falls: what is under it is there. */
    static BlockState ground(int x, int z, RandomSource random) {
        double stain = Biome.BIOME_INFO_NOISE.getValue(x / 17.0 + 300, z / 17.0 - 700, false) + random.nextDouble() * 0.3 - 0.15;
        if (stain > 0.45) {
            return Blocks.SAND.defaultBlockState();
        }
        return (stain > -0.35 ? Blocks.GRAVEL : random.nextInt(3) == 0 ? Blocks.TUFF : random.nextBoolean() ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState();
    }

    /** Of what comes out of the water. */
    static BlockState rock(RandomSource random) {
        int which = random.nextInt(10);
        return (which < 5 ? Blocks.DEEPSLATE : which < 8 ? Blocks.COBBLED_DEEPSLATE : which < 9 ? Blocks.TUFF : Blocks.SMOOTH_BASALT).defaultBlockState();
    }

    /** From the level of the sea. */
    private static double wanted(WorldGenLevel level, int x, int z) {
        double free = 1 - Lands.nearClearing(level, new BlockPos(x, 0, z), FLAT_AROUND);
        double waves = Biome.BIOME_INFO_NOISE.getValue(x / 30.0, z / 30.0, false) * WAVES;
        double rock = Biome.BIOME_INFO_NOISE.getValue(x / WIDE - 2000, z / WIDE + 2000, false);
        return Math.min(TOP, FLOOR + (waves + Math.max(0, rock - SHORE) * SLOPE) * free);
    }

    /** From 0, beside another biome, to 1, well inside. */
    private static double inside(WorldGenLevel level, int x, int z) {
        int in = 0;
        int all = 0;
        for (int ring : RINGS) {
            for (int i = 0; i < 8; i++) {
                double turn = i * Math.PI / 4;
                all++;
                if (isTriangle(level, x + (int) Math.round(Math.cos(turn) * ring), z + (int) Math.round(Math.sin(turn) * ring))) {
                    in++;
                }
            }
        }
        return Math.max(0, (double) in / all * 2 - 1);
    }
}
