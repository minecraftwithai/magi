package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiNature;
import io.github.minecraftwithai.magi.craft.FireColor;
import io.github.minecraftwithai.magi.crystal.CrystalBolt;
import io.github.minecraftwithai.magi.crystal.Vein;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.IntStream;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** The crystals, the woods, the plants and the craft of the grove, in the world and in the hand. */
final class NatureSteps {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String SWEEP = "fill -12 151 1 12 166 24 air";

    /** What a picture of the tab shows, and how many pictures show all of it. */
    private static final int PAGE = 77;
    private static final int PAGES = 4;
    private static final List<String> TOOLS = List.of("sword", "pickaxe", "axe", "shovel", "hoe");

    private NatureSteps() {
    }

    static void scene(String name, String stand, String wait, String... blocks) {
        List<String> all = new ArrayList<>(List.of("kill @e[type=!player]", SWEEP, "fill -12 150 -12 12 150 24 grass_block"));
        all.addAll(List.of(blocks));
        all.addAll(List.of("kill @e[type=item]", "tp @a " + stand));
        step(name, () -> {
            GAME.setScreen(null);
            GAME.options.hideGui = true;
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            commands(all.toArray(String[]::new)).run();
        }, after(50, () -> true));
        picture("nature_" + wait);
    }

    static String set(double x, int y, int z, String block) {
        return "setblock " + (int) x + " " + y + " " + z + " " + (block.contains(":") ? block : "magi:" + block);
    }

