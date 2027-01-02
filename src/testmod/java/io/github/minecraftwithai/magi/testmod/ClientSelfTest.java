package io.github.minecraftwithai.magi.testmod;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.japi.api.Cooldowns;
import io.github.minecraftwithai.japi.api.Nodes;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.client.gui.TreeScreen;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.anvil.FusionMenu;
import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.book.Volume;
import io.github.minecraftwithai.magi.RoseColor;
import io.github.minecraftwithai.magi.brew.BrewCauldronBlock;
import io.github.minecraftwithai.magi.brew.BrewCauldronEntity;
import io.github.minecraftwithai.magi.brew.BrewStage;
import io.github.minecraftwithai.magi.brew.RuneCircle;
import io.github.minecraftwithai.magi.client.FusionScreen;
import io.github.minecraftwithai.magi.client.PageScreen;
import io.github.minecraftwithai.magi.client.ReadingScreens;
import io.github.minecraftwithai.magi.client.RecipeBookScreen;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.creature.Raven;
import io.github.minecraftwithai.magi.spell.FireBolt;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.tower.Boulder;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import io.github.minecraftwithai.magi.wand.Core;
import io.github.minecraftwithai.magi.wand.Wand;
import io.github.minecraftwithai.magi.wand.WandItem;
import io.github.minecraftwithai.magi.wand.WandThread;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * Plays by itself in a real client, from the brew to the spells and the creatures, and takes pictures:
 * {@code runClientSelfTest}. The parts do not need each other: {@code -Ppart=spells}, {@code -Ppart=wand}
 * and so on.
 * {@code -Ppart=tower} is always apart, because it looks for the towers in a common world.
 * The log ends with SELF TEST PASSED or SELF TEST FAILED.
 */
@Mod.EventBusSubscriber(modid = TestMod.ID, value = Dist.CLIENT)
final class ClientSelfTest {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("magi.selftest");
    /** Only one part of it, or all if empty. */
    private static final String PART = System.getProperty("magi.selftest.part", "");
    /** The parts that look at the land of the game itself. */
    private static final boolean NORMAL = PART.equals("tower") || PART.equals("wilds") || PART.equals("land") || PART.equals("forest") || PART.equals("haunts") || PART.equals("reef") || PART.equals("sanctuary")
            || PART.equals("triangle");
    private static final String WORLD = "magi_selftest_" + System.currentTimeMillis();
    /** A common world takes longer to be made. */
    private static final long PATIENCE = NORMAL ? 90_000 : 45_000;
    private static final BlockPos ALTAR = new BlockPos(0, 151, 3);
    static final Minecraft GAME = Minecraft.getInstance();

    private record Step(String name, Runnable action, BooleanSupplier done) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static Step current;
    private static long started;
    private static String picture;
    private static int frames;
    /** How the world turned the last tower. */
    private static volatile Rotation towerTurn = Rotation.NONE;

    private ClientSelfTest() {
    }

    static {
        step("the title screen", () -> GAME.options.pauseOnLostFocus = false,
                () -> GAME.screen instanceof TitleScreen && GAME.getOverlay() == null);
        step("a new world", ClientSelfTest::createWorld, () -> GAME.player != null && GAME.getSingleplayerServer() != null
                && !GAME.getSingleplayerServer().getPlayerList().getPlayers().isEmpty());
        if (PART.equals("tower")) {
            towers();
        } else if (PART.equals("wilds")) {
            NatureSteps.wilds();
        } else if (PART.equals("forest")) {
            HauntedSteps.forest();
        } else if (PART.equals("haunts")) {
            HauntedSteps.haunts();
        } else if (PART.equals("reef")) {
            ReefSteps.reef();
        } else if (PART.equals("sanctuary")) {
            ReefSteps.sanctuary();
        } else if (PART.equals("triangle")) {
            TriangleSteps.triangle();
        } else if (PART.equals("land")) {
            LandSteps.land();
        } else {
            garden();
        }
    }

    private static void garden() {
        step("a place in the sky", commands("gamemode spectator @a", "tp @a 0.5 160 0.5", "forceload add -16 -16 16 32",
                "time set 6000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false"),
                after(40, () -> true));
        step("the garden", commands("fill -8 150 -4 8 150 24 grass_block", "setblock 0 151 3 magi:witch_altar[facing=north]",
                "setblock -3 151 4 magi:violet_witch_rose", "setblock -2 151 4 magi:black_witch_rose",
                "setblock 2 151 4 magi:wine_witch_rose", "setblock 3 151 4 magi:ember_witch_rose",
                "setblock -5 151 4 magi:potted_violet_witch_rose", "setblock 5 151 4 magi:potted_ember_witch_rose",
                "gamemode survival @a", "tp @a 0.5 151 0.5 0 25"), after(60, () -> GAME.level.getBlockState(ALTAR)
                .is(MagiBlocks.WITCH_ALTAR.get())));
        if (part("spells")) {
            spells();
        }
        if (part("brew")) {
            brew();
        }
        if (part("golem")) {
            golem();
        }
        Map<String, Runnable> creatures = Map.of("grove", CreatureSteps::grove, "field", CreatureSteps::field, "haunted", CreatureSteps::haunted,
                "sea", CreatureSteps::sea, "fire", CreatureSteps::fire, "gear", GearSteps::gear, "arms", GearSteps::arms, "sun", SunSteps::sun,
                "nature", NatureSteps::nature, "books", BookSteps::books);
        creatures.forEach((name, steps) -> {
            if (part(name)) {
                steps.run();
            }
        });
        if (part("gloom")) {
            GloomSteps.gloom();
        }
        if (part("palm")) {
            ReefSteps.palm();
        }
        if (part("abyss")) {
            TriangleSteps.abyss();
        }
        if (part("wand")) {
            wand();
        }
        if (part("life")) {
            life();
            wild("moss", Level.NETHER, "ember_moss_grows", MagiBlocks.EMBER_MOSS, 90);
            wild("kelp", Level.OVERWORLD, "moon_kelp_grows", MagiBlocks.MOON_KELP, 60);
        }
    }

