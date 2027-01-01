package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.SunCow;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.Tags;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The sun cow, its leather and what is made of reinforced gold. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class SunGameTests {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private static final long DAY = 24000;
    private static final int NOON = 6000;
    private static final int MIDNIGHT = 18000;

    private SunGameTests() {
    }

    private static void time(ServerLevel level, long time, boolean rain) {
        level.setDayTime(time);
        level.setRainLevel(rain ? 1 : 0);
        level.updateSkyBrightness();
    }

    private static Map<Item, Integer> fallen(ServerPlayer player) {
        Map<Item, Integer> found = new HashMap<>();
        for (ItemEntity one : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(6))) {
            found.merge(one.getItem().getItem(), one.getItem().getCount(), Integer::sum);
            one.discard();
        }
        return found;
    }

    private static ItemStack use(ServerPlayer player, SunCow cow, ItemStack held) {
        player.setItemInHand(HAND, held);
        player.interactOn(cow, HAND);
        return held;
    }

    /** As the world does it, at a moment when it looks at the sky. */
    private static void live(SunCow cow) {
        cow.tickCount = 20;
        cow.aiStep();
    }

    @GameTest(template = "empty", batch = "sun", timeoutTicks = 200)
    public static void onlyOnePairOfShearsUnderTheSun(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        ServerPlayer player = join(helper);
        SunCow cow = mob(helper, MagiEntities.SUN_COW.get(), 0, 1.5);
        BlockPos roof = cow.blockPosition().above(3);
        fallen(player);
        time(level, NOON, false);
        equal(helper, 0, use(player, cow, new ItemStack(Items.SHEARS)).getDamageValue(), "the common ones cut nothing");
        time(level, MIDNIGHT, false);
        ItemStack shears = use(player, cow, new ItemStack(MagiGear.REINFORCED_GOLD_SHEARS.get()));
        equal(helper, false, cow.isSheared(), "sheared by night");
        time(level, NOON, false);
        BlockPos.betweenClosed(roof.offset(-16, 0, -16), roof.offset(16, 0, 16)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
        helper.runAfterDelay(30, () -> {
            time(level, NOON, false);
            use(player, cow, shears);
            boolean under = cow.isSheared();
            BlockPos.betweenClosed(roof.offset(-16, 0, -16), roof.offset(16, 0, 16)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
            equal(helper, false, under, "sheared under a roof");
            equal(helper, Map.of(), fallen(player), "nothing fell");
        });
        helper.runAfterDelay(60, () -> {
            time(level, NOON, false);
            use(player, cow, shears);
            equal(helper, true, cow.isSheared(), "sheared under the sun");
            equal(helper, 1, shears.getDamageValue(), "the wear of the shears");
            use(player, cow, shears);
            equal(helper, Map.of(MagiItems.RARE_LEATHER.get(), SunCow.HIDES), fallen(player), "what fell, in two times");
            equal(helper, 1, shears.getDamageValue(), "the wear after the second time");
            time(level, before, false);
            cow.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "sun_days")
    public static void fourDaysOfSunBringTheCoatBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = level.getDayTime();
        ServerPlayer player = join(helper);
        SunCow cow = mob(helper, MagiEntities.SUN_COW.get(), 0, 1.5);
        time(level, 10 * DAY + 1000, false);
        use(player, cow, new ItemStack(MagiGear.REINFORCED_GOLD_SHEARS.get()));
        equal(helper, true, cow.isSheared(), "sheared");
        fallen(player);
        time(level, 10 * DAY + NOON, false);
        live(cow);
        int sunny = 0;
        for (int day = 11; sunny < SunCow.DAYS; day++) {
            equal(helper, true, cow.isSheared(), "without coat on the day " + day);
            time(level, (day - 1) * DAY + MIDNIGHT, false);
            live(cow);
            boolean rain = day == 12;
            time(level, day * DAY + 1000, rain);
            live(cow);
            time(level, day * DAY + NOON, rain);
            live(cow);
            sunny += rain ? 0 : 1;
            if (day == 13) {
                // The world is closed and opened again.
                CompoundTag saved = new CompoundTag();
                cow.save(saved);
                cow.discard();
                cow = (SunCow) EntityType.create(saved, level).orElseThrow();
                level.addFreshEntity(cow);
            }
        }
        equal(helper, false, cow.isSheared(), "without coat after four days of sun");
        time(level, before, false);
        cow.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void inTheRestItIsACow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        SunCow cow = mob(helper, MagiEntities.SUN_COW.get(), 0, 1.5);
        player.setItemInHand(HAND, new ItemStack(Items.BUCKET));
        player.interactOn(cow, HAND);
        equal(helper, Items.MILK_BUCKET, player.getMainHandItem().getItem(), "its milk");
        equal(helper, EntityType.COW, cow.getBreedOffspring(level, cow).getType(), "its calf");
        for (int i = 0; i < 100; i++) {
            SunCow one = MagiEntities.SUN_COW.get().create(level);
            one.moveTo(cow.position());
            one.finalizeSpawn(level, level.getCurrentDifficultyAt(cow.blockPosition()), MobSpawnType.NATURAL, null, null);
            equal(helper, false, one.isBaby(), "a young one by itself");
        }
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, cow)
                .withParameter(LootContextParams.ORIGIN, cow.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic()).create(LootContextParamSets.ENTITY);
        Set<Item> left = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            level.getServer().getLootData().getLootTable(cow.getLootTable()).getRandomItems(params).stream()
                    .filter(stack -> !stack.isEmpty()).forEach(stack -> left.add(stack.getItem()));
        }
        equal(helper, Set.of(Items.LEATHER, Items.BEEF), left, "what it leaves");
        cow.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void itLivesWithTheSunflowers(GameTestHelper helper) {
        Map<String, Integer> found = new TreeMap<>();
        helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).entrySet().forEach(biome ->
                biome.getValue().getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream().filter(one -> one.type == MagiEntities.SUN_COW.get())
                        .forEach(one -> found.merge(biome.getKey().location().getPath(), one.getWeight().asInt(), Integer::sum)));
        equal(helper, Map.of("sunflower_plains", 10, "plains", 2, "savanna", 2), found, "where it lives");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theShearsDoAllThatTheOthersDo(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        ItemStack shears = new ItemStack(MagiGear.REINFORCED_GOLD_SHEARS.get());
        equal(helper, 500, shears.getMaxDamage(), "uses");
        helper.assertTrue(shears.getItem().isFireResistant(), "they do not burn");
        helper.assertTrue(shears.is(Tags.Items.SHEARS), "they are shears for the other mods");
        helper.assertTrue(Enchantments.BLOCK_EFFICIENCY.canEnchant(shears) && Enchantments.UNBREAKING.canEnchant(shears), "the book on the anvil");
        helper.assertTrue(shears.getItem().isValidRepairItem(shears, new ItemStack(MagiGear.REINFORCED_GOLD_INGOT.get())), "what mends them");
        player.setItemInHand(HAND, shears);
        int fewest = 9;
        int most = 0;
        for (int i = 0; i < 60; i++) {
            Sheep sheep = mob(helper, EntityType.SHEEP, 0, 1.5);
            sheep.setColor(DyeColor.LIGHT_BLUE);
            fallen(player);
            player.interactOn(sheep, HAND);
            Map<Item, Integer> wool = fallen(player);
            equal(helper, Set.of(Items.LIGHT_BLUE_WOOL), wool.keySet(), "the wool");
            fewest = Math.min(fewest, wool.get(Items.LIGHT_BLUE_WOOL));
            most = Math.max(most, wool.get(Items.LIGHT_BLUE_WOOL));
            player.interactOn(sheep, HAND);
            equal(helper, Map.of(), fallen(player), "without wool");
            sheep.discard();
        }
        equal(helper, List.of(2, 4), List.of(fewest, most), "one more than the one to three of the game");
        for (Block block : List.of(Blocks.OAK_LEAVES, Blocks.VINE, Blocks.GRASS)) {
            List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), level, player.blockPosition(), null, player, shears);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(block.asItem()), block + " cut: " + drops);
        }
        // In a dispenser.
        BlockPos at = BlockPos.containing(at(helper, 4, 0));
        level.setBlockAndUpdate(at, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH));
        ((DispenserBlockEntity) level.getBlockEntity(at)).setItem(0, shears.copy());
        Sheep sheep = mob(helper, EntityType.SHEEP, 4, 1);
        Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH).tick(level, at, level.random);
        equal(helper, true, sheep.isSheared(), "the sheep in front of the dispenser");
        sheep.discard();
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        fallen(player);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void nineIngotsAndBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        TransientCraftingContainer table = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i = 0; i < 9; i++) {
            table.setItem(i, new ItemStack(MagiGear.REINFORCED_GOLD_INGOT.get()));
        }
        ItemStack block = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, level).orElseThrow().assemble(table, level.registryAccess());
        equal(helper, MagiGear.REINFORCED_GOLD_BLOCK.get(), block.getItem(), "the block");
        helper.assertTrue(block.getItem().isFireResistant(), "it does not burn");
        table.clearContent();
        table.setItem(4, block);
        ItemStack back = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, level).orElseThrow().assemble(table, level.registryAccess());
        helper.assertTrue(back.is(MagiGear.REINFORCED_GOLD_INGOT.get()) && back.getCount() == 9, "back: " + back);
        var state = MagiBlocks.REINFORCED_GOLD_BLOCK.get().defaultBlockState();
        helper.assertTrue(state.is(BlockTags.BEACON_BASE_BLOCKS), "a beacon stands on it");
        helper.assertTrue(new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(state), "iron takes it");
        helper.assertTrue(!new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state), "stone does not");
        List<ItemStack> drops = Block.getDrops(state, level, player.blockPosition(), null, player, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(MagiGear.REINFORCED_GOLD_BLOCK.get()), "what it leaves: " + drops);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theLeatherMakesTheCloak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        TransientCraftingContainer table = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int slot : new int[] {0, 2, 3, 5}) {
            table.setItem(slot, new ItemStack(MagiItems.RARE_LEATHER.get()));
        }
        table.setItem(1, new ItemStack(MagiItems.ANCIENT_ECTOPLASM.get()));
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, level).orElseThrow().assemble(table, level.registryAccess());
        equal(helper, MagiGear.INVISIBILITY_CLOAK.get(), made.getItem(), "the cloak");
        helper.succeed();
    }
}
