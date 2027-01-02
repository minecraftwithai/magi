package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.at;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.equal;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.join;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.mob;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.put;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.wizard;

import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.creature.sea.CoralFlamingo;
import io.github.minecraftwithai.magi.creature.sea.GlowSeahorse;
import io.github.minecraftwithai.magi.creature.sea.ReefMermaid;
import io.github.minecraftwithai.magi.creature.sea.StormEel;
import io.github.minecraftwithai.magi.reef.CoralAltarBlock;
import io.github.minecraftwithai.magi.reef.ThrownNet;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.tree.HangingCoconutBlock;
import io.github.minecraftwithai.magi.tree.PalmFrondBlock;
import io.github.minecraftwithai.magi.tree.PalmTrunkBlock;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.world.SunkenStructure;
import java.util.List;
import java.util.stream.Stream;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The palms, what the reef has and its peace. How it looks is in the parts {@code palm}, {@code reef} and {@code sanctuary} of the client. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class ReefGameTests {
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private ReefGameTests() {
    }

    private static void clear(ServerLevel level, BlockPos ground, int reach, int high) {
        BlockPos.betweenClosed(ground.offset(-reach, -1, -reach), ground.offset(reach, high, reach)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET));
        level.getEntitiesOfClass(ItemEntity.class, new AABB(ground).inflate(reach + 8)).forEach(Entity::discard);
    }

    /** Grown from the coconut, in the sand. All of it comes down with its foot... but for the trunk, as with any tree. */
    @GameTest(template = "empty", batch = "palms", timeoutTicks = 200)
    public static void thePalmsGrowAndFall(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos ground = BlockPos.containing(at(helper, 0, 60));
        var sprout = MagiWoods.SETS.get(Timber.COCONUT).sapling().get();
        for (int i = 0; i < 24; i++) {
            BlockPos.betweenClosed(ground.offset(-3, -1, -3), ground.offset(3, -1, 3)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), QUIET));
            BlockPos.betweenClosed(ground.offset(-3, 0, -3), ground.offset(3, 0, 3)).forEach(pos -> level.setBlock(pos, Blocks.SAND.defaultBlockState(), QUIET));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiWoods.COCONUT.get()));
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(ground.getCenter(), Direction.UP, ground, false)));
            BlockPos foot = ground.above();
            helper.assertTrue(level.getBlockState(foot).is(sprout), "a coconut is planted in the sand");
            for (int tries = 0; tries < 10 && level.getBlockState(foot).is(sprout); tries++) {
                sprout.growAtNight(level, foot, level.getBlockState(foot));
            }
            helper.assertTrue(level.getBlockState(foot).is(MagiWoods.COCONUT_TRUNK.get()) && level.getBlockState(foot).getValue(PalmTrunkBlock.FOOT), "it grew");
            List<BlockPos> trunk = BlockPos.betweenClosedStream(foot.offset(-4, 0, -4), foot.offset(4, 12, 4)).filter(pos -> level.getBlockState(pos).is(MagiWoods.COCONUT_TRUNK.get()))
                    .map(BlockPos::immutable).toList();
            BlockPos crown = BlockPos.betweenClosedStream(foot.offset(-4, 0, -4), foot.offset(4, 12, 4)).filter(pos -> level.getBlockState(pos).is(MagiWoods.COCONUT_CROWN.get()))
                    .map(BlockPos::immutable).findFirst().orElseThrow();
            equal(helper, crown.getY() - foot.getY(), trunk.size(), "one piece in each layer");
            helper.assertTrue(level.getBlockState(crown).canSurvive(level, crown), "the crown is held");
            equal(helper, 8, count(level, crown, MagiWoods.COCONUT_FROND.get()), "leaves");
            equal(helper, 3, count(level, crown, MagiWoods.HANGING_COCONUT.get()), "coconuts");
            level.destroyBlock(crown.below(), true);
            helper.assertTrue(level.getBlockState(crown).isAir(), "the crown falls");
            equal(helper, 0, count(level, crown, MagiWoods.COCONUT_FROND.get()) + count(level, crown, MagiWoods.HANGING_COCONUT.get()), "left in the air");
            clear(level, ground, 6, 14);
        }
        helper.succeed();
    }

    private static int count(ServerLevel level, BlockPos crown, Block what) {
        return (int) BlockPos.betweenClosedStream(crown.offset(-3, -2, -3), crown.offset(3, 2, 3)).filter(pos -> level.getBlockState(pos).is(what)).count();
    }

    @GameTest(template = "empty")
    public static void theLeavesTurnWithTheLand(GameTestHelper helper) {
        for (BlockState state : MagiWoods.COCONUT_FROND.get().getStateDefinition().getPossibleStates()) {
            BlockPos at = PalmFrondBlock.from(BlockPos.ZERO, state.getValue(PalmFrondBlock.TURN));
            for (var turn : Rotation.values()) {
                equal(helper, at.rotate(turn), PalmFrondBlock.from(BlockPos.ZERO, state.rotate(helper.getLevel(), at, turn).getValue(PalmFrondBlock.TURN)), turn + " of " + state);
            }
            equal(helper, new BlockPos(at.getX(), 0, -at.getZ()), PalmFrondBlock.from(BlockPos.ZERO, state.mirror(Mirror.LEFT_RIGHT)
                    .getValue(PalmFrondBlock.TURN)), "left to right of " + state);
            equal(helper, new BlockPos(-at.getX(), 0, at.getZ()), PalmFrondBlock.from(BlockPos.ZERO, state.mirror(Mirror.FRONT_BACK)
                    .getValue(PalmFrondBlock.TURN)), "front to back of " + state);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aRipeCoconutIsTaken(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos trunk = BlockPos.containing(at(helper, 0, 30));
        level.setBlockAndUpdate(trunk, MagiWoods.COCONUT_TRUNK.get().defaultBlockState());
        BlockPos pos = trunk.south();
        BlockState coconut = MagiWoods.HANGING_COCONUT.get().defaultBlockState().setValue(HangingCoconutBlock.FACING, Direction.NORTH);
        level.setBlockAndUpdate(pos, coconut);
        var hit = new BlockHitResult(pos.getCenter(), Direction.SOUTH, pos, false);
        helper.assertTrue(!level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit).consumesAction(), "a green one is left there");
        equal(helper, List.of(), Block.getDrops(level.getBlockState(pos), level, pos, null), "a green one that is broken");
        for (int i = 0; i < HangingCoconutBlock.RIPE; i++) {
            MagiWoods.HANGING_COCONUT.get().growAtNight(level, pos, level.getBlockState(pos));
        }
        equal(helper, HangingCoconutBlock.RIPE, level.getBlockState(pos).getValue(HangingCoconutBlock.AGE), "ripe");
        helper.assertTrue(level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit).consumesAction(), "a ripe one is taken");
        equal(helper, 0, level.getBlockState(pos).getValue(HangingCoconutBlock.AGE), "another one grows");
        equal(helper, 1, (int) level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2), one -> one.getItem().is(MagiWoods.COCONUT.get())).size(), "what was taken");
        level.setBlockAndUpdate(trunk, Blocks.AIR.defaultBlockState());
        helper.assertTrue(level.getBlockState(pos).isAir(), "without the trunk it falls");
        clear(level, trunk, 3, 3);
        helper.succeed();
    }

    /** The same spell, through the same water. */
    @GameTest(template = "empty", batch = "wood_coconut", timeoutTicks = 100)
    public static void theCoconutWandCrossesTheWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos from = BlockPos.containing(at(helper, 0, 0));
        BlockPos.betweenClosed(from.offset(-2, -1, 1), from.offset(2, 4, 8)).forEach(pos -> level.setBlock(pos, Blocks.GLASS.defaultBlockState(), QUIET));
        BlockPos.betweenClosed(from.offset(-1, 0, 2), from.offset(1, 3, 7)).forEach(pos -> level.setBlock(pos, Blocks.WATER.defaultBlockState(), QUIET));
        BlockPos.betweenClosed(from.offset(-1, 0, 1), from.offset(1, 3, 1)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET));
        ServerPlayer oak = wizard(helper, Wood.OAK);
        Husk husk = mob(helper, EntityType.HUSK, 0, 6);
        put(helper, oak, 3);
        oak.tick();
        Powers.use(oak, Spells.FIRE);
        helper.runAfterDelay(30, () -> {
            equal(helper, husk.getMaxHealth(), husk.getHealth(), "the water put it out");
            oak.discard();
            ServerPlayer coconut = wizard(helper, Wood.COCONUT);
            Husk other = mob(helper, EntityType.HUSK, 0, 6);
            put(helper, coconut, 3);
            coconut.tick();
            Powers.use(coconut, Spells.FIRE);
            helper.runAfterDelay(30, () -> {
                helper.assertTrue(other.getHealth() < other.getMaxHealth(), "it crossed the water");
                other.discard();
                clear(level, from.south(4), 6, 5);
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void theReefIsWhole(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var reef = registries.registryOrThrow(Registries.BIOME).getOrThrow(MagiWorld.TIDE_REEF);
        for (String one : List.of("reef_ground", "coconut_palms", "reef_corals", "reef_garden", "moon_kelp", "mail_reed", "crystal_ore_tide")) {
            var feature = registries.registryOrThrow(Registries.PLACED_FEATURE).getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Magi.id(one)));
            helper.assertTrue(reef.getGenerationSettings().hasFeature(feature), one + " is not in the reef");
        }
        List<String> born = Stream.of(MobCategory.values()).flatMap(kind -> reef.getMobSettings().getMobs(kind).unwrap().stream())
                .map(one -> EntityType.getKey(one.type).toString()).toList();
        for (String one : List.of("magi:reef_mermaid", "magi:coral_flamingo", "magi:glow_seahorse", "magi:tide_crab", "minecraft:tropical_fish", "minecraft:dolphin")) {
            equal(helper, 1L, born.stream().filter(one::equals).count(), one + " in the reef");
        }
        // They are of the island of the skeletons.
        helper.assertTrue(!born.contains("magi:island_skeleton"), "no skeleton walks by day in the reef");
        helper.assertTrue(!reef.getGenerationSettings().hasFeature(registries.registryOrThrow(Registries.PLACED_FEATURE).getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE,
                Magi.id("salt_cactus")))), "no salt cactus in the reef");
        var sanctuary = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Magi.id("sunken_sanctuary")));
        helper.assertTrue(sanctuary instanceof SunkenStructure && sanctuary.biomes().stream().allMatch(biome -> biome.is(MagiWorld.TIDE_REEF)), "the sanctuary is in the reef");
        GroveGameTests.lives(helper, "sunken_sanctuary", "magi:reef_mermaid", 3, "magi:chests/sanctuary", 2);
        GroveGameTests.lives(helper, "sunken_sanctuary", "magi:glow_seahorse", 2, "magi:chests/sanctuary", 2);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "reef_peace", timeoutTicks = 200)
    public static void theMermaidsKeepTheirCoral(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos pos = BlockPos.containing(at(helper, 2, 2));
        BlockPos altar = pos.south(4);
        BlockState lit = MagiReef.CORAL_ALTAR.get().defaultBlockState().setValue(CoralAltarBlock.LIT, true).setValue(CoralAltarBlock.WATERLOGGED, true);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), QUIET);
        BlockState coral = MagiReef.SANCTUARY_CORAL.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false);
        // Or its water runs over the land of the other tests.
        for (Direction side : Direction.values()) {
            if (side != Direction.UP) {
                level.setBlock(altar.relative(side), Blocks.GLASS.defaultBlockState(), QUIET);
            }
        }
        level.setBlock(altar, lit, QUIET);
        level.getEntitiesOfClass(ReefMermaid.class, player.getBoundingBox().inflate(64)).forEach(Entity::discard);
        level.setBlock(pos, coral, QUIET);
        player.gameMode.destroyBlock(pos);
        helper.assertTrue(level.getBlockState(altar).getValue(CoralAltarBlock.LIT), "nobody saw it");
        ReefMermaid mermaid = mob(helper, MagiEntities.REEF_MERMAID.get(), 0, 12);
        CoralFlamingo wild = MagiEntities.CORAL_FLAMINGO.get().create(level);
        wild.moveTo(at(helper, 6, 6));
        level.addFreshEntity(wild);
        CoralFlamingo fed = mob(helper, MagiEntities.CORAL_FLAMINGO.get(), -6, 6);
        level.setBlock(pos, coral, QUIET);
        player.gameMode.destroyBlock(pos);
        equal(helper, player, mermaid.getTarget(), "who the mermaid is after");
        helper.assertTrue(!level.getBlockState(altar).getValue(CoralAltarBlock.LIT), "the flame goes out");
        helper.assertTrue(level.getBlockTicks().hasScheduledTick(altar, MagiReef.CORAL_ALTAR.get()), "it is going to come back");
        mermaid.discard();
        helper.runAfterDelay(140, () -> {
            helper.assertTrue(wild.isRemoved() && !fed.isRemoved(), "the wild one goes away, and the other does not");
            fed.discard();
            MagiReef.CORAL_ALTAR.get().tick(level.getBlockState(altar), level, altar, level.random);
            helper.assertTrue(level.getBlockState(altar).getValue(CoralAltarBlock.LIT), "the flame is back");
            clear(level, altar, 4, 2);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void theAltarBurnsInTheWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = BlockPos.containing(at(helper, 0, 20));
        CoralAltarBlock altar = MagiReef.CORAL_ALTAR.get();
        level.setBlock(pos, altar.defaultBlockState(), QUIET);
        helper.assertTrue(!level.getBlockState(pos).getValue(CoralAltarBlock.LIT), "dry, it is out");
        helper.assertTrue(altar.placeLiquid(level, pos, level.getBlockState(pos), Fluids.WATER.getSource(false)), "it takes the water");
        BlockState wet = level.getBlockState(pos);
        helper.assertTrue(wet.getValue(CoralAltarBlock.LIT) && wet.getValue(BlockStateProperties.WATERLOGGED) && wet.getLightEmission(level, pos) == 14, "it burns: " + wet);
        equal(helper, Items.WATER_BUCKET, altar.pickupBlock(level, pos, wet).getItem(), "the water of it");
        BlockState dry = level.getBlockState(pos);
        helper.assertTrue(!dry.getValue(CoralAltarBlock.LIT) && !dry.getValue(BlockStateProperties.WATERLOGGED), "out again: " + dry);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            var box = dry.setValue(CoralAltarBlock.FACING, side).getShape(level, pos).bounds();
            helper.assertTrue(box.maxY > 1.9 && box.maxY <= 2, "two blocks high to " + side);
        }
        clear(level, pos, 2, 2);
        helper.succeed();
    }

    private static ThrownNet throwNet(GameTestHelper helper, ServerPlayer player) {
        player.getCooldowns().removeCooldown(MagiReef.FISHING_NET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiReef.FISHING_NET.get()));
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "the net leaves the hand");
        return helper.getLevel().getEntitiesOfClass(ThrownNet.class, player.getBoundingBox().inflate(4)).get(0);
    }

    private static List<ItemEntity> nets(ServerLevel level, Vec3 near) {
        return level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(near, 16, 60, 16), one -> one.getItem().is(MagiReef.FISHING_NET.get()));
    }

    @GameTest(template = "empty", batch = "net_holds", timeoutTicks = 200)
    public static void theNetHolds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        GlowSeahorse seahorse = mob(helper, MagiEntities.GLOW_SEAHORSE.get(), 0, 4);
        seahorse.setPos(seahorse.position().add(0, 1.1, 0));
        ThrownNet net = throwNet(helper, player);
        helper.runAfterDelay(10, () -> {
            equal(helper, seahorse, net.caught(), "who is in the net");
            equal(helper, seahorse.getMaxHealth(), seahorse.getHealth(), "it does not hurt");
            Vec3 place = seahorse.position();
            seahorse.setDeltaMovement(1, 0, 0);
            helper.runAfterDelay(20, () -> {
                helper.assertTrue(seahorse.position().distanceTo(place) < 0.05, "it does not leave");
                helper.runAfterDelay(ThrownNet.HOLDS, () -> {
                    helper.assertTrue(net.isRemoved() && seahorse.isAlive(), "then it is free");
                    equal(helper, 1, nets(level, place).size(), "the net is not lost");
                    nets(level, place).forEach(Entity::discard);
                    seahorse.discard();
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", batch = "net_bucket", timeoutTicks = 200)
    public static void aFishInTheNetGoesInABucket(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        var fish = mob(helper, EntityType.COD, 0, 3);
        fish.setPos(fish.position().add(0, 1.3, 0));
        throwNet(helper, player);
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(ThrownNet.around(fish).isPresent(), "the cod is caught");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, InteractionHand.MAIN_HAND, fish));
            equal(helper, Items.COD_BUCKET, player.getMainHandItem().getItem(), "the bucket");
            helper.assertTrue(fish.isRemoved(), "it is in the bucket");
            nets(level, fish.position()).forEach(Entity::discard);
            ReefMermaid mermaid = mob(helper, MagiEntities.REEF_MERMAID.get(), 0, 4);
            ThrownNet other = throwNet(helper, player);
            helper.runAfterDelay(10, () -> {
                helper.assertTrue(other.caught() == null && ThrownNet.around(mermaid).isEmpty(), "a mermaid is not caught");
                other.discard();
                mermaid.discard();
                nets(level, mermaid.position()).forEach(Entity::discard);
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", batch = "net_eel", timeoutTicks = 100)
    public static void theEelBurstsInTheNet(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        StormEel eel = mob(helper, MagiEntities.STORM_EEL.get(), 0, 5);
        eel.setPos(eel.position().add(0, 1, 0));
        BlockPos dirt = eel.blockPosition().east(2);
        level.setBlock(dirt, Blocks.DIRT.defaultBlockState(), QUIET);
        throwNet(helper, player);
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(ThrownNet.around(eel).isPresent(), "the eel is caught");
            Husk beside = mob(helper, EntityType.HUSK, 1, 5);
            eel.hurt(level.damageSources().genericKill(), 1000);
            helper.assertTrue(beside.getHealth() < beside.getMaxHealth(), "who is beside is hurt");
            helper.assertTrue(level.getBlockState(dirt).is(Blocks.DIRT), "no block is broken");
            helper.assertTrue(ThrownNet.around(eel).isEmpty(), "the net is gone with it");
            beside.discard();
            clear(level, dirt, 2, 1);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void theSeahorseInTheBucketIsTheSame(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        for (String color : List.of("amber", "forest", "violet")) {
            GlowSeahorse one = mob(helper, MagiEntities.GLOW_SEAHORSE.get(), 0, 4);
            one.mover().color(color);
            String its = one.mover().color();
            one.tame(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
            one.interact(player, InteractionHand.MAIN_HAND);
            ItemStack bucket = player.getMainHandItem();
            equal(helper, MagiReef.GLOW_SEAHORSE_BUCKET.get(), bucket.getItem(), "the bucket");
            helper.assertTrue(one.isRemoved(), "it is in the bucket");
            CompoundTag tag = bucket.getTag();
            GlowSeahorse other = mob(helper, MagiEntities.GLOW_SEAHORSE.get(), 0, 4);
            other.loadFromBucketTag(tag);
            equal(helper, its, other.mover().color(), "its color");
            equal(helper, player.getUUID(), other.getOwnerUUID(), "its friend");
            other.discard();
        }
        helper.succeed();
    }
}
