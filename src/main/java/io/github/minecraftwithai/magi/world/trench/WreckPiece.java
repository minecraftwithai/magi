package io.github.minecraftwithai.magi.world.trench;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiTriangle;
import io.github.minecraftwithai.magi.MagiWorld;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** What was built before, and is around the trench: the ship, the nest and what was left of others. */
public final class WreckPiece extends TemplateStructurePiece {
    static final ResourceLocation SHIP = Magi.id("lost_ship");

    /** What hangs in the cabin. It is not in the file of the ship, where a frame keeps the place where it was made. */
    private record Hung(BlockPos at, Direction side, Supplier<ItemStack> what) {
    }

    private static final Supplier<ItemStack> MAP = () -> new ItemStack(MagiTriangle.USELESS_MAP.get());
    private static final Map<ResourceLocation, List<Hung>> HUNG = Map.of(SHIP, List.of(
            new Hung(new BlockPos(7, 13, 5), Direction.SOUTH, MAP), new Hung(new BlockPos(9, 13, 5), Direction.SOUTH, MAP), new Hung(new BlockPos(8, 12, 14), Direction.NORTH, MAP),
            new Hung(new BlockPos(7, 12, 9), Direction.UP, MAP), new Hung(new BlockPos(7, 12, 10), Direction.UP, () -> new ItemStack(Items.COMPASS))));

    WreckPiece(StructureTemplateManager templates, ResourceLocation name, Turned place, BlockPos here) {
        super(MagiWorld.WRECK_PIECE.get(), 0, templates, name, name.toString(), settings(place.turn()), place.toWorld(here));
    }

    public WreckPiece(StructureTemplateManager templates, CompoundTag tag) {
        super(MagiWorld.WRECK_PIECE.get(), tag, templates, name -> settings(Rotation.valueOf(tag.getString("Turn"))));
    }

    private static StructurePlaceSettings settings(Rotation turn) {
        return new StructurePlaceSettings().setRotation(turn).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Turn", placeSettings.getRotation().name());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos at, BlockPos pivot) {
        super.postProcess(level, structures, generator, random, chunk, at, pivot);
        for (Hung one : HUNG.getOrDefault(ResourceLocation.parse(templateName), List.of())) {
            BlockPos pos = one.at.rotate(placeSettings.getRotation()).offset(templatePosition);
            if (chunk.isInside(pos)) {
                ItemFrame frame = new ItemFrame(level.getLevel(), pos, placeSettings.getRotation().rotate(one.side));
                frame.setItem(one.what.get(), false);
                level.addFreshEntity(frame);
            }
        }
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox chunk) {
    }
}
