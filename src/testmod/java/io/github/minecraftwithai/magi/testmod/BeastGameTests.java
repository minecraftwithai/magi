package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.japi.api.Modifiers;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.creature.beast.Basilisk;
import io.github.minecraftwithai.magi.creature.dragon.DragonKind;
import io.github.minecraftwithai.magi.creature.dragon.ElementDragon;
import io.github.minecraftwithai.magi.creature.field.FarmerGiant;
import io.github.minecraftwithai.magi.creature.field.FieldGoblin;
import io.github.minecraftwithai.magi.creature.field.MossBoar;
import io.github.minecraftwithai.magi.creature.field.PlainsCentaur;
import io.github.minecraftwithai.magi.creature.field.StormGriffin;
import io.github.minecraftwithai.magi.creature.field.WitchRat;
import io.github.minecraftwithai.magi.creature.grove.GroveElf;
import io.github.minecraftwithai.magi.creature.grove.OrchidFairy;
import io.github.minecraftwithai.magi.creature.grove.PearlUnicorn;
import io.github.minecraftwithai.magi.creature.haunted.NightWerewolf;
import io.github.minecraftwithai.magi.creature.sea.GlowSeahorse;
import io.github.minecraftwithai.magi.creature.sea.TideCrab;
import io.github.minecraftwithai.magi.wand.Core;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

