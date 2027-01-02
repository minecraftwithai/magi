package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Nodes;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.api.Trees;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.RoseColor;
import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.brew.RuneCircle;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The path, the altar, the recipes and the roses. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class WizardGameTests {
    private static final BlockPos PLACE = new BlockPos(1, 1, 1);

    private WizardGameTests() {
    }

    private static Item craft(GameTestHelper helper, Item... items) {
        var grid = new TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
            @Override
            public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(net.minecraft.world.entity.player.Player player) {
                return true;
            }
        }, 3, 3, NonNullList.withSize(9, ItemStack.EMPTY));
        for (int slot = 0; slot < items.length; slot++) {
            grid.setItem(slot, new ItemStack(items[slot]));
        }
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.assemble(grid, helper.getLevel().registryAccess()).getItem()).orElse(Items.AIR);
    }

    /** Of the game, or of the trees of the mod. */
    private static ResourceLocation planks(Wood wood) {
        String name = wood.name().toLowerCase(Locale.ROOT) + "_planks";
        return Arrays.stream(Timber.values()).anyMatch(one -> one.wood() == wood) ? Magi.id(name) : ResourceLocation.withDefaultNamespace(name);
    }

    @GameTest(template = "empty")
    public static void thePlankChoosesTheWand(GameTestHelper helper) {
        for (Wood wood : Wood.values()) {
            Item plank = ForgeRegistries.ITEMS.getValue(planks(wood));
            equal(helper, MagiItems.WANDS.get(wood).get(), craft(helper, Items.AIR, Items.AIR, MagiItems.GROVE_BRANCH.get(), Items.AIR, Items.STRING,
                    Items.AIR, plank), wood.wandName());
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void eachRoseGivesItsColor(GameTestHelper helper) {
        Map<RoseColor, Item> dyes = Map.of(RoseColor.VIOLET, Items.PURPLE_DYE, RoseColor.BLACK, Items.BLACK_DYE,
                RoseColor.WINE, Items.RED_DYE, RoseColor.EMBER, Items.ORANGE_DYE);
        dyes.forEach((color, dye) -> equal(helper, dye, craft(helper, MagiItems.ROSES.get(color).get()), color.blockName()));
        helper.succeed();
    }

    private static List<Item> drops(GameTestHelper helper, Block block) {
        return Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(PLACE), null).stream()
                .map(ItemStack::getItem).toList();
    }

    @GameTest(template = "empty")
    public static void aRoseGoesInAPotAndDrops(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        for (RoseColor color : RoseColor.values()) {
            Item rose = MagiItems.ROSES.get(color).get();
            helper.setBlock(PLACE, Blocks.FLOWER_POT);
            use(helper, player, new ItemStack(rose));
            helper.assertBlockPresent(MagiBlocks.POTTED_ROSES.get(color).get(), PLACE);
            equal(helper, List.of(rose), drops(helper, MagiBlocks.ROSES.get(color).get()), "the rose");
            equal(helper, List.of(Items.FLOWER_POT, rose), drops(helper, MagiBlocks.POTTED_ROSES.get(color).get()), "the pot");
        }
        equal(helper, List.of(MagiItems.WITCH_ALTAR.get()), drops(helper, MagiBlocks.WITCH_ALTAR.get()), "the altar");
        helper.succeed();
    }

    private static void use(GameTestHelper helper, ServerPlayer player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockPos pos = helper.absolutePos(PLACE);
        helper.getBlockState(PLACE).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
    }

    private static boolean repaired(GameTestHelper helper) {
        BlockState state = helper.getBlockState(PLACE);
        return state.getValue(WitchAltarBlock.REPAIRED);
    }

    private static double experience(ServerPlayer player) {
        return Progression.mastery(player, Wizard.MAGIC).orElseThrow().experience();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void theBrewMakesAWizard(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack brew = new ItemStack(MagiItems.WITCH_BREW.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, brew);
        equal(helper, true, brew.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "drinking");
        equal(helper, false, Wizard.is(player), "before the last gulp");
        equal(helper, Items.GLASS_BOTTLE, brew.finishUsingItem(helper.getLevel(), player).getItem(), "what is left");
        equal(helper, true, Wizard.is(player), "after it");
        player.stopUsingItem();
        ItemStack another = new ItemStack(MagiItems.WITCH_BREW.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, another);
        equal(helper, false, another.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "again");
        equal(helper, 1, circles(player), "the runes");
        helper.runAfterDelay(RuneCircle.END + 20, () -> {
            equal(helper, 0, circles(player), "the runes, later");
            helper.succeed();
        });
    }

    private static int circles(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(RuneCircle.class, player.getBoundingBox().inflate(3)).size();
    }

    @GameTest(template = "empty")
    public static void aBowlAndAStickMakeTheSpoon(GameTestHelper helper) {
        equal(helper, MagiItems.WOODEN_SPOON.get(), craft(helper, Items.BOWL, Items.STICK), "the spoon");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void threeShardsMendTheAltar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        helper.setBlock(PLACE, MagiBlocks.WITCH_ALTAR.get());
        ItemStack shards = new ItemStack(MagiItems.ALTAR_SHARD.get(), 2);
        use(helper, player, shards);
        equal(helper, false, repaired(helper), "with two");
        equal(helper, 2, shards.getCount(), "the two");
        Progression.enter(player, Wizard.PATH);
        shards.setCount(5);
        use(helper, player, shards);
        equal(helper, true, repaired(helper), "with five");
        equal(helper, 2, shards.getCount(), "what is left");
        near(helper, 60, experience(player), "the experience");
        helper.setBlock(PLACE, MagiBlocks.WITCH_ALTAR.get());
        use(helper, player, new ItemStack(Items.AMETHYST_SHARD, 3));
        near(helper, 60, experience(player), "the experience of another one");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theMendedAltarLetsAWizardLearn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        helper.setBlock(PLACE, MagiBlocks.WITCH_ALTAR.get().defaultBlockState().setValue(WitchAltarBlock.REPAIRED, true));
        use(helper, player, ItemStack.EMPTY);
        equal(helper, false, Trees.mayChange(player, Spells.LEVITATE), "someone who is not a wizard");
        Progression.enter(player, Wizard.PATH);
        equal(helper, false, Trees.mayChange(player, Spells.LEVITATE), "before using it");
        use(helper, player, ItemStack.EMPTY);
        equal(helper, false, Trees.mayChange(player, Spells.LEVITATE), "from far");
        player.moveTo(helper.absolutePos(PLACE.above()).getCenter());
        use(helper, player, ItemStack.EMPTY);
        equal(helper, true, Trees.mayChange(player, Spells.LEVITATE), "a wizard");
        helper.setBlock(PLACE, Blocks.AIR);
        equal(helper, false, Trees.mayChange(player, Spells.LEVITATE), "with the altar gone");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theFirstStepsReachTheFirstSpell(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Progression.enter(player, Wizard.PATH);
        near(helper, 40, Reserves.get(player, Wizard.MANA).orElseThrow().max(), "mana of level 1");
        Wizard.first(player, Wizard.MEND_ALTAR);
        ItemStack wand = new ItemStack(MagiItems.WANDS.get(Wood.BIRCH).get());
        ForgeEventFactory.firePlayerCraftingEvent(player, wand, player.getInventory());
        ForgeEventFactory.firePlayerCraftingEvent(player, wand, player.getInventory());
        equal(helper, 2, Progression.activeLevel(player, Wizard.MAGIC), "the level");
        near(helper, 20, experience(player), "the experience");
        player.getInventory().add(new ItemStack(MagiItems.RAVEN_FEATHER.get()));
        equal(helper, true, Nodes.learn(player, Spells.LEVITATE).done(), "learning");
        equal(helper, true, Nodes.prepare(player, Spells.LEVITATE).done(), "preparing");
        equal(helper, false, Powers.hasFocus(player, Wizard.PATH), "with no wand");
        player.setItemInHand(InteractionHand.OFF_HAND, wand);
        equal(helper, Optional.of(Spells.LEVITATE), Powers.selected(player, Wizard.PATH), "the spell of the wand");
        equal(helper, Optional.of(Wizard.PATH), Powers.shownPath(player), "with the wand in the other hand");
        equal(helper, 8, Powers.bar(player, Wizard.PATH).size(), "the places");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theWandCasts(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.BIRCH);
        near(helper, 130, Reserves.get(player, Wizard.MANA).orElseThrow().value(), "mana before");
        Powers.select(player, Wizard.PATH, Powers.bar(player, Wizard.PATH).indexOf(Optional.of(Spells.BREATHING)));
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        near(helper, 110, Reserves.get(player, Wizard.MANA).orElseThrow().value(), "mana after");
        near(helper, 15, experience(player), "the experience of a spell");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyDataFileIsUsed(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Progression.enter(player, Wizard.PATH);
        equal(helper, List.of(Wizard.MAGIC, Magi.id("potions"), Magi.id("transmutation")), Progression.order(player, Wizard.PATH), "masteries");
        for (ResourceLocation spell : List.of(Spells.LEVITATE, Spells.REPULSE, Spells.FIRE, Spells.BREATHING)) {
            equal(helper, true, Nodes.get(player, spell).isPresent(), spell + "");
        }
        helper.succeed();
    }
}
