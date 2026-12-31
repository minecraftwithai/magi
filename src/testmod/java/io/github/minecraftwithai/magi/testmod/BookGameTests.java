package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.data.DefinitionLoader;
import io.github.minecraftwithai.japi.data.NodeDefinition;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.book.PageColor;
import io.github.minecraftwithai.magi.book.PageItem;
import io.github.minecraftwithai.magi.book.Volume;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** What the pages and the books say is what the world has. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class BookGameTests {
    private BookGameTests() {
    }

    private static List<ItemStack> chest(GameTestHelper helper, ResourceLocation table) {
        LootParams params = new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
        return helper.getLevel().getServer().getLootData().getLootTable(table).getRandomItems(params);
    }

    private static long pages(List<ItemStack> items) {
        return items.stream().filter(stack -> stack.getItem() instanceof PageItem).count();
    }

    /** A page with a catalyst is of a spell that is in the tree, and the other way around. */
    @GameTest(template = "empty")
    public static void thePagesTellTheTruth(GameTestHelper helper) {
        for (Page page : Page.values()) {
            Optional<NodeDefinition> node = DefinitionLoader.current().node(Magi.id(page.id()));
            equal(helper, page.catalyst().isPresent(), node.isPresent(), "the spell of " + page);
            node.ifPresent(spell -> {
                equal(helper, spell.level(), page.level(), "the level of " + page);
                var wanted = spell.catalyst().orElseThrow().ways().get(0).items().get(0).item();
                equal(helper, true, wanted.test(new ItemStack(page.catalyst().orElseThrow())), "the catalyst of " + page);
            });
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theBooksShowRecipesThatExist(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (Volume volume : Volume.values()) {
            for (Volume.Leaf leaf : volume.leaves()) {
                leaf.recipe().ifPresent(id -> equal(helper, true, recipes.byKey(id).isPresent(), "the recipe " + id));
                equal(helper, true, leaf.stacks().stream().noneMatch(ItemStack::isEmpty), "the items of " + leaf.name());
            }
        }
        equal(helper, true, recipes.byKey(Magi.id("recipe_book_1")).isPresent(), "the recipe of the first volume");
        helper.succeed();
    }

    /** Only the ones of spells that exist, and the secrets. */
    @GameTest(template = "empty")
    public static void theTowerHasPages(GameTestHelper helper) {
        Set<Page> found = EnumSet.noneOf(Page.class);
        for (int i = 0; i < 300; i++) {
            List<ItemStack> top = chest(helper, Magi.id("chests/cracked_tower_top"));
            equal(helper, 1L, pages(top), "pages in the chest of the top");
            top.stream().filter(stack -> stack.getItem() instanceof PageItem).forEach(stack -> found.add(((PageItem) stack.getItem()).page()));
        }
        Set<Page> expected = EnumSet.noneOf(Page.class);
        for (Page page : Page.values()) {
            if (page.color() == PageColor.SECRET || page.catalyst().isPresent()) {
                expected.add(page);
            }
        }
        equal(helper, expected, found, "the pages");
        long below = IntStream.range(0, 300).mapToLong(i -> pages(chest(helper, Magi.id("chests/cracked_tower")))).sum();
        helper.assertTrue(below > 45 && below < 150, "pages in 300 of the other chests: " + below);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theVillagesHaveTheFirstVolume(GameTestHelper helper) {
        var book = MagiItems.RECIPE_BOOKS.get(Volume.I).get();
        for (String village : List.of("plains", "desert", "savanna", "snowy", "taiga")) {
            var table = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_" + village + "_house");
            long books = IntStream.range(0, 300).mapToLong(i -> chest(helper, table).stream().filter(stack -> stack.is(book)).count()).sum();
            helper.assertTrue(books > 35 && books < 120, "books in 300 chests of " + village + ": " + books);
        }
        var other = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/simple_dungeon");
        equal(helper, 0L, IntStream.range(0, 100).mapToLong(i -> chest(helper, other).stream().filter(stack -> stack.is(book)).count()).sum(), "in another chest");
        helper.succeed();
    }

    /** A server has no screens: reading there does nothing, and spends nothing. */
    @GameTest(template = "empty")
    public static void readingSpendsNothing(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        for (var item : List.of(MagiItems.PAGES.get(Page.FIRE), MagiItems.RECIPE_BOOKS.get(Volume.I))) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.get()));
            player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
            equal(helper, 1, player.getMainHandItem().getCount(), "after reading " + item.getId());
        }
        helper.succeed();
    }
}
