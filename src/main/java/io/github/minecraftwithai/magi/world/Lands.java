package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.Magi;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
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

/** Where the places of the mod are. */
public final class Lands {
    public static final ResourceKey<Structure> ANCIENT_TREE = place("ancient_tree");
    public static final ResourceKey<Structure> FAIRY_VILLAGE = place("fairy_village");
    public static final ResourceKey<Structure> CEMETERY = place("cemetery");
    public static final ResourceKey<Structure> SORCERER_CASTLE = place("sorcerer_castle");
    public static final ResourceKey<Structure> VEIL_ALTAR = place("veil_altar");
    /** Where the land does not put anything of its own. */
    private static final TagKey<Structure> CLEARINGS = TagKey.create(Registries.STRUCTURE, Magi.id("clearings"));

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

    /** While the land is being made: the clearings that reach the chunk of this block. */
    static List<BoundingBox> clearings(WorldGenLevel level, BlockPos pos) {
        StructureManager structures = level.getLevel().structureManager();
        if (level instanceof WorldGenRegion region) {
            structures = structures.forWorldGenRegion(region);
        }
        List<BoundingBox> found = new ArrayList<>();
        for (var clearing : level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTagOrEmpty(CLEARINGS)) {
            for (var start : structures.startsForStructure(SectionPos.of(pos), clearing.value())) {
                start.getPieces().forEach(piece -> found.add(piece.getBoundingBox()));
            }
        }
        return found;
    }
}