    static void nature() {
        step("free as a spectator", commands("gamemode creative @a", "clear @a", "time set 6000", "weather clear"), after(5, () -> true));
        for (int page = 0; page < PAGES; page++) {
            int first = page * PAGE;
            step("the tab " + page, () -> {
                List<ItemStack> all = MagiNature.all().stream().map(ItemStack::new).toList();
                GAME.setScreen(new ShowcaseScreen(all.subList(Math.min(all.size(), first), Math.min(all.size(), first + PAGE)), List.of()));
            }, after(5, () -> GAME.screen != null && MagiNature.all().size() <= PAGES * PAGE));
            picture("nature_tab_" + page);
        }

        List<String> ores = new ArrayList<>();
        int x = -6;
        for (Vein vein : Vein.values()) {
            String ore = "crystal_ore_" + vein.id();
            ores.add(set(x, 153, 7, ore));
            ores.add(set(x, 152, 7, vein == Vein.EMBER ? "minecraft:basalt" : "deepslate_" + ore));
            ores.add(set(x, 151, 7, "crystal_lamp_" + vein.id()));
            x += 2;
        }
        ores.addAll(List.of(set(6, 153, 7, "jet_ore"), set(6, 152, 7, "deepslate_jet_ore"), set(6, 151, 7, "ember_bricks"), set(7, 151, 7, "frost_bricks"),
                set(7, 152, 7, "ember_bricks"), set(7, 153, 7, "frost_bricks"), set(-8, 153, 7, "minecraft:stone"), set(-8, 152, 7, "sap_lantern[hanging=true]"),
                set(-8, 151, 7, "sap_lantern")));
        scene("the ores", "0.5 152 1.5 0 2", "ores", ores.toArray(String[]::new));

        for (Timber timber : Timber.values()) {
            String wood = timber.id();
            scene("the wood " + wood, "0.5 152.6 1.4 0 18", "wood_" + wood, set(-5, 151, 7, wood + "_log"), set(-5, 152, 7, wood + "_log"),
                    set(-4, 151, 7, wood + "_log[axis=x]"), set(-4, 152, 7, wood + "_wood"), set(-3, 151, 7, "stripped_" + wood + "_log"),
                    set(-3, 152, 7, "stripped_" + wood + "_log[axis=z]"), set(-3, 153, 7, "stripped_" + wood + "_wood"),
                    "fill -2 151 7 0 153 7 magi:" + wood + "_planks", set(-1, 151, 7, wood + "_door[facing=north,half=lower]"),
                    set(-1, 152, 7, wood + "_door[facing=north,half=upper]"), set(1, 151, 7, wood + "_stairs[facing=south]"), set(2, 151, 7, wood + "_slab"),
                    set(2, 153, 7, wood + "_slab[type=top]"), set(1, 153, 7, wood + "_trapdoor[facing=north,half=bottom,open=true]"),
                    set(3, 151, 7, wood + "_fence[east=true]"), set(4, 151, 7, wood + "_fence_gate[facing=south]"), set(5, 151, 7, wood + "_fence[west=true]"),
                    set(-2, 151, 5, wood + "_pressure_plate"), set(0, 152, 6, wood + "_button[face=wall,facing=north]"),
                    set(2, 151, 5, wood + "_trapdoor[facing=north]"), set(4, 153, 7, wood + (timber.isTree() ? "_leaves[persistent=true]" : "_planks")),
                    set(5, 153, 7, wood + (timber.isTree() ? "_leaves[persistent=true]" : "_planks")), set(4, 151, 5, wood + (timber.isTree() ? "_sapling" : "_button")), set(6, 151, 7, timber == Timber.ANCIENT ? "mossy_ancient_log" : timber == Timber.BLOOD_WILLOW ? "blood_willow_log_sap"
                            : wood + "_planks"), set(7, 151, 7, timber == Timber.ANCIENT ? "mossy_ancient_log" : timber == Timber.BLOOD_WILLOW ? "blood_willow_log_sap" : wood + "_log"));
            if (timber.isTree()) scene("the tree " + wood, "0.5 153 -9.5 0 -12", "tree_" + wood, "place feature magi:" + wood + "_tree 0 151 10");
        }

        List<String> plants = new ArrayList<>(List.of("fill -8 150 4 8 150 9 grass_block"));
        List<String> row = List.of("bluebell", "elixir_mushroom", "ogre_root", "veil_lily", "fairy_orchid", "clover_patch", "thunder_herb");
        for (int i = 0; i < row.size(); i++) {
            plants.add(set(-5 + i * 2 - 1, 151, 4, row.get(i)));
        }
        Map<String, String> over = new TreeMap<>(Map.of("frost_flower", "snow_block", "salt_cactus", "sand", "inverted_nettle", "gravel", "acid_fungus", "warped_nylium",
                "soul_ember", "soul_soil"));
        int at = -6;
        for (var one : over.entrySet()) {
            plants.add(set(at, 151, 7, "minecraft:" + one.getValue()));
            plants.add(set(at, 152, 7, one.getKey()));
            at += 2;
        }
        plants.addAll(List.of(set(4, 151, 7, "foxglove[half=lower]"), set(4, 152, 7, "foxglove[half=upper]"), set(6, 150, 7, "minecraft:sand"), set(7, 150, 7, "minecraft:water"),
                set(6, 151, 7, "mail_reed[tip=false]"), set(6, 152, 7, "mail_reed")));
        scene("the plants", "0.5 152 0.2 0 20", "plants", plants.toArray(String[]::new));
        scene("the plants nearer", "-3 151 1.6 0 22", "plants_left", plants.toArray(String[]::new));
        scene("the plants nearer, the others", "4 151 1.6 0 22", "plants_right", plants.toArray(String[]::new));
        scene("what hangs", "0.5 151 1.5 0 -8", "hanging", "fill -4 155 5 4 155 6 oak_leaves[persistent=true]", set(-4, 154, 5, "forest_fruit[age=0]"), set(-3, 154, 5, "forest_fruit[age=1]"),
                set(-2, 154, 5, "forest_fruit[age=2]"), set(0, 154, 5, "mist_vine[tip=false]"), set(0, 153, 5, "mist_vine[tip=false]"), set(0, 152, 5, "mist_vine"),
                set(1, 154, 5, "mist_vine"), set(3, 154, 5, "blood_willow_curtain[tip=false]"), set(3, 153, 5, "blood_willow_curtain"), set(4, 154, 5, "blood_willow_curtain"));
        scene("the lotus", "0.5 151 2 0 24", "lotus", "fill -3 151 4 3 153 8 glass", "fill -2 151 5 2 153 7 water", "fill -2 151 5 2 151 7 sand", "fill -2 152 4 2 153 4 glass",
                set(-1, 152, 5, "abyss_lotus[open=false]"), set(1, 152, 5, "abyss_lotus[open=true]"));
        List<String> craft = new ArrayList<>();
        int column = -11;
        for (Timber timber : Timber.values()) {
            String id = "magi:" + timber.id();
            String text = "{front_text:{messages:['\"Bosque\"','\"das\"','\"Criaturas\"','\"\"']}}";
            craft.add(set(column, 151, 6, id + "_sign[rotation=8]" + text));
            craft.add(set(column, 154, 7, id + "_planks"));
            craft.add(set(column, 153, 7, id + "_hanging_sign[rotation=8,attached=false]" + text));
            craft.add(set(column + 2, 152, 8, id + "_planks"));
            craft.add(set(column + 2, 152, 7, id + "_wall_sign[facing=north]" + text));
            craft.add(set(column + 2, 154, 8, id + "_planks"));
            craft.add(set(column + 1, 154, 8, id + "_wall_hanging_sign[facing=north]" + text));
            craft.add("summon magi:boat " + (column + 0.5) + " 151 3.5 {Wood:\"" + timber.id() + "\",Rotation:[150f,0f]}");
            craft.add("summon magi:chest_boat " + (column + 2.3) + " 151 3.5 {Wood:\"" + timber.id() + "\",Rotation:[150f,0f]}");
            column += 4;
        }
        scene("signs and boats", "0.5 153 -3.5 0 14", "woodcraft", craft.toArray(String[]::new));
        scene("the signs", "0.5 151.6 -0.5 0 -4", "signs", craft.stream().filter(one -> !one.startsWith("summon")).toArray(String[]::new));
        scene("the post", "0.5 151 3.4 0 12", "owl_post", set(-1, 151, 6, "owl_post[facing=north]"), set(1, 151, 6, "owl_post[facing=north,mail=true]"));

        step("a night for the fires", commands("time set 18000"), after(5, () -> true));
        List<String> fires = new ArrayList<>();
        for (FireColor color : FireColor.values()) {
            fires.add(set(-5 + color.ordinal() * 2, 151, 6, color.blockName()));
        }
        scene("the fires", "0.5 151.5 1 0 20", "campfires", fires.toArray(String[]::new));
        step("the day again", commands("time set 6000"), after(5, () -> true));

        for (boolean back : new boolean[] {false, true}) {
            step("the armors" + back, () -> {
                commands("kill @e[type=!player]", SWEEP, "tp @a 0.5 151.3 0 0 14").run();
                server(player -> {
                    for (Vein vein : Vein.values()) {
                        ArmorStand stand = new ArmorStand(player.level(), 4.25 - vein.ordinal() * 1.5, 151, 5);
                        stand.setYRot(back ? 20 : 200);
                        stand.setShowArms(true);
                        for (String piece : List.of("helmet", "chestplate", "leggings", "boots")) {
                            ItemStack one = GearSteps.stack("crystal_" + vein.id() + "_" + piece);
                            stand.setItemSlot(LivingEntity.getEquipmentSlotForItem(one), one);
                        }
                        stand.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("crystal_staff_" + vein.id()));
                        player.level().addFreshEntity(stand);
                    }
                }).run();
            }, after(15, () -> GAME.level.getEntitiesOfClass(ArmorStand.class, GAME.player.getBoundingBox().inflate(20)).size() == Vein.values().length));
            picture("nature_armors" + (back ? "_back" : ""));
        }

