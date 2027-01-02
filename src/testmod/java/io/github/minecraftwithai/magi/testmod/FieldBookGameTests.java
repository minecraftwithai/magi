package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import com.google.gson.JsonParser;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.book.FieldNotes;
import io.github.minecraftwithai.magi.book.FieldPage;
import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.book.Volume;
import io.github.minecraftwithai.magi.plant.WildPlantBlock;
import io.github.minecraftwithai.magi.wand.Wood;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The books that write themselves: what is in them, when a page is written, and what it allows. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class FieldBookGameTests {
    private static final BlockPos GROUND = new BlockPos(1, 1, 1);
    private static final Pattern NAME = Pattern.compile("\"name\": *\"([a-z_]+:[a-z_/]+)\"");

    private FieldBookGameTests() {
    }

    private static ServerPlayer reader(GameTestHelper helper, FieldBook... books) {
        ServerPlayer player = join(helper);
        for (FieldBook book : books) {
            // Not in the hand.
            player.getInventory().setItem(20 + book.ordinal(), new ItemStack(MagiItems.FIELD_BOOKS.get(book).get()));
        }
        return player;
    }

    /** The block that is two in front of the eyes of who {@link TestPlayers#join came in}. */
    private static BlockPos front(ServerPlayer player, int far) {
        return BlockPos.containing(player.getEyePosition()).south(far);
    }

    @GameTest(template = "empty")
    public static void everyPlantAndCreatureHasAPage(GameTestHelper helper) {
        Set<String> creatures = MagiItems.EGGS.keySet().stream().map(type -> type.getId().getPath()).collect(Collectors.toCollection(HashSet::new));
        creatures.addAll(List.of("moon_rabbit", "raven", "witch_toad", "tower_golem"));
        equal(helper, creatures, FieldBook.CREATURES.pages().stream().map(FieldPage::id).collect(Collectors.toSet()), "the creatures");
        Set<Item> plants = FieldBook.PLANTS.pages().stream().flatMap(page -> FieldPage.stacks(((FieldPage.Plant) page).plants()).stream())
                .map(ItemStack::getItem).collect(Collectors.toSet());
        ForgeRegistries.BLOCKS.getEntries().stream().filter(one -> one.getKey().location().getNamespace().equals(Magi.ID) && one.getValue() instanceof WildPlantBlock)
                .forEach(one -> helper.assertTrue(plants.contains(one.getValue().asItem()), one.getKey().location() + " has no page"));
        for (FieldBook book : FieldBook.values()) {
            equal(helper, book.pages().size(), (int) book.pages().stream().map(FieldPage::id).distinct().count(), "pages with the same name in " + book);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void thePagesHaveWords(GameTestHelper helper) {
        for (String language : List.of("pt_br", "en_us")) {
            try (var file = FieldBook.class.getResourceAsStream("/assets/magi/lang/" + language + ".json")) {
                var words = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
                for (FieldBook book : FieldBook.values()) {
                    helper.assertTrue(words.has("item.magi." + book.itemName()) && words.has("magi.field." + book.id() + ".unknown"), book + " in " + language);
                    for (FieldPage page : book.pages()) {
                        for (var text : List.of(page.title(book), page.text(book))) {
                            String key = ((TranslatableContents) text.getContents()).getKey();
                            helper.assertTrue(words.has(key), key + " in " + language);
                        }
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        helper.succeed();
    }

    /** What a page says that a creature leaves is what it leaves, besides what it gives alive. */
    @GameTest(template = "empty")
    public static void theCreaturesLeaveWhatIsWritten(GameTestHelper helper) {
        Set<Item> gifts = Set.of(MagiCraft.ELIXIR_FLASK.get(), MagiItems.FAIRY_DUST.get(), MagiItems.LIVING_SEED.get(), MagiItems.UNICORN_HAIR.get(),
                MagiItems.UNICORN_TEAR.get(), MagiItems.RARE_LEATHER.get(), MagiItems.RAVEN_FEATHER.get());
        List<String> wrong = new ArrayList<>();
        for (FieldPage page : FieldBook.CREATURES.pages()) {
            FieldPage.Creature creature = (FieldPage.Creature) page;
            Set<Item> written = FieldPage.stacks(creature.gives()).stream().map(ItemStack::getItem).collect(Collectors.toSet());
            helper.assertTrue(!written.isEmpty() && written.size() <= 5, page.id() + " gives " + written.size());
            Set<Item> left = new HashSet<>();
            String path = "/data/magi/loot_tables/entities/" + page.id() + ".json";
            try (var file = FieldBook.class.getResourceAsStream(path)) {
                var names = NAME.matcher(new String(file.readAllBytes(), StandardCharsets.UTF_8));
                while (names.find()) {
                    ResourceLocation name = ResourceLocation.tryParse(names.group(1));
                    if (ForgeRegistries.ITEMS.containsKey(name)) {
                        left.add(ForgeRegistries.ITEMS.getValue(name));
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            Set<Item> missing = new HashSet<>(left);
            // A skin of another color is the same skin.
            missing.removeIf(one -> written.stream().anyMatch(known -> one.toString().equals(known.toString()) || one.toString().startsWith(known + "_")));
            written.removeAll(left);
            written.removeAll(gifts);
            if (!missing.isEmpty() || !written.isEmpty()) {
                wrong.add(page.id() + " also leaves " + missing + " and never gives " + written);
            }
        }
        equal(helper, List.of(), wrong, "the pages");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aBookAndOneThingMakeThem(GameTestHelper helper) {
        made(helper, FieldBook.PLANTS, MagiPlants.BLUEBELL.get());
        made(helper, FieldBook.PLANTS, MagiPlants.FOXGLOVE_ITEM.get());
        made(helper, FieldBook.CREATURES, MagiItems.RAVEN_FEATHER.get());
        made(helper, FieldBook.POTIONS, MagiPlants.ELIXIR_MUSHROOM.get());
        for (Page page : Page.values()) {
            made(helper, FieldBook.SPELLS, MagiItems.PAGES.get(page).get());
        }
        helper.succeed();
    }

    private static void made(GameTestHelper helper, FieldBook book, ItemLike with) {
        var table = new TransientCraftingContainer(new AbstractContainerMenu(null, 0) {
            @Override
            public ItemStack quickMoveStack(Player player, int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return true;
            }
        }, 2, 1, NonNullList.of(ItemStack.EMPTY, new ItemStack(Items.BOOK), new ItemStack(with)));
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, helper.getLevel());
        equal(helper, MagiItems.FIELD_BOOKS.get(book).get(), recipe.map(one -> one.assemble(table, helper.getLevel().registryAccess()).getItem()).orElse(Items.AIR),
                "a book with " + with.asItem());
    }

    @GameTest(template = "empty")
    public static void aPlantIsWrittenWhenItIsSeen(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        BlockPos pos = front(player, 3);
        helper.getLevel().setBlockAndUpdate(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        helper.getLevel().setBlockAndUpdate(pos, MagiBlocks.ROSES.values().iterator().next().get().defaultBlockState());
        // The middle of a flower is a little lower than the eyes.
        player.lookAt(EntityAnchorArgument.Anchor.EYES, pos.getCenter().add(0, -0.2, 0));
        FieldNotes.look(player);
        equal(helper, Set.of(), FieldNotes.of(player, FieldBook.PLANTS), "without the book");
        player.getInventory().add(new ItemStack(MagiItems.FIELD_BOOKS.get(FieldBook.CREATURES).get()));
        FieldNotes.look(player);
        equal(helper, Set.of(), FieldNotes.of(player, FieldBook.PLANTS), "with another book");
        player.getInventory().add(new ItemStack(MagiItems.FIELD_BOOKS.get(FieldBook.PLANTS).get()));
        FieldNotes.look(player);
        equal(helper, Set.of("witch_rose"), FieldNotes.of(player, FieldBook.PLANTS), "with the book");
        player.setYRot(180);
        player.setYHeadRot(180);
        helper.getLevel().setBlockAndUpdate(pos, MagiPlants.BLUEBELL.get().defaultBlockState());
        FieldNotes.look(player);
        equal(helper, Set.of("witch_rose"), FieldNotes.of(player, FieldBook.PLANTS), "behind the back");
        helper.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        helper.getLevel().setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aCreatureIsWrittenWhenItIsSeen(GameTestHelper helper) {
        ServerPlayer player = reader(helper, FieldBook.CREATURES);
        Mob cow = mob(helper, MagiEntities.SUN_COW.get(), 0, 6);
        BlockPos wall = front(player, 3);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, cow.getBoundingBox().getCenter());
        for (BlockPos one : BlockPos.betweenClosed(wall.offset(-1, -2, 0), wall.offset(1, 1, 0))) {
            helper.getLevel().setBlockAndUpdate(one, Blocks.STONE.defaultBlockState());
        }
        FieldNotes.look(player);
        equal(helper, Set.of(), FieldNotes.of(player, FieldBook.CREATURES), "behind a wall");
        for (BlockPos one : BlockPos.betweenClosed(wall.offset(-1, -2, 0), wall.offset(1, 1, 0))) {
            helper.getLevel().setBlockAndUpdate(one, Blocks.AIR.defaultBlockState());
        }
        FieldNotes.look(player);
        equal(helper, Set.of("sun_cow"), FieldNotes.of(player, FieldBook.CREATURES), "in front");
        cow.discard();
        Mob other = mob(helper, EntityType.COW, 0, 6);
        FieldNotes.look(player);
        equal(helper, Set.of("sun_cow"), FieldNotes.of(player, FieldBook.CREATURES), "a cow of the game");
        other.discard();
        helper.succeed();
    }

    /** By itself, with no one calling it. */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void thePlayerOnlyHasToCarryIt(GameTestHelper helper) {
        ServerPlayer player = reader(helper, FieldBook.POTIONS);
        player.getInventory().add(new ItemStack(MagiCraft.TIDE_FLASK.get()));
        for (int tick = 0; tick < 12; tick++) {
            player.tick();
            player.doTick();
        }
        equal(helper, Set.of("tide_flask"), FieldNotes.of(player, FieldBook.POTIONS), "what is carried");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void readingWritesTheOtherBooks(GameTestHelper helper) {
        ServerPlayer player = reader(helper, FieldBook.SPELLS, FieldBook.POTIONS);
        for (var item : List.of(MagiItems.PAGES.get(Page.LEVITATE), MagiItems.PAGES.get(Page.SMOKE), MagiItems.PAGES.get(Page.ROSE_SECRET),
                MagiItems.RECIPE_BOOKS.get(Volume.II), MagiItems.RECIPE_BOOKS.get(Volume.I))) {
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(item.get()));
            player.gameMode.useItem(player, helper.getLevel(), player.getOffhandItem(), InteractionHand.OFF_HAND);
        }
        equal(helper, Set.of("levitate"), FieldNotes.of(player, FieldBook.SPELLS), "the spells that exist");
        equal(helper, Set.of("witch_brew"), FieldNotes.of(player, FieldBook.POTIONS), "the brew of the first volume");
        helper.succeed();
    }

    /** Who learned a spell at the altar finds its page when the book opens. */
    @GameTest(template = "empty")
    public static void aLearnedSpellIsInTheBook(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        FieldNotes.open(player, FieldBook.SPELLS);
        equal(helper, Set.of("levitate", "repulse", "fire", "breathing"), FieldNotes.of(player, FieldBook.SPELLS), "the spells of a wizard");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theNotesSurviveDeath(GameTestHelper helper) {
        ServerPlayer player = reader(helper, FieldBook.PLANTS);
        equal(helper, true, FieldNotes.see(player, FieldBook.PLANTS, "bluebell"), "the first time");
        equal(helper, false, FieldNotes.see(player, FieldBook.PLANTS, "bluebell"), "the second time");
        equal(helper, false, FieldNotes.see(player, FieldBook.PLANTS, "dandelion"), "a page that does not exist");
        ServerPlayer again = join(helper);
        again.restoreFrom(player, false);
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.Clone(again, player, true));
        equal(helper, Set.of("bluebell"), FieldNotes.of(again, FieldBook.PLANTS), "after death");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aPlantOnlyTakesRootForWhoKnowsIt(GameTestHelper helper) {
        ServerPlayer player = reader(helper, FieldBook.PLANTS);
        equal(helper, false, plants(helper, player, MagiPlants.BLUEBELL.get()), "without the page");
        equal(helper, 1, player.getMainHandItem().getCount(), "it stays in the hand");
        FieldNotes.see(player, FieldBook.PLANTS, "bluebell");
        equal(helper, true, plants(helper, player, MagiPlants.BLUEBELL.get()), "with the page");
        equal(helper, false, plants(helper, player, MagiPlants.FOXGLOVE_ITEM.get()), "another one");
        equal(helper, true, plants(helper, player, Blocks.POPPY), "a flower of the game");
        player.setGameMode(GameType.CREATIVE);
        equal(helper, true, plants(helper, player, MagiPlants.FOXGLOVE_ITEM.get()), "in creative");
        helper.succeed();
    }

    private static boolean plants(GameTestHelper helper, ServerPlayer player, ItemLike plant) {
        helper.setBlock(GROUND.above(2), Blocks.AIR);
        helper.setBlock(GROUND.above(), Blocks.AIR);
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(plant));
        BlockPos pos = helper.absolutePos(GROUND);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter().add(0, 0.5, 0), Direction.UP, pos, false)));
        return !helper.getBlockState(GROUND.above()).isAir();
    }
}
