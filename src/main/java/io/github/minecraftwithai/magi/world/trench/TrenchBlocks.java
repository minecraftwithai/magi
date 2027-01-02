package io.github.minecraftwithai.magi.world.trench;

import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiTriangle;
import io.github.minecraftwithai.magi.plant.AbyssLotusBlock;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** What each block of the trench is, always the same for the same place. Nothing here knows how the trench is turned. */
final class TrenchBlocks {
    private static final List<Block> HIGH = List.of(Blocks.STONE, Blocks.STONE, Blocks.STONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.TUFF, Blocks.MOSSY_COBBLESTONE);
    private static final List<Block> MIDDLE = List.of(Blocks.DEEPSLATE, Blocks.DEEPSLATE, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF);
    private static final List<Block> DEEP = List.of(Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.DEEPSLATE, Blocks.SMOOTH_BASALT, Blocks.SMOOTH_BASALT,
            Blocks.COBBLED_DEEPSLATE, Blocks.OBSIDIAN);
    private static final int MIDDLE_FROM = -20;
    private static final int DEEP_FROM = -46;
    /** The smooth crystal where the mother of tides rests. */
    static final int REST_Z = 56;
    private static final double REST = 7.4;

    /** The rock that comes out of the sea beside the ship, and how high the sea is. */
    static final int ISLET_X = 36;
    static final int ISLET_Z = -38;
    static final int SEA = 34;
    private static final int ISLET_TOP = SEA + 4;
    /** It also goes into the ground. */
    private static final int ISLET_ROOT = 6;

    /** From the ledges and from the roof: x, z, from and to. */
    private static final int[][] CHAINS = {{-4, -8, -25, -37}, {7, 9, -38, -50}, {10, -2, -55, -63}, {-15, 3, -35, -40}, {-9, 9, -38, -45}};

    private final TrenchShape shape;

    TrenchBlocks(TrenchShape shape) {
        this.shape = shape;
    }

    /** @return nothing where the land stays as it was */
    @Nullable
    BlockState at(int x, int y, int z) {
        if (y >= 0 || y >= -ISLET_ROOT && isIslet(x, y, z)) {
            return over(x, y, z);
        }
        double rock = shape.rock(x, y, z);
        if (rock < 0) {
            return inWater(x, y, z, rock);
        }
        if (rock > TrenchShape.SHELL) {
            return null;
        }
        // The edge is of the floor of the sea.
        return y < -3 || rock < 1 ? wall(x, y, z) : null;
    }

    private static boolean isCave(int y, int z) {
        return z >= TrenchShape.CAVE_FROM - 2 && y < TrenchShape.BOTTOM + 20;
    }

    private static boolean isNest(int y, int z) {
        return z < -22 && y < TrenchShape.BOTTOM + 24;
    }

    // ------------------------------------------------------------------ the rock

    private BlockState wall(int x, int y, int z) {
        if (y == TrenchShape.BOTTOM - 1 && shape.isWater(x, y + 1, z)) {
            return ground(x, y, z);
        }
        BlockState crystal = crystal(x, y, z);
        return crystal == null ? stone(x, y, z) : crystal;
    }

    private static BlockState stone(int x, int y, int z) {
        // One layer goes into the other, as grains.
        double at = y + (TrenchShape.chance(x, y, z, 1) - 0.5) * 12;
        List<Block> kinds = at > MIDDLE_FROM ? HIGH : at > DEEP_FROM ? MIDDLE : DEEP;
        return kinds.get((int) (TrenchShape.chance(x, y, z, 2) * kinds.size())).defaultBlockState();
    }

    private boolean isSand(int x, int z) {
        if (isCave(TrenchShape.BOTTOM, z)) {
            return true;
        }
        if (isNest(TrenchShape.BOTTOM, z)) {
            int toX = Math.abs(x);
            int toZ = Math.abs(z - TrenchShape.NEST_Z);
            double far = Math.hypot(toX, toZ);
            return far > 10 && Math.abs(toX - toZ) < 6 + shape.small(x, 0, z, 4) * 2;
        }
        return shape.small(x, 50, z, 7) > 0.15;
    }

