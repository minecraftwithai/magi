package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import io.github.minecraftwithai.magi.tower.TowerPedestalBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;

@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class TowerGameTests {
    private static final BlockPos PLACE = new BlockPos(0, 1, 0);

    private TowerGameTests() {
    }

    private static List<Block> marbles() {
        List<Block> all = new ArrayList<>(List.of(MagiBlocks.MARBLE.get(), MagiBlocks.MARBLE_BRICKS.get(),
                MagiBlocks.CRACKED_MARBLE_BRICKS.get(), MagiBlocks.MOSSY_MARBLE_BRICKS.get()));
        MagiBlocks.MARBLE_SHAPES.stream().map(RegistryObject::get).forEach(all::add);
        return all;
    }

    private static List<ItemStack> drops(GameTestHelper helper, BlockState state) {
        return Block.getDrops(state, helper.getLevel(), helper.absolutePos(PLACE), null);
    }

    private static void click(GameTestHelper helper, ServerPlayer player) {
        BlockPos pos = helper.absolutePos(PLACE);
        helper.getBlockState(PLACE).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
    }

    @GameTest(template = "empty")
    public static void theMarbleIsAStone(GameTestHelper helper) {
        for (Block marble : marbles()) {
            List<ItemStack> drops = drops(helper, marble.defaultBlockState());
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(marble.asItem()) && drops.get(0).getCount() == 1, "what " + marble + " drops");
            equal(helper, true, marble.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), marble + " with a pickaxe");
            if (marble instanceof SlabBlock) {
                equal(helper, 2, drops(helper, marble.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE)).get(0).getCount(), "two slabs");
            }
        }
        helper.succeed();
    }

    /** Each one is made by a recipe, and the cutter makes the shapes. */
    @GameTest(template = "empty")
    public static void theMarbleIsMade(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var registries = helper.getLevel().registryAccess();
        var made = recipes.getRecipes().stream().map(recipe -> recipe.getResultItem(registries).getItem()).collect(Collectors.toSet());
        marbles().forEach(marble -> equal(helper, true, made.contains(marble.asItem()), "a recipe of " + marble));
        long cuts = recipes.getAllRecipesFor(RecipeType.STONECUTTING).stream().filter(recipe -> recipe.getId().getNamespace().equals(Magi.ID)
                && recipe.getId().getPath().contains("marble")).count();
        equal(helper, 10L, cuts, "cuts");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void thePedestalHoldsTheStone(GameTestHelper helper) {
        var full = MagiBlocks.TOWER_PEDESTAL.get().defaultBlockState().setValue(TowerPedestalBlock.STONE, true);
        helper.setBlock(PLACE, full);
        ServerPlayer player = join(helper);
        click(helper, player);
        equal(helper, 1, player.getInventory().countItem(MagiItems.PRECIOUS_STONE.get()), "taken");
        equal(helper, false, helper.getBlockState(PLACE).getValue(TowerPedestalBlock.STONE), "empty");
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));
        click(helper, player);
        equal(helper, false, helper.getBlockState(PLACE).getValue(TowerPedestalBlock.STONE), "only that stone");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.PRECIOUS_STONE.get(), 2));
        click(helper, player);
        equal(helper, true, helper.getBlockState(PLACE).getValue(TowerPedestalBlock.STONE), "back in its place");
        equal(helper, 1, player.getMainHandItem().getCount(), "one was used");
        equal(helper, Set.of(MagiItems.TOWER_PEDESTAL.get(), MagiItems.PRECIOUS_STONE.get()),
                drops(helper, full).stream().map(ItemStack::getItem).collect(Collectors.toSet()), "broken with the stone");
        equal(helper, 1, drops(helper, full.setValue(TowerPedestalBlock.STONE, false)).size(), "broken without it");
        helper.setBlock(PLACE, Blocks.AIR);
        helper.succeed();
    }

    /** The whole tower: what mends the altar is in it. */
    @GameTest(template = "empty", batch = "tower")
    public static void theTowerHasWhatTheAltarAsksFor(GameTestHelper helper) {
        var level = helper.getLevel();
        var tower = level.getStructureManager().get(Magi.id("cracked_tower")).orElseThrow();
        BlockPos corner = helper.absolutePos(BlockPos.ZERO).atY(220);
        BlockPos end = corner.offset(tower.getSize()).offset(-1, -1, -1);
        BlockPos.betweenClosed(corner, end).forEach(pos -> level.getChunk(pos));
        tower.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.random, Block.UPDATE_CLIENTS);
        ServerPlayer player = join(helper);
        int shards = 0;
        int pages = 0;
        int containers = 0;
        int altars = 0;
        int pedestals = 0;
        for (BlockPos pos : BlockPos.betweenClosed(corner, end)) {
            BlockState state = level.getBlockState(pos);
            altars += state.is(MagiBlocks.WITCH_ALTAR.get()) && !state.getValue(WitchAltarBlock.REPAIRED) ? 1 : 0;
            pedestals += state.is(MagiBlocks.TOWER_PEDESTAL.get()) && state.getValue(TowerPedestalBlock.STONE) ? 1 : 0;
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) {
                container.unpackLootTable(player);
                containers++;
                shards += container.countItem(MagiItems.ALTAR_SHARD.get());
                pages += MagiItems.PAGES.values().stream().mapToInt(page -> container.countItem(page.get())).sum();
            }
        }
        equal(helper, 3, containers, "chests");
        equal(helper, WitchAltarBlock.SHARDS, shards, "shards");
        helper.assertTrue(pages >= 1 && pages <= 3, "pages: " + pages);
        equal(helper, 1, altars, "altars");
        equal(helper, 1, pedestals, "pedestals");
        var golems = level.getEntitiesOfClass(TowerGolem.class, AABB.of(BoundingBox.fromCorners(corner, end)));
        equal(helper, 1, golems.size(), "golems");
        equal(helper, TowerGolem.Act.SLEEP, golems.get(0).act(), "what it does");
        equal(helper, true, level.noCollision(golems.get(0)), "it has room");
        golems.forEach(Entity::discard);
        BlockPos.betweenClosed(corner, end).forEach(pos -> {
            level.removeBlockEntity(pos);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        });
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theTowerIsInTheForests(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var tower = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Magi.id("cracked_tower")));
        equal(helper, Set.of(MagiWorld.CREATURES_GROVE, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST),
                tower.biomes().stream().map(Holder::unwrapKey).map(Optional::orElseThrow).collect(Collectors.toSet()), "biomes");
        equal(helper, true, registries.registryOrThrow(Registries.STRUCTURE_SET).containsKey(Magi.id("cracked_tower")), "its set");
        helper.succeed();
    }
}