/** What the creatures do besides fighting. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class BeastGameTests {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final long DAY = 24000;
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;

    private BeastGameTests() {
    }

    // ------------------------------------------------------------------ all of them

    /** Each test that lasts has its own place, so that they do not find each other. */
    private static <T extends Mob> T real(GameTestHelper helper, RegistryObject<EntityType<T>> type, double east, double south) {
        floor(helper);
        T mob = type.get().create(helper.getLevel());
        mob.moveTo(at(helper, east, south));
        mob.setPersistenceRequired();
        helper.getLevel().addFreshEntity(mob);
        return mob;
    }

    private static void floor(GameTestHelper helper) {
        BlockPos middle = BlockPos.containing(at(helper, 0, 0)).below();
        BlockPos.betweenClosed(middle.offset(-5, 0, -3), middle.offset(5, 0, 9)).forEach(pos -> {
            if (helper.getLevel().isEmptyBlock(pos)) {
                helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            }
        });
    }

    private static int count(Entity near, Item item) {
        return near.level().getEntitiesOfClass(ItemEntity.class, near.getBoundingBox().inflate(8), one -> one.getItem().is(item)).stream()
                .mapToInt(one -> one.getItem().getCount()).sum();
    }

    private static void sweep(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getEntities(player, player.getBoundingBox().inflate(30)).forEach(Entity::discard);
    }

    private static void wait(Mob mob, int ticks) {
        for (int i = 0; i < ticks; i++) {
            mob.aiStep();
        }
    }

    @GameTest(template = "empty")
    public static void eachOneIsReady(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        MagiItems.EGGS.forEach((type, egg) -> {
            ResourceLocation id = type.getId();
            Mob mob = type.get().create(helper.getLevel());
            mob.moveTo(at(helper, 0, 2));
            helper.assertTrue(helper.getLevel().addFreshEntity(mob), id + " came");
            CompoundTag saved = new CompoundTag();
            mob.save(saved);
            helper.assertTrue(EntityType.create(saved, helper.getLevel()).isPresent(), id + " comes back");
            LootTable table = helper.getLevel().getServer().getLootData().getLootTable(mob.getLootTable());
            helper.assertTrue(table != LootTable.EMPTY, id + " leaves something");
            mob.discard();
        });
        equal(helper, 38, MagiItems.EGGS.size(), "creatures");
        sweep(helper, player);
        helper.succeed();
    }

    private static Map<Item, Integer> drops(GameTestHelper helper, Mob mob, ServerPlayer killer) {
        LootParams params = new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.THIS_ENTITY, mob)
                .withParameter(LootContextParams.ORIGIN, mob.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, helper.getLevel().damageSources().playerAttack(killer))
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer).create(LootContextParamSets.ENTITY);
        LootTable table = helper.getLevel().getServer().getLootData().getLootTable(mob.getLootTable());
        Map<Item, Integer> found = new HashMap<>();
        for (int i = 0; i < 300; i++) {
            table.getRandomItems(params).stream().filter(stack -> !stack.isEmpty()).forEach(stack -> found.merge(stack.getItem(), stack.getCount(), Integer::sum));
        }
        return found;
    }

    private static Mob colored(GameTestHelper helper, RegistryObject<? extends EntityType<? extends Mob>> type, String color) {
        Mob mob = type.get().create(helper.getLevel());
        mob.moveTo(at(helper, 0, 2));
        CompoundTag tag = new CompoundTag();
        mob.addAdditionalSaveData(tag);
        tag.putString("Color", color);
        mob.readAdditionalSaveData(tag);
        return mob;
    }

    @GameTest(template = "empty")
    public static void theSkinIsOfItsColor(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Map<String, Item> cobras = Map.of("", MagiItems.SNAKE_SKIN.get(), "sand", MagiItems.SNAKE_SKIN_SAND.get(), "black",
                MagiItems.SNAKE_SKIN_BLACK.get(), "teal", MagiItems.SNAKE_SKIN_TEAL.get());
        cobras.forEach((color, skin) -> {
            Set<Item> left = drops(helper, colored(helper, MagiEntities.MARSH_COBRA, color), player).keySet();
            equal(helper, Set.of(skin, MagiItems.SNAKE_FANG.get()), left, "of a cobra " + color);
        });
        equal(helper, false, drops(helper, colored(helper, MagiEntities.NIGHT_WEREWOLF, "red"), player).containsKey(MagiItems.WEREWOLF_HEART.get()), "a common heart");
        equal(helper, true, drops(helper, colored(helper, MagiEntities.NIGHT_WEREWOLF, NightWerewolf.MOON), player).containsKey(MagiItems.WEREWOLF_HEART.get()),
                "a heart under the full moon");
        Map<Item, Integer> dragon = drops(helper, colored(helper, MagiEntities.LIGHTNING_DRAGON, ""), player);
        for (Item one : List.of(MagiItems.LIGHTNING_DRAGON_HEART.get(), MagiItems.DRAGON_CREST.get(), MagiItems.DRAGON_FANG.get())) {
            equal(helper, 300, dragon.get(one), one + " of 300 dragons");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void anyDragonHeartIsACore(GameTestHelper helper) {
        for (var heart : List.of(MagiItems.DRAGON_HEART, MagiItems.FIRE_DRAGON_HEART, MagiItems.ICE_DRAGON_HEART, MagiItems.LIGHTNING_DRAGON_HEART, MagiItems.WATER_DRAGON_HEART)) {
            equal(helper, true, new ItemStack(heart.get()).is(Core.DRAGON_HEARTS), heart.getId().toString());
        }
        helper.succeed();
    }

    /** It falls in its own time, and not in one second. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void itFallsInItsOwnTime(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Mob ogre = real(helper, MagiEntities.OGRE, 0, 4);
        ogre.kill();
        helper.runAfterDelay(30, () -> helper.assertTrue(!ogre.isRemoved(), "it is still falling"));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(ogre.isRemoved(), "it is gone");
            sweep(helper, player);
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ grove

    /** Once a day, and never twice. */
    private static void onceADay(GameTestHelper helper, Mob mob, ServerPlayer player, Item gift, int many, int ticks) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        equal(helper, true, mob.interact(player, HAND).consumesAction(), "it takes it");
        wait(mob, ticks);
        equal(helper, many, count(mob, gift), "the first day");
        mob.interact(player, HAND);
        wait(mob, ticks);
        equal(helper, many, count(mob, gift), "the same day");
        level.setDayTime(before + DAY);
        mob.interact(player, HAND);
        wait(mob, ticks);
        equal(helper, many * 2, count(mob, gift), "another day");
        level.setDayTime(before);
    }

    @GameTest(template = "empty", batch = "days")
    public static void theGroveGivesOnceADay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        OrchidFairy fairy = mob(helper, MagiEntities.ORCHID_FAIRY.get(), 0, 2);
        onceADay(helper, fairy, player, MagiItems.FAIRY_DUST.get(), 1, 50);
        GroveElf elf = mob(helper, MagiEntities.GROVE_ELF.get(), 0, 2);
        player.setItemInHand(HAND, new ItemStack(Items.SWEET_BERRIES, GroveElf.PRICE - 1));
        elf.interact(player, HAND);
        equal(helper, GroveElf.PRICE - 1, player.getMainHandItem().getCount(), "too few berries");
        player.setItemInHand(HAND, new ItemStack(Items.SWEET_BERRIES, 64));
        onceADay(helper, elf, player, MagiItems.LIVING_SEED.get(), 1, 60);
        equal(helper, 64 - GroveElf.PRICE * 2, player.getMainHandItem().getCount(), "the berries left");
        PearlUnicorn unicorn = mob(helper, MagiEntities.PEARL_UNICORN.get(), 0, 2);
        player.setItemInHand(HAND, new ItemStack(Items.BRUSH));
        onceADay(helper, unicorn, player, MagiItems.UNICORN_HAIR.get(), PearlUnicorn.HAIRS, 70);
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "days")
    public static void aUnicornCriesForWhoHeals(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        PearlUnicorn unicorn = mob(helper, MagiEntities.PEARL_UNICORN.get(), 2, 4);
        Cow cow = mob(helper, EntityType.COW, 0, 2);
        cow.setHealth(1);
        cow.heal(1);
        wait(unicorn, 60);
        equal(helper, 0, count(unicorn, MagiItems.UNICORN_TEAR.get()), "nobody helped it");
        // It is not every time.
        for (int day = 1; day < 60 && count(unicorn, MagiItems.UNICORN_TEAR.get()) == 0; day++) {
            level.setDayTime(before + day * DAY);
            cow.setHealth(1);
            ForgeHooks.onInteractEntity(player, cow, HAND);
            cow.heal(2);
            wait(unicorn, 60);
        }
        equal(helper, 1, count(unicorn, MagiItems.UNICORN_TEAR.get()), "tears");
        level.setDayTime(before);
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theGroveMournsItsOwn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        OrchidFairy fairy = mob(helper, MagiEntities.ORCHID_FAIRY.get(), 0, 2);
        GroveElf elf = mob(helper, MagiEntities.GROVE_ELF.get(), 2, 3);
        fairy.hurt(player.damageSources().playerAttack(player), 100);
        equal(helper, player, elf.getTarget(), "who the elf is angry with");
        sweep(helper, player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ field

    @GameTest(template = "empty", batch = "goblin", timeoutTicks = 800)
    public static void theGoblinStealsFood(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.CREATIVE);
        ServerLevel level = helper.getLevel();
        BlockPos middle = new BlockPos(1800, 220, 1800);
        FightGameTests.load(level, middle, true);
        FightGameTests.arena(level, middle, false);
        FieldGoblin goblin = MagiEntities.FIELD_GOBLIN.get().create(level);
        goblin.moveTo(Vec3.atBottomCenterOf(middle.offset(4, 1, 2)));
        goblin.setPersistenceRequired();
        level.addFreshEntity(goblin);
        BlockPos at = middle.offset(-3, 1, 0);
        level.setBlockAndUpdate(at, Blocks.CHEST.defaultBlockState());
        ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(at);
        chest.setItem(3, new ItemStack(Items.DIAMOND));
        chest.setItem(5, new ItemStack(Items.BREAD, 10));
        helper.succeedWhen(() -> {
            equal(helper, 6, chest.getItem(5).getCount(), "the bread, with the goblin at " + goblin.position().subtract(at.getCenter()));
            equal(helper, 1, chest.getItem(3).getCount(), "the diamond");
            equal(helper, true, goblin.stolen().is(Items.BREAD), "what it has");
            goblin.hurt(player.damageSources().playerAttack(player), 100);
            equal(helper, 4, count(goblin, Items.BREAD), "what it leaves");
            level.removeBlock(at, false);
            level.getEntities(goblin, goblin.getBoundingBox().inflate(20)).forEach(Entity::discard);
            goblin.discard();
            FightGameTests.load(level, middle, false);
            sweep(helper, player);
        });
    }

    /** It only keeps the coins if it knows of a tower, and then it gives the map. */
    @GameTest(template = "empty", batch = "centaur")
    public static void theCentaurSellsItsMap(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        PlainsCentaur centaur = mob(helper, MagiEntities.PLAINS_CENTAUR.get(), 0, 2);
        player.setItemInHand(HAND, new ItemStack(MagiItems.GOBLIN_COIN.get(), PlainsCentaur.PRICE - 1));
        centaur.interact(player, HAND);
        wait(centaur, 60);
        equal(helper, PlainsCentaur.PRICE - 1, player.getMainHandItem().getCount(), "too few coins");
        player.setItemInHand(HAND, new ItemStack(MagiItems.GOBLIN_COIN.get(), PlainsCentaur.PRICE));
        centaur.interact(player, HAND);
        wait(centaur, 60);
        int maps = count(centaur, Items.FILLED_MAP);
        LOGGER.info("the centaur sold {} map(s)", maps);
        equal(helper, maps == 1 ? 0 : PlainsCentaur.PRICE, player.getMainHandItem().getCount(), "the coins, for " + maps + " map(s)");
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "giant", timeoutTicks = 1400)
    public static void theGiantWatersTheCrops(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SPECTATOR);
        FarmerGiant giant = real(helper, MagiEntities.FARMER_GIANT, 0, 0);
        BlockPos middle = BlockPos.containing(at(helper, 0, 6)).below();
        List<BlockPos> field = BlockPos.betweenClosedStream(middle.offset(-2, 0, -2), middle.offset(2, 0, 2)).map(BlockPos::immutable).toList();
        field.forEach(pos -> {
            helper.getLevel().setBlockAndUpdate(pos, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
            helper.getLevel().setBlockAndUpdate(pos.above(), Blocks.WHEAT.defaultBlockState());
        });
        helper.succeedWhen(() -> {
            long grown = field.stream().map(pos -> helper.getLevel().getBlockState(pos.above()))
                    .filter(state -> state.getBlock() instanceof CropBlock crop && crop.getAge(state) > 0).count();
            helper.assertTrue(grown >= 2, grown + " grew, with the giant at " + giant.position().subtract(middle.getCenter()));
            field.forEach(pos -> helper.getLevel().removeBlock(pos.above(), false));
            sweep(helper, player);
        });
    }

    private static void win(GameTestHelper helper, ServerPlayer player, TamableAnimal animal, Item food) {
        for (int i = 0; i < 200 && !animal.isTame(); i++) {
            player.setItemInHand(HAND, new ItemStack(food));
            animal.interact(player, HAND);
        }
        equal(helper, true, animal.isOwnedBy(player), animal.getType() + " is tame");
        player.setItemInHand(HAND, ItemStack.EMPTY);
    }

    @GameTest(template = "empty", batch = "shoulder")
    public static void theRatWarnsFromTheShoulder(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        WitchRat rat = mob(helper, MagiEntities.WITCH_RAT.get(), 0, 2);
        win(helper, player, rat, Items.WHEAT_SEEDS);
        rat.interact(player, HAND);
        equal(helper, player, rat.bearer(), "who carries it");
        for (int i = 0; i < 40; i++) {
            rat.rideTick();
        }
        equal(helper, "", rat.mover().habit(), "at peace");
        Husk husk = mob(helper, EntityType.HUSK, 0, 6);
        for (int i = 0; i < 40; i++) {
            rat.tickCount++;
            rat.aiStep();
        }
        equal(helper, "warn", rat.mover().habit(), "with a husk near");
        husk.discard();
        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        player.setOnGround(true);
        for (int i = 0; i < 20; i++) {
            rat.aiStep();
        }
        equal(helper, false, rat.isPassenger(), "still on the shoulder of who crouched");
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theSeahorseHelpsInTheWater(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        GlowSeahorse seahorse = mob(helper, MagiEntities.GLOW_SEAHORSE.get(), 0, 1);
        win(helper, player, seahorse, MagiItems.MOON_KELP.get());
        seahorse.climb(player);
        equal(helper, false, GlowSeahorse.helps(player), "on dry land");
        BlockPos at = player.blockPosition();
        helper.getLevel().setBlockAndUpdate(at, Blocks.WATER.defaultBlockState());
        player.doTick();
        equal(helper, true, GlowSeahorse.helps(player), "in the water");
        near(helper, 1.25, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 1, Wizard.MANA), "the mana that comes back");
        helper.getLevel().removeBlock(at, false);
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void withASaddleItIsRidden(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        MossBoar boar = mob(helper, MagiEntities.MOSS_BOAR.get(), 0, 2);
        equal(helper, false, boar.isSaddleable(), "a saddle on a wild one");
        win(helper, player, boar, Items.CARROT);
        StormGriffin griffin = mob(helper, MagiEntities.STORM_GRIFFIN.get(), 0, 2);
        win(helper, player, griffin, Items.BEEF);
        for (var mount : List.of(boar, griffin)) {
            mount.equipSaddle(SoundSource.NEUTRAL);
            equal(helper, InteractionResult.CONSUME, mount.interact(player, HAND), "the click on " + mount.getType());
            equal(helper, mount, player.getVehicle(), "what it rides");
            equal(helper, player, mount.getControllingPassenger(), "who leads");
            CompoundTag saved = new CompoundTag();
            mount.addAdditionalSaveData(saved);
            equal(helper, true, saved.getBoolean("Saddle"), "the saddle is kept");
            player.stopRiding();
        }
        Entity young = boar.getBreedOffspring(helper.getLevel(), boar);
        equal(helper, true, young instanceof MossBoar, "the young one");
        sweep(helper, player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ others

    @GameTest(template = "empty")
    public static void theCrabIsSafeInItsShell(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        TideCrab crab = mob(helper, MagiEntities.TIDE_CRAB.get(), 0, 2);
        for (int i = 0; i < 50 && !crab.isHidden(); i++) {
            crab.setHealth(crab.getMaxHealth());
            crab.invulnerableTime = 0;
            crab.hurt(helper.getLevel().damageSources().generic(), 1);
        }
        equal(helper, true, crab.isHidden(), "it hides");
        crab.setHealth(10);
        crab.invulnerableTime = 0;
        crab.hurt(player.damageSources().playerAttack(player), 10);
        helper.assertTrue(crab.getHealth() > 8, "a blow on the shell: " + crab.getHealth());
        wait(crab, 95);
        equal(helper, false, crab.isHidden(), "still hidden");
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "night")
    public static void theMoonChangesTheWerewolf(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        NightWerewolf wolf = mob(helper, MagiEntities.NIGHT_WEREWOLF.get(), 0, 2);
        wolf.mover().color("red");
        float health = wolf.getMaxHealth();
        Consumer<Long> passes = time -> {
            level.setDayTime(time);
            level.updateSkyBrightness();
            for (int i = 0; i < 41; i++) {
                wolf.tickCount++;
                wolf.aiStep();
            }
        };
        passes.accept(18000L);
        equal(helper, true, wolf.isMoonlit(), "under the full moon");
        helper.assertTrue(wolf.getMaxHealth() > health, "stronger");
        passes.accept(DAY + 18000);
        equal(helper, "red", wolf.mover().color(), "the next night");
        equal(helper, health, wolf.getMaxHealth(), "as it was");
        level.setDayTime(before);
        level.updateSkyBrightness();
        wolf.discard();
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "basilisk", timeoutTicks = 900)
    public static void onlyWhoLooksBackIsSlow(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SPECTATOR);
        Basilisk basilisk = real(helper, MagiEntities.BASILISK, 0, -1);
        Pig looks = EntityType.PIG.create(helper.getLevel());
        looks.setNoAi(true);
        // To the north, where the basilisk is.
        looks.moveTo(at(helper, 0, 8).x, at(helper, 0, 8).y, at(helper, 0, 8).z, 180, -15);
        looks.setYHeadRot(180);
        helper.getLevel().addFreshEntity(looks);
        boolean[] slow = {false, false};
        helper.onEachTick(() -> {
            looks.setHealth(10);
            basilisk.setTarget(looks);
            basilisk.setDeltaMovement(0, 0, 0);
            basilisk.moveTo(at(helper, 0, -1));
            boolean now = looks.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
            slow[looks.getYRot() == 180 ? 0 : 1] |= now;
            if (now) {
                looks.removeAllEffects();
                looks.setYRot(0);
                looks.setYHeadRot(0);
            }
        });
        helper.runAtTickTime(800, () -> {
            equal(helper, true, slow[0], "who looks");
            equal(helper, false, slow[1], "who does not look");
            sweep(helper, player);
            helper.succeed();
        });
    }

    /** Several at once: what comes after the boat is gone depends on the tick in which it goes. */
    @GameTest(template = "empty", batch = "boat", timeoutTicks = 800)
    public static void theBoatIsPulledUnder(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<Boat> boats = new ArrayList<>();
        List<Mob> monsters = new ArrayList<>();
        List<BlockPos> middles = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            ServerPlayer player = join(helper);
            BlockPos middle = new BlockPos(2000 + i * 80, 220, 1600);
            FightGameTests.load(level, middle, true);
            FightGameTests.arena(level, middle, true);
            Vec3 top = Vec3.atBottomCenterOf(middle.above(8));
            player.setNoGravity(false);
            player.moveTo(top);
            Boat boat = new Boat(level, top.x, top.y, top.z);
            level.addFreshEntity(boat);
            player.startRiding(boat, true);
            Mob monster = MagiEntities.LAKE_MONSTER.get().create(level);
            monster.moveTo(Vec3.atBottomCenterOf(middle.offset(-5, 2, i - 3)));
            level.addFreshEntity(monster);
            monster.setTarget(player);
            boats.add(boat);
            monsters.add(monster);
            middles.add(middle);
        }
        helper.onEachTick(() -> monsters.forEach(monster -> {
            int i = monsters.indexOf(monster);
            if (boats.get(i).getFirstPassenger() instanceof ServerPlayer player) {
                player.setHealth(20);
                monster.setTarget(player);
            }
        }));
        helper.startSequence().thenWaitUntil(() -> {
            long left = boats.stream().filter(Entity::isAlive).count();
            helper.assertTrue(left == 0, left + " boats left, with the first monster at " + monsters.get(0).position().subtract(middles.get(0).getCenter()));
        }).thenIdle(10).thenExecute(() -> {
            monsters.forEach(monster -> {
                helper.assertTrue(monster.isAlive(), "a monster is gone");
                level.getEntities(monster, monster.getBoundingBox().inflate(20), one -> !(one instanceof ServerPlayer)).forEach(Entity::discard);
                monster.discard();
            });
            middles.forEach(middle -> FightGameTests.load(level, middle, false));
        }).thenSucceed();
    }

    // ------------------------------------------------------------------ dragons

    @GameTest(template = "empty", batch = "days")
    public static void aDragonAcceptsOneOfferingADay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        Map<RegistryObject<EntityType<ElementDragon>>, Item> offerings = Map.of(MagiEntities.FIRE_DRAGON, MagiItems.EMBER_MOSS.get(), MagiEntities.ICE_DRAGON, Items.COD,
                MagiEntities.LIGHTNING_DRAGON, Items.COPPER_INGOT);
        offerings.forEach((type, offering) -> {
            ElementDragon dragon = mob(helper, type.get(), 0, 4);
            player.setItemInHand(HAND, new ItemStack(offering, 5));
            onceADay(helper, dragon, player, dragon.kind().scale(), 1, 100);
            equal(helper, 3, player.getMainHandItem().getCount(), "what is left of " + offering);
            sweep(helper, player);
        });
        ElementDragon water = mob(helper, MagiEntities.WATER_DRAGON.get(), 0, 4);
        player.setItemInHand(HAND, new ItemStack(MagiPlants.ABYSS_LOTUS.get(), 5));
        player.getInventory().add(new ItemStack(Items.KELP, 5));
        for (int day = 0; day < 3; day++) {
            level.setDayTime(before + day * DAY);
            water.interact(player, HAND);
            wait(water, 90);
        }
        equal(helper, 2, count(water, DragonKind.WATER.scale()), "the scales");
        equal(helper, 1, count(water, MagiItems.DRAGON_PEARL.get()), "the pearl of the second day");
        level.setDayTime(before);
        sweep(helper, player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "dragon", timeoutTicks = 1200)
    public static void aDragonSleepsWarnsAndFights(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SPECTATOR);
        // Far from everyone: it only sleeps when nobody is near.
        ServerLevel level = helper.getLevel();
        BlockPos middle = new BlockPos(1800, 220, 2000);
        FightGameTests.load(level, middle, true);
        FightGameTests.arena(level, middle, false);
        ElementDragon dragon = MagiEntities.ICE_DRAGON.get().create(level);
        dragon.moveTo(Vec3.atBottomCenterOf(middle.above()));
        level.addFreshEntity(dragon);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(dragon.isAsleep(), "it does not sleep, at " + dragon.position().subtract(Vec3.atBottomCenterOf(middle.above())))).thenExecute(() -> {
            player.setGameMode(GameType.SURVIVAL);
            player.moveTo(dragon.getX(), dragon.getY(), dragon.getZ() + 6);
            player.setHealth(20);
        }).thenWaitUntil(() -> helper.assertTrue(!dragon.isAsleep(), "it does not wake")).thenExecute(() ->
                helper.assertTrue(dragon.getTarget() == null, "without a warning")).thenWaitUntil(() -> {
            player.moveTo(dragon.getX(), dragon.getY(), dragon.getZ() + 5);
            player.setHealth(20);
            helper.assertTrue(dragon.getTarget() == player, "it is still patient");
        }).thenExecute(() -> {
            sweep(helper, player);
            FightGameTests.load(level, middle, false);
        }).thenSucceed();
    }

    /** Peaceful ones are never in the list of the monsters, and the other way around. */
    @GameTest(template = "empty")
    public static void whoHuntsIsAnEnemy(GameTestHelper helper) {
        for (var type : MagiItems.EGGS.keySet()) {
            boolean monster = type.get().getCategory() == MobCategory.MONSTER;
            helper.assertTrue(!monster || type.get().create(helper.getLevel()) instanceof Enemy, BuiltInRegistries.ENTITY_TYPE.getKey(type.get()).toString());
        }
        helper.succeed();
    }
}
