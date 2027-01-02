package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Whether the creatures come to the world by themselves. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class BirthGameTests {
    private static final int TRIES = 60;

    private BirthGameTests() {
    }

    /** Those whose place is not built yet, and the one that comes with its lake. */
    private static Set<EntityType<?>> waiting() {
        return Set.of(MagiEntities.FIRE_DRAGON.get(), MagiEntities.ICE_DRAGON.get(), MagiEntities.LIGHTNING_DRAGON.get(), MagiEntities.WATER_DRAGON.get(),
                MagiEntities.SALAMANDER_MOTHER.get(), MagiEntities.MOTHER_OF_TIDES.get(), MagiEntities.CROWN_SPIDER.get(),
                MagiEntities.CROWN_SPIDERLING.get(), MagiEntities.LAKE_MONSTER.get(), MagiEntities.TRENCH_LEVIATHAN.get());
    }

    @GameTest(template = "empty")
    public static void allButTheWaitingOnesHaveABiome(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        MagiItems.EGGS.keySet().forEach(type -> {
            boolean lives = biomes.stream().anyMatch(biome -> biome.getMobSettings().getMobs(type.get().getCategory()).unwrap().stream()
                    .anyMatch(spawner -> spawner.type == type.get()));
            equal(helper, !waiting().contains(type.get()), lives, type.getId() + " in some biome");
        });
        helper.succeed();
    }

    /** As the game asks before it puts one in the world: in which ground and at which time. */
    @GameTest(template = "empty", batch = "births")
    public static void theWorldAcceptsThem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        Map<String, BlockPos> places = new LinkedHashMap<>();
        int east = 0;
        for (Block ground : new Block[] {Blocks.GRASS_BLOCK, Blocks.OAK_LEAVES, Blocks.SAND, Blocks.SOUL_SAND, Blocks.BASALT, Blocks.WATER}) {
            BlockPos at = new BlockPos(3000 + east++ * 32, 200, 3000);
            level.getChunkAt(at);
            BlockPos.betweenClosed(at.offset(-4, -5, -4), at.offset(4, -1, 4)).forEach(pos -> level.setBlock(pos,
                    (ground == Blocks.WATER && pos.getY() == at.getY() - 5 ? Blocks.STONE : ground).defaultBlockState(), 2));
            if (ground == Blocks.BASALT) {
                level.setBlock(at.offset(2, -1, 0), Blocks.LAVA.defaultBlockState(), 2);
            }
            places.put(ground.getDescriptionId().replace("block.minecraft.", ""), ground == Blocks.WATER ? at.below(3) : at);
        }
        helper.runAfterDelay(20, () -> {
            Map<String, Set<String>> found = new TreeMap<>();
            for (String time : new String[] {"day", "night", "storm"}) {
                level.setDayTime(time.equals("day") ? 6000 : 18000);
                level.setRainLevel(time.equals("storm") ? 1 : 0);
                level.updateSkyBrightness();
                MagiItems.EGGS.keySet().forEach(type -> places.forEach((ground, at) -> {
                    boolean fits = NaturalSpawner.isSpawnPositionOk(SpawnPlacements.getPlacementType(type.get()), level, at, type.get());
                    for (int i = 0; fits && i < TRIES; i++) {
                        if (SpawnPlacements.checkSpawnRules(type.get(), level, MobSpawnType.NATURAL, at, level.random)) {
                            found.computeIfAbsent(type.getId().getPath(), key -> new TreeSet<>()).add(ground + " by " + time);
                            break;
                        }
                    }
                }));
            }
            level.setDayTime(before);
            level.setRainLevel(0);
            level.updateSkyBrightness();
            found.forEach((who, where) -> BeastGameTests.LOGGER.info("born: {} {}", who, where));
            MagiItems.EGGS.keySet().forEach(type -> helper.assertTrue(waiting().contains(type.get()) || found.containsKey(type.getId().getPath()),
                    type.getId() + " is never born"));
            equal(helper, Set.of("water by storm"), found.get("storm_eel"), "the eel");
            equal(helper, false, found.get("lost_ghost").contains("grass_block by day"), "a ghost by day");
            helper.succeed();
        });
    }
}
