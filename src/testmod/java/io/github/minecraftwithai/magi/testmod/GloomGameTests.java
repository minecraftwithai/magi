package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiHaunted;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.haunted.CrackedBellBlock;
import io.github.minecraftwithai.magi.haunted.CrackedBellEntity;
import io.github.minecraftwithai.magi.haunted.GravestoneBlock;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.tree.BranchBlock;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.wand.Wood;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The gloom wood, its trees and its wand, and what is of the cemetery. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class GloomGameTests {
    private static final int REACH = 14;

    private GloomGameTests() {
    }

    private static BlockState branch() {
        return MagiWoods.GLOOM_BRANCH.get().defaultBlockState();
    }

    private static boolean grow(GameTestHelper helper, String tree, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ConfiguredFeature<?, ?> feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOptional(Magi.id(tree)).orElseThrow();
        return feature.place(level, level.getChunkSource().getGenerator(), level.random, at);
    }

    private static Iterable<BlockPos> around(BlockPos ground) {
        return BlockPos.betweenClosed(ground.offset(-REACH, -4, -REACH), ground.offset(REACH, 24, REACH));
    }

    /** Many of each one, as no two are the same: every piece is held, and no leaf is going to fall. */
    @GameTest(template = "empty", batch = "gloom_trees", timeoutTicks = 400)
    public static void theGloomTreesHoldTogether(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = BlockPos.containing(at(helper, 0, 60));
        Block leaves = MagiWoods.SETS.get(Timber.GLOOM).leaves().get();
        for (String tree : List.of("gloom_tree", "dead_gloom_tree_small", "dead_gloom_tree_medium", "dead_gloom_tree_large")) {
            for (int i = 0; i < 8; i++) {
                BlockPos.betweenClosed(ground.offset(-REACH, 0, -REACH), ground.offset(REACH, 0, REACH))
                        .forEach(pos -> level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16));
                // A step in the ground.
                BlockPos.betweenClosed(ground.offset(1, 0, -REACH), ground.offset(REACH, 0, REACH)).forEach(pos -> level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 2 | 16));
                if (i % 2 == 1) {
                    BlockPos.betweenClosed(ground.offset(1, 0, -REACH), ground.offset(REACH, 0, REACH)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16));
                }
                helper.assertTrue(grow(helper, tree, ground.above()), tree + " did not grow");
                Set<BlockPos> wood = new HashSet<>();
                Set<BlockPos> branches = new HashSet<>();
                int foliage = 0;
                for (BlockPos pos : around(ground)) {
                    BlockState state = level.getBlockState(pos);
                    if (state.is(MagiWoods.GLOOM_BRANCH.get())) {
                        branches.add(pos.immutable());
                        for (Direction side : Direction.values()) {
                            BlockState beside = level.getBlockState(pos.relative(side));
                            boolean end = state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side));
                            boolean joins = MagiWoods.GLOOM_BRANCH.get().joins(beside);
                            helper.assertTrue(end == joins || end && side == Direction.DOWN && beside.isSolid(), tree + ": a loose end to " + side + " of " + state);
                        }
                    } else if (MagiWoods.GLOOM_BRANCH.get().joins(state)) {
                        wood.add(pos.immutable());
                    } else if (state.is(leaves)) {
                        foliage++;
                        helper.assertTrue(state.getValue(LeavesBlock.DISTANCE) < LeavesBlock.DECAY_DISTANCE, "a leaf too far");
                    }
                }
                Deque<BlockPos> next = new ArrayDeque<>(wood);
                while (!next.isEmpty()) {
                    BlockPos pos = next.remove();
                    Direction.stream().map(pos::relative).filter(branches::remove).forEach(next::add);
                }
                equal(helper, Set.of(), branches, tree + ": branches that nothing holds");
                helper.assertTrue(wood.size() >= 3 && (foliage > 100) == tree.equals("gloom_tree"), tree + ": " + wood.size() + " of wood, " + foliage + " leaves");
                around(ground).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16));
            }
        }
        BlockPos stone = ground.above();
        level.setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
        helper.assertTrue(!grow(helper, "gloom_tree", stone), "it grew on stone");
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(ground.above(4), Blocks.STONE.defaultBlockState());
        helper.assertTrue(!grow(helper, "gloom_tree", stone), "it grew through a roof");
        level.setBlockAndUpdate(ground.above(4), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(ground, Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theBranchesJoin(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos floor = helper.absolutePos(new BlockPos(0, 1, 0));
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiWoods.GLOOM_BRANCH.get(), 8));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(floor.getCenter(), Direction.UP, floor, false)));
        BlockPos first = floor.above();
        equal(helper, branch().setValue(PipeBlock.DOWN, true), level.getBlockState(first), "on the ground");
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(first.getCenter(), Direction.UP, first, false)));
        equal(helper, branch().setValue(PipeBlock.DOWN, true).setValue(PipeBlock.UP, true), level.getBlockState(first), "with another on it");
        level.setBlockAndUpdate(first.above(2), MagiWoods.SETS.get(Timber.GLOOM).log().get().defaultBlockState());
        helper.assertTrue(level.getBlockState(first.above()).getValue(PipeBlock.UP), "to the trunk");
        level.setBlockAndUpdate(first.above(2), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(first.above(2), Blocks.AIR.defaultBlockState());
        helper.assertTrue(!level.getBlockState(first.above()).getValue(PipeBlock.UP), "the trunk is gone");
        level.setBlockAndUpdate(floor, Blocks.AIR.defaultBlockState());
        helper.assertTrue(!level.getBlockState(first).getValue(PipeBlock.DOWN) && level.getBlockState(first).getBlock() instanceof BranchBlock, "the ground is gone");
        level.setBlockAndUpdate(first, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(first.above(), Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theGravestonesTurn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        for (var stone : List.of(MagiHaunted.GRAVESTONE_ARCH, MagiHaunted.GRAVESTONE_CROSS, MagiHaunted.GRAVESTONE_BROKEN, MagiHaunted.GRAVESTONE_WITCH)) {
            BlockState state = stone.get().defaultBlockState();
            var north = state.getShape(level, pos).bounds();
            var east = state.setValue(GravestoneBlock.FACING, Direction.EAST).getShape(level, pos).bounds();
            near(helper, north.getXsize(), east.getZsize(), stone.getId() + " to the east");
            near(helper, north.getYsize(), stone == MagiHaunted.GRAVESTONE_WITCH ? 1.5 : north.getYsize(), "how tall it is");
            helper.assertTrue(north.getXsize() > north.getZsize(), "wider than it is deep");
            equal(helper, List.of(stone.get().asItem()), Block.getDrops(state, level, pos, null).stream().map(ItemStack::getItem).toList(), "what it leaves");
            helper.assertTrue(new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(state) && !new ItemStack(Items.IRON_AXE).isCorrectToolForDrops(state), "a pickaxe");
        }
        // The tall side of the broken one goes around with it.
        BlockState broken = MagiHaunted.GRAVESTONE_BROKEN.get().defaultBlockState();
        Vec3 tall = new Vec3(12.5 / 16, 10.5 / 16, 0.5);
        helper.assertTrue(broken.getShape(level, pos).bounds().contains(tall) && !inside(broken, level, pos, new Vec3(1 - tall.x, tall.y, tall.z)) && inside(broken, level, pos, tall), "north");
        helper.assertTrue(inside(broken.setValue(GravestoneBlock.FACING, Direction.SOUTH), level, pos, new Vec3(1 - tall.x, tall.y, tall.z)), "south");
        helper.assertTrue(inside(broken.setValue(GravestoneBlock.FACING, Direction.EAST), level, pos, new Vec3(0.5, tall.y, tall.x)), "east");
        helper.assertTrue(inside(broken.setValue(GravestoneBlock.FACING, Direction.WEST), level, pos, new Vec3(0.5, tall.y, 1 - tall.x)), "west");
        helper.succeed();
    }

    private static boolean inside(BlockState state, ServerLevel level, BlockPos pos, Vec3 point) {
        return state.getShape(level, pos).toAabbs().stream().anyMatch(box -> box.contains(point));
    }

    @GameTest(template = "empty", timeoutTicks = 120)
    public static void theCrackedBellSwings(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos pos = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockState state = MagiHaunted.CRACKED_BELL.get().defaultBlockState().setValue(CrackedBellBlock.FACING, Direction.NORTH);
        level.setBlockAndUpdate(pos, state);
        CrackedBellEntity bell = (CrackedBellEntity) level.getBlockEntity(pos);
        helper.assertTrue(!hit(player, state, pos, Direction.EAST, 0.5) && !hit(player, state, pos, Direction.NORTH, 0.9), "not by the post nor by the bar");
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(!bell.isSwinging(), "it is still");
            helper.assertTrue(hit(player, state, pos, Direction.SOUTH, 0.5), "from behind");
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(bell.isSwinging() && bell.side() == Direction.SOUTH, "it swings");
                helper.runAfterDelay(55, () -> {
                    helper.assertTrue(!bell.isSwinging(), "it calmed down");
                    Snowball ball = new Snowball(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() - 2);
                    ball.setDeltaMovement(0, 0.05, 1);
                    level.addFreshEntity(ball);
                    helper.runAfterDelay(8, () -> {
                        helper.assertTrue(bell.isSwinging() && bell.side() == Direction.NORTH, "a snowball rings it");
                        level.removeBlock(pos, false);
                        helper.succeed();
                    });
                });
            });
        });
    }

    private static boolean hit(ServerPlayer player, BlockState state, BlockPos pos, Direction side, double high) {
        Vec3 at = Vec3.atBottomCenterOf(pos).add(side.getStepX() * 0.3, high, side.getStepZ() * 0.3);
        return state.use(player.level(), player, InteractionHand.MAIN_HAND, new BlockHitResult(at, side, pos, false)).consumesAction();
    }

    @GameTest(template = "empty", batch = "wood_gloom", timeoutTicks = 60)
    public static void theGloomWoodMarks(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        Husk first = mob(helper, EntityType.HUSK, 0, 3);
        Powers.use(player, Spells.REPULSE);
        helper.assertTrue(first.getHealth() < first.getMaxHealth() && !first.hasEffect(MobEffects.GLOWING), "with oak nothing glows");
        first.discard();
        ServerPlayer other = wizard(helper, Wood.GLOOM);
        Husk husk = mob(helper, EntityType.HUSK, 0, 4);
        Powers.use(other, Spells.FIRE);
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), "it was hit");
            var glow = husk.getEffect(MobEffects.GLOWING);
            helper.assertTrue(glow != null && glow.getDuration() > 80 && glow.getDuration() <= 100, "it glows for five seconds: " + glow);
            helper.assertTrue(!other.hasEffect(MobEffects.GLOWING), "the wizard does not");
            husk.discard();
            helper.succeed();
        });
    }
}