    private static boolean part(String name) {
        return PART.isEmpty() || PART.equals(name);
    }

    /** From the brew to the spells. */
    private static void spells() {
        picture("altar_cracked");
        step("the brew", () -> {
            server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.WITCH_BREW.get()))).run();
            commands("tp @a 0.5 151 0.5 180 0").run();
        }, after(20, () -> GAME.player.getMainHandItem().is(MagiItems.WITCH_BREW.get())));
        picture("brew");
        step("drinking it", () -> {
            GAME.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            GAME.player.setXRot(-25);
            GAME.options.keyUse.setDown(true);
            click(GAME.options.keyUse);
        }, () -> circle(9));
        step("the last gulp", () -> GAME.options.keyUse.setDown(false), () -> Wizard.is(GAME.player));
        picture("wizard_runes");
        step("the sparks", () -> { }, () -> circle(32));
        picture("wizard_sparks");
        step("the stars", () -> { }, () -> circle(44));
        picture("wizard_stars");
        step("back to the altar", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.ALTAR_SHARD.get(), 3))).run();
            commands("tp @a 0.5 151 0.5 0 25").run();
        }, after(20, () -> GAME.player.getMainHandItem().is(MagiItems.ALTAR_SHARD.get())));
        step("mending the altar with a click", () -> click(GAME.options.keyUse),
                () -> GAME.level.getBlockState(ALTAR).getValue(WitchAltarBlock.REPAIRED));
        step("the light of it", () -> { }, after(8, () -> true));
        picture("altar_mended");
        step("a wand, and what the spells ask for", server(player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.WANDS.get(Wood.BIRCH).get()));
            Progression.setLevel(player, Wizard.MAGIC, 6);
            for (var item : List.of(MagiItems.RAVEN_FEATHER, MagiItems.ELIXIR_JELLY, MagiItems.EMBER_MOSS, MagiItems.MOON_KELP)) {
                player.getInventory().add(new ItemStack(item.get()));
            }
        }), after(10, () -> Powers.hasFocus(GAME.player, Wizard.PATH)));
        picture("wand_empty");
        step("the altar opens the tree", () -> click(GAME.options.keyUse), after(5, () -> GAME.screen instanceof TreeScreen));
        picture("tree");
        for (ResourceLocation spell : List.of(Spells.LEVITATE, Spells.REPULSE, Spells.FIRE, Spells.BREATHING)) {
            // A click elsewhere closes the text of the one before.
            step("choosing " + spell, () -> {
                tree().keyPressed(258, 0, 0);
                tree().keyPressed(258, 0, 0);
                tree().keyPressed(258, 0, 0);
            }, after(3, () -> tree().selected() == null));
            step("reading " + spell, () -> click(tree().placeOf(spell).orElseThrow()), after(5, () -> spell.equals(tree().selected())));
            picture("tree_" + spell.getPath());
            step("learning " + spell, () -> tree().detailsButton().ifPresent(ClientSelfTest::click),
                    after(3, () -> Nodes.get(GAME.player, spell).orElseThrow().learned()));
            // The button only changes when it is drawn again, and a slow computer may take some ticks to do it.
            picture("tree_" + spell.getPath() + "_learned");
            step("preparing " + spell, () -> tree().detailsButton().ifPresent(ClientSelfTest::click),
                    () -> Nodes.works(GAME.player, spell));
        }
        picture("tree_full");
        step("another tab", () -> tree().keyPressed(258, 0, 0), after(5, () -> !Wizard.MAGIC.equals(tree().mastery())));
        picture("tree_potions");
        step("closing it", () -> GAME.setScreen(null), after(5, () -> GAME.screen == null));
        step("somewhere to aim", commands("setblock 0 151 3 air", "summon husk 0.5 151 12.5 {NoAI:1b,Silent:1b}",
                "tp @a 0.5 151 0.5 0 0"), after(20, () -> true));
        picture("bar");
        step("the fire, with the wand", () -> {
            server(player -> {
                Cooldowns.clearAll(player);
                Powers.select(player, Wizard.PATH, Powers.bar(player, Wizard.PATH).indexOf(Optional.of(Spells.FIRE)));
            }).run();
        }, () -> Powers.selected(GAME.player, Wizard.PATH).equals(Optional.of(Spells.FIRE)));
        step("a click casts it", () -> click(GAME.options.keyUse), () -> GAME.level.getEntitiesOfClass(FireBolt.class,
                GAME.player.getBoundingBox().inflate(30)).stream().anyMatch(bolt -> bolt.tickCount > 1));
        picture("fire");
        step("someone burns", () -> { }, () -> GAME.level.getEntities(GAME.player, GAME.player.getBoundingBox().inflate(20),
                one -> one.isOnFire()).size() == 1);
        step("the bubble", server(player -> Powers.use(player, Spells.BREATHING)), () -> GAME.player.hasEffect(MobEffects.WATER_BREATHING));
        step("the push", commands("tp @e[type=husk] 0.5 151 4", "tp @a 0.5 151 0.5 0 10"), after(10, () -> true));
        step("repulse", server(player -> Powers.use(player, Spells.REPULSE)), after(3, () -> !Cooldowns.ready(GAME.player, Spells.REPULSE)));
        picture("repulse");
        step("an item on the ground", commands("kill @e[type=husk]", "summon item 0.5 151 6.5 {Item:{id:\"minecraft:diamond\",Count:1b}}",
                "tp @a 0.5 151 0.5 0 15"), after(30, () -> true));
        step("it comes to the hand", server(player -> Powers.use(player, Spells.LEVITATE)),
                () -> GAME.player.getInventory().countItem(Items.DIAMOND) == 1);
        step("less mana", () -> { }, () -> Reserves.get(GAME.player, Wizard.MANA).orElseThrow().value() < 60);
        picture("bar_waiting");
        step("the tab of the creative mode", () -> {
            server(player -> player.setGameMode(GameType.CREATIVE)).run();
        }, after(10, () -> GAME.gameMode.hasInfiniteItems()));
        step("open", () -> {
            var screen = new CreativeModeInventoryScreen(GAME.player, GAME.level.enabledFeatures(), false);
            GAME.setScreen(screen);
            // The tab of the mod is the first one of the last page.
            screen.children().stream().filter(child -> child instanceof Button button && button.getMessage().getString().equals(">"))
                    .forEach(child -> ((Button) child).onPress());
            screen.mouseClicked(screen.getGuiLeft() + 13, screen.getGuiTop() - 12, 0);
            screen.mouseReleased(screen.getGuiLeft() + 13, screen.getGuiTop() - 12, 0);
        }, after(5, () -> true));
        picture("inventory");
    }

    private static ItemStack wand(Wood wood, Core core, WandThread thread, int attunement) {
        return new Wand(core, thread, attunement, 0, 0).putIn(new ItemStack(MagiItems.WANDS.get(wood).get()));
    }

    private static String standWith(WandThread thread, double x) {
        return String.format(Locale.ROOT, "summon armor_stand %.1f 151 2.6 {ShowArms:1b,NoGravity:1b,Rotation:[180f,0f],Pose:{RightArm:[-90f,0f,0f]},"
                + "HandItems:[{id:\"magi:oak_wand\",Count:1b,tag:{wand:{core:\"grove_branch\",thread:\"%s\",attunement:3}}},{}]}", x,
                thread.name().toLowerCase(Locale.ROOT));
    }

    /** The threads and the cores, the marble anvil, the books and the pages. */
    private static void wand() {
        WandThread[] threads = WandThread.values();
        step("a wand of each thread", commands("setblock 0 151 3 air", standWith(threads[0], 2.7), standWith(threads[1], 1.6), standWith(threads[2], 0.5),
                standWith(threads[3], -0.6), standWith(threads[4], -1.7), "tp @a 0.5 151 -0.6 0 12"), after(30, () -> true));
        step("only them", () -> GAME.options.hideGui = true, () -> true);
        picture("wand_threads");
        step("the anvil", () -> {
            GAME.options.hideGui = false;
            commands("kill @e[type=armor_stand]", "setblock 0 151 3 magi:marble_anvil[facing=east]", "setblock 2 151 3 magi:marble_anvil[facing=north]",
                    "tp @a 0.5 151 0.5 0 25").run();
        }, after(30, () -> GAME.level.getBlockState(ALTAR).is(MagiBlocks.MARBLE_ANVIL.get())));
        for (WandThread thread : threads) {
            step("a hand with " + thread, server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, wand(Wood.CHERRY, Core.GROVE_BRANCH, thread, 4))),
                    after(20, () -> Wand.in(GAME.player.getMainHandItem()).thread() == thread));
            picture("wand_hand_" + thread.name().toLowerCase(Locale.ROOT));
        }
        step("two wands", server(player -> {
            player.getInventory().clearContent();
            player.getInventory().setItem(0, wand(Wood.CHERRY, Core.GROVE_BRANCH, WandThread.STRING, 1));
            player.getInventory().setItem(1, wand(Wood.OAK, Core.GOLEM_CORE, WandThread.ROYAL_SILK, 34));
        }), after(10, () -> GAME.player.getInventory().getItem(1).getItem() instanceof WandItem));
        step("the anvil opens with a click", () -> click(GAME.options.keyUse), after(5, () -> GAME.screen instanceof FusionScreen));
        picture("fusion_empty");
        for (int hotbar = 0; hotbar < 2; hotbar++) {
            int slot = FusionMenu.RESULT + 1 + 27 + hotbar;
            step("the wand " + hotbar, () -> GAME.gameMode.handleInventoryMouseClick(fusion().getMenu().containerId, slot, 0, ClickType.QUICK_MOVE, GAME.player),
                    after(5, () -> !fusion().getMenu().getSlot(slot).hasItem()));
        }
        step("the result is shown", () -> { }, () -> fusion().getMenu().getSlot(FusionMenu.RESULT).hasItem());
        picture("fusion_ready");
        step("a click on the large result", () -> {
            Rect place = fusion().placeOf("result_slot");
            fusion().mouseClicked(place.centerX(), place.centerY(), 0);
            fusion().mouseReleased(place.centerX(), place.centerY(), 0);
        }, after(10, () -> Wand.in(fusion().getMenu().getCarried()).equals(new Wand(Core.GOLEM_CORE, WandThread.ROYAL_SILK, 34, 0, 0))));
        picture("fusion_taken");
        step("closing it", () -> GAME.player.closeContainer(), after(5, () -> GAME.screen == null
                && GAME.player.getInventory().countItem(MagiItems.GROVE_BRANCH.get()) == 1 && GAME.player.getInventory().countItem(Items.STRING) == 1));
        step("a book in the hand", server(player -> {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.RECIPE_BOOKS.get(Volume.I).get()));
        }), after(20, () -> GAME.player.getMainHandItem().is(MagiItems.RECIPE_BOOKS.get(Volume.I).get())));
        step("looking up", commands("tp @a 0.5 151 0.5 180 0"), after(5, () -> true));
        step("it opens with a click", () -> click(GAME.options.keyUse), () -> GAME.screen instanceof RecipeBookScreen);
        for (Volume volume : Volume.values()) {
            if (volume != Volume.I) {
                step("the volume " + volume, () -> ReadingScreens.open(volume), () -> true);
            }
            for (int i = 0; i < volume.leaves().size(); i++) {
                Volume.Leaf leaf = volume.leaves().get(i);
                boolean first = i == 0;
                step("the page " + leaf.name() + " of " + volume, () -> {
                    if (!first) {
                        book().keyPressed(262, 0, 0);
                    }
                }, after(3, () -> book().leaf() == leaf));
                picture("book_" + volume.number() + "_" + i);
                step(leaf.name() + " of " + volume + " fits", () -> { }, () -> book().fits());
            }
            step("the end of " + volume, () -> { }, () -> !book().turn(1));
        }
        for (Page page : Page.values()) {
            step("the loose page " + page, () -> ReadingScreens.open(page), after(2, () -> true));
            picture("page_" + page.id());
            step(page + " fits", () -> { }, () -> ((PageScreen) GAME.screen).fits());
        }
        step("everything new", () -> {
            List<ItemStack> items = new ArrayList<>();
            for (WandThread thread : threads) {
                items.add(wand(Wood.OAK, Core.GROVE_BRANCH, thread, 1));
            }
            MagiItems.RECIPE_BOOKS.values().forEach(book -> items.add(new ItemStack(book.get())));
            items.add(new ItemStack(MagiItems.MARBLE_ANVIL.get()));
            for (Core core : Core.values()) {
                items.add(new ItemStack(core.item()));
            }
            for (var loose : List.of(MagiItems.THICK_WEB, MagiItems.UNICORN_HAIR, MagiItems.GOLDEN_THREAD, MagiItems.EMPTY_SPOOL)) {
                items.add(new ItemStack(loose.get()));
            }
            for (int i = 1; i < threads.length; i++) {
                items.add(new ItemStack(threads[i].item()));
            }
            for (Page page : List.of(Page.FIRE, Page.WATER, Page.ICE, Page.THUNDER, Page.SHRINK, Page.LEVITATE, Page.DEATH, Page.ROSE_SECRET)) {
                items.add(new ItemStack(MagiItems.PAGES.get(page).get()));
            }
            GAME.setScreen(new ShowcaseScreen(items, List.of(wand(Wood.OAK, Core.GOLEM_CORE, WandThread.MOON_THREAD, 34),
                    new ItemStack(MagiItems.WEB_BALL.get()))));
        }, after(3, () -> true));
        picture("new_items");
        step("done with the screens", () -> GAME.setScreen(null), after(3, () -> GAME.screen == null));
    }

    private static FusionScreen fusion() {
        return (FusionScreen) GAME.screen;
    }

    private static RecipeBookScreen book() {
        return (RecipeBookScreen) GAME.screen;
    }

    /** The creatures and the plants. */
    private static void life() {
        step("moon rabbits", () -> {
            // Neither the bar nor the hand in front of them.
            GAME.options.hideGui = true;
            commands("setblock 0 151 3 air", "summon magi:moon_rabbit 1.4 151 2.6 {NoAI:1b,Silent:1b,Rotation:[150f,0f]}",
                    "summon magi:moon_rabbit 0.4 151 2.6 {NoAI:1b,Silent:1b,Rotation:[20f,0f]}",
                    "summon magi:moon_rabbit -0.5 151 2.4 {NoAI:1b,Silent:1b,Age:-24000,Rotation:[215f,0f]}",
                    "tp @a 0.5 151 1.1 0 45").run();
        }, () -> rabbits().size() == 3);
        for (int phase : new int[] {4, 6, 0, 2}) {
            step("the moon " + phase, commands("time set " + (phase * 24000 + 6000)), after(10, () -> GAME.level.getMoonPhase() == phase));
            step("without the lights of the change", () -> GAME.particleEngine.setLevel(GAME.level), () -> true);
            picture("moon_" + phase);
            step("its night", commands("time set " + (phase * 24000 + 18000)), after(20, () -> GAME.level.getDayTime() % 24000 >= 18000));
            picture("moon_" + phase + "_night");
        }
        step("they go", commands("tp @e[type=magi:moon_rabbit] 0.5 -100 0.5", "time set 6000"), after(5, () -> rabbits().isEmpty()));
        step("one that hops, from the side", commands("gamemode creative @a",
                "summon magi:moon_rabbit 2.5 151 2.4 {Silent:1b,Rotation:[90f,0f]}", "tp @a 0.5 151 0.1 0 28"), () -> rabbits().size() == 1);
        step("in the middle of a hop", server(player -> player.serverLevel().getEntitiesOfClass(MoonRabbit.class,
                player.getBoundingBox().inflate(20)).forEach(rabbit -> rabbit.getNavigation().moveTo(-6, 151, 2.4, 1.2))),
                () -> !rabbits().isEmpty() && rabbits().get(0).getJumpCompletion(0) > 0.3f && rabbits().get(0).getX() < 2);
        picture("moon_hop");
        step("the plants", commands("gamemode survival @a", "kill @e[type=magi:moon_rabbit]", "setblock 1 151 3 basalt",
                "setblock 2 151 4 blackstone", "setblock 3 151 3 magma_block", "setblock 1 152 3 magi:ember_moss",
                "setblock 2 152 4 magi:ember_moss", "setblock 3 152 3 magi:ember_moss", "fill -4 151 3 -1 153 5 barrier",
                "fill -3 151 4 -2 151 4 sand", "fill -3 152 4 -2 153 4 water", "setblock -3 152 4 magi:moon_kelp",
                "setblock -2 152 4 magi:moon_kelp", "tp @a 0.5 151 -0.2 0 12"), after(40, () -> true));
        picture("plants");
        step("their light", commands("time set 18000"), after(20, () -> GAME.level.getDayTime() % 24000 >= 18000));
        picture("plants_night");
        step("the ones of the lagoon and of the trees", () -> {
            commands("time set 6000", "fill -4 151 3 4 153 5 air", "kill @e[type=item]",
                    "summon magi:witch_toad -0.9 151 2.6 {NoAI:1b,Silent:1b,Rotation:[205f,0f]}",
                    "summon magi:witch_toad -2.3 151 3.4 {NoAI:1b,Silent:1b,Rotation:[60f,0f]}",
                    "summon frog -1.9 151 1.9 {NoAI:1b,Silent:1b,Rotation:[200f,0f]}", "tp @a 0.5 151 0 0 18").run();
            server(player -> {
                raven(player, 1.2, 151, 2.6, 160);
                raven(player, 2.2, 151, 3, 95).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));
                raven(player, 0.7, 152.4, 4, 150).setNoAi(true);
                raven(player, 2.8, 152.3, 4.6, 60).setNoAi(true);
            }).run();
        }, after(30, () -> GAME.level.getEntitiesOfClass(Raven.class, GAME.player.getBoundingBox().inflate(20)).size() == 4));
        picture("creatures");
        step("a moment later", () -> { }, after(5, () -> true));
        picture("creatures_2");
        step("at night", commands("time set 18000"), after(20, () -> GAME.level.getDayTime() % 24000 >= 18000));
        picture("creatures_night");
        step("they go too", commands("time set 6000", "kill @e[type=!player]"), () -> true);
        step("the bar again", () -> GAME.options.hideGui = false, () -> true);
    }

    /** The brew, from the water to the bottle, with the clicks of the player. */
    private static void brew() {
        BlockPos pot = new BlockPos(0, 152, 2);
        step("a cauldron over the fire", commands("gamemode survival @a", "setblock 0 151 3 air", "setblock 0 151 2 campfire", "setblock 2 151 2 magma_block",
                "setblock -2 151 2 magma_block", "setblock 0 152 2 water_cauldron[level=3]", "setblock 2 152 2 magi:brew_cauldron[stage=ready]",
                "setblock -2 152 2 magi:brew_cauldron[stage=ruined]", "fill -2 152 0 2 152 0 smooth_stone", "tp @a 0.5 153 0.5 0 45"),
                after(40, () -> GAME.level.getBlockState(pot).is(Blocks.WATER_CAULDRON)));
        // The items do not exist yet when the steps are written.
        List<Supplier<? extends Item>> all = List.of(MagiItems.WITCH_FINGER, MagiItems.MOON_RABBIT_TAIL, MagiItems.RAVEN_FEATHER,
                MagiItems.WITCH_TOAD_FOOT, () -> Items.BONE, MagiItems.ROSES.get(RoseColor.VIOLET), () -> Items.SUGAR);
        for (int i = 0; i < all.size(); i++) {
            Supplier<? extends Item> one = all.get(i);
            step("ingredient " + (i + 1) + " in the hand", server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(one.get(), 2))),
                    after(4, () -> GAME.player.getMainHandItem().is(one.get())));
            step("ingredient " + (i + 1) + " in the cauldron", () -> click(GAME.options.keyUse),
                    after(4, () -> GAME.player.getMainHandItem().getCount() == 1 && GAME.level.getBlockState(pot).is(MagiBlocks.BREW_CAULDRON.get())));
            if (i == 0) {
                picture("brew_mix");
            }
        }
        step("the spoon", server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.WOODEN_SPOON.get()))),
                after(30, () -> GAME.player.getMainHandItem().is(MagiItems.WOODEN_SPOON.get())));
        for (int i = 1; i < BrewCauldronEntity.STIRS; i++) {
            step("stirring " + i, () -> click(GAME.options.keyUse), after(4, () -> !GAME.player.getCooldowns().isOnCooldown(MagiItems.WOODEN_SPOON.get())));
        }
        step("the last time", () -> click(GAME.options.keyUse), after(25, () -> GAME.level.getBlockState(pot).getValue(BrewCauldronBlock.STAGE) == BrewStage.READY));
        picture("brew_ready");
        step("a bottle", server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE))),
                after(4, () -> GAME.player.getMainHandItem().is(Items.GLASS_BOTTLE)));
        step("filled", () -> click(GAME.options.keyUse), after(4, () -> GAME.player.getMainHandItem().is(MagiItems.WITCH_BREW.get())
                && GAME.level.getBlockState(pot).is(Blocks.CAULDRON)));
        picture("brew_bottle");
        step("the one that is ruined", commands("tp @a -1.5 153 0.6 0 50"), after(45, () -> true));
        picture("brew_ruined");
        step("the one that is ready", commands("tp @a 2.5 153 0.6 0 50"), after(45, () -> true));
        picture("brew_ready_near");
        step("the place as it was", commands("fill -2 151 0 2 152 3 air", "setblock 0 151 3 magi:witch_altar[facing=north]", "clear @a",
                "tp @a 0.5 151 0.5 0 25"), after(20, () -> GAME.level.getBlockState(ALTAR).is(MagiBlocks.WITCH_ALTAR.get())));
    }

    /** The golem of the tower, with a husk that it does not like. */
    private static void golem() {
        step("the golem", () -> {
            GAME.options.hideGui = true;
            commands("gamemode spectator @a", "fill -8 151 -4 8 153 24 air", "fill -8 150 -4 8 150 24 smooth_stone",
                    "setblock 4 151 8 magi:tower_pedestal[stone=true]", "setblock -4 151 8 magi:reinforced_stone",
                    "summon magi:tower_golem 0.5 151 8.5 {Rotation:[180f,0f]}", "tp @a 3.7 151.6 3.6 facing 0.5 152.6 8.5").run();
        }, after(60, () -> theGolem().isPresent()));
        picture("golem_asleep");
        step("in the dark", commands("time set 18000"), after(20, () -> GAME.level.getDayTime() % 24000 >= 18000));
        picture("golem_asleep_night");
        step("someone hits it", () -> {
            commands("time set 6000", "summon husk 0.5 151 5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Health:20f}").run();
            server(player -> angry(player, 1)).run();
        }, acting(TowerGolem.Act.WAKE, 8));
        picture("golem_wakes_1");
        step("on its knees", () -> { }, acting(TowerGolem.Act.WAKE, 30));
        picture("golem_wakes_2");
        step("the fists go up", () -> { }, acting(TowerGolem.Act.SLAM, 12));
        picture("golem_slam_1");
        step("the blow", () -> { }, acting(TowerGolem.Act.SLAM, 18));
        picture("golem_slam_2");
        step("someone far", commands("kill @e[type=husk]", "summon husk -1.5 151 -3 {NoAI:1b,Silent:1b,PersistenceRequired:1b}"), after(30, () -> true));
        step("it is angry", server(player -> angry(player, 1)), acting(TowerGolem.Act.THROW, 11));
        picture("golem_throw_1");
        step("over its head", () -> { }, acting(TowerGolem.Act.THROW, 15));
        picture("golem_throw_2");
        step("the boulder flies", () -> { }, () -> GAME.level.getEntitiesOfClass(Boulder.class, GAME.player.getBoundingBox().inflate(20)).stream()
                .anyMatch(one -> one.tickCount > 1));
        picture("golem_throw_3");
        step("it walks", commands("tp @e[type=husk] 0.5 151 20", "tp @a 7.5 151.2 13 facing 0.5 152.4 12"),
                after(12, () -> theGolem().filter(one -> one.act() == TowerGolem.Act.AWAKE && one.getZ() > 10).isPresent()));
        picture("golem_walks");
        double[] walked = {0, 0};
        step("its steps", () -> {
            walked[0] = theGolem().orElseThrow().getZ();
            walked[1] = GAME.level.getGameTime();
        }, after(20, () -> true));
        step("how fast", () -> LOGGER.info("SELF TEST golem walks {} blocks a second", (theGolem().orElseThrow().getZ() - walked[0])
                / (GAME.level.getGameTime() - walked[1]) * 20), () -> true);
        step("its light", commands("time set 18000"), after(10, () -> GAME.level.getDayTime() % 24000 >= 18000));
        picture("golem_walks_night");
        step("at peace", () -> {
            commands("time set 6000", "kill @e[type=husk]", "tp @e[type=magi:tower_golem] 0.5 151 8.5 180 0", "tp @a 3.7 151.6 3.6 facing 0.5 152.6 8.5").run();
            server(player -> TowerGolem.altarMended(player.level(), new BlockPos(0, 151, 8), player)).run();
        }, acting(TowerGolem.Act.GIVE, 24));
        picture("golem_token");
        step("it sits down", () -> { }, acting(TowerGolem.Act.GIVE, 58));
        picture("golem_sits");
        step("it sleeps", () -> { }, acting(TowerGolem.Act.SLEEP, 20));
        picture("golem_sleeps_again");
        step("the end of it", server(player -> angry(player, 1)), acting(TowerGolem.Act.AWAKE, 5));
        step("it falls", server(player -> angry(player, 1000)), () -> theGolem().filter(one -> one.fallingApart() >= 14).isPresent());
        picture("golem_falls_1");
        step("the stones", () -> { }, () -> theGolem().filter(one -> one.fallingApart() >= 32).isPresent());
        picture("golem_falls_2");
        step("what is left", () -> { }, () -> theGolem().isEmpty());
        picture("golem_falls_3");
        step("the bar after the golem", () -> GAME.options.hideGui = false, () -> true);
    }

    private static Optional<TowerGolem> theGolem() {
        return GAME.level.getEntitiesOfClass(TowerGolem.class, GAME.player.getBoundingBox().inflate(30)).stream().findFirst();
    }

    private static BooleanSupplier acting(TowerGolem.Act act, int ticks) {
        return () -> theGolem().filter(golem -> golem.act() == act && golem.actTicks() >= ticks).isPresent();
    }

    /** The husk hits it. */
    private static void angry(ServerPlayer player, float damage) {
        var around = player.getBoundingBox().inflate(40);
        var husks = player.serverLevel().getEntitiesOfClass(Husk.class, around, Husk::isAlive);
        var source = husks.isEmpty() ? player.damageSources().playerAttack(player) : player.damageSources().mobAttack(husks.get(0));
        player.serverLevel().getEntitiesOfClass(TowerGolem.class, around).forEach(golem -> golem.hurt(source, damage));
    }

    @SubscribeEvent
    static void onTick(TickEvent.ClientTickEvent event) {
        if (!ON || event.phase != TickEvent.Phase.END) {
            return;
        }
        if (current == null) {
            current = STEPS.poll();
            if (current == null) {
                end("PASSED");
                return;
            }
            started = System.currentTimeMillis();
            current.action.run();
        } else if (current.done.getAsBoolean()) {
            LOGGER.info("SELF TEST ok: {}", current.name);
            current = null;
        } else if (System.currentTimeMillis() - started > PATIENCE) {
            end("FAILED at: " + current.name + " (screen " + GAME.screen + ")");
        }
    }

    private static void end(String result) {
        LOGGER.info("SELF TEST {}", result);
        current = new Step("the end", () -> { }, () -> false);
        started = Long.MAX_VALUE;
        GAME.stop();
    }

    static void step(String name, Runnable action, BooleanSupplier done) {
        STEPS.add(new Step(name, action, done));
    }

    /** In {@code screenshots}, for someone to look at. */
    static void picture(String name) {
        step("a picture: " + name, () -> {
            GAME.gui.getChat().clearMessages(true);
            GAME.getTutorial().setStep(TutorialSteps.NONE);
            GAME.getToasts().clear();
            frames = 3;
            picture = name;
        }, () -> picture == null);
    }

    @SubscribeEvent
    static void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.END && picture != null && --frames <= 0) {
            Screenshot.grab(GAME.gameDirectory, picture + ".png", GAME.getMainRenderTarget(), text -> { });
            picture = null;
        }
    }

    /** Looks for a plant where the world itself put it. */
    private static void wild(String name, ResourceKey<Level> dimension, String biomes, Supplier<? extends Block> plant, int height) {
        BlockPos[] found = {null};
        step("the land of the " + name, () -> {
            GAME.setScreen(null);
            server(player -> {
                player.setGameMode(GameType.SPECTATOR);
                ServerLevel level = player.server.getLevel(dimension);
                BlockPos land = level.findClosestBiome3d(one -> one.is(TagKey.create(Registries.BIOME, Magi.id(biomes))), new BlockPos(0, height, 0), 6400, 32, 64).getFirst();
                player.teleportTo(level, land.getX(), height, land.getZ(), 0, 90);
            }).run();
        }, after(20, () -> GAME.level.dimension() == dimension));
        step("the wild " + name, server(player -> {
            int all = 0;
            ChunkPos middle = player.chunkPosition();
            for (ChunkPos chunk : ChunkPos.rangeClosed(middle, 3).toList()) {
                player.serverLevel().getChunk(chunk.x, chunk.z);
                for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), 1, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 126, chunk.getMaxBlockZ())) {
                    if (player.serverLevel().getBlockState(pos).is(plant.get())) {
                        all++;
                        found[0] = found[0] == null || pos.distSqr(player.blockPosition()) < found[0].distSqr(player.blockPosition()) ? pos.immutable() : found[0];
                    }
                }
            }
            LOGGER.info("SELF TEST wild {}: {} in 49 chunks, one at {}", name, all, found[0]);
        }), () -> found[0] != null);
        step("near the wild " + name, () -> commands("execute in " + dimension.location() + " run tp @a " + (found[0].getX() + 0.5) + " "
                + (found[0].getY() + 0.6) + " " + (found[0].getZ() - 2.5) + " 0 25").run(),
                after(60, () -> GAME.level.getBlockState(found[0]).is(plant.get())));
        picture("wild_" + name);
    }

    /** The nearest tower to each of these places, as the world itself made it. */
    private static void towers() {
        step("a spectator", commands("gamemode spectator @a", "time set 6000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false",
                "gamerule doMobSpawning false"), after(5, () -> GAME.player.isSpectator()));
        step("only the world", () -> GAME.options.hideGui = true, () -> true);
        marbles();
        BlockPos[] places = {BlockPos.ZERO, new BlockPos(3000, 0, 0), new BlockPos(0, 0, 3000), new BlockPos(-3000, 0, -3000)};
        for (int i = 0; i < places.length; i++) {
            BlockPos from = places[i];
            BoundingBox[] box = {null};
            step("a tower near " + from, server(player -> box[0] = tower(player.serverLevel(), from)), () -> box[0] != null);
            if (i < 2) {
                look("tower_" + i, box, new Vec3(20, 19, 20), new Vec3(0, 9, 0));
            }
            if (i == 0) {
                look("tower_golem", box, new Vec3(1.5, 2.4, 6.5), new Vec3(-0.2, 1.6, -4));
                look("tower_pedestal", box, new Vec3(1.6, 3, 2.4), new Vec3(-0.6, 1.8, -0.8));
                look("tower_altar", box, new Vec3(1.8, 11.2, 2.5), new Vec3(-3.5, 9.8, -0.5));
                look("tower_top", box, new Vec3(4.5, 19, 3.5), new Vec3(-5, 16, -2));
            }
        }
    }

    /** Each block of the tower by itself. */
    private static void marbles() {
        step("the marble", commands("tp @a 3.5 202.4 -1.6 0 32", "fill -1 200 0 8 200 5 smooth_stone", "setblock 0 201 3 magi:marble",
                "setblock 1 201 3 magi:marble_bricks", "setblock 2 201 3 magi:cracked_marble_bricks", "setblock 3 201 3 magi:mossy_marble_bricks",
                "setblock 5 201 3 magi:tower_pedestal", "setblock 7 201 3 magi:tower_pedestal[stone=true]",
                "setblock 0 201 1 magi:marble_brick_stairs[facing=south]", "setblock 1 201 1 magi:marble_brick_slab",
                "setblock 2 201 1 magi:marble_brick_wall[east=low]", "setblock 3 201 1 magi:marble_brick_wall[west=low]",
                "setblock 4 201 1 magi:mossy_marble_brick_stairs[facing=south]", "setblock 5 201 1 magi:mossy_marble_brick_slab[type=top]",
                "setblock 6 201 1 magi:mossy_marble_brick_wall[east=low]", "setblock 7 201 1 magi:mossy_marble_brick_wall[west=low]"),
                after(40, () -> GAME.level.getBlockState(new BlockPos(7, 201, 3)).is(MagiBlocks.TOWER_PEDESTAL.get())));
        picture("marble");
    }

    /** From one point to another, both from the middle of the floor of the tower. */
    private static void look(String name, BoundingBox[] box, Vec3 from, Vec3 to) {
        step("a place to see " + name, () -> {
            // Turned as the tower: the drawing has the door to the south and the middle at 12, 12.
            Vec3 eye = turned(box[0], from).subtract(0, 1.62, 0);
            Vec3 aim = turned(box[0], to).subtract(0, 1.62, 0);
            commands(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", eye.x, eye.y, eye.z, aim.x, aim.y, aim.z)).run();
        }, after(40, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture(name);
    }

    private static Vec3 turned(BoundingBox box, Vec3 at) {
        return Vec3.atBottomCenterOf(box.getCenter().atY(box.minY())).add(at.yRot((float) -Math.toRadians(towerTurn.ordinal() * 90)));
    }

    private static BoundingBox tower(ServerLevel level, BlockPos from) {
        var tower = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, Magi.id("cracked_tower")));
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(tower), from, 100, false);
        BlockPos pos = found.getFirst();
        var start = level.structureManager().getStartForStructure(SectionPos.of(new ChunkPos(pos), 0), tower.value(), level.getChunk(pos));
        var piece = (PoolElementStructurePiece) start.getPieces().get(0);
        towerTurn = piece.getRotation();
        BoundingBox box = piece.getBoundingBox();
        ChunkPos.rangeClosed(new ChunkPos(box.getCenter()), 3).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
        // What of its first layer has nothing under it, and how much the land goes up around it.
        int hanging = 0;
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (BlockPos one : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.minY(), box.maxZ())) {
            boolean marble = ForgeRegistries.BLOCKS.getKey(level.getBlockState(one).getBlock()).getNamespace().equals(Magi.ID);
            hanging += marble && !level.getBlockState(one.below()).isFaceSturdy(level, one.below(), Direction.UP) ? 1 : 0;
            if (one.getX() == box.minX() || one.getX() == box.maxX() || one.getZ() == box.minZ() || one.getZ() == box.maxZ()) {
                int land = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, one.getX(), one.getZ()) - 1 - box.minY();
                lowest = Math.min(lowest, land);
                highest = Math.max(highest, land);
            }
        }
        LOGGER.info("SELF TEST tower at {} turned {} in {}: {} blocks hanging, land from {} to {}", box, towerTurn,
                level.getBiome(box.getCenter()).unwrapKey().orElseThrow().location(), hanging, lowest, highest);
        return box;
    }

    /** One that stays where it is put. */
    private static Raven raven(ServerPlayer player, double x, double y, double z, float yaw) {
        Raven raven = MagiEntities.RAVEN.get().create(player.level());
        raven.goalSelector.removeAllGoals(goal -> true);
        raven.setSilent(true);
        raven.moveTo(x, y, z, yaw, 0);
        raven.setYBodyRot(yaw);
        raven.setYHeadRot(yaw);
        player.level().addFreshEntity(raven);
        return raven;
    }

    /** The runes under the player are there for so long. */
    private static boolean circle(int ticks) {
        return GAME.level.getEntitiesOfClass(RuneCircle.class, GAME.player.getBoundingBox().inflate(3)).stream()
                .anyMatch(circle -> circle.tickCount >= ticks);
    }

    private static List<MoonRabbit> rabbits() {
        return GAME.level.getEntitiesOfClass(MoonRabbit.class, GAME.player.getBoundingBox().inflate(20));
    }

    private static TreeScreen tree() {
        return (TreeScreen) GAME.screen;
    }

    private static void click(Rect place) {
        tree().mouseClicked(place.centerX(), place.centerY(), 0);
        tree().mouseReleased(place.centerX(), place.centerY(), 0);
    }

    static void click(KeyMapping key) {
        KeyMapping.click(key.getKey());
    }

    /** True for so many ticks in a row. */
    static BooleanSupplier after(int ticks, BooleanSupplier done) {
        int[] passed = {0};
        return () -> {
            passed[0] = done.getAsBoolean() ? passed[0] + 1 : 0;
            return passed[0] >= ticks;
        };
    }

    static Runnable server(Consumer<ServerPlayer> action) {
        return () -> {
            var server = GAME.getSingleplayerServer();
            server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
        };
    }

    static Runnable commands(String... commands) {
        return server(player -> {
            for (String command : commands) {
                player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), command);
            }
        });
    }

    private static void createWorld() {
        GAME.createWorldOpenFlows().createFreshLevel(WORLD,
                new LevelSettings(WORLD, GameType.SURVIVAL, false, Difficulty.EASY, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(1, NORMAL && !PART.equals("wilds"), false), NORMAL ? WorldPresets::createNormalWorldDimensions : ClientSelfTest::sea);
    }

    /** A flat sea with all that grows in it: much faster than the land of the game. The Nether is as always. */
    private static WorldDimensions sea(RegistryAccess registries) {
        var settings = new FlatLevelGeneratorSettings(Optional.empty(),
                registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.WARM_OCEAN), List.of());
        settings.setDecoration();
        settings.getLayersInfo().addAll(List.of(new FlatLayerInfo(110, Blocks.STONE), new FlatLayerInfo(4, Blocks.SAND),
                new FlatLayerInfo(14, Blocks.WATER)));
        settings.updateLayers();
        return WorldPresets.createNormalWorldDimensions(registries).replaceOverworldGenerator(registries, new FlatLevelSource(settings));
    }
}
