package io.github.minecraftwithai.magi.world.trench;

import java.util.Arrays;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Where there is water under the floor of the Triangle: the trench, the cave halfway down, the two at the bottom and the shaft of the
 * ship. It only knows numbers. The middle of the trench is 0, 0; the height 0 is the first block over the floor of the sea; the ship
 * is to the east, the nest of the dragon to the north and the cave of the mother of tides to the south.
 */
final class TrenchShape {
    /** The height of the first block of water over the ground of the trench and of its two caves. */
    static final int BOTTOM = -69;
    /** Where the two ledges are walked on, and the ground of the cave halfway. */
    static final int NORTH_LEDGE = -21;
    static final int SOUTH_LEDGE = -33;
    static final int DEN = -46;
    static final int NEST_Z = -42;
    static final int CAVE_FROM = 24;
    static final int CAVE_TO = 64;
    /** How thick the rock is made around all the water. */
    static final int SHELL = 4;
    static final int SHAFT_X = 24;
    static final int SHAFT_DEEP = -18;

    private static final double FAR = 100;
    private static final double[][] COLUMNS = {{-4.5, 35}, {4.5, 37}, {5, 49}, {-5, 47}};
    private static final double[][] PILLARS = {{-13, -9}, {-14, 9}};

    private final SimplexNoise wide;
    private final SimplexNoise small;

    TrenchShape(long seed) {
        RandomSource random = RandomSource.create(seed);
        wide = new SimplexNoise(random);
        small = new SimplexNoise(random);
    }

    /** For each block always the same, from 0 to 1. */
    static double chance(int x, int y, int z, int salt) {
        long seed = Mth.getSeed(x, y * 31 + salt, z) * 0x9E3779B97F4A7C15L;
        return ((seed ^ seed >>> 29) >>> 11 & 0xFFFFFFFFFFFFFL) / (double) (1L << 52);
    }

    double wide(double x, double y, double z, double size) {
        return wide.getValue(x / size, y / size, z / size);
    }

    double small(double x, double y, double z, double size) {
        return small.getValue(x / size, y / size, z / size);
    }

    /** @return about how far this block is from the water: under 0, it is in it */
    double rock(int x, int y, int z) {
        if (y >= 0) {
            return FAR;
        }
        double out = Math.min(trench(x, y, z), shaft(x, y, z));
        if (y > -62 && y < -22) {
            out = Math.min(out, den(x, y, z));
        }
        if (y < BOTTOM + 24) {
            out = Math.min(out, Math.min(nest(x, y, z), cave(x, y, z)));
        }
        return out;
    }

    boolean isWater(int x, int y, int z) {
        return rock(x, y, z) < 0;
    }

    private double trench(int x, int y, int z) {
        int deep = -1 - y;
        // It is the same for some blocks up and down: that makes steps.
        int step = Mth.floor(deep / 5.0) * 5;
        double rough = wide(x, step * 1.2, z, 13) * 3.2 + small(x, y, z, 5) * 0.7;
        double lip = Math.max(0, 6 - deep) * 0.7;
        double wideX = 14.5 + lip;
        double wideZ = 17 + lip;
        double out = (Math.hypot(x / wideX, z / wideZ) - 1) * wideX - rough;
        out = Math.max(out, ledge(y, NORTH_LEDGE, 4, -6.5 + rough - z));
        out = Math.max(out, ledge(y, SOUTH_LEDGE, 5, z - 7.5 + rough));
        out = Math.max(out, ledge(y, -52, 3, x - 8 + rough));
        return Math.max(out, BOTTOM - y - 0.5);
    }

    /** Over 0 in the ledge that is walked on at this height. */
    private static double ledge(int y, int top, int thick, double into) {
        return Math.min(into, Math.min(top - y - 0.5, y - (top - thick) + 0.5));
    }

    private double den(int x, int y, int z) {
        double out = (Math.sqrt(Mth.square((x + 19) / 21.0) + Mth.square((y - DEN) / 15.0) + Mth.square(z / 16.0)) - 1) * 14 - small(x, y, z, 8) * 1.8;
        for (double[] pillar : PILLARS) {
            out = Math.max(out, 2.3 + Math.abs(y - DEN - 6) * 0.12 - Math.hypot(x - pillar[0], z - pillar[1]));
        }
        return Math.max(out, DEN - y - 0.5);
    }

    private double nest(int x, int y, int z) {
        int up = y - BOTTOM;
        double round = (Math.sqrt(Mth.square(x / 17.5) + Mth.square(up / 18.0) + Mth.square((z - NEST_Z) / 17.5)) - 1) * 17.5;
        round -= wide(x, Mth.floor(up / 3.0) * 3, z, 9) * 1.6;
        double arch = z > NEST_Z && z < -8 ? Math.hypot(x, Math.max(0, up - 4)) - 4.2 - small(x, y, z, 4) * 0.5 : FAR;
        return Math.max(Math.min(round, arch), -up - 0.5);
    }

    private double cave(int x, int y, int z) {
        int up = y - BOTTOM;
        double middle = (CAVE_FROM + CAVE_TO) / 2.0;
        double side = Math.hypot(x, Math.max(0, Math.abs(z - middle) - 10)) - 10.4 - wide(x, Mth.floor(up / 2.0) * 2, z, 7) * 1.2;
        double roof = up - 12.5 + Mth.square(x / 10.0) * 3.5 - small(x, 0, z, 6) * 1.2;
        double out = Math.max(side, roof);
        for (double[] column : COLUMNS) {
            out = Math.max(out, 1.5 + Math.max(0, 2 - up) * 0.5 + Math.max(0, up - 9) * 0.5 - Math.hypot(x - column[0], z - column[1]));
        }
        double arch = z > 8 && z < middle ? Math.hypot(x, Math.max(0, up - 3)) - 3.4 - small(x, y, z, 4) * 0.4 : FAR;
        return Math.max(Math.min(out, arch), -up - 0.5);
    }

    /** In one of the four columns of the cave. */
    static boolean isColumn(int x, int z) {
        return Arrays.stream(COLUMNS).anyMatch(column -> Math.hypot(x - column[0], z - column[1]) < 4);
    }

    /** From the hatch in the hold down, and then to the trench. */
    private static double shaft(int x, int y, int z) {
        return Math.min(box(x, y, z, SHAFT_X, SHAFT_DEEP, SHAFT_X + 1, -1), box(x, y, z, 6, SHAFT_DEEP, SHAFT_X + 1, SHAFT_DEEP + 2));
    }

    private static double box(int x, int y, int z, int fromX, int fromY, int toX, int toY) {
        int out = Math.max(Math.max(Math.max(fromX - x, x - toX), Math.max(fromY - y, y - toY)), Math.max(-1 - z, z));
        return out > 0 ? out : -0.5;
    }
}
