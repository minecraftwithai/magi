package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.RoseColor;
import io.github.minecraftwithai.magi.brew.BrewCauldronBlock;
import io.github.minecraftwithai.magi.brew.BrewCauldronEntity;
import io.github.minecraftwithai.magi.brew.BrewStage;
import io.github.minecraftwithai.magi.brew.WitchBrewItem;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The clicks go the whole way of the game, events included. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class BrewGameTests {
    private static final BlockPos FIRE = new BlockPos(0, 1, 0);
    private static final BlockPos POT = FIRE.above();
    private static final BlockState WATER = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);

    private BrewGameTests() {
    }

    private static List<Item> ingredients(Item rose) {
        List<Item> all = new ArrayList<>(List.of(MagiItems.WITCH_FINGER.get(), MagiItems.MOON_RABBIT_TAIL.get(), MagiItems.RAVEN_FEATHER.get(),
                MagiItems.WITCH_TOAD_FOOT.get(), Items.BONE, rose, Items.SUGAR));
        Collections.shuffle(all);
        return all;
    }

    private static ServerPlayer cook(GameTestHelper helper, BlockState heat) {
        helper.setBlock(FIRE, heat);
        helper.setBlock(POT, WATER);
        return join(helper);
    }

    /** Clicks with so many of it, and gives what is in the hand afterwards. */
    private static ItemStack click(GameTestHelper helper, ServerPlayer player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockPos pos = helper.absolutePos(POT);
        player.gameMode.useItemOn(player, helper.getLevel(), held, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
        return player.getMainHandItem();
    }

    private static void add(GameTestHelper helper, ServerPlayer player, Item item) {
        equal(helper, 1, click(helper, player, new ItemStack(item, 2)).getCount(), "left of " + item);
    }

    private static void stir(GameTestHelper helper, ServerPlayer player, int times) {
        for (int i = 0; i < times; i++) {
            click(helper, player, new ItemStack(MagiItems.WOODEN_SPOON.get()));
            player.getCooldowns().removeCooldown(MagiItems.WOODEN_SPOON.get());
        }
    }

    private static void is(GameTestHelper helper, BrewStage stage) {
        helper.assertBlockPresent(MagiBlocks.BREW_CAULDRON.get(), POT);
        equal(helper, stage, helper.getBlockState(POT).getValue(BrewCauldronBlock.STAGE), "the brew");
    }

    private static ItemStack brew(GameTestHelper helper, ServerPlayer player, Item rose) {
        for (Item item : ingredients(rose)) {
            add(helper, player, item);
            is(helper, BrewStage.MIX);
        }
        stir(helper, player, BrewCauldronEntity.STIRS - 1);
        is(helper, BrewStage.MIX);
        stir(helper, player, 1);
        is(helper, BrewStage.READY);
        equal(helper, 15, helper.getBlockState(POT).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POT)), "its signal");
        ItemStack bottle = click(helper, player, new ItemStack(Items.GLASS_BOTTLE));
        helper.assertBlockPresent(Blocks.CAULDRON, POT);
        return bottle;
    }

    /** Over each fire, in any order. */
    @GameTest(template = "empty")
    public static void theBrewIsMade(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        for (Block heat : List.of(Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE, Blocks.MAGMA_BLOCK)) {
            helper.setBlock(FIRE, heat);
            helper.setBlock(POT, WATER);
            ItemStack bottle = brew(helper, player, Items.POPPY);
            helper.assertTrue(bottle.is(MagiItems.WITCH_BREW.get()) && bottle.getCount() == 1, "in the bottle: " + bottle);
            bottle.getItem().finishUsingItem(bottle.copy(), helper.getLevel(), join(helper));
        }
        ItemStack bottle = player.getMainHandItem();
        bottle.getItem().finishUsingItem(bottle, helper.getLevel(), player);
        equal(helper, true, Wizard.is(player), "a wizard");
        equal(helper, 1, Progression.activeLevel(player, Wizard.MAGIC), "the level of Magic");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theWitchRoseMakesItStronger(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        ItemStack bottle = brew(helper, player, MagiItems.ROSES.get(RoseColor.EMBER).get());
        equal(helper, true, bottle.hasTag() && bottle.getTag().getBoolean(WitchBrewItem.WITCH_ROSE), "it says so");
        bottle.getItem().finishUsingItem(bottle, helper.getLevel(), player);
        equal(helper, 2, Progression.activeLevel(player, Wizard.MAGIC), "the level of Magic");
        helper.succeed();
    }

    /** Nothing is spent without a fire, or without all the water. */
    @GameTest(template = "empty")
    public static void itAsksForFireAndWater(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        equal(helper, 2, click(helper, player, new ItemStack(Items.SUGAR, 2)).getCount(), "over a campfire that is out");
        helper.setBlock(FIRE, Blocks.CAMPFIRE);
        helper.setBlock(POT, WATER.setValue(LayeredCauldronBlock.LEVEL, 2));
        equal(helper, 2, click(helper, player, new ItemStack(Items.SUGAR, 2)).getCount(), "with less water");
        helper.assertBlockPresent(Blocks.WATER_CAULDRON, POT);
        helper.setBlock(POT, WATER);
        equal(helper, 1, click(helper, player, new ItemStack(Items.SUGAR, 2)).getCount(), "with both");
        helper.setBlock(FIRE, Blocks.STONE);
        equal(helper, 2, click(helper, player, new ItemStack(Items.BONE, 2)).getCount(), "after the fire is gone");
        is(helper, BrewStage.MIX);
        helper.succeed();
    }

    /** The water of the cauldron still does what it does in the game. */
    @GameTest(template = "empty")
    public static void theCommonCauldronIsTheSame(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        click(helper, player, new ItemStack(Items.GLASS_BOTTLE));
        equal(helper, Items.POTION, player.getMainHandItem().getItem(), "a bottle of water");
        equal(helper, WATER.setValue(LayeredCauldronBlock.LEVEL, 2), helper.getBlockState(POT), "one bottle less");
        helper.setBlock(POT, WATER);
        equal(helper, 2, click(helper, player, new ItemStack(Items.RABBIT_FOOT, 2)).getCount(), "what no recipe begins with");
        helper.assertBlockPresent(Blocks.WATER_CAULDRON, POT);
        helper.succeed();
    }

    /** Twice the same, or what does not belong to it; the spoon throws it out. */
    @GameTest(template = "empty")
    public static void theWrongThingRuinsIt(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        for (Item wrong : List.of(Items.SUGAR, Items.RABBIT_FOOT, Items.FEATHER)) {
            helper.setBlock(POT, WATER);
            add(helper, player, Items.SUGAR);
            is(helper, BrewStage.MIX);
            add(helper, player, wrong);
            is(helper, BrewStage.RUINED);
            equal(helper, 1, click(helper, player, new ItemStack(Items.GLASS_BOTTLE, 2)).getCount(), "it breaks the glass");
            is(helper, BrewStage.RUINED);
            equal(helper, 2, click(helper, player, new ItemStack(Items.BONE, 2)).getCount(), "nothing more goes in");
            stir(helper, player, 1);
            helper.assertBlockPresent(Blocks.CAULDRON, POT);
        }
        helper.succeed();
    }

    /** A flask with a shell takes the dead broth out, and comes back from a good brew too. */
    @GameTest(template = "empty")
    public static void theShellFlaskLasts(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        add(helper, player, Items.SUGAR);
        add(helper, player, Items.FEATHER);
        is(helper, BrewStage.RUINED);
        ItemStack flask = click(helper, player, new ItemStack(MagiReef.SHELL_FLASK.get()));
        equal(helper, MagiReef.SHELL_FLASK.get(), flask.getItem(), "the flask");
        helper.assertBlockPresent(Blocks.CAULDRON, POT);
        helper.setBlock(POT, WATER);
        ingredients(Items.POPPY).forEach(item -> add(helper, player, item));
        stir(helper, player, BrewCauldronEntity.STIRS);
        is(helper, BrewStage.READY);
        ItemStack brew = click(helper, player, new ItemStack(MagiReef.SHELL_FLASK.get()));
        helper.assertTrue(!brew.is(MagiReef.SHELL_FLASK.get()) && !brew.isEmpty(), "filled: " + brew);
        player.setItemInHand(InteractionHand.MAIN_HAND, brew);
        equal(helper, MagiReef.SHELL_FLASK.get(), brew.finishUsingItem(helper.getLevel(), player).getItem(), "after it is drunk");
        helper.succeed();
    }

    /** Stirred too early it is only stirred, and what is not an ingredient does not go in. */
    @GameTest(template = "empty")
    public static void theSpoonWaitsForAll(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        List<Item> all = ingredients(Items.POPPY);
        add(helper, player, all.get(0));
        stir(helper, player, 5);
        is(helper, BrewStage.MIX);
        equal(helper, 2, click(helper, player, new ItemStack(Items.DIAMOND, 2)).getCount(), "diamonds");
        equal(helper, Items.GLASS_BOTTLE, click(helper, player, new ItemStack(Items.GLASS_BOTTLE)).getItem(), "too early for a bottle");
        all.subList(1, all.size()).forEach(item -> add(helper, player, item));
        stir(helper, player, BrewCauldronEntity.STIRS - 1);
        is(helper, BrewStage.MIX);
        stir(helper, player, 1);
        is(helper, BrewStage.READY);
        helper.succeed();
    }

    /** Saved in the middle, and broken: only the cauldron falls. */
    @GameTest(template = "empty")
    public static void theCauldronRemembers(GameTestHelper helper) {
        ServerPlayer player = cook(helper, Blocks.CAMPFIRE.defaultBlockState());
        List<Item> all = ingredients(Items.POPPY);
        all.subList(0, 4).forEach(item -> add(helper, player, item));
        var tag = helper.getBlockEntity(POT).saveWithoutMetadata();
        helper.setBlock(POT, Blocks.AIR);
        helper.setBlock(POT, MagiBlocks.BREW_CAULDRON.get());
        helper.getBlockEntity(POT).load(tag);
        equal(helper, 4, helper.getBlockState(POT).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POT)), "its signal");
        all.subList(4, all.size()).forEach(item -> add(helper, player, item));
        stir(helper, player, BrewCauldronEntity.STIRS);
        is(helper, BrewStage.READY);
        var drops = Block.getDrops(helper.getBlockState(POT), helper.getLevel(), helper.absolutePos(POT), helper.getBlockEntity(POT));
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.CAULDRON), "what falls: " + drops);
        helper.succeed();
    }
}
