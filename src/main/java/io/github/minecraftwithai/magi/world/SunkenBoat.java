package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** What is left of a boat that the monster of the lake took down, with its chest. */
final class SunkenBoat {
    static final ResourceLocation CHEST = Magi.id("chests/sunken_boat");

    private static final int UPDATE = 2;
    /**
     * From its keel up, and in each one from its front to its back: planks, slabs, the sides, the posts of the ends, the
     * mast and the chest. What is missing is broken.
     */
    private static final String[][] LAYERS = {
            {"  P  ", " PPP ", " PPP ", " PPP ", " PP  ", " PPP ", "  P  "},
            {"  O  ", " WPE ", "W   E", "W M E", "W    ", " WCE ", "  S  "},
            {"  O  ", "     ", "    F", "F M  ", "     ", "     ", "     "},
            {"     ", "     ", "     ", "  M  ", "     ", "     ", "     "}};

    private SunkenBoat() {
    }

    /** @param bottom the middle of it, over the ground of the lake */
    static void place(WorldGenLevel level, RandomSource random, BlockPos bottom) {
        Rotation turn = Rotation.getRandom(random);
        for (int y = 0; y < LAYERS.length; y++) {
            for (int z = 0; z < LAYERS[y].length; z++) {
                for (int x = 0; x < LAYERS[y][z].length(); x++) {
                    BlockState state = part(LAYERS[y][z].charAt(x));
                    if (state != null) {
                        set(level, random, bottom.offset(new BlockPos(x - 2, y, z - 3).rotate(turn)), state.rotate(level, bottom, turn));
                    }
                }
            }
        }
    }

    private static void set(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState state) {
        boolean wet = level.getFluidState(pos).is(FluidTags.WATER);
        level.setBlock(pos, state.hasProperty(BlockStateProperties.WATERLOGGED) ? state.setValue(BlockStateProperties.WATERLOGGED, wet) : state, UPDATE);
        if (state.is(Blocks.CHEST)) {
            RandomizableContainerBlockEntity.setLootTable(level, random, pos, CHEST);
        }
    }

    private static BlockState part(char part) {
        return switch (part) {
            case 'P' -> Blocks.SPRUCE_PLANKS.defaultBlockState();
            case 'S' -> Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM);
            case 'O' -> Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            case 'M' -> Blocks.SPRUCE_FENCE.defaultBlockState();
            case 'F' -> Blocks.SPRUCE_SLAB.defaultBlockState();
            case 'W' -> side(Direction.EAST);
            case 'E' -> side(Direction.WEST);
            case 'C' -> Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
            default -> null;
        };
    }

    /** Wider above than below. */
    private static BlockState side(Direction inside) {
        Block stairs = Blocks.SPRUCE_STAIRS;
        return stairs.defaultBlockState().setValue(StairBlock.FACING, inside).setValue(StairBlock.HALF, Half.TOP);
    }
}
