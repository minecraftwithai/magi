package io.github.minecraftwithai.magi.world;

import com.mojang.serialization.Codec;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.plant.HangingPlantBlock;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.world.GloomTreeFeature.Config;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** The trees of the gloom wood: one that lives, and three that died standing, with the arms bare. */
public final class GloomTreeFeature extends Feature<Config> {
    /** The blocks around already know what they have beside them. */
    private static final int UPDATE = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE;
    /** How far down a trunk goes after the ground of a slope. */
    private static final int DEEP = 3;
    /** Of the canopy, from its lowest row to the highest. */
    private static final double[] CANOPY = {4.3, 4.6, 3.9, 2.4};

    public enum Shape implements StringRepresentable {
        ALIVE, SMALL, MEDIUM, LARGE;

        public static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public record Config(Shape shape) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = Shape.CODEC.fieldOf("shape").xmap(Config::new, Config::shape).codec();
    }

    public GloomTreeFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        if (!level.getBlockState(context.origin().below()).is(BlockTags.DIRT)) {
            return false;
        }
        Sketch tree = new Sketch(context.random());
        switch (context.config().shape()) {
            case ALIVE -> tree.alive();
            case SMALL -> tree.small();
            case MEDIUM -> tree.medium();
            case LARGE -> tree.large();
        }
        return new Planting(level, context.origin(), Rotation.getRandom(context.random()), context.random()).plant(tree);
    }

    /** A tree around the zero, still of nobody. */
    private static final class Sketch {
        private final RandomSource random;
        /** What has to have its place for the tree to stand. */
        private final Map<BlockPos, BlockState> trunk = new LinkedHashMap<>();
        /** The feet beside the trunk. */
        private final Set<BlockPos> feet = new LinkedHashSet<>();
        private final Set<BlockPos> branches = new LinkedHashSet<>();
        /** The branches that go into the ground. */
        private final Set<BlockPos> roots = new LinkedHashSet<>();
        private final Set<BlockPos> leaves = new LinkedHashSet<>();
        /** From where they hang, and how long. */
        private final Map<BlockPos, Integer> vines = new LinkedHashMap<>();

        private Sketch(RandomSource random) {
            this.random = random;
        }

        private void alive() {
            int tall = 7 + random.nextInt(2);
            thick(tall);
            // Inside the leaves, so that none of them is too far from the wood.
            for (int out = 1; out <= 3; out++) {
                bark(1 + out, tall - 1, 0);
                bark(-out, tall - 1, 1);
                bark(1, tall - 1, 1 + out);
                bark(0, tall - 1, -out);
            }
            for (int row = 0; row < CANOPY.length; row++) {
                int y = tall - 2 + row;
                for (int x = -5; x <= 6; x++) {
                    for (int z = -5; z <= 6; z++) {
                        double far = Math.hypot(x - 0.5, z - 0.5);
                        boolean under = row == 0 && (far < 2.4 || random.nextInt(5) == 0);
                        if (!under && far <= CANOPY[row] + random.nextDouble() * 0.5 - 0.25) {
                            leaves.add(new BlockPos(x, y, z));
                        }
                    }
                }
            }
            for (BlockPos leaf : Set.copyOf(leaves)) {
                if (!leaves.contains(leaf.below()) && random.nextInt(6) == 0) {
                    vines.put(leaf.below(), 1 + random.nextInt(3));
                }
            }
        }

        private void small() {
            int tall = 3;
            for (int y = 0; y < tall; y++) {
                log(0, y, 0);
            }
            roots(new BlockPos(0, 0, 0), 1);
            int top = tall - 1;
            curl(new BlockPos(0, top, 0), Direction.EAST, true, 2, true);
            curl(new BlockPos(0, top, 0), Direction.WEST, true, 1, true);
            curl(new BlockPos(0, top - 1, 0), Direction.SOUTH, true, 1, false);
            BlockPos crown = grow(grow(new BlockPos(0, top, 0), Direction.UP), Direction.UP);
            curl(crown, Direction.NORTH, false, 2, true);
        }

        private void medium() {
            int tall = 7 + random.nextInt(2);
            for (int y = 0; y < tall; y++) {
                bark(0, y, 0);
            }
            roots(new BlockPos(0, 0, 0), 2);
            int arm = tall - 4;
            bark(1, arm, 0);
            bark(2, arm + 1, 0);
            bark(-1, arm + 1, 0);
            bark(-2, arm + 1, 0);
            bark(0, arm, 1);
            bark(0, arm + 1, 2);
            curl(new BlockPos(2, arm + 1, 0), Direction.EAST, false, 2, true);
            curl(new BlockPos(-2, arm + 1, 0), Direction.WEST, false, 2, true);
            curl(new BlockPos(0, arm + 1, 2), Direction.SOUTH, false, 2, true);
            curl(new BlockPos(0, arm + 2, 0), Direction.NORTH, true, 2, false);
            branches.add(new BlockPos(0, tall, 0));
            curl(new BlockPos(0, tall, 0), Direction.EAST, false, 2, false);
            curl(new BlockPos(0, tall, 0), Direction.WEST, false, 1, true);
            vines.put(new BlockPos(2, arm, 0), 2);
            vines.put(new BlockPos(0, arm, 2), 2);
            vines.put(new BlockPos(-2, arm, 0), 2);
        }

        private void large() {
            int tall = 7 + random.nextInt(2);
            thick(tall);
            int up = tall - 7;
            for (int[] at : new int[][] {{2, 5, 0}, {3, 5, 0}, {3, 6, 0}, {4, 6, 0}, {-1, 6, 1}, {-2, 6, 1}, {-2, 7, 1}, {-2, 8, 1}, {-3, 8, 1}, {-3, 9, 1},
                    {0, 5, 2}, {0, 5, 3}, {0, 6, 3}, {0, 6, 4}, {1, 7, 0}, {1, 8, 0}, {1, 8, -1}, {1, 9, -1}, {1, 10, -1}, {1, 10, -2}}) {
                bark(at[0], at[1] + up, at[2]);
            }
            curl(new BlockPos(4, 6 + up, 0), Direction.EAST, false, 2, true);
            curl(new BlockPos(4, 6 + up, 0), Direction.NORTH, false, 1, false);
            curl(new BlockPos(0, 6 + up, 4), Direction.SOUTH, false, 2, true);
            curl(new BlockPos(0, 6 + up, 4), Direction.WEST, false, 1, false);
            curl(new BlockPos(-3, 9 + up, 1), Direction.WEST, false, 3, true);
            curl(new BlockPos(-3, 9 + up, 1), Direction.SOUTH, false, 2, false);
            curl(new BlockPos(1, 10 + up, -2), Direction.EAST, false, 3, true);
            curl(new BlockPos(1, 10 + up, -2), Direction.NORTH, false, 2, true);
            curl(new BlockPos(1, 10 + up, -2), Direction.WEST, false, 1, false);
            vines.put(new BlockPos(4, 5 + up, 0), 3);
            vines.put(new BlockPos(0, 5 + up, 4), 3);
            vines.put(new BlockPos(-2, 5 + up, 1), 2);
        }

        /** Two by two, with some feet around it. */
        private void thick(int tall) {
            for (int y = 0; y < tall; y++) {
                for (int x = 0; x <= 1; x++) {
                    for (int z = 0; z <= 1; z++) {
                        log(x, y, z);
                    }
                }
            }
            for (int[] at : new int[][] {{-1, 0}, {-1, 1}, {2, 0}, {2, 1}, {0, -1}, {1, -1}, {0, 2}, {1, 2}}) {
                BlockPos foot = new BlockPos(at[0], 0, at[1]);
                if (random.nextInt(5) < 3) {
                    feet.add(foot);
                } else if (random.nextBoolean()) {
                    roots.add(foot);
                }
            }
        }

        private void log(int x, int y, int z) {
            trunk.put(new BlockPos(x, y, z), MagiWoods.SETS.get(Timber.GLOOM).log().get().defaultBlockState());
        }

        private void bark(int x, int y, int z) {
            trunk.putIfAbsent(new BlockPos(x, y, z), MagiWoods.SETS.get(Timber.GLOOM).wood().get().defaultBlockState());
        }

        private void roots(BlockPos foot, int longest) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos at = foot.relative(side);
                if (longest > 1 && random.nextBoolean()) {
                    branches.add(at);
                    at = at.relative(random.nextBoolean() ? side : random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise());
                }
                roots.add(at);
            }
        }

        /** A bare branch that leaves to a side and climbs crooked, with smaller ones beside it. */
        private void curl(BlockPos from, Direction side, boolean far, int steps, boolean forks) {
            BlockPos at = grow(from, side);
            if (far) {
                at = grow(at, side);
            }
            at = grow(at, Direction.UP);
            for (int i = 0; i < steps; i++) {
                Direction bend = random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise();
                if (forks && random.nextInt(3) > 0) {
                    BlockPos other = grow(grow(at, bend), Direction.UP);
                    if (random.nextBoolean()) {
                        grow(other, random.nextBoolean() ? bend : Direction.UP);
                    }
                    bend = bend.getOpposite();
                }
                at = grow(at, random.nextInt(3) > 0 ? side : bend);
                at = grow(at, Direction.UP);
                if (random.nextInt(4) == 0) {
                    at = grow(at, Direction.UP);
                }
            }
        }

        private BlockPos grow(BlockPos from, Direction side) {
            BlockPos at = from.relative(side);
            branches.add(at);
            return at;
        }
    }

    /** Puts a sketch in the world, turned to any side. */
    private record Planting(WorldGenLevel level, BlockPos origin, Rotation turn, RandomSource random) {
        private BlockPos at(BlockPos drawn) {
            return origin.offset(drawn.rotate(turn));
        }

        private boolean plant(Sketch tree) {
            Map<BlockPos, BlockState> wood = new LinkedHashMap<>();
            for (Map.Entry<BlockPos, BlockState> piece : tree.trunk.entrySet()) {
                BlockPos pos = at(piece.getKey());
                if (!free(pos)) {
                    return false;
                }
                wood.put(pos, piece.getValue());
                if (piece.getKey().getY() == 0 && !stands(pos, piece.getValue(), wood)) {
                    return false;
                }
            }
            BlockState bark = MagiWoods.SETS.get(Timber.GLOOM).wood().get().defaultBlockState();
            for (BlockPos foot : tree.feet) {
                BlockPos pos = at(foot);
                Map<BlockPos, BlockState> leg = new HashMap<>(Map.of(pos, bark));
                if (free(pos) && stands(pos, bark, leg)) {
                    wood.putAll(leg);
                }
            }
            wood.forEach(this::set);
            wood.keySet().stream().map(BlockPos::below).filter(pos -> level.getBlockState(pos).is(Blocks.GRASS_BLOCK))
                    .forEach(pos -> set(pos, Blocks.DIRT.defaultBlockState()));
            branches(tree, wood.keySet());
            leaves(tree, wood.keySet());
            tree.vines.forEach((from, length) -> hang(at(from), length));
            return true;
        }

        private boolean free(BlockPos pos) {
            BlockState here = level.getBlockState(pos);
            return !level.isOutsideBuildHeight(pos) && (here.isAir() || here.is(BlockTags.LEAVES) || here.canBeReplaced());
        }

        /** Goes down to the ground. @return false if it is too far */
        private boolean stands(BlockPos foot, BlockState piece, Map<BlockPos, BlockState> wood) {
            BlockPos pos = foot.below();
            for (int i = 0; i <= DEEP; i++) {
                if (!free(pos)) {
                    return true;
                }
                wood.put(pos, piece);
                pos = pos.below();
            }
            return false;
        }

        /** Only those that are still held by the trunk: one may have met a wall. */
        private void branches(Sketch tree, Set<BlockPos> wood) {
            Set<BlockPos> wanted = new HashSet<>();
            tree.branches.stream().map(this::at).filter(this::free).forEach(wanted::add);
            Set<BlockPos> deep = new HashSet<>();
            tree.roots.stream().map(this::at).filter(this::free).filter(pos -> sturdy(pos.below())).forEach(deep::add);
            wanted.addAll(deep);
            wanted.removeAll(wood);
            Set<BlockPos> held = new LinkedHashSet<>();
            Deque<BlockPos> next = new ArrayDeque<>(wood);
            while (!next.isEmpty()) {
                BlockPos pos = next.remove();
                for (Direction side : Direction.values()) {
                    BlockPos beside = pos.relative(side);
                    if (wanted.contains(beside) && held.add(beside)) {
                        next.add(beside);
                    }
                }
            }
            held.forEach(pos -> set(pos, MagiWoods.GLOOM_BRANCH.get().defaultBlockState()));
            for (BlockPos pos : held) {
                BlockState joined = MagiWoods.GLOOM_BRANCH.get().among(level, pos);
                set(pos, deep.contains(pos) ? joined.setValue(PipeBlock.DOWN, true) : joined);
            }
        }

        private boolean sturdy(BlockPos pos) {
            return level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP);
        }

        /** Each leaf knows how far it is from the wood, or it would fall. */
        private void leaves(Sketch tree, Set<BlockPos> wood) {
            Set<BlockPos> wanted = new HashSet<>();
            tree.leaves.stream().map(this::at).filter(pos -> !wood.contains(pos)).filter(this::free).forEach(wanted::add);
            BlockState leaf = MagiWoods.SETS.get(Timber.GLOOM).leaves().get().defaultBlockState();
            Set<BlockPos> edge = wood;
            for (int far = 1; far < LeavesBlock.DECAY_DISTANCE; far++) {
                Set<BlockPos> reached = new LinkedHashSet<>();
                for (BlockPos pos : edge) {
                    for (Direction side : Direction.values()) {
                        if (wanted.remove(pos.relative(side))) {
                            reached.add(pos.relative(side));
                        }
                    }
                }
                for (BlockPos pos : reached) {
                    set(pos, leaf.setValue(LeavesBlock.DISTANCE, far));
                }
                edge = reached;
            }
        }

        private void hang(BlockPos from, int length) {
            HangingPlantBlock vine = MagiPlants.MIST_VINE.get();
            BlockPos pos = from;
            for (int i = 0; i < length && level.isEmptyBlock(pos) && vine.defaultBlockState().canSurvive(level, pos); i++) {
                set(pos, vine.defaultBlockState());
                if (i > 0) {
                    set(pos.above(), vine.defaultBlockState().setValue(HangingPlantBlock.TIP, false));
                }
                pos = pos.below();
            }
        }

        private void set(BlockPos pos, BlockState state) {
            level.setBlock(pos, state, UPDATE);
        }
    }
}
