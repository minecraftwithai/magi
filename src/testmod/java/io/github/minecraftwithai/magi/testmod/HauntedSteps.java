package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.client.world.EndlessNight;
import io.github.minecraftwithai.magi.creature.core.Beast;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** The haunted forest of a common world, where it is always night. */
final class HauntedSteps {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int AROUND = 6;
    private static final int NOON = 6000;
    private static final int MIDNIGHT = 18000;

    private HauntedSteps() {
    }

    static void forest() {
        step("a spectator at noon", commands("gamemode spectator @a", "time set " + NOON, "gamerule doDaylightCycle false", "gamerule doWeatherCycle false",
                "gamerule doMobSpawning false", "difficulty normal"), after(5, () -> GAME.player.isSpectator()));
        step("only the world", () -> GAME.options.hideGui = true, () -> true);
        BlockPos[] middle = {null};
        BlockPos[] edge = {null, null};
        boolean[] whole = {false};
        step("the haunted forest", server(player -> {
            ServerLevel level = player.serverLevel();
            BlockPos at = LandSteps.share(level, MagiWorld.HAUNTED_FOREST);
            Map<String, Integer> many = new TreeMap<>();
            int[] stacked = {0};
            ChunkPos.rangeClosed(new ChunkPos(at), AROUND).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
            ChunkPos.rangeClosed(new ChunkPos(at), AROUND).forEach(chunk -> {
                for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), 62, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 160, chunk.getMaxBlockZ())) {
                    Block block = level.getBlockState(pos).getBlock();
                    stacked[0] += LandSteps.isOnATree(level, pos) ? 1 : 0;
                    if (block != Blocks.AIR) {
                        ResourceLocation name = ForgeRegistries.BLOCKS.getKey(block);
                        if (name.getNamespace().equals(Magi.ID) || name.getPath().endsWith("_log") || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL || block == Blocks.GRASS_BLOCK) {
                            many.merge(name.toString(), 1, Integer::sum);
                        }
                    }
                }
            });
            LOGGER.info("SELF TEST in the haunted forest at {} grow {}; {} trees over another one", at, many, stacked[0]);
            whole[0] = stacked[0] == 0 && many.containsKey("magi:gloom_log") && many.containsKey("magi:gloom_branch") && many.containsKey("magi:mist_vine");
            middle[0] = at;
            // The way out of it: the last of the forest, and the first of what is not.
            BlockPos one = at;
            while (level.getBiome(one).is(MagiWorld.HAUNTED_FOREST)) {
                one = one.east(4);
            }
            edge[0] = one.west(12);
            edge[1] = one.east(12);
        }), () -> whole[0]);
        step("there", () -> LandSteps.stand(middle[0], 2.5, 1, 1).run(), after(100, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        step("it is night at noon", () -> { }, () -> shows(MIDNIGHT) && EndlessNight.darkness() == 1);
        for (int i = 0; i < 3; i++) {
            int place = i;
            step("a clear place " + i, server(player -> LandSteps.clearing(player, middle[0], place)), after(80, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture("forest_" + i);
        }
        step("from above", () -> LandSteps.stand(middle[0], 34, 1, 1).run(), after(60, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture("forest_above");
        step("outside", server(player -> from(player.serverLevel(), edge[1], edge[0]).run()), after(140, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        step("it is noon outside", () -> { }, () -> shows(NOON) && EndlessNight.darkness() == 0);
        picture("forest_edge_outside");
        step("one step in", server(player -> from(player.serverLevel(), edge[0], edge[1]).run()), after(30, () -> true));
        picture("forest_night_falls");
        step("in", () -> { }, after(80, () -> shows(MIDNIGHT)));
        picture("forest_edge_inside");
        Set<EntityType<?>> may = new HashSet<>();
        step("its people are born, and for the world it is noon", server(player -> {
            ServerLevel level = player.serverLevel();
            for (EntityType<?> who : List.of(MagiEntities.LOST_GHOST.get(), MagiEntities.ANCIENT_GHOST.get(), MagiEntities.NIGHT_WEREWOLF.get(), MagiEntities.DARK_SORCERER.get())) {
                for (int i = 0; i < 1000; i++) {
                    level.getChunk(middle[0].offset(i % 50, 0, i / 20));
                    BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, middle[0].offset(i % 50, 0, i / 20));
                    if (SpawnPlacements.checkSpawnRules(who, level, MobSpawnType.NATURAL, at, level.random)) {
                        may.add(who);
                    }
                }
            }
            LOGGER.info("SELF TEST at noon may be born {}", may);
            LandSteps.stand(middle[0], 2.5, 1, 1).run();
            player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), "gamemode creative @a");
            player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), "gamerule doMobSpawning true");
        }), after(300, () -> may.size() == 4));
        step("who was born", server(player -> {
            Map<String, Integer> who = new TreeMap<>();
            player.serverLevel().getEntitiesOfClass(Mob.class, new AABB(middle[0]).inflate(140, 200, 140)).forEach(one -> who.merge((one.blockPosition().getY()
                    >= player.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, one.getBlockX(), one.getBlockZ()) - 2 ? "" : "below ")
                    + ForgeRegistries.ENTITY_TYPES.getKey(one.getType()), 1, Integer::sum));
            LOGGER.info("SELF TEST in the haunted forest at noon were born {}", who);
        }), () -> true);
        picture("forest_people");
    }

    /** How they lie on the land and how they are inside. */
    static void haunts() {
        step("a spectator at noon", commands("gamemode spectator @a", "time set " + NOON, "gamerule doDaylightCycle false", "gamerule doWeatherCycle false",
                "gamerule doMobSpawning false", "difficulty normal"), after(5, () -> GAME.player.isSpectator()));
        step("only the world", () -> GAME.options.hideGui = true, () -> true);
        BlockPos[] middle = {null};
        step("the haunted forest", server(player -> middle[0] = LandSteps.share(player.serverLevel(), MagiWorld.HAUNTED_FOREST)), () -> middle[0] != null);
        Place cemetery = new Place("cemetery", middle);
        cemetery.see("front", -6, 15, 31, 0, 3, 2, true);
        cemetery.see("back", 24, 17, -27, -3, 3, 0, true);
        cemetery.see("gate", 0, 1.6, 26, -2, 3, 4, true);
        cemetery.see("graves", 14, 2.5, 17, -6, 2.5, -2, false);
        cemetery.see("chapel", -6, 2, -6.5, -6, 2.6, -14, false);
        cemetery.see("crypt_way", 6.5, 3.5, -2, 6.5, -3, -9, false);
        cemetery.see("crypt", 3.5, -2.6, -11.5, 9, -4, -16, false);
        Place castle = new Place("sorcerer_castle", middle);
        castle.see("front", 26, 22, 44, 0, 12, 0, true);
        castle.see("back", -40, 30, -38, 0, 14, 0, true);
        castle.see("gate", 1.5, 3, 31, 0, 8, 14, true);
        castle.see("hall", 1.5, 3.5, 13, 0, 4, -6, false);
        castle.see("library", 8, 11.5, -1, -4, 13, 10, false);
        castle.see("library_up", -7, 19.5, -1, 3, 15, 9, false);
        castle.see("potions", 5.6, 11.8, -6, 9, 10.5, -14, false);
        castle.see("bedroom", -12.5, 22.5, -13.5, -10.5, 21.3, -17.5, false);
        castle.see("cells", 0, -3.4, 12, 1, -4.5, 0, false);
        castle.see("altar", 0, -3.2, -4.5, 0, -5, -12, false);
        Place altar = new Place("veil_altar", middle);
        altar.see("front", 9, 9, 17, 0, 4, 0, true);
        altar.see("near", -3, 4.6, 7, 0, 5, -3, true);
    }

    /** One of its places. What is seen is told from its middle, as if its door was always to the south. */
    private static final class Place {
        private final String name;
        private final PoolElementStructurePiece[] piece = {null};

        Place(String name, BlockPos[] middle) {
            this.name = name;
            int[] hanging = {-1};
            step("the nearest " + name, server(player -> {
                ServerLevel level = player.serverLevel();
                var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, Magi.id(name)));
                BlockPos pos = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), middle[0], 100, false).getFirst();
                piece[0] = (PoolElementStructurePiece) level.structureManager().getStartForStructure(SectionPos.of(new ChunkPos(pos), 0), structure.value(), level.getChunk(pos))
                        .getPieces().get(0);
                BoundingBox box = piece[0].getBoundingBox();
                ChunkPos.rangeClosed(new ChunkPos(box.getCenter()), 5).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
                hanging[0] = (int) BlockPos.betweenClosedStream(box.minX(), box.minY(), box.minZ(), box.maxX(), box.minY(), box.maxZ())
                        .filter(one -> !level.getBlockState(one).isAir() && !level.getBlockState(one.below()).blocksMotion()).count();
                int ground = box.minY() + piece[0].getGroundLevelDelta();
                int[] sides = {0, 0, 0};
                for (int x = box.minX() - 3; x <= box.maxX() + 3; x++) {
                    for (int z = box.minZ() - 3; z <= box.maxZ() + 3; z++) {
                        if (x == box.minX() - 3 || x == box.maxX() + 3 || z == box.minZ() - 3 || z == box.maxZ() + 3) {
                            int high = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - ground;
                            sides[high < -3 ? 0 : high > 3 ? 2 : 1]++;
                        }
                    }
                }
                LOGGER.info("SELF TEST in {} live {}", name, level.getEntitiesOfClass(Beast.class, AABB.of(box)).stream().map(one -> one.getType().toShortString() + one.blockPosition().subtract(box.getCenter())).toList());
                LOGGER.info("SELF TEST {} at {}, {} blocks from the middle: {} blocks hanging; the land around is lower {}, even {}, higher {}", name, box,
                        Math.round(Math.sqrt(box.getCenter().distSqr(middle[0]))), hanging[0], sides[0], sides[1], sides[2]);
            }), () -> piece[0] != null && hanging[0] == 0);
        }

        /** @param night to also see it as it is, and not only with the eyes of a potion */
        void see(String what, double x, double y, double z, double toX, double toY, double toZ, boolean night) {
            step(name + ": " + what, server(player -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
                Vec3 middle = new Vec3((piece[0].getBoundingBox().minX() + piece[0].getBoundingBox().maxX() + 1) / 2.0,
                        piece[0].getBoundingBox().minY() + piece[0].getGroundLevelDelta(), (piece[0].getBoundingBox().minZ() + piece[0].getBoundingBox().maxZ() + 1) / 2.0);
                LandSteps.look(player, middle.add(turned(x, y, z)), middle.add(turned(toX, toY, toZ)));
            }), after(40, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture(name + "_" + what);
            if (night) {
                step(name + ": " + what + " in the dark", server(player -> player.removeAllEffects()), after(10, () -> GAME.levelRenderer.hasRenderedAllChunks()));
                picture(name + "_" + what + "_night");
            }
        }

        private Vec3 turned(double x, double y, double z) {
            return switch (piece[0].getRotation()) {
                case CLOCKWISE_90 -> new Vec3(-z, y, x);
                case CLOCKWISE_180 -> new Vec3(-x, y, -z);
                case COUNTERCLOCKWISE_90 -> new Vec3(z, y, -x);
                default -> new Vec3(x, y, z);
            };
        }
    }

    private static boolean shows(int time) {
        return Math.abs(Math.floorMod(GAME.level.getDayTime(), 24000) - time) <= 1;
    }

    private static Runnable from(ServerLevel level, BlockPos at, BlockPos to) {
        level.getChunk(at);
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ());
        return server(player -> LandSteps.look(player, new Vec3(at.getX() + 0.5, ground + 3, at.getZ() + 0.5), new Vec3(to.getX() + 0.5, ground + 3, to.getZ() + 0.5)));
    }
}
