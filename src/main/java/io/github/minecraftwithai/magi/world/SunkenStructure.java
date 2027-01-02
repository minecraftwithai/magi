package io.github.minecraftwithai.magi.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.minecraftwithai.magi.MagiWorld;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/** A place on the floor of the sea. Only where all of its land is under the water, and its top is never out of it. */
public final class SunkenStructure extends Structure {
    public static final Codec<SunkenStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(one -> one.pool),
            Codec.intRange(1, 64).fieldOf("tall").forGetter(one -> one.tall),
            Codec.intRange(1, 64).fieldOf("least_depth").forGetter(one -> one.leastDepth),
            Codec.intRange(0, 64).fieldOf("reach").forGetter(one -> one.reach)).apply(instance, SunkenStructure::new));
    private static final int FARTHEST = 80;

    private final Holder<StructureTemplatePool> pool;
    /** From its ground to its top. */
    private final int tall;
    /** Of the sea, in the middle and at {@link #reach} blocks to each side. */
    private final int leastDepth;
    private final int reach;

    private SunkenStructure(StructureSettings settings, Holder<StructureTemplatePool> pool, int tall, int leastDepth, int reach) {
        super(settings);
        this.pool = pool;
        this.tall = tall;
        this.leastDepth = leastDepth;
        this.reach = reach;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int sea = context.chunkGenerator().getSeaLevel();
        BlockPos middle = context.chunkPos().getMiddleBlockPosition(0);
        boolean fits = IntStream.range(0, 9).mapToObj(i -> middle.offset((i % 3 - 1) * reach, sea, (i / 3 - 1) * reach))
                .allMatch(pos -> isOfIt(context, pos) && sea - floor(context, pos) >= leastDepth);
        if (!fits) {
            return Optional.empty();
        }
        int ground = Math.min(floor(context, middle), sea - tall);
        // The place is turned around its corner, and the land is asked about its middle.
        BlockPos corner = new BlockPos(context.chunkPos().getMinBlockX(), ground, context.chunkPos().getMinBlockZ());
        return JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, corner, false, Optional.empty(), FARTHEST);
    }

    private static boolean isOfIt(GenerationContext context, BlockPos pos) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()),
                context.randomState().sampler()));
    }

    private static int floor(GenerationContext context, BlockPos pos) {
        return context.chunkGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return MagiWorld.SUNKEN.get();
    }
}
