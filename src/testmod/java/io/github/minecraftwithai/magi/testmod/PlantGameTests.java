package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.book.FieldNotes;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class PlantGameTests {
    private static final BlockPos GROUND = new BlockPos(0, 1, 0);

    private PlantGameTests() {
    }

    /** On the top of the ground, as a player does. */
    private static BlockState plant(GameTestHelper helper, Block ground, Block over, Item plant) {
        helper.setBlock(GROUND, ground);
        helper.setBlock(GROUND.above(), over);
        ServerPlayer player = join(helper);
        FieldBook.PLANTS.pages().forEach(page -> FieldNotes.write(player, FieldBook.PLANTS, page.id()));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(plant));
        BlockPos pos = helper.absolutePos(GROUND);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter().add(0, 0.5, 0), Direction.UP, pos, false)));
        return helper.getBlockState(GROUND.above());
    }

    @GameTest(template = "empty")
    public static void theMossGrowsOnStonesOfFire(GameTestHelper helper) {
        for (Block ground : List.of(Blocks.BASALT, Blocks.BLACKSTONE, Blocks.MAGMA_BLOCK, Blocks.STONE, Blocks.GRASS_BLOCK)) {
            equal(helper, ground != Blocks.STONE && ground != Blocks.GRASS_BLOCK,
                    plant(helper, ground, Blocks.AIR, MagiItems.EMBER_MOSS.get()).is(MagiBlocks.EMBER_MOSS.get()), "on " + ground);
        }
        equal(helper, true, MagiItems.EMBER_MOSS.get().isFireResistant(), "it does not burn");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theMoonKelpNeedsWater(GameTestHelper helper) {
        equal(helper, false, plant(helper, Blocks.SAND, Blocks.AIR, MagiItems.MOON_KELP.get()).is(MagiBlocks.MOON_KELP.get()), "dry");
        equal(helper, false, plant(helper, Blocks.STONE, Blocks.WATER, MagiItems.MOON_KELP.get()).is(MagiBlocks.MOON_KELP.get()), "on stone");
        equal(helper, true, plant(helper, Blocks.SAND, Blocks.WATER, MagiItems.MOON_KELP.get()).is(MagiBlocks.MOON_KELP.get()), "in the water");
        helper.getLevel().destroyBlock(helper.absolutePos(GROUND.above()), false);
        equal(helper, true, helper.getBlockState(GROUND.above()).is(Blocks.WATER), "what it leaves");
        helper.setBlock(GROUND.above(), Blocks.AIR);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aPlantDropsItself(GameTestHelper helper) {
        for (Block plant : List.of(MagiBlocks.EMBER_MOSS.get(), MagiBlocks.MOON_KELP.get())) {
            equal(helper, List.of(plant.asItem()), Block.getDrops(plant.defaultBlockState(), helper.getLevel(), helper.absolutePos(GROUND), null)
                    .stream().map(ItemStack::getItem).toList(), plant.toString());
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void eachOneGrowsInItsPlace(GameTestHelper helper) {
        growsIn(helper, "ember_moss", Set.of(Biomes.BASALT_DELTAS));
        growsIn(helper, "moon_kelp", Set.of(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, MagiWorld.TIDE_REEF));
        helper.succeed();
    }

    private static void growsIn(GameTestHelper helper, String plant, Set<ResourceKey<Biome>> places) {
        var feature = helper.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE).getOrThrow(
                ResourceKey.create(Registries.PLACED_FEATURE, Magi.id(plant)));
        helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).entrySet().forEach(biome -> equal(helper,
                places.contains(biome.getKey()), biome.getValue().getGenerationSettings().hasFeature(feature), plant + " in " + biome.getKey().location()));
    }

    @GameTest(template = "empty", batch = "branches")
    public static void theLeavesOfTheGroveHideBranches(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(GROUND);
        equal(helper, 0, branches(helper, pos, ItemStack.EMPTY), "in the plains");
        fillBiome(helper, pos, "magi:creatures_grove");
        int found = branches(helper, pos, ItemStack.EMPTY);
        helper.assertTrue(found > 60 && found < 145, "in the grove: " + found);
        equal(helper, 0, branches(helper, pos, new ItemStack(Items.SHEARS)), "with shears");
        fillBiome(helper, pos, "plains");
        helper.succeed();
    }

    /** The border between two biomes is not straight: also some blocks around. */
    private static void fillBiome(GameTestHelper helper, BlockPos pos, String biome) {
        var server = helper.getLevel().getServer();
        int bottom = helper.getLevel().getMinBuildHeight();
        ChunkPos.rangeClosed(new ChunkPos(pos), 1).forEach(chunk -> helper.getLevel().getChunk(chunk.x, chunk.z));
        int changed = server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "fillbiome %d %d %d %d %d %d %s".formatted(
                pos.getX() - 8, bottom, pos.getZ() - 8, pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8, biome));
        helper.assertTrue(changed > 0, "the biome did not change");
    }

    private static int branches(GameTestHelper helper, BlockPos pos, ItemStack tool) {
        int found = 0;
        for (int i = 0; i < 2000; i++) {
            found += (int) Block.getDrops(Blocks.OAK_LEAVES.defaultBlockState(), helper.getLevel(), pos, null, null, tool).stream()
                    .filter(drop -> drop.is(MagiItems.GROVE_BRANCH.get())).count();
        }
        return found;
    }
}
