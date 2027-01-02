package io.github.minecraftwithai.magi.world.trench;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.world.SeaPlants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** The trench itself, with its caves, and the islet. Each chunk makes its own part of it. */
public final class TrenchPiece extends StructurePiece {
    private static final BlockPos FROM = new BlockPos(-46, TrenchShape.BOTTOM - 5, -66);
    private static final BlockPos TO = new BlockPos(54, TrenchBlocks.SEA + 6, 72);
    private static final BlockPos OPEN_FROM = new BlockPos(-24, 0, -55);
    private static final BlockPos OPEN_TO = new BlockPos(54, 1, 24);

    private final Turned place;
    private final long seed;
    private final TrenchShape shape;
    private final TrenchBlocks blocks;

    TrenchPiece(Turned place, long seed) {
        super(MagiWorld.TRENCH_PIECE.get(), 0, place.box(FROM, TO));
        this.place = place;
        this.seed = seed;
        shape = new TrenchShape(seed);
        blocks = new TrenchBlocks(shape);
    }

    public TrenchPiece(CompoundTag tag) {
        super(MagiWorld.TRENCH_PIECE.get(), tag);
        place = Turned.read(tag);
        seed = tag.getLong("Seed");
        shape = new TrenchShape(seed);
        blocks = new TrenchBlocks(shape);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        place.write(tag);
        tag.putLong("Seed", seed);
    }

    /** What of it is seen from above. The caves are under the common floor of the sea. */
    public BoundingBox opening() {
        return place.box(OPEN_FROM, OPEN_TO);
    }

    /** @param here from the middle of the trench, with the height 0 over the floor of the sea */
    public BlockPos toWorld(BlockPos here) {
        return place.toWorld(here);
    }

    public boolean isWater(BlockPos here) {
        return shape.isWater(here.getX(), here.getY(), here.getZ());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos at, BlockPos pivot) {
        land(level, at);
        for (BlockPos pos : BlockPos.betweenClosed(Math.max(chunk.minX(), boundingBox.minX()), boundingBox.minY(), Math.max(chunk.minZ(), boundingBox.minZ()),
                Math.min(chunk.maxX(), boundingBox.maxX()), boundingBox.maxY(), Math.min(chunk.maxZ(), boundingBox.maxZ()))) {
            BlockPos here = place.fromWorld(pos);
            BlockState piece = blocks.at(here.getX(), here.getY(), here.getZ());
            if (piece != null) {
                level.setBlock(pos, piece.rotate(level, pos, place.turn()), Block.UPDATE_CLIENTS);
                if (!piece.canOcclude()) {
                    drop(level, pos, chunk);
                }
            }
        }
        for (int x = Math.max(chunk.minX(), boundingBox.minX()); x <= Math.min(chunk.maxX(), boundingBox.maxX()); x++) {
            for (int z = Math.max(chunk.minZ(), boundingBox.minZ()); z <= Math.min(chunk.maxZ(), boundingBox.maxZ()); z++) {
                SeaPlants.clearLoose(level, x, z, boundingBox.minY(), level.getSeaLevel());
            }
        }
        settle(level, chunk, MagiEntities.WATER_DRAGON.get(), new BlockPos(0, TrenchShape.BOTTOM + 2, TrenchShape.NEST_Z), 0);
        settle(level, chunk, MagiEntities.MOTHER_OF_TIDES.get(), new BlockPos(0, TrenchShape.BOTTOM + 3, TrenchBlocks.REST_Z), 180);
        settle(level, chunk, MagiEntities.TRENCH_LEVIATHAN.get(), new BlockPos(-20, TrenchShape.DEN + 3, 0), -90);
    }

    /** In the chunk beside, already made, something may have grown on what was dug here. */
    private static void drop(WorldGenLevel level, BlockPos pos, BoundingBox chunk) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos other = pos.relative(side);
            if (!chunk.isInside(other) && !level.getBlockState(other).canSurvive(level, other)) {
                level.setBlock(other, level.getFluidState(other).createLegacyBlock(), Block.UPDATE_CLIENTS);
            }
        }
    }

    /** Down there it is the same land as over it, and not that of the caves around. */
    private void land(WorldGenLevel level, ChunkPos at) {
        Holder<Biome> triangle = level.registryAccess().registryOrThrow(Registries.BIOME).getHolder(MagiWorld.BERMUDA_TRIANGLE).orElse(null);
        if (triangle == null) {
            return;
        }
        ChunkAccess chunk = level.getChunk(at.x, at.z);
        BiomeResolver lands = (x, y, z, climate) -> {
            BlockPos here = place.fromWorld(new BlockPos(QuartPos.toBlock(x) + 2, QuartPos.toBlock(y) + 2, QuartPos.toBlock(z) + 2));
            boolean in = here.getY() < 0 && here.getY() > TrenchShape.BOTTOM - 6 && shape.rock(here.getX(), here.getY(), here.getZ()) < TrenchShape.SHELL + 2;
            return in ? triangle : chunk.getNoiseBiome(x, y, z);
        };
        chunk.fillBiomesFromNoise(lands, Climate.empty());
    }

    private void settle(WorldGenLevel level, BoundingBox chunk, EntityType<? extends Guardian> type, BlockPos here, float yaw) {
        BlockPos home = place.toWorld(here);
        Guardian guardian = chunk.isInside(home) ? type.create(level.getLevel()) : null;
        if (guardian != null) {
            guardian.moveTo(home, yaw + place.yaw(), 0);
            guardian.setYBodyRot(guardian.getYRot());
            guardian.setYHeadRot(guardian.getYRot());
            guardian.finalizeSpawn(level, level.getCurrentDifficultyAt(home), MobSpawnType.STRUCTURE, null, null);
            guardian.nestsAt(home);
            level.addFreshEntityWithPassengers(guardian);
        }
    }
}
