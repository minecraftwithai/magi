package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.tower.Boulder;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import io.github.minecraftwithai.magi.tower.TowerGolem.Act;
import io.github.minecraftwithai.magi.tower.TowerPedestalBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** On a floor in the sky: the golem in the middle, looking to the south, and the pedestal two blocks to its west. One at a time. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class GolemGameTests {
    private static final int WIDE = 18;
    private static final double PEDESTAL = -3;

    private GolemGameTests() {
    }

    private static TowerGolem golem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos middle = BlockPos.containing(at(helper, 0, 0));
        AABB all = new AABB(middle).inflate(64);
        level.getEntitiesOfClass(Entity.class, all, one -> !(one instanceof Player)).forEach(Entity::discard);
        // Who came in for the tests before.
        level.getEntitiesOfClass(ServerPlayer.class, all).forEach(level.getServer().getPlayerList()::remove);
        BlockPos.betweenClosed(middle.offset(-WIDE, -1, -WIDE), middle.offset(WIDE, 4, WIDE)).forEach(pos ->
                level.setBlock(pos, (pos.getY() < middle.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS));
        level.setBlockAndUpdate(pedestal(helper), MagiBlocks.TOWER_PEDESTAL.get().defaultBlockState().setValue(TowerPedestalBlock.STONE, true));
        TowerGolem golem = MagiEntities.TOWER_GOLEM.get().create(level);
        golem.moveTo(at(helper, 0, 0).x, middle.getY(), at(helper, 0, 0).z, 0, 0);
        level.addFreshEntity(golem);
        return golem;
    }

    private static BlockPos pedestal(GameTestHelper helper) {
        return BlockPos.containing(at(helper, PEDESTAL, 0));
    }

    private static ServerPlayer player(GameTestHelper helper, double south) {
        ServerPlayer player = join(helper);
        put(helper, player, south);
        return player;
    }

    private static void click(GameTestHelper helper, BlockPos pos, ServerPlayer player) {
        helper.getLevel().getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
    }

    private static int dropped(TowerGolem golem, Item item) {
        return golem.level().getEntitiesOfClass(ItemEntity.class, golem.getBoundingBox().inflate(16), one -> one.getItem().is(item)).stream()
                .mapToInt(one -> one.getItem().getCount()).sum();
    }

    private static void is(GameTestHelper helper, TowerGolem golem, Act act) {
        equal(helper, act, golem.act(), "what it does, at " + golem.position().subtract(at(helper, 0, 0)) + " turned " + golem.getYRot());
    }

    @GameTest(template = "empty", batch = "golem_sleeps")
    public static void itSleepsWhileNobodyBothersIt(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        Vec3 place = golem.position();
        player(helper, 3);
        helper.runAfterDelay(90, () -> {
            is(helper, golem, Act.SLEEP);
            near(helper, 0, golem.position().distanceTo(place), "how far it went");
            helper.succeed();
        });
    }

    /** It wakes up, fights who took the stone, and sleeps in its place when the stone is back. */
    @GameTest(template = "empty", batch = "golem_stone", timeoutTicks = 900)
    public static void theStoneWakesItAndCalmsIt(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer thief = player(helper, 9);
        click(helper, pedestal(helper), thief);
        is(helper, golem, Act.WAKE);
        helper.startSequence()
                .thenWaitUntil(() -> is(helper, golem, Act.AWAKE))
                .thenExecute(() -> equal(helper, thief, golem.getTarget(), "its enemy"))
                .thenWaitUntil(() -> helper.assertTrue(golem.position().distanceTo(at(helper, 0, 0)) > 2.5, "it goes after the thief"))
                .thenExecute(() -> {
                    thief.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.PRECIOUS_STONE.get()));
                    click(helper, pedestal(helper), thief);
                    equal(helper, true, golem.getTarget() == null, "at peace");
                })
                .thenWaitUntil(() -> is(helper, golem, Act.LIE_DOWN))
                .thenWaitUntil(() -> is(helper, golem, Act.SLEEP))
                .thenExecute(() -> {
                    helper.assertTrue(golem.position().distanceTo(at(helper, 0, 0)) < 1, "in its place");
                    helper.assertTrue(Math.abs(golem.getYRot()) <= 1, "to where it looked: " + golem.getYRot());
                    equal(helper, 0, dropped(golem, MagiItems.GOLEM_TOKEN.get()), "tokens");
                })
                .thenSucceed();
    }

    /** Without the stone it stays awake, but it is not angry with anyone else. */
    @GameTest(template = "empty", batch = "golem_pedestal", timeoutTicks = 700)
    public static void theBrokenPedestalWakesIt(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer thief = player(helper, 9);
        ServerPlayer other = player(helper, 5);
        thief.gameMode.destroyBlock(pedestal(helper));
        is(helper, golem, Act.WAKE);
        helper.startSequence()
                .thenWaitUntil(() -> is(helper, golem, Act.AWAKE))
                .thenExecute(() -> {
                    equal(helper, thief, golem.getTarget(), "its enemy");
                    put(helper, thief, 60);
                })
                .thenIdle(200)
                .thenExecute(() -> {
                    is(helper, golem, Act.AWAKE);
                    equal(helper, true, golem.getTarget() == null, "who runs away is left alone");
                    equal(helper, other.getMaxHealth(), other.getHealth(), "the other one");
                })
                .thenSucceed();
    }

    @GameTest(template = "empty", batch = "golem_slam", timeoutTicks = 300)
    public static void theFistsHurtWhoIsNear(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer player = player(helper, 2.2);
        LivingEntity beside = mob(helper, EntityType.COW, 1.5, 2);
        LivingEntity far = mob(helper, EntityType.COW, 0, 8);
        player.attack(golem);
        is(helper, golem, Act.WAKE);
        helper.startSequence()
                .thenWaitUntil(() -> is(helper, golem, Act.SLAM))
                .thenExecute(() -> equal(helper, player.getMaxHealth(), player.getHealth(), "before the blow"))
                .thenWaitUntil(() -> is(helper, golem, Act.AWAKE))
                .thenExecute(() -> {
                    helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the player is hurt");
                    helper.assertTrue(beside.getHealth() < beside.getMaxHealth(), "and who is beside");
                    equal(helper, far.getMaxHealth(), far.getHealth(), "not who is far");
                })
                .thenSucceed();
    }

    /** With a hole between them, it throws. The world stays as it was. */
    @GameTest(template = "empty", batch = "golem_boulder", timeoutTicks = 400)
    public static void theBoulderReachesWhoIsFar(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer player = player(helper, 12);
        ServerLevel level = helper.getLevel();
        BlockPos middle = BlockPos.containing(at(helper, 0, 0));
        BlockPos.betweenClosed(middle.offset(-WIDE, -1, 5), middle.offset(WIDE, -1, 8)).forEach(pos -> level.removeBlock(pos, false));
        List<BlockState> before = BlockPos.betweenClosedStream(middle.offset(-WIDE, -1, -WIDE), middle.offset(WIDE, 4, WIDE)).map(level::getBlockState).toList();
        golem.hurt(level.damageSources().playerAttack(player), 1);
        helper.startSequence()
                .thenWaitUntil(() -> is(helper, golem, Act.THROW))
                .thenWaitUntil(() -> equal(helper, 1, level.getEntitiesOfClass(Boulder.class, golem.getBoundingBox().inflate(20)).size(), "boulders"))
                .thenWaitUntil(() -> helper.assertTrue(player.getHealth() < player.getMaxHealth(), "it hits"))
                .thenExecute(() -> {
                    equal(helper, 0, level.getEntitiesOfClass(Boulder.class, golem.getBoundingBox().inflate(20)).size(), "it breaks");
                    equal(helper, before, BlockPos.betweenClosedStream(middle.offset(-WIDE, -1, -WIDE), middle.offset(WIDE, 4, WIDE))
                            .map(level::getBlockState).toList(), "the world");
                })
                .thenSucceed();
    }

    /** Who mends the altar gets the token, once, and the golem sleeps again. */
    @GameTest(template = "empty", batch = "golem_altar", timeoutTicks = 900)
    public static void theMendedAltarGivesTheToken(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer wizard = wizardAtTheAltar(helper);
        // It hurts, and still it thanks.
        golem.hurt(helper.getLevel().damageSources().playerAttack(wizard), 1);
        BlockPos altar = altar(helper);
        click(helper, altar, wizard);
        equal(helper, true, helper.getLevel().getBlockState(altar).getValue(WitchAltarBlock.REPAIRED), "mended");
        helper.startSequence()
                .thenWaitUntil(() -> is(helper, golem, Act.GIVE))
                .thenWaitUntil(() -> is(helper, golem, Act.SLEEP))
                .thenExecute(() -> {
                    equal(helper, 1, dropped(golem, MagiItems.GOLEM_TOKEN.get()), "tokens");
                    equal(helper, wizard.getMaxHealth(), wizard.getHealth(), "nobody is hurt");
                    TowerGolem.altarMended(helper.getLevel(), altar, wizard);
                })
                .thenIdle(200)
                .thenExecute(() -> {
                    is(helper, golem, Act.SLEEP);
                    equal(helper, 1, dropped(golem, MagiItems.GOLEM_TOKEN.get()), "only one");
                })
                .thenSucceed();
    }

    private static BlockPos altar(GameTestHelper helper) {
        return BlockPos.containing(at(helper, 3, 4));
    }

    private static ServerPlayer wizardAtTheAltar(GameTestHelper helper) {
        helper.getLevel().setBlockAndUpdate(altar(helper), MagiBlocks.WITCH_ALTAR.get().defaultBlockState());
        ServerPlayer wizard = player(helper, 4);
        wizard.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.ALTAR_SHARD.get(), WitchAltarBlock.SHARDS));
        return wizard;
    }

    @GameTest(template = "empty", batch = "golem_death", timeoutTicks = 300)
    public static void itFallsApart(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer player = player(helper, 6);
        golem.hurt(helper.getLevel().damageSources().playerAttack(player), 1000);
        equal(helper, true, golem.isDeadOrDying(), "dead");
        helper.runAfterDelay(48, () -> equal(helper, false, golem.isRemoved(), "the stones are still there"));
        helper.runAfterDelay(70, () -> {
            equal(helper, true, golem.isRemoved(), "nothing is left");
            equal(helper, 1, dropped(golem, MagiItems.GOLEM_TOKEN.get()), "tokens");
            helper.succeed();
        });
    }

    /** What is saved: that it gave the token, that it is awake, its place. */
    @GameTest(template = "empty", batch = "golem_saved", timeoutTicks = 100)
    public static void itRemembers(GameTestHelper helper) {
        TowerGolem golem = golem(helper);
        ServerPlayer player = player(helper, 6);
        helper.runAfterDelay(5, () -> {
            CompoundTag tag = golem.saveWithoutId(new CompoundTag());
            equal(helper, false, tag.getBoolean("Awake"), "asleep");
            equal(helper, BlockPos.containing(at(helper, 0, 0)), BlockPos.of(tag.getLong("Home")), "its place");
            tag.putBoolean("TokenGiven", true);
            tag.putBoolean("Awake", true);
            golem.load(tag);
            is(helper, golem, Act.AWAKE);
            CompoundTag again = golem.saveWithoutId(new CompoundTag());
            equal(helper, true, again.getBoolean("Awake") && again.getBoolean("TokenGiven"), "saved again");
            golem.hurt(helper.getLevel().damageSources().playerAttack(player), 1000);
            equal(helper, 0, dropped(golem, MagiItems.GOLEM_TOKEN.get()), "it has no other token");
            helper.succeed();
        });
    }
}
