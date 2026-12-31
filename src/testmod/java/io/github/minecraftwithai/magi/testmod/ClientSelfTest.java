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
import io.github.minecraftwithai.magi.brew.RuneCircle;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.creature.Raven;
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
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Plays by itself in a real client, from the brew to the spells and the creatures, and takes pictures:
 * {@code runClientSelfTest}. The two parts do not need each other: {@code -Ppart=spells} and {@code -Ppart=life}.
 * The log ends with SELF TEST PASSED or SELF TEST FAILED.
 */
@Mod.EventBusSubscriber(modid = TestMod.ID, value = Dist.CLIENT)
final class ClientSelfTest {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("magi.selftest");
    /** Only one part of it, or all if empty. */
    private static final String PART = System.getProperty("magi.selftest.part", "");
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
        if (part("spells")) {
            spells();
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
                new WorldOptions(1, false, false), ClientSelfTest::sea);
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
