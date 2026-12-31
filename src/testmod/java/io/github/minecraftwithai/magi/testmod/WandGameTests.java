package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Cooldowns;
import io.github.minecraftwithai.japi.api.Modifiers;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.anvil.FusionMenu;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wand.Core;
import io.github.minecraftwithai.magi.wand.Wand;
import io.github.minecraftwithai.magi.wand.WandItem;
import io.github.minecraftwithai.magi.wand.WandThread;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** What is inside a wand: how it is put there, what it does, how it grows and how two of them become one. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class WandGameTests {
    private static final BlockPos PLACE = new BlockPos(0, 1, 0);

    private WandGameTests() {
    }

    private static ItemStack wand(Wood wood, Wand inside) {
        return inside.putIn(new ItemStack(MagiItems.WANDS.get(wood).get()));
    }

    private static Wand held(ServerPlayer player) {
        return Wand.in(player.getMainHandItem());
    }

    private static void hold(ServerPlayer player, Wand inside) {
        player.setItemInHand(InteractionHand.MAIN_HAND, wand(Wood.MANGROVE, inside));
    }

    private static double mana(ServerPlayer player) {
        return Reserves.get(player, Wizard.MANA).orElseThrow().value();
    }

    /** What it takes of the mana, with nothing to wait for. */
    private static double cost(ServerPlayer player, ResourceLocation spell) {
        Reserves.restore(player, Wizard.MANA, 1000);
        Cooldowns.clearAll(player);
        double before = mana(player);
        Powers.use(player, spell);
        return before - mana(player);
    }

    /** What the crafting table makes of these, in rows of three. */
    private static ItemStack craft(GameTestHelper helper, Item... grid) {
        ServerLevel level = helper.getLevel();
        TransientCraftingContainer table = new TransientCraftingContainer(join(helper).inventoryMenu, 3, 3);
        for (int i = 0; i < grid.length; i++) {
            table.setItem(i, new ItemStack(grid[i]));
        }
        Optional<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, level);
        return recipe.map(found -> found.assemble(table, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** Eight around one. */
    private static ItemStack around(GameTestHelper helper, Item loose, Item middle) {
        return craft(helper, loose, loose, loose, loose, middle, loose, loose, loose, loose);
    }

    @GameTest(template = "empty", batch = "wand_parts")
    public static void aWandKeepsItsCoreAndItsThread(GameTestHelper helper) {
        Item none = Items.AIR;
        for (Core core : Core.values()) {
            for (WandThread thread : WandThread.values()) {
                ItemStack made = craft(helper, none, none, core.item(), none, thread.item(), none, Items.CHERRY_PLANKS, none, none);
                helper.assertTrue(made.is(MagiItems.WANDS.get(Wood.CHERRY).get()), "a wand of " + core + " and " + thread + ": " + made);
                equal(helper, new Wand(core, thread, core.lowest(), 0, 0), Wand.in(made), "what is inside");
            }
        }
        equal(helper, Wand.of(Core.GROVE_BRANCH, WandThread.STRING), Wand.in(new ItemStack(MagiItems.WANDS.get(Wood.OAK).get())), "a wand of an older world");
        ItemStack broken = wand(Wood.OAK, Wand.of(Core.PALE_BONE, WandThread.STRING));
        broken.getTagElement("wand").putInt("attunement", 900);
        equal(helper, 20, Wand.in(broken).attunement(), "never more than its core allows");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_recipes")
    public static void theThreadsAreMade(GameTestHelper helper) {
        equal(helper, MagiItems.MOON_THREAD.get(), around(helper, Items.STRING, MagiItems.MOON_RABBIT_TAIL.get()).getItem(), "the moon thread");
        equal(helper, MagiItems.WEB_BALL.get(), around(helper, MagiItems.THICK_WEB.get(), Items.SLIME_BALL).getItem(), "the web ball");
        equal(helper, MagiItems.UNICORN_LOCK.get(), around(helper, MagiItems.UNICORN_HAIR.get(), Items.GOLD_INGOT).getItem(), "the unicorn lock");
        equal(helper, MagiItems.ROYAL_SILK.get(), around(helper, MagiItems.GOLDEN_THREAD.get(), MagiItems.EMPTY_SPOOL.get()).getItem(), "the royal silk");
        Item none = Items.AIR;
        equal(helper, MagiItems.EMPTY_SPOOL.get(), craft(helper, none, Items.OAK_PLANKS, none, Items.GOLD_NUGGET, Items.STICK, Items.GOLD_NUGGET,
                none, Items.BIRCH_PLANKS, none).getItem(), "the spool");
        Item marble = MagiItems.MARBLE.get();
        Item gold = Items.GOLD_INGOT;
        equal(helper, MagiItems.MARBLE_ANVIL.get(), craft(helper, marble, marble, marble, none, gold, none, gold, gold, gold).getItem(), "the anvil");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_grows")
    public static void onlySpellsThatDoSomethingCount(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        cost(player, Spells.REPULSE);
        equal(helper, 0, held(player).progress(), "with nobody there");
        Husk husk = mob(helper, EntityType.HUSK, 0, 3);
        husk.setInvulnerable(true);
        for (int i = 1; i <= 20; i++) {
            husk.setPos(at(helper, 0, 3));
            equal(helper, 1, held(player).attunement(), "before the spell " + i);
            cost(player, Spells.REPULSE);
        }
        equal(helper, Wand.of(Core.GROVE_BRANCH, WandThread.STRING).attunement() + 1, held(player).attunement(), "after 20");
        // The first dragon point asks for three times as many.
        hold(player, new Wand(Core.DRAGON_HEART, WandThread.STRING, 41, 5900, 0));
        cost(player, Spells.REPULSE);
        equal(helper, 42, held(player).attunement(), "after 60 with a dragon heart");
        hold(player, new Wand(Core.GROVE_BRANCH, WandThread.STRING, 10, 0, 0));
        cost(player, Spells.REPULSE);
        equal(helper, new Wand(Core.GROVE_BRANCH, WandThread.STRING, 10, 0, 0), held(player), "at the limit of the core");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_fire", timeoutTicks = 60)
    public static void fireCountsWhenItHits(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        hold(player, Wand.of(Core.GROVE_BRANCH, WandThread.WEB_BALL));
        Husk husk = mob(helper, EntityType.HUSK, 0, 6);
        Powers.use(player, Spells.FIRE);
        equal(helper, 0, held(player).progress(), "in the air");
        helper.succeedWhen(() -> {
            helper.assertTrue(husk.isOnFire(), "it was hit");
            equal(helper, 100, held(player).progress(), "one spell");
            helper.assertTrue(husk.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "slowed by the web");
        });
    }

    @GameTest(template = "empty", batch = "wand_strength")
    public static void theAttunementMakesMagicStrongerAndDearer(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        near(helper, 10, cost(player, Spells.REPULSE), "the cost at 1");
        near(helper, 4, Modifiers.of(player).apply(Stat.STRENGTH, 4, Spells.FIRE), "the strength at 1");
        hold(player, new Wand(Core.DRAGON_HEART, WandThread.STRING, 50, 0, 0));
        near(helper, 11.5, cost(player, Spells.REPULSE), "the cost at 50");
        near(helper, 5, Modifiers.of(player).apply(Stat.STRENGTH, 4, Spells.FIRE), "the strength at 50");
        hold(player, new Wand(Core.BASILISK_FANG, WandThread.STRING, 25, 0, 0));
        near(helper, 4 * (1 + 0.25 * 24 / 49), Modifiers.of(player).apply(Stat.STRENGTH, 4, Spells.FIRE), "the strength at 25");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_threads")
    public static void eachThreadDoesItsPart(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        ServerLevel level = helper.getLevel();
        hold(player, Wand.of(Core.GROVE_BRANCH, WandThread.UNICORN_LOCK));
        near(helper, 9, cost(player, Spells.REPULSE), "the cost with the unicorn");
        hold(player, Wand.of(Core.GROVE_BRANCH, WandThread.MOON_THREAD));
        long time = level.getDayTime();
        level.setDayTime(6000);
        level.updateSkyBrightness();
        near(helper, 1, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 1, Wizard.MANA), "the moon thread in the day");
        level.setDayTime(18000);
        level.updateSkyBrightness();
        near(helper, 1.2, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 1, Wizard.MANA), "the moon thread at night");
        level.setDayTime(time);
        level.updateSkyBrightness();
        Husk husk = mob(helper, EntityType.HUSK, 0, 3);
        cost(player, Spells.REPULSE);
        equal(helper, false, husk.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "slowed by the moon thread");
        hold(player, Wand.of(Core.GROVE_BRANCH, WandThread.WEB_BALL));
        husk.setPos(at(helper, 0, 3));
        cost(player, Spells.REPULSE);
        equal(helper, 20, husk.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getDuration(), "slowed by the web");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_silk")
    public static void withRoyalSilkOneInEightIsFree(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        // Stronger, so that the free one has a higher cost to take away.
        hold(player, new Wand(Core.DRAGON_HEART, WandThread.ROYAL_SILK, 50, 0, 0));
        for (int i = 1; i <= 16; i++) {
            near(helper, i % 8 == 0 ? 0 : 11.5, cost(player, Spells.REPULSE), "the cost of the spell " + i);
        }
        hold(player, Wand.of(Core.GROVE_BRANCH, WandThread.ROYAL_SILK));
        Husk husk = mob(helper, EntityType.HUSK, 0, 3);
        husk.setInvulnerable(true);
        for (int i = 1; i <= 16; i++) {
            husk.setPos(at(helper, 0, 3));
            equal(helper, 1, held(player).attunement(), "before the spell " + i);
            cost(player, Spells.REPULSE);
        }
        equal(helper, 2, held(player).attunement(), "after 16, and not 20");
        helper.succeed();
    }

    private static FusionMenu open(GameTestHelper helper, ServerPlayer player) {
        helper.setBlock(PLACE, MagiBlocks.MARBLE_ANVIL.get());
        BlockPos pos = helper.absolutePos(PLACE);
        player.moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        helper.getBlockState(PLACE).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
        helper.assertTrue(player.containerMenu instanceof FusionMenu, "the anvil opens");
        return (FusionMenu) player.containerMenu;
    }

    @GameTest(template = "empty", batch = "wand_fusion")
    public static void theAnvilKeepsTheBestOfTwoWands(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        FusionMenu menu = open(helper, player);
        ItemStack stays = wand(Wood.CHERRY, new Wand(Core.GROVE_BRANCH, WandThread.UNICORN_LOCK, 10, 0, 0));
        stays.setHoverName(Component.literal("Rosa"));
        player.getInventory().add(stays.copy());
        player.getInventory().add(wand(Wood.OAK, new Wand(Core.PALE_BONE, WandThread.MOON_THREAD, 14, 700, 0)));
        player.getInventory().add(new ItemStack(Items.STICK));
        equal(helper, true, menu.getSlot(FusionMenu.RESULT).getItem().isEmpty(), "with nothing in it");
        // With shift, from the hotbar: a wand to each place, and nothing else.
        for (int hotbar = 0; hotbar < 3; hotbar++) {
            menu.clicked(FusionMenu.RESULT + 1 + 27 + hotbar, 0, ClickType.QUICK_MOVE, player);
        }
        equal(helper, 1, player.getInventory().countItem(Items.STICK), "a stick does not go in");
        helper.assertTrue(ItemStack.matches(stays, menu.getSlot(FusionMenu.STAYS).getItem()), "the first one stays");
        ItemStack shown = menu.getSlot(FusionMenu.RESULT).getItem().copy();
        helper.assertTrue(shown.is(MagiItems.WANDS.get(Wood.CHERRY).get()) && shown.getHoverName().getString().equals("Rosa"), "its wood and its name: " + shown);
        equal(helper, new Wand(Core.PALE_BONE, WandThread.UNICORN_LOCK, 14, 700, 0), Wand.in(shown), "the best of the two");
        menu.clicked(FusionMenu.RESULT, 0, ClickType.PICKUP, player);
        helper.assertTrue(ItemStack.matches(shown, menu.getCarried()), "what was shown is what comes");
        equal(helper, true, menu.getSlot(FusionMenu.STAYS).getItem().isEmpty() && menu.getSlot(FusionMenu.GOES).getItem().isEmpty(), "both were spent");
        equal(helper, 1, player.getInventory().countItem(MagiItems.GROVE_BRANCH.get()), "the other core comes back");
        equal(helper, 1, player.getInventory().countItem(MagiItems.MOON_THREAD.get()), "the other thread comes back");
        equal(helper, 0, player.getInventory().countItem(MagiItems.PALE_BONE.get()), "the core that was used does not");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_fusion_shift")
    public static void theResultMayBeTakenWithShift(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        FusionMenu menu = open(helper, player);
        menu.getSlot(FusionMenu.STAYS).set(wand(Wood.OAK, Wand.of(Core.GROVE_BRANCH, WandThread.STRING)));
        menu.getSlot(FusionMenu.GOES).set(wand(Wood.OAK, Wand.of(Core.GOLEM_CORE, WandThread.STRING)));
        menu.clicked(FusionMenu.RESULT, 0, ClickType.QUICK_MOVE, player);
        List<ItemStack> wands = player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof WandItem).toList();
        equal(helper, 1, wands.size(), "wands");
        equal(helper, Core.GOLEM_CORE, Wand.in(wands.get(0)).core(), "its core");
        equal(helper, 1, player.getInventory().countItem(MagiItems.GROVE_BRANCH.get()), "the other core");
        equal(helper, 1, player.getInventory().countItem(Items.STRING), "the other string");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_fusion_close")
    public static void closingTheAnvilGivesBothBack(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        FusionMenu menu = open(helper, player);
        menu.getSlot(FusionMenu.STAYS).set(wand(Wood.OAK, Wand.of(Core.GROVE_BRANCH, WandThread.STRING)));
        menu.getSlot(FusionMenu.GOES).set(wand(Wood.BIRCH, Wand.of(Core.GOLEM_CORE, WandThread.STRING)));
        player.closeContainer();
        equal(helper, 1, player.getInventory().countItem(MagiItems.WANDS.get(Wood.OAK).get()), "the oak one");
        equal(helper, 1, player.getInventory().countItem(MagiItems.WANDS.get(Wood.BIRCH).get()), "the birch one");
        equal(helper, 0, player.getInventory().countItem(MagiItems.GROVE_BRANCH.get()), "nothing else");
        menu = open(helper, player);
        helper.setBlock(PLACE, Blocks.AIR);
        equal(helper, false, menu.stillValid(player), "without the anvil");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wand_anvil")
    public static void theAnvilIsMined(GameTestHelper helper) {
        var state = MagiBlocks.MARBLE_ANVIL.get().defaultBlockState();
        var drops = Block.getDrops(state, helper.getLevel(), helper.absolutePos(PLACE), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(MagiItems.MARBLE_ANVIL.get()), "it drops itself: " + drops);
        equal(helper, true, state.is(BlockTags.MINEABLE_WITH_PICKAXE), "with a pickaxe");
        helper.succeed();
    }
}