    private BlockState ground(int x, int y, int z) {
        double which = TrenchShape.chance(x, y, z, 3);
        if (isSand(x, z)) {
            return (which < 0.95 ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState();
        }
        return which < 0.3 ? Blocks.GRAVEL.defaultBlockState() : stone(x, y, z);
    }

    /** What the crystals grow on, or nothing. */
    @Nullable
    private BlockState crystal(int x, int y, int z) {
        double which = TrenchShape.chance(x, y, z, 4);
        if (isCave(y, z) && z > TrenchShape.CAVE_FROM) {
            if (TrenchShape.isColumn(x, z) && y < TrenchShape.BOTTOM + 11 || shape.small(x, y, z, 6) < -0.42) {
                return null;
            }
            boolean lilac = shape.wide(x, y + 200, z, 5) > 0.3;
            if (which < 0.1) {
                return (lilac ? Blocks.BUDDING_AMETHYST : MagiTriangle.BUDDING_ABYSSAL_CRYSTAL.get()).defaultBlockState();
            }
            return which < 0.2 ? Blocks.PRISMARINE.defaultBlockState() : (lilac ? Blocks.AMETHYST_BLOCK : MagiTriangle.ABYSSAL_CRYSTAL_BLOCK.get()).defaultBlockState();
        }
        double rare = isNest(y, z) ? 0.5 : y < DEEP_FROM - 4 ? 0.58 : 2;
        if (shape.small(x, y, z, 4) < rare) {
            return null;
        }
        return (which < 0.35 ? MagiTriangle.BUDDING_ABYSSAL_CRYSTAL.get() : MagiTriangle.ABYSSAL_CRYSTAL_BLOCK.get()).defaultBlockState();
    }

    // ------------------------------------------------------------------ the water

    private BlockState inWater(int x, int y, int z, double rock) {
        if (isChain(x, y, z)) {
            return Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.WATERLOGGED, true);
        }
        int up = y - TrenchShape.BOTTOM;
        double rest = Math.hypot(x, z - REST_Z);
        if (up == 0 && rest < REST || up == 1 && rest < REST - 1.5) {
            return (rest > REST - 1 && up == 0 ? Blocks.PRISMARINE_BRICKS : MagiTriangle.ABYSSAL_CRYSTAL_BLOCK.get()).defaultBlockState();
        }
        if (rock > -2) {
            BlockState grown = grown(x, y, z);
            if (grown != null) {
                return grown;
            }
        }
        if (up == 0 && isSand(x, z) && TrenchShape.chance(x, y, z, 5) < lotuses(x, z)) {
            return MagiPlants.ABYSS_LOTUS.get().defaultBlockState().setValue(AbyssLotusBlock.OPEN, true);
        }
        if (up == 0 && isSand(x, z) && TrenchShape.chance(x, y, z, 6) < 0.05) {
            return Blocks.SEAGRASS.defaultBlockState();
        }
        return Blocks.WATER.defaultBlockState();
    }

    private static boolean isChain(int x, int y, int z) {
        for (int[] chain : CHAINS) {
            if (x == chain[0] && z == chain[1] && y <= chain[2] && y >= chain[3]) {
                return true;
            }
        }
        return false;
    }

    private static double lotuses(int x, int z) {
        if (!isCave(TrenchShape.BOTTOM, z)) {
            return isNest(TrenchShape.BOTTOM, z) ? 0.09 : 0.05;
        }
        // Two beds, with a way in the middle and another one across.
        boolean bed = Math.abs(x) > 2 && z > TrenchShape.CAVE_FROM + 3 && z < REST_Z - 8 && (z < 38 || z > 41);
        return bed ? 0.36 : 0;
    }

    @Nullable
    private BlockState grown(int x, int y, int z) {
        for (Direction side : Direction.values()) {
            int toX = x + side.getStepX();
            int toY = y + side.getStepY();
            int toZ = z + side.getStepZ();
            if (toY >= 0 || shape.isWater(toX, toY, toZ) || toY == TrenchShape.BOTTOM - 1) {
                continue;
            }
            BlockState on = crystal(toX, toY, toZ);
            if (on == null || on.is(Blocks.PRISMARINE) || TrenchShape.chance(x, y, z, 7) > (isCave(y, z) ? 0.3 : 0.6)) {
                continue;
            }
            double size = TrenchShape.chance(x, y, z, 8);
            boolean lilac = on.is(Blocks.AMETHYST_BLOCK) || on.is(Blocks.BUDDING_AMETHYST);
            Block crystal = size < 0.55 ? lilac ? Blocks.AMETHYST_CLUSTER : MagiTriangle.ABYSSAL_CLUSTER.get()
                    : size < 0.8 ? lilac ? Blocks.LARGE_AMETHYST_BUD : MagiTriangle.LARGE_ABYSSAL_BUD.get()
                    : lilac ? Blocks.MEDIUM_AMETHYST_BUD : MagiTriangle.MEDIUM_ABYSSAL_BUD.get();
            return crystal.defaultBlockState().setValue(AmethystClusterBlock.FACING, side.getOpposite()).setValue(AmethystClusterBlock.WATERLOGGED, true);
        }
        return null;
    }

    // ------------------------------------------------------------------ over the floor of the sea

    private boolean isIslet(int x, int y, int z) {
        double wide = 13.5 - 8.0 * y / SEA + shape.wide(x, layer(y), z, 9) * 2.4;
        if (y >= SEA) {
            wide -= (y - SEA + 1) * 1.5;
        }
        return y < ISLET_TOP && Math.hypot(x - ISLET_X, z - ISLET_Z) < wide;
    }

    private static int layer(int y) {
        return Math.floorDiv(y, 4) * 4;
    }

    @Nullable
    private BlockState over(int x, int y, int z) {
        if (Math.abs(x - ISLET_X) > 17 || Math.abs(z - ISLET_Z) > 17) {
            return null;
        }
        if (isIslet(x, y, z)) {
            double which = TrenchShape.chance(x, y, z, 9);
            return (which < 0.5 ? Blocks.DEEPSLATE : which < 0.8 ? Blocks.COBBLED_DEEPSLATE : which < 0.92 ? Blocks.TUFF : Blocks.SMOOTH_BASALT).defaultBlockState();
        }
        if (y >= SEA && isIslet(x, y - 1, z)) {
            double which = TrenchShape.chance(x, y, z, 10);
            return which < 0.07 ? MagiPlants.THUNDER_HERB.get().defaultBlockState() : which < 0.16 ? MagiPlants.INVERTED_NETTLE.get().defaultBlockState() : null;
        }
        return null;
    }
}
