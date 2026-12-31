package io.github.minecraftwithai.magi.testmod;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.japi.api.Cooldowns;
import io.github.minecraftwithai.japi.api.Nodes;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.client.gui.TreeScreen;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.spell.FireBolt;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Plays by itself in a real client, from the cracked altar to the spells, and takes pictures: {@code runClientSelfTest}.
 * The log ends with SELF TEST PASSED or SELF TEST FAILED.
 */
@Mod.EventBusSubscriber(modid = TestMod.ID, value = Dist.CLIENT)
final class ClientSelfTest {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("magi.selftest");
    private static final String WORLD = "magi_selftest_" + System.currentTimeMillis();
    private static final long PATIENCE = 45_000;
    private static final BlockPos ALTAR = new BlockPos(0, 151, 3);
    private static final Minecraft GAME = Minecraft.getInstance();

    private record Step(String name, Runnable action, BooleanSupplier done) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static Step current;
    private static long started;
    private static String picture;
    private static int frames;

    private ClientSelfTest() {
    }

    static {
        step("the title screen", () -> GAME.options.pauseOnLostFocus = false,
                () -> GAME.screen instanceof TitleScreen && GAME.getOverlay() == null);
        step("a new world", ClientSelfTest::createWorld, () -> GAME.player != null && GAME.getSingleplayerServer() != null
                && !GAME.getSingleplayerServer().getPlayerList().getPlayers().isEmpty());
        step("a place in the sky", commands("gamemode spectator @a", "tp @a 0.5 160 0.5", "forceload add -16 -16 16 32",
                "time set 6000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false"),
                after(40, () -> true));
        step("the garden", commands("fill -8 150 -4 8 150 24 grass_block", "setblock 0 151 3 magi:witch_altar[facing=north]",
                "setblock -3 151 4 magi:violet_witch_rose", "setblock -2 151 4 magi:black_witch_rose",
                "setblock 2 151 4 magi:wine_witch_rose", "setblock 3 151 4 magi:ember_witch_rose",
                "setblock -5 151 4 magi:potted_violet_witch_rose", "setblock 5 151 4 magi:potted_ember_witch_rose",
                "gamemode survival @a", "tp @a 0.5 151 0.5 0 25"), after(60, () -> GAME.level.getBlockState(ALTAR)
                .is(MagiBlocks.WITCH_ALTAR.get())));
        picture("altar_cracked");
        step("becoming a wizard", server(player -> {
            Progression.enter(player, Wizard.PATH);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.AMETHYST_SHARD, 3));
        }), after(10, () -> Progression.isIn(GAME.player, Wizard.PATH)));
        step("mending the altar with a click", () -> click(GAME.options.keyUse),
                () -> GAME.level.getBlockState(ALTAR).getValue(WitchAltarBlock.REPAIRED));
        step("the light of it", () -> { }, after(8, () -> true));
        picture("altar_mended");
        step("a wand, and what the spells ask for", server(player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.WANDS.get(Wood.BIRCH).get()));
            Progression.setLevel(player, Wizard.MAGIC, 6);
            for (var item : List.of(Items.FEATHER, Items.SLIME_BALL, Items.BLAZE_POWDER, Items.KELP)) {
                player.getInventory().add(new ItemStack(item));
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
        step("moon rabbits", () -> {
            // Neither the bar nor the hand in front of them.
            GAME.options.hideGui = true;
            commands("kill @e[type=item]", "summon magi:moon_rabbit 1.4 151 2.6 {NoAI:1b,Silent:1b,Rotation:[150f,0f]}",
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
        step("the bar again", () -> GAME.options.hideGui = false, () -> true);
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

    private static void step(String name, Runnable action, BooleanSupplier done) {
        STEPS.add(new Step(name, action, done));
    }

    /** In {@code screenshots}, for someone to look at. */
    private static void picture(String name) {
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

    private static void click(KeyMapping key) {
        KeyMapping.click(key.getKey());
    }

    /** True for so many ticks in a row. */
    private static BooleanSupplier after(int ticks, BooleanSupplier done) {
        int[] passed = {0};
        return () -> {
            passed[0] = done.getAsBoolean() ? passed[0] + 1 : 0;
            return passed[0] >= ticks;
        };
    }

    private static Runnable server(Consumer<ServerPlayer> action) {
        return () -> {
            var server = GAME.getSingleplayerServer();
            server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
        };
    }

    private static Runnable commands(String... commands) {
        return server(player -> {
            for (String command : commands) {
                player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), command);
            }
        });
    }

    private static void createWorld() {
        GAME.createWorldOpenFlows().createFreshLevel(WORLD,
                new LevelSettings(WORLD, GameType.SURVIVAL, false, Difficulty.EASY, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(1, false, false), WorldPresets::createNormalWorldDimensions);
    }
}
