package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiWoodcraft;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.creature.grove.StarOwl;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.tree.TimberBoatItem;
import io.github.minecraftwithai.magi.tree.TimberVessel;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The land of the grove, its places, its owl, and the signs and boats of its woods. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class GroveGameTests {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;

    private GroveGameTests() {
    }

    @GameTest(template = "empty")
    public static void theSignsKeepWhatIsWritten(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        for (Timber timber : Timber.values()) {
            MagiWoodcraft.Signs signs = MagiWoodcraft.SIGNS.get(timber);
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos.south(), Blocks.STONE.defaultBlockState());
            for (Block block : List.of(signs.standing().get(), signs.wall().get(), signs.hanging().get(), signs.wallHanging().get())) {
                level.setBlock(pos, block.defaultBlockState(), 2);
                helper.assertTrue(level.getBlockEntity(pos) instanceof SignBlockEntity, block + " has nothing to write on");
                SignBlockEntity sign = (SignBlockEntity) level.getBlockEntity(pos);
                sign.updateText(text -> text.setMessage(1, Component.literal("grove")), true);
                CompoundTag saved = sign.saveWithFullMetadata();
                SignBlockEntity again = (SignBlockEntity) BlockEntity.loadStatic(pos, block.defaultBlockState(), saved);
                equal(helper, "grove", again.getFrontText().getMessage(1, false).getString(), block + " after it is saved");
                boolean hangs = block == signs.hanging().get() || block == signs.wallHanging().get();
                equal(helper, List.of((hangs ? signs.hanging().get() : signs.standing().get()).asItem()),
                        Block.getDrops(block.defaultBlockState(), level, pos, sign).stream().map(ItemStack::getItem).toList(), block + " leaves");
            }
        }
        Stream.of(pos.below(), pos.above(), pos.south(), pos).forEach(one -> level.removeBlock(one, false));
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "boats")
    public static void theBoatsAreOfTheirWood(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos middle = BlockPos.containing(at(helper, 0, 3)).below();
        BlockPos.betweenClosed(middle.offset(-2, 0, -2), middle.offset(2, 0, 2)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState()));
        for (Timber timber : Timber.values()) {
            for (TimberBoatItem item : List.of(MagiWoodcraft.BOATS.get(timber).get(), MagiWoodcraft.CHEST_BOATS.get(timber).get())) {
                player.setItemInHand(HAND, new ItemStack(item));
                player.lookAt(EntityAnchorArgument.Anchor.EYES, middle.getCenter().add(0, 0.4, 0));
                item.use(level, player, HAND);
                equal(helper, 0, player.getMainHandItem().getCount(), item + " was used");
                Boat boat = theBoat(helper, middle);
                CompoundTag saved = new CompoundTag();
                boat.save(saved);
                Boat again = (Boat) EntityType.create(saved, level).orElseThrow();
                equal(helper, timber, ((TimberVessel) again).timber(), item + " after it is saved");
                equal(helper, item, again.getDropItem(), "what it leaves");
                ItemEntity planks = boat.spawnAtLocation(boat.getVariant().getPlanks());
                equal(helper, MagiWoods.SETS.get(timber).planks().get().asItem(), planks.getItem().getItem(), "what is left of a broken one");
                planks.discard();
                boat.discard();
            }
        }
        BlockPos dispenser = middle.offset(-3, 0, 0);
        level.setBlockAndUpdate(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        ((DispenserBlockEntity) level.getBlockEntity(dispenser)).setItem(0, new ItemStack(MagiWoodcraft.BOATS.get(Timber.FAIRY).get()));
        level.getBlockState(dispenser).tick(level, dispenser, level.random);
        Boat boat = theBoat(helper, middle);
        equal(helper, Timber.FAIRY, ((TimberVessel) boat).timber(), "from the dispenser");
        boat.discard();
        level.removeBlock(dispenser, false);
        BlockPos.betweenClosed(middle.offset(-2, 0, -2), middle.offset(2, 0, 2)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        helper.succeed();
    }

    private static Boat theBoat(GameTestHelper helper, BlockPos middle) {
        List<Boat> boats = helper.getLevel().getEntitiesOfClass(Boat.class, new AABB(middle).inflate(4));
        equal(helper, 1, boats.size(), "boats in the water");
        return boats.get(0);
    }

    @GameTest(template = "empty", batch = "owl")
    public static void theOwlAsksForAPost(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        helper.assertTrue(!offer(helper, player, 30), "it trusted someone without a post");
        equal(helper, 64, player.getMainHandItem().getCount(), "the fruits without a post");
        BlockPos post = BlockPos.containing(at(helper, 0, 8));
        level.setBlockAndUpdate(post, MagiCraft.OWL_POST.get().defaultBlockState());
        helper.assertTrue(offer(helper, player, 200), "it did not trust someone with a post near");
        level.removeBlock(post, false);
        // Now only the home has one, far away.
        BlockPos home = post.offset(200, 0, 0);
        player.setRespawnPosition(level.dimension(), home, 0, true, false);
        helper.assertTrue(!offer(helper, player, 30), "the home has none yet");
        level.setBlockAndUpdate(home.offset(3, 1, 3), MagiCraft.OWL_POST.get().defaultBlockState());
        helper.assertTrue(offer(helper, player, 200), "it did not trust someone with a post at home");
        level.removeBlock(home.offset(3, 1, 3), false);
        helper.succeed();
    }

    private static boolean offer(GameTestHelper helper, ServerPlayer player, int times) {
        StarOwl owl = mob(helper, MagiEntities.STAR_OWL.get(), 0, 2);
        player.setItemInHand(HAND, new ItemStack(MagiPlants.FOREST_FRUIT_ITEM.get(), 64));
        for (int i = 0; i < times && !owl.isTame(); i++) {
            owl.interact(player, HAND);
        }
        boolean trusts = owl.isTame();
        owl.discard();
        return trusts;
    }

    @GameTest(template = "empty")
    public static void theGroveHasItsPeople(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var grove = registries.registryOrThrow(Registries.BIOME).getOrThrow(MagiWorld.CREATURES_GROVE);
        Set<String> born = Stream.of(MobCategory.values()).flatMap(kind -> grove.getMobSettings().getMobs(kind).unwrap().stream())
                .map(one -> EntityType.getKey(one.type).toString()).collect(Collectors.toSet());
        for (String one : List.of("orchid_fairy", "grove_elf", "pearl_unicorn", "star_owl", "raven", "moon_rabbit", "bluebell_duck", "elixir_slime", "witch_toad")) {
            helper.assertTrue(born.contains("magi:" + one), one + " is not born in the grove: " + born);
        }
        for (String one : List.of("fairy_orchid", "forest_fruit", "clover_patch", "elixir_mushroom", "bluebell", "crystal_ore_sap", "jet_ore", "grove_trees",
                "grove_lagoon", "deep_lake", "fallen_log", "witch_rose")) {
            var feature = registries.registryOrThrow(Registries.PLACED_FEATURE).getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Magi.id(one)));
            helper.assertTrue(grove.getGenerationSettings().hasFeature(feature), one + " does not grow in the grove");
        }
        helper.succeed();
    }

    /** Every block that the files of the places ask for, and who lives in them. */
    @GameTest(template = "empty")
    public static void thePlacesAreWhole(GameTestHelper helper) {
        lives(helper, "ancient_tree", "magi:grove_elf", 7, "magi:chests/ancient_tree", 4);
        lives(helper, "fairy_village", "magi:orchid_fairy", 8, "magi:chests/fairy_village", 5);
        helper.succeed();
    }

    private static void lives(GameTestHelper helper, String place, String who, int many, String loot, int chests) {
        var server = helper.getLevel().getServer();
        CompoundTag file = server.getStructureManager().get(Magi.id(place)).orElseThrow().save(new CompoundTag());
        equal(helper, many, (int) file.getList("entities", Tag.TAG_COMPOUND).stream().filter(one ->
                ((CompoundTag) one).getCompound("nbt").getString("id").equals(who)).count(), who + " in " + place);
        equal(helper, chests, (int) file.getList("blocks", Tag.TAG_COMPOUND).stream().filter(one ->
                ((CompoundTag) one).getCompound("nbt").getString("LootTable").equals(loot)).count(), "chests in " + place);
        helper.assertTrue(!server.getLootData().getLootTable(Magi.id(loot.substring(5))).getLootTableId().getPath().equals("empty"), loot + " is not there");
    }
}
