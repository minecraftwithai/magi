package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.Moon;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class CreatureGameTests {
    private static final long DAY = 24000;

    private CreatureGameTests() {
    }

    @GameTest(template = "empty", batch = "moon")
    public static void theRabbitIsOfTheMoonOfTheSky(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        MoonRabbit rabbit = mob(helper, MagiEntities.MOON_RABBIT.get(), 0, 2);
        List<Moon> month = List.of(Moon.FULL, Moon.WANING, Moon.WANING, Moon.WANING, Moon.NEW, Moon.WAXING, Moon.WAXING, Moon.WAXING,
                Moon.FULL);
        for (int night = 0; night < month.size(); night++) {
            level.setDayTime(night * DAY + 18000);
            equal(helper, month.get(night), rabbit.moon(), "the night " + night);
        }
        level.setDayTime(before);
        rabbit.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theYoungOneIsAMoonRabbit(GameTestHelper helper) {
        MoonRabbit one = mob(helper, MagiEntities.MOON_RABBIT.get(), 0, 2);
        MoonRabbit other = mob(helper, MagiEntities.MOON_RABBIT.get(), 1, 2);
        helper.assertTrue(one.getBreedOffspring(helper.getLevel(), other) instanceof MoonRabbit, "the young one");
        one.discard();
        other.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theEggMakesOne(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        BlockPos ground = BlockPos.containing(at(helper, 0, 3));
        helper.getLevel().setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.MOON_RABBIT_EGG.get()));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(ground.getCenter(), Direction.UP, ground, false)));
        List<MoonRabbit> found = helper.getLevel().getEntitiesOfClass(MoonRabbit.class, player.getBoundingBox().inflate(4));
        equal(helper, 1, found.size(), "rabbits");
        found.get(0).discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void itLivesInTheClearWoods(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        for (var biome : List.of(Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DESERT)) {
            boolean found = biomes.getOrThrow(biome).getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
                    .anyMatch(spawner -> spawner.type == MagiEntities.MOON_RABBIT.get());
            equal(helper, biome != Biomes.DESERT, found, biome.location().toString());
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "moon_spawn")
    public static void itComesOutMoreAtNight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        BlockPos ground = BlockPos.containing(at(helper, 0, 3));
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        // The light of the sky takes a moment to reach the new block.
        helper.runAfterDelay(20, () -> {
            int night = tries(level, ground.above(), 18000);
            int day = tries(level, ground.above(), 6000);
            level.setDayTime(before);
            level.updateSkyBrightness();
            equal(helper, 500, night, "at night");
            helper.assertTrue(day > 50 && day < 160, "by day: " + day);
            helper.succeed();
        });
    }

    private static int tries(ServerLevel level, BlockPos pos, long time) {
        level.setDayTime(time);
        level.updateSkyBrightness();
        int done = 0;
        for (int i = 0; i < 500; i++) {
            if (MoonRabbit.canSpawn(MagiEntities.MOON_RABBIT.get(), level, MobSpawnType.NATURAL, pos, level.random)) {
                done++;
            }
        }
        return done;
    }
}
