package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.creature.Moon;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.creature.Raven;
import io.github.minecraftwithai.magi.creature.WitchToad;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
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
    public static void eachOneLivesInItsPlace(GameTestHelper helper) {
        var grove = Set.of(MagiWorld.CREATURES_GROVE);
        livesIn(helper, MagiEntities.MOON_RABBIT.get(), grove);
        livesIn(helper, MagiEntities.RAVEN.get(), Set.of(MagiWorld.CREATURES_GROVE, MagiWorld.HAUNTED_FOREST));
        livesIn(helper, MagiEntities.WITCH_TOAD.get(), Set.of(MagiWorld.CREATURES_GROVE, Biomes.SWAMP, Biomes.MANGROVE_SWAMP));
        helper.succeed();
    }

    private static void livesIn(GameTestHelper helper, EntityType<?> type, Set<ResourceKey<Biome>> places) {
        helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).entrySet().forEach(biome -> equal(helper,
                places.contains(biome.getKey()), biome.getValue().getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
                        .anyMatch(spawner -> spawner.type == type), type + " in " + biome.getKey().location()));
    }

    /** What so many of them leave, from the same table as in the game. */
    private static int dropped(GameTestHelper helper, Entity who, Item item, int times) {
        LootParams params = new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.THIS_ENTITY, who)
                .withParameter(LootContextParams.ORIGIN, who.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, helper.getLevel().damageSources().generic())
                .create(LootContextParamSets.ENTITY);
        var table = helper.getLevel().getServer().getLootData().getLootTable(((LivingEntity) who).getLootTable());
        int found = 0;
        for (int i = 0; i < times; i++) {
            found += table.getRandomItems(params).stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
        }
        return found;
    }

    @GameTest(template = "empty")
    public static void oneInFourLeavesItsIngredient(GameTestHelper helper) {
        Map<EntityType<? extends Mob>, Item> parts = Map.of(EntityType.WITCH, MagiItems.WITCH_FINGER.get(),
                MagiEntities.MOON_RABBIT.get(), MagiItems.MOON_RABBIT_TAIL.get(), MagiEntities.WITCH_TOAD.get(), MagiItems.WITCH_TOAD_FOOT.get());
        parts.forEach((type, part) -> {
            Mob mob = mob(helper, type, 0, 2);
            int found = dropped(helper, mob, part, 1000);
            mob.discard();
            helper.assertTrue(found > 180 && found < 320, part + ": " + found);
        });
        Mob zombie = mob(helper, EntityType.ZOMBIE, 0, 2);
        equal(helper, 0, dropped(helper, zombie, MagiItems.WITCH_FINGER.get(), 200), "the fingers of a zombie");
        zombie.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theToadHasNoYoung(GameTestHelper helper) {
        WitchToad toad = mob(helper, MagiEntities.WITCH_TOAD.get(), 0, 2);
        equal(helper, false, toad.isFood(new ItemStack(Items.SLIME_BALL)), "in love with a slime ball");
        toad.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theRavenTrustsWhoGivesItSomething(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Raven raven = mob(helper, MagiEntities.RAVEN.get(), 0, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS, 9));
        equal(helper, InteractionResult.PASS, raven.mobInteract(player, InteractionHand.MAIN_HAND), "with seeds");
        ItemStack nuggets = new ItemStack(Items.GOLD_NUGGET, 64);
        player.setItemInHand(InteractionHand.MAIN_HAND, nuggets);
        while (!raven.isTame() && !nuggets.isEmpty()) {
            raven.mobInteract(player, InteractionHand.MAIN_HAND);
        }
        equal(helper, true, raven.isOwnedBy(player), "its owner");
        int left = nuggets.getCount();
        raven.mobInteract(player, InteractionHand.MAIN_HAND);
        equal(helper, left, nuggets.getCount(), "the nuggets of one that is well");
        raven.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aTameRavenGivesAFeatherADay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Raven raven = mob(helper, MagiEntities.RAVEN.get(), 0, 2);
        raven.tame(player);
        CompoundTag kept = new CompoundTag();
        raven.addAdditionalSaveData(kept);
        kept.putInt("UntilFeather", 2);
        raven.readAdditionalSaveData(kept);
        raven.aiStep();
        equal(helper, 0, items(raven, MagiItems.RAVEN_FEATHER.get()).size(), "too soon");
        raven.aiStep();
        equal(helper, 1, items(raven, MagiItems.RAVEN_FEATHER.get()).size(), "feathers");
        raven.addAdditionalSaveData(kept);
        equal(helper, Raven.DAY, kept.getInt("UntilFeather"), "until the next one");
        items(raven, MagiItems.RAVEN_FEATHER.get()).forEach(Entity::discard);
        raven.discard();
        helper.succeed();
    }

    private static List<ItemEntity> items(Entity near, Item item) {
        return near.level().getEntitiesOfClass(ItemEntity.class, near.getBoundingBox().inflate(4), found -> found.getItem().is(item));
    }

    @GameTest(template = "empty", batch = "raven", timeoutTicks = 1200)
    public static void aTameRavenBringsWhatWasLeft(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = helper.getLevel();
        BlockPos start = BlockPos.containing(at(helper, 0, 0)).below();
        BlockPos.betweenClosed(start.offset(-6, 0, -6), start.offset(6, 0, 16)).forEach(
                pos -> level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
        ChunkPos chunk = new ChunkPos(start);
        ChunkPos.rangeClosed(chunk, 1).forEach(near -> level.setChunkForced(near.x, near.z, true));
        player.setGameMode(GameType.CREATIVE);
        Raven raven = MagiEntities.RAVEN.get().create(level);
        raven.moveTo(at(helper, 0, 2));
        raven.tame(player);
        level.addFreshEntity(raven);
        ItemEntity emerald = new ItemEntity(level, at(helper, 0, 12).x, at(helper, 0, 12).y, at(helper, 0, 12).z, new ItemStack(Items.EMERALD, 3));
        level.addFreshEntity(emerald);
        helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(items(player, Items.EMERALD).size() == 1, "not here yet: the raven is at " + raven.position() + ", the emerald is " + emerald.getRemovalReason());
            helper.assertTrue(raven.getMainHandItem().isEmpty(), "still in the beak");
            CompoundTag kept = new CompoundTag();
            raven.addAdditionalSaveData(kept);
            helper.assertTrue(kept.getInt("UntilGift") > Raven.DAY / 2, "only one a day");
        }).thenExecute(() -> {
            items(player, Items.EMERALD).forEach(Entity::discard);
            raven.discard();
            ChunkPos.rangeClosed(chunk, 1).forEach(near -> level.setChunkForced(near.x, near.z, false));
        }).thenSucceed();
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
