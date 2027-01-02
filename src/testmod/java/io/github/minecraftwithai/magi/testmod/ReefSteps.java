package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;
import static io.github.minecraftwithai.magi.testmod.NatureSteps.scene;
import static io.github.minecraftwithai.magi.testmod.NatureSteps.set;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.reef.ThrownNet;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** The palms, the reef of a common world and its sanctuary. */
final class ReefSteps {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int AROUND = 6;
    private static final int NOON = 6000;

    private ReefSteps() {
    }

    /** What the reef has, in the garden. */
    static void palm() {
        step("free as a spectator", commands("gamemode spectator @a", "clear @a", "time set 6000", "weather clear"), after(5, () -> true));
        String floor = "fill -12 149 -12 12 149 24 sandstone";
        String sand = "fill -12 150 -12 12 150 24 sand";
        scene("palms", "0.5 155 -6.5 0 2", "palms", floor, sand, "place feature magi:coconut_tree -7 151 7", "place feature magi:coconut_tree 0 151 10", "place feature magi:coconut_tree 7 151 5");
        scene("a palm from below", "0.5 151.5 3.5 0 -35", "palm_below", floor, sand, "place feature magi:coconut_tree 0 151 8");
        scene("what is made of it", "0.5 153 -1 0 14", "palm_wood", floor, sand, set(-5, 151, 5, "coconut_log"), set(-4, 151, 5, "stripped_coconut_log"), set(-3, 151, 5, "coconut_wood"),
                set(-2, 151, 5, "coconut_planks"), set(-1, 151, 5, "coconut_stairs[facing=south]"), set(0, 151, 5, "coconut_slab"), set(1, 151, 5, "coconut_fence"),
                set(2, 151, 5, "coconut_fence_gate"), set(3, 151, 5, "coconut_door[half=lower]"), set(3, 152, 5, "coconut_door[half=upper]"), set(5, 151, 5, "coconut_leaves"),
                set(-5, 151, 3, "coconut_sign"), set(-3, 151, 3, "coconut_sapling"), set(0, 151, 3, "coconut_trapdoor"), set(5, 152, 3, "coconut_wall_sign[facing=north]"),
                set(5, 152, 4, "coconut_planks"), "summon magi:boat 1.5 151 1.5 {Wood:\"coconut\"}");
        scene("the sanctuary, block by block", "0.5 153 -1 0 14", "sanctuary_blocks", floor, sand, set(-5, 151, 5, "sanctuary_stone"), set(-4, 151, 5, "sanctuary_bricks"),
                set(-3, 151, 5, "sanctuary_wave_bricks"), set(-2, 151, 5, "worn_sanctuary_bricks"), set(-1, 151, 5, "sanctuary_brick_stairs[facing=south]"),
                set(0, 151, 5, "sanctuary_brick_slab"), set(2, 151, 5, "coral_altar[facing=north]"), set(4, 151, 5, "coral_altar[facing=north,lit=true]"),
                set(-3, 151, 3, "dead_sanctuary_coral[waterlogged=false]"));
        scene("in the water", "0.5 151 0.5 0 14", "net", floor, sand, "fill -6 151 -1 6 156 12 water", "fill -7 151 -2 7 156 -2 glass", "fill -7 151 13 7 156 13 glass",
                "fill -7 151 -2 -7 156 13 glass", "fill 7 151 -2 7 156 13 glass", set(2, 151, 5, "coral_altar[facing=north,lit=true,waterlogged=true]"), set(-2, 151, 5, "sanctuary_coral"),
                set(-3, 151, 6, "sanctuary_coral"), "summon magi:glow_seahorse 0.5 151.6 5.5 {NoAI:1b}");
        step("a net is thrown", server(player -> {
            player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), "gamemode creative @a");
            player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), "tp @a 0.5 151 0.5 0 12");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiReef.FISHING_NET.get()));
            player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
        }), () -> GAME.level.getEntitiesOfClass(ThrownNet.class, GAME.player.getBoundingBox().inflate(12)).stream().anyMatch(net -> net.caught() != null));
        picture("reef_net");
        step("in the hand", () -> {
            GAME.options.hideGui = false;
            server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("coconut_wand"))).run();
        }, after(20, () -> true));
        picture("reef_wand");
        step("as before", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            commands("kill @e[type=!player]", "fill -12 151 -12 12 166 24 air").run();
        }, after(5, () -> true));
    }

    private static void spectate() {
        step("a spectator at noon", commands("gamemode spectator @a", "time set " + NOON, "gamerule doDaylightCycle false", "gamerule doWeatherCycle false",
                "gamerule doMobSpawning false", "difficulty normal"), after(5, () -> GAME.player.isSpectator()));
        step("only the world", () -> GAME.options.hideGui = true, () -> true);
    }

    /** The land. */
    static void reef() {
        spectate();
        BlockPos[] middle = {null};
        boolean[] whole = {false};
        step("the reef", server(player -> {
            ServerLevel level = player.serverLevel();
            BlockPos at = LandSteps.share(level, MagiWorld.TIDE_REEF);
            Map<String, Integer> many = new TreeMap<>();
            Map<Integer, Integer> deep = new TreeMap<>();
            ChunkPos.rangeClosed(new ChunkPos(at), AROUND).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
            ChunkPos.rangeClosed(new ChunkPos(at), AROUND).forEach(chunk -> {
                for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), 30, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 90, chunk.getMaxBlockZ())) {
                    if (pos.getY() == 62 && level.getBiome(pos).is(MagiWorld.TIDE_REEF)) {
                        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());
                        deep.merge(Math.max(-1, level.getSeaLevel() - floor) / 4 * 4, 1, Integer::sum);
                        many.merge("on top " + name(level.getBlockState(pos.atY(floor - 1)).getBlock()), 1, Integer::sum);
                    }
                    Block block = level.getBlockState(pos).getBlock();
                    String name = name(block);
                    if (name.startsWith(Magi.ID) || name.contains("coral") || name.contains("kelp") || name.endsWith("seagrass")) {
                        many.merge(name, 1, Integer::sum);
                    }
                }
            });
            LOGGER.info("SELF TEST in the reef at {} there is {}; its depth {}", at, many, deep);
            whole[0] = many.containsKey("magi:coconut_trunk") && many.containsKey("magi:hanging_coconut");
            middle[0] = at;
        }), () -> whole[0]);
        int[] loose = {-1};
        step("no plant is in the water without a floor", server(player -> loose[0] = LandSteps.loosePlants(player.serverLevel(), middle[0], 90)), () -> loose[0] == 0);
        step("from above", () -> eye(middle[0], 45, 1, 1, 0.1).run(), after(120, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture("reef_above");
        for (int i = 0; i < 4; i++) {
            int place = i;
            step("a beach " + i, server(player -> shore(player, middle[0], place)), after(60, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture("reef_shore_" + i);
        }
        for (int i = 0; i < 4; i++) {
            int place = i;
            step("under the water " + i, server(player -> under(player, middle[0], place)), after(60, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture("reef_under_" + i);
        }
        step("its people are born", commands("gamemode creative @a", "gamerule doMobSpawning true"), after(300, () -> true));
        step("who was born", server(player -> {
            Map<String, Integer> who = new TreeMap<>();
            player.serverLevel().getEntitiesOfClass(Mob.class, new AABB(player.blockPosition()).inflate(140, 200, 140))
                    .forEach(one -> who.merge(ForgeRegistries.ENTITY_TYPES.getKey(one.getType()).toString(), 1, Integer::sum));
            LOGGER.info("SELF TEST in the reef were born {}", who);
        }), () -> true);
    }

    private static String name(Block block) {
        return ForgeRegistries.BLOCKS.getKey(block).toString();
    }

    private static Runnable eye(BlockPos at, double high, int x, int z, double down) {
        return server(player -> LandSteps.look(player, new Vec3(at.getX(), 62 + high, at.getZ()), new Vec3(at.getX() + x * 50, 62 + high * down, at.getZ() + z * 50)));
    }

    /** Over the water, to a palm. */
    private static void shore(ServerPlayer player, BlockPos middle, int which) {
        ServerLevel level = player.serverLevel();
        var palms = BlockPos.betweenClosedStream(middle.offset(-90, 0, -90).atY(62), middle.offset(90, 0, 90).atY(72))
                .filter(pos -> level.getBlockState(pos).is(MagiWoods.COCONUT_CROWN.get())).map(BlockPos::immutable).toList();
        if (palms.isEmpty()) {
            return;
        }
        BlockPos palm = palms.get(palms.size() * which / 4);
        for (int i = 0; i < 16; i++) {
            Vec3 from = palm.getCenter().add(Vec3.directionFromRotation(0, i * 22.5f).scale(16));
            BlockPos at = BlockPos.containing(from.x, 62, from.z);
            if (level.getFluidState(at).is(FluidTags.WATER) && level.isEmptyBlock(at.above(3))) {
                LandSteps.look(player, new Vec3(from.x, 65.5, from.z), palm.getCenter().subtract(0, 3, 0));
                return;
            }
        }
        LandSteps.look(player, palm.getCenter().add(12, 1, 12), palm.getCenter().subtract(0, 3, 0));
    }

    /** Where there is the most coral. */
    private static void under(ServerPlayer player, BlockPos middle, int which) {
        ServerLevel level = player.serverLevel();
        BlockPos side = middle.offset(which % 2 * 60 - 60, 0, which / 2 * 60 - 60);
        int most = -1;
        BlockPos best = side;
        for (int x = 0; x < 60; x += 6) {
            for (int z = 0; z < 60; z += 6) {
                BlockPos at = side.offset(x, 0, z);
                at = at.atY(level.getHeight(Heightmap.Types.OCEAN_FLOOR, at.getX(), at.getZ()));
                int coral = (int) BlockPos.betweenClosedStream(at.offset(-5, -2, 4), at.offset(5, 6, 14)).filter(pos -> name(level.getBlockState(pos).getBlock()).contains("coral")).count();
                if (at.getY() < 58 && coral > most) {
                    most = coral;
                    best = at;
                }
            }
        }
        LandSteps.look(player, best.getCenter().add(0, 2.5, -3), best.getCenter().add(0, 0.5, 9));
    }

    static void sanctuary() {
        spectate();
        BlockPos[] middle = {null};
        step("the reef", server(player -> middle[0] = LandSteps.share(player.serverLevel(), MagiWorld.TIDE_REEF)), () -> middle[0] != null);
        HauntedSteps.Place place = new HauntedSteps.Place("sunken_sanctuary", middle);
        place.see("front", -14, 15, 33, 0, 7, 0, true);
        place.see("stairs", 1, 7.6, 25, 0, 8, 0, true);
        place.see("altar", 0, 7.5, 10, 0, 7, 0, false);
        place.see("side", -2, 8, 1, 11, 7.5, 0, false);
        place.see("above", 20, 45, 30, 0, 12, 0, false);
        place.see("house", 9, 7, 21, 18, 2, 9, false);
        int[] loose = {-1};
        step("no plant is in the water without a floor", server(player -> loose[0] = LandSteps.loosePlants(player.serverLevel(), player.blockPosition(), 48)), () -> loose[0] == 0);
    }
}