        step("the tools of crystal", () -> {
            List<ItemStack> tools = new ArrayList<>();
            for (Vein vein : Vein.values()) {
                TOOLS.forEach(tool -> tools.add(GearSteps.stack("crystal_" + vein.id() + "_" + tool)));
                tools.add(GearSteps.stack("crystal_" + vein.id()));
                while (tools.size() % 11 != 0) {
                    tools.add(ItemStack.EMPTY);
                }
            }
            GAME.setScreen(new ShowcaseScreen(tools, List.of()));
        }, after(5, () -> GAME.screen != null));
        picture("nature_tools");
        step("the tools in the hands", () -> {
            GAME.setScreen(null);
            commands("kill @e[type=!player]", SWEEP, "clear @a", "tp @a 0.5 151.3 0 0 14").run();
            server(player -> {
                for (Vein vein : Vein.values()) {
                    ArmorStand stand = new ArmorStand(player.level(), 4.25 - vein.ordinal() * 1.5, 151, 5);
                    stand.setYRot(200);
                    stand.setShowArms(true);
                    stand.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("crystal_" + vein.id() + "_sword"));
                    stand.setItemInHand(InteractionHand.OFF_HAND, GearSteps.stack("crystal_" + vein.id() + "_pickaxe"));
                    player.level().addFreshEntity(stand);
                }
            }).run();
        }, after(15, () -> GAME.level.getEntitiesOfClass(ArmorStand.class, GAME.player.getBoundingBox().inflate(20)).size() == Vein.values().length));
        picture("nature_tools_held");

        List<String> hands = new ArrayList<>(List.of("fairy_wand", "ancient_wand", "blood_willow_wand", "gloom_wand", "crystal_staff_sap", "crystal_staff_storm",
                "crystal_tide_sword", "crystal_storm_pickaxe"));
        for (String name : hands) {
            step("holding " + name, () -> {
                GAME.options.hideGui = false;
                GAME.options.setCameraType(CameraType.FIRST_PERSON);
                commands("kill @e[type=!player]", SWEEP, "gamemode survival @a", "clear @a", "tp @a 0.5 151 0.5 0 0").run();
                server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack(name))).run();
            }, after(25, () -> GAME.player.getMainHandItem().is(GearSteps.stack(name).getItem())));
            picture("nature_hand_" + name);
            step("holding it from the front", () -> GAME.options.setCameraType(CameraType.THIRD_PERSON_FRONT), after(5, () -> true));
            picture("nature_held_" + name);
        }
        for (Vein vein : Vein.values()) {
            step("a staff of " + vein, () -> {
                GAME.options.hideGui = true;
                GAME.options.setCameraType(CameraType.FIRST_PERSON);
                commands("kill @e[type=!player]", "summon husk 0.5 151 16.5 {NoAI:1b,Silent:1b}").run();
                server(player -> {
                    Progression.enter(player, Wizard.PATH);
                    Progression.setLevel(player, Wizard.MAGIC, 10);
                    Reserves.set(player, Wizard.MANA, Wizard.MANA, 100);
                    player.getCooldowns().removeCooldown(GearSteps.stack("crystal_staff_" + vein.id()).getItem());
                    player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("crystal_staff_" + vein.id()));
                }).run();
            }, after(25, () -> GAME.player.getMainHandItem().is(GearSteps.stack("crystal_staff_" + vein.id()).getItem())));
            step("it shoots", () -> click(GAME.options.keyUse), () -> !GAME.level.getEntitiesOfClass(CrystalBolt.class, GAME.player.getBoundingBox().inflate(40), one -> one.tickCount >= 3).isEmpty());
            picture("nature_shot_" + vein.id());
        }
        step("nothing is left", () -> {
            GAME.options.hideGui = false;
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            commands("kill @e[type=!player]", SWEEP, "clear @a").run();
        }, after(5, () -> true));
    }

    // What the world itself makes.

    static void wilds() {
        step("a spectator", commands("gamemode spectator @a", "time set 6000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false"),
                after(5, () -> GAME.player.isSpectator()));
        land("sap_veins", Level.OVERWORLD, 64, "crystal_ore_sap", "jet_ore", "minecraft:diamond_ore");
        land("frost_veins", Level.OVERWORLD, 120, "crystal_ore_frost");
        land("storm_veins", Level.OVERWORLD, 90, "crystal_ore_storm", "thunder_herb");
        land("tide_veins", Level.OVERWORLD, 50, "crystal_ore_tide");
        land("haunted", Level.OVERWORLD, 64, "crystal_ore_veil", "foxglove", "mist_vine", "veil_lily");
        land("ember_veins", Level.NETHER, 60, "crystal_ore_ember");
        land("creatures_grove", Level.OVERWORLD, 64, "forest_fruit", "fairy_orchid", "clover_patch", "elixir_mushroom");
        land("toad_lagoon", Level.OVERWORLD, 64, "bluebell");
        land("beaches", Level.OVERWORLD, 64, "mail_reed", "salt_cactus", "inverted_nettle");
        land("frost_flowers", Level.OVERWORLD, 120, "frost_flower");
        land("ogres", Level.OVERWORLD, 80, "ogre_root");
        land("lotuses", Level.OVERWORLD, 50, "abyss_lotus");
        land("acid_fungi", Level.NETHER, 60, "acid_fungus");
        land("soul_embers", Level.NETHER, 60, "soul_ember");
    }

    /** How many of each around the nearest of these biomes, and then around others, until each was seen; and a picture of one. */
    private static void land(String biomes, ResourceKey<Level> dimension, int height, String... names) {
        BlockPos[] found = {null};
        boolean[] all = {false};
        step("the land of " + biomes, server(player -> {
            // Only now: when the steps are written, the blocks are not there yet.
            List<Block> blocks = new ArrayList<>();
            for (String name : names) {
                ResourceLocation id = name.contains(":") ? ResourceLocation.parse(name) : Magi.id(name);
                blocks.add(ForgeRegistries.BLOCKS.getValue(id));
                blocks.add(ForgeRegistries.BLOCKS.getValue(id.withPrefix("deepslate_")));
            }
            ServerLevel level = player.server.getLevel(dimension);
            int[] many = new int[blocks.size()];
            int chunks = 0;
            Set<BlockPos> seen = new HashSet<>();
            for (int place = 0; place < 10 && !all[0]; place++) {
                BlockPos from = new BlockPos(place % 3 * 900, height, place / 3 * 900);
                var near = level.findClosestBiome3d(one -> one.is(TagKey.create(Registries.BIOME, Magi.id(biomes))), from, 6400, 32, 64);
                if (near == null || !seen.add(near.getFirst())) {
                    continue;
                }
                for (ChunkPos chunk : ChunkPos.rangeClosed(new ChunkPos(near.getFirst()), 4).toList()) {
                    level.getChunk(chunk.x, chunk.z);
                    chunks++;
                    for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(), chunk.getMaxBlockX(),
                            Math.min(level.getMaxBuildHeight() - 1, 200), chunk.getMaxBlockZ())) {
                        Block block = level.getBlockState(pos).getBlock();
                        int which = block == Blocks.AIR ? -1 : blocks.indexOf(block);
                        if (which >= 0) {
                            many[which]++;
                            if (found[0] == null || which == 0 && level.hasChunk(chunk.x, chunk.z - 1) && !level.getBlockState(pos.north()).canOcclude()) {
                                found[0] = pos.immutable();
                            }
                        }
                    }
                }
                all[0] = IntStream.range(0, names.length).allMatch(i -> many[2 * i] + many[2 * i + 1] > 0);
            }
            StringBuilder said = new StringBuilder();
            for (int i = 0; i < names.length; i++) {
                said.append(names[i]).append(' ').append(many[2 * i]).append('+').append(many[2 * i + 1]).append(", ");
            }
            LOGGER.info("SELF TEST wild {} in {} chunks: {}one at {}", biomes, chunks, said, found[0]);
        }), () -> all[0]);
        step("near it in " + biomes, () -> commands("effect give @a night_vision infinite 0 true", "execute in " + dimension.location() + " run tp @a " + (found[0].getX() + 0.5) + " "
                + (found[0].getY() + 0.2) + " " + (found[0].getZ() - 2.5) + " 0 20").run(), after(60, () -> true));
        picture("wild_" + biomes);
    }
}
