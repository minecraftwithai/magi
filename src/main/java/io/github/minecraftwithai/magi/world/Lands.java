package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.world.trench.TrenchPiece;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** Where the places of the mod are. */
public final class Lands {
    public static final ResourceKey<Structure> ANCIENT_TREE = place("ancient_tree");
    public static final ResourceKey<Structure> FAIRY_VILLAGE = place("fairy_village");
    public static final ResourceKey<Structure> CEMETERY = place("cemetery");
    public static final ResourceKey<Structure> SORCERER_CASTLE = place("sorcerer_castle");
    public static final ResourceKey<Structure> VEIL_ALTAR = place("veil_altar");
    public static final ResourceKey<Structure> SUNKEN_SANCTUARY = place("sunken_sanctuary");
    /** The ship, the trench and who lives down there. */
    public static final ResourceKey<Structure> LOST_SHIP = place("lost_ship");
    /** Where the land does not put anything of its own. */
    private static final TagKey<Structure> CLEARINGS = TagKey.create(Registries.STRUCTURE, Magi.id("clearings"));

    /** How many blocks the floor of the sea goes up for each one farther from a sunken place. */
    private static final double AROUND_SUNKEN = 1.1;

    private Lands() {
    }

    private static ResourceKey<Structure> place(String name) {
        return ResourceKey.create(Registries.STRUCTURE, Magi.id(name));
    }

    public static boolean isIn(ServerLevel level, BlockPos pos, ResourceKey<Structure> place) {
        return level.structureManager().getStructureWithPieceAt(pos, place).isValid();
    }

    /** While the land is being made: if one of the clearings comes to less than {@code margin} blocks of it, at any height. */
    static boolean isInClearing(WorldGenLevel level, BlockPos pos, int margin) {
        return clearings(level, pos).stream().anyMatch(box -> pos.getX() >= box.minX() - margin && pos.getX() <= box.maxX() + margin
                && pos.getZ() >= box.minZ() - margin && pos.getZ() <= box.maxZ() + margin);
    }

    /** While the land is being made: 1 in a clearing, and less and less until 0 at {@code margin} blocks of it. */
    static double nearClearing(WorldGenLevel level, BlockPos pos, int margin) {
        return clearings(level, pos).stream().mapToDouble(box -> {
            double x = Math.max(0, Math.max(box.minX() - pos.getX(), pos.getX() - box.maxX()));
            double z = Math.max(0, Math.max(box.minZ() - pos.getZ(), pos.getZ() - box.maxZ()));
            return Math.max(0, 1 - Math.hypot(x, z) / margin);
        }).max().orElse(0);
    }

    /** While the land is being made: how high the floor of the sea can be here, so that no wall of it is left around a sunken place. */
    static int floorAround(WorldGenLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x, 0, z);
        Structure sunken = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(SUNKEN_SANCTUARY);
        if (sunken == null) {
            return Integer.MAX_VALUE;
        }
        return structures(level).startsForStructure(SectionPos.of(pos), sunken).stream().map(StructureStart::getPieces).flatMap(List::stream).map(StructurePiece::getBoundingBox)
                .mapToInt(box -> {
                    BlockPos middle = box.getCenter();
                    double out = Math.hypot(x - middle.getX(), z - middle.getZ()) - box.getXSpan() / 2.0;
                    return box.minY() + 1 + (int) Math.round(Math.max(0, out) * AROUND_SUNKEN);
                }).min().orElse(Integer.MAX_VALUE);
    }

    private static StructureManager structures(WorldGenLevel level) {
        StructureManager structures = level.getLevel().structureManager();
        return level instanceof WorldGenRegion region ? structures.forWorldGenRegion(region) : structures;
    }

    /** While the land is being made: the clearings that reach the chunk of this block. */
    static List<BoundingBox> clearings(WorldGenLevel level, BlockPos pos) {
        return clearings(level, pos, place -> true);
    }

    /** Those that stand on the ground, and need it whole. Under the lost ship is its trench. */
    static List<BoundingBox> grounds(WorldGenLevel level, BlockPos pos) {
        return clearings(level, pos, place -> !place.is(LOST_SHIP));
    }

    private static List<BoundingBox> clearings(WorldGenLevel level, BlockPos pos, Predicate<Holder<Structure>> which) {
        StructureManager structures = structures(level);
        List<BoundingBox> found = new ArrayList<>();
        for (var clearing : level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTagOrEmpty(CLEARINGS)) {
            for (var start : which.test(clearing) ? structures.startsForStructure(SectionPos.of(pos), clearing.value()) : List.<StructureStart>of()) {
                start.getPieces().forEach(piece -> found.add(piece instanceof TrenchPiece trench ? trench.opening() : piece.getBoundingBox()));
            }
        }
        return found;
    }
}
