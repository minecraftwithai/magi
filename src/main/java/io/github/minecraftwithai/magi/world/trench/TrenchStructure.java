package io.github.minecraftwithai.magi.world.trench;

import com.mojang.serialization.Codec;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiWorld;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

/** The ship at the edge of the trench, with all there is under it: always the same one beside the other, turned to any side. */
public final class TrenchStructure extends Structure {
    public static final Codec<TrenchStructure> CODEC = simpleCodec(TrenchStructure::new);
    private static final BlockPos SHIP = new BlockPos(19, -1, -10);
    private static final BlockPos NEST = new BlockPos(-9, TrenchShape.BOTTOM - 1, TrenchShape.NEST_Z - 9);
    private static final BlockPos BONES = new BlockPos(-7, TrenchShape.NORTH_LEDGE, -16);
    private static final BlockPos WRECK = new BlockPos(-7, TrenchShape.SOUTH_LEDGE, 7);
    /** In the floor of the sea, all of this is of the Triangle. */
    private static final int AROUND = 6;

    private TrenchStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int sea = context.chunkGenerator().getSeaLevel();
        BlockPos origin = context.chunkPos().getMiddleBlockPosition(sea - TrenchBlocks.SEA);
        return Rotation.getShuffled(context.random()).stream().map(turn -> new Turned(origin, turn))
                .filter(place -> around().allMatch(here -> isOfIt(context, place.toWorld(here)))).findFirst()
                .map(place -> new GenerationStub(origin.atY(sea), pieces -> build(pieces, context, place)));
    }

    /** The trench, the ship and the islet, each with its four corners. */
    private static Stream<BlockPos> around() {
        List<int[]> parts = List.of(new int[] {-22, -22, 22, 22}, new int[] {19, -10, 75, 10}, new int[] {TrenchBlocks.ISLET_X - 16, TrenchBlocks.ISLET_Z - 16,
                TrenchBlocks.ISLET_X + 16, TrenchBlocks.ISLET_Z + 16});
        return parts.stream().flatMap(part -> Stream.of(0.0, 0.5, 1.0).flatMap(x -> Stream.of(0.0, 0.5, 1.0).map(z -> new BlockPos(
                (int) (part[0] - AROUND + x * (part[2] - part[0] + 2 * AROUND)), TrenchBlocks.SEA, (int) (part[1] - AROUND + z * (part[3] - part[1] + 2 * AROUND))))));
    }

    private static boolean isOfIt(GenerationContext context, BlockPos pos) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()),
                context.randomState().sampler()));
    }

    private static void build(StructurePiecesBuilder pieces, GenerationContext context, Turned place) {
        pieces.addPiece(new TrenchPiece(place, context.random().nextLong()));
        pieces.addPiece(new WreckPiece(context.structureTemplateManager(), WreckPiece.SHIP, place, SHIP));
        pieces.addPiece(new WreckPiece(context.structureTemplateManager(), Magi.id("water_dragon_nest"), place, NEST));
        pieces.addPiece(new WreckPiece(context.structureTemplateManager(), Magi.id("trench_bones"), place, BONES));
        pieces.addPiece(new WreckPiece(context.structureTemplateManager(), Magi.id("trench_wreck"), place, WRECK));
    }

    @Override
    public StructureType<?> type() {
        return MagiWorld.TRENCH.get();
    }
}
