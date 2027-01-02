package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Combat;
import io.github.minecraftwithai.japi.api.Modifiers;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.MagiCrystals;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.MagiTriangle;
import io.github.minecraftwithai.magi.MagiWoodcraft;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.craft.ColorFires;
import io.github.minecraftwithai.magi.craft.FireColor;
import io.github.minecraftwithai.magi.creature.grove.ElixirSlime;
import io.github.minecraftwithai.magi.creature.haunted.Ghost;
import io.github.minecraftwithai.magi.crystal.CrystalBolt;
import io.github.minecraftwithai.magi.crystal.CrystalStaff;
import io.github.minecraftwithai.magi.crystal.Vein;
import io.github.minecraftwithai.magi.plant.AbyssLotusBlock;
import io.github.minecraftwithai.magi.plant.ForestFruitBlock;
import io.github.minecraftwithai.magi.plant.HangingPlantBlock;
import io.github.minecraftwithai.magi.plant.MailReedBlock;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.tree.BleedingLogBlock;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.triangle.NestEggBlock;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The crystals, the woods, the plants and the craft of the grove. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class NatureGameTests {
    private NatureGameTests() {
    }

    // What every block and every recipe must have.

    private static Stream<Block> blocks() {
        return ForgeRegistries.BLOCKS.getEntries().stream().filter(one -> one.getKey().location().getNamespace().equals(Magi.ID)).map(Map.Entry::getValue);
    }

    @GameTest(template = "empty")
    public static void everyBlockLeavesSomething(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        tool.enchant(Enchantments.SILK_TOUCH, 1);
        List<Block> nothing = blocks().filter(one -> one != MagiBlocks.SOUL_FLAME.get() && one != MagiPlants.THUNDER_HERB.get()
                && one != MagiWoods.HANGING_COCONUT.get() && one != MagiTriangle.BUDDING_ABYSSAL_CRYSTAL.get() && !(one instanceof NestEggBlock)).filter(one -> {
            BlockState state = one.defaultBlockState();
            return Block.getDrops(state, level, helper.absolutePos(BlockPos.ZERO), null, null, tool).isEmpty();
        }).toList();
        equal(helper, List.of(), nothing, "blocks that leave nothing");
        helper.succeed();
    }

    /** What is missing in the files only shows in the log: here each block asks for its recipe. */
    @GameTest(template = "empty")
    public static void whatIsMadeHasARecipe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<Item> made = new ArrayList<>();
        level.getRecipeManager().getRecipes().forEach(one -> made.add(one.getResultItem(level.registryAccess()).getItem()));
        List<Item> expected = new ArrayList<>();
        MagiWoods.SETS.values().forEach(set -> Stream.of(set.wood(), set.strippedWood(), set.planks(), set.stairs(), set.slab(), set.fence(), set.gate(), set.door(),
                set.trapdoor(), set.plate(), set.button()).forEach(one -> expected.add(one.get().asItem())));
        for (Timber timber : Timber.values()) {
            expected.add(MagiItems.WANDS.get(timber.wood()).get());
            expected.addAll(List.of(MagiWoodcraft.SIGNS.get(timber).standing().get().asItem(), MagiWoodcraft.SIGNS.get(timber).hanging().get().asItem(),
                    MagiWoodcraft.BOATS.get(timber).get(), MagiWoodcraft.CHEST_BOATS.get(timber).get()));
        }
        for (Vein vein : Vein.values()) {
            expected.addAll(List.of(MagiCrystals.DUSTS.get(vein).get(), MagiCrystals.LAMPS.get(vein).get().asItem(), MagiCrystals.STAFFS.get(vein).get()));
            MagiCrystals.ARMORS.get(vein).values().forEach(one -> expected.add(one.get()));
        }
        MagiCraft.CAMPFIRES.values().forEach(one -> expected.add(one.get().asItem()));
        Stream.<ItemLike>of(MagiTriangle.ABYSSAL_CRYSTAL_BLOCK.get(), MagiTriangle.ABYSSAL_GEM.get(), MagiTriangle.ABYSSAL_VISOR.get(), MagiTriangle.HELMET_WITH_VISOR.get(),
                MagiTriangle.LONG_BREATH_FLASK.get(), MagiTriangle.SHIP_CANNON.get(), MagiTriangle.SHIP_GLOBE.get(), MagiTriangle.HAMMOCK.get()).forEach(one -> expected.add(one.asItem()));
        Stream.<ItemLike>of(MagiCrystals.EMBER_BRICKS.get(), MagiCrystals.FROST_BRICKS.get(), MagiCrystals.SAP_LANTERN.get(), MagiCrystals.REINFORCED_HANDLE.get(),
                MagiCrystals.PRECIOUS_SHARD.get(), MagiCraft.MORTAR.get(), MagiCraft.GOLD_DUST.get(), MagiCraft.HORN_DUST.get(), MagiCraft.FAIRY_PIGMENT.get(),
                MagiCraft.TIDE_FLASK.get(), MagiCraft.HORN_FLASK.get(), MagiCraft.CAPTURE_JAR.get(), MagiCraft.OWL_POST.get(), MagiWoods.MOSSY_ANCIENT_LOG.get(), MagiWoods.GLOOM_BRANCH.get(),
                MagiWoods.OPEN_COCONUT.get(), MagiReef.SANCTUARY_STONE.get(), MagiReef.SANCTUARY_BRICKS.get(), MagiReef.SANCTUARY_BRICK_STAIRS.get(), MagiReef.SANCTUARY_BRICK_SLAB.get(),
                MagiReef.SANCTUARY_WAVE_BRICKS.get(), MagiReef.WORN_SANCTUARY_BRICKS.get(), MagiReef.CORAL_ALTAR.get(), MagiReef.SHELL_FLASK.get(), MagiReef.FISHING_NET.get())
                .forEach(one -> expected.add(one.asItem()));
        expected.removeAll(made);
        equal(helper, List.of(), expected, "what cannot be made");
        helper.succeed();
    }

    private static CraftingRecipe recipe(GameTestHelper helper, TransientCraftingContainer table) {
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, helper.getLevel()).orElseThrow();
    }

    private static TransientCraftingContainer table(ServerPlayer player, ItemLike... things) {
        TransientCraftingContainer table = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i = 0; i < things.length; i++) {
            table.setItem(i, things[i] == Items.AIR ? ItemStack.EMPTY : new ItemStack(things[i]));
        }
        return table;
    }

    private static ItemStack make(GameTestHelper helper, ServerPlayer player, ItemLike... things) {
        TransientCraftingContainer table = table(player, things);
        return recipe(helper, table).assemble(table, helper.getLevel().registryAccess());
    }

    // The crystals.

    private static List<Item> drops(GameTestHelper helper, BlockState state, ItemStack tool) {
        return Block.getDrops(state, helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null, null, tool).stream().map(ItemStack::getItem).toList();
    }

    @GameTest(template = "empty")
    public static void ironTakesTheOres(GameTestHelper helper) {
        ItemStack iron = new ItemStack(Items.IRON_PICKAXE);
        ItemStack silk = new ItemStack(Items.IRON_PICKAXE);
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        List<Block> ores = new ArrayList<>(List.of(MagiCrystals.JET_ORE.get(), MagiCrystals.DEEPSLATE_JET_ORE.get()));
        MagiCrystals.ORES.values().forEach(one -> ores.add(one.get()));
        MagiCrystals.DEEP_ORES.values().forEach(one -> ores.add(one.get()));
        equal(helper, 13, ores.size(), "the ores");
        for (Block ore : ores) {
            BlockState state = ore.defaultBlockState();
            equal(helper, true, iron.isCorrectToolForDrops(state), "iron takes " + ore);
            equal(helper, false, new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state), "stone takes " + ore);
            equal(helper, List.of(ore.asItem()), drops(helper, state, silk), "silk");
        }
        for (Vein vein : Vein.values()) {
            equal(helper, List.of(MagiCrystals.RAW.get(vein).get()), drops(helper, MagiCrystals.ORES.get(vein).get().defaultBlockState(), iron), vein.id());
        }
        equal(helper, List.of(MagiCrystals.JET.get()), drops(helper, MagiCrystals.JET_ORE.get().defaultBlockState(), iron), "jet");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "altar_crystals")
    public static void theAltarPolishesAndBreaks(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        BlockPos altar = new BlockPos(0, 1, 0);
        helper.setBlock(altar, MagiBlocks.WITCH_ALTAR.get().defaultBlockState().setValue(WitchAltarBlock.REPAIRED, true));
        for (Vein vein : Vein.values()) {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiCrystals.RAW.get(vein).get()));
            click(helper, player, altar, Direction.UP);
            equal(helper, 1, player.getInventory().countItem(MagiCrystals.POLISHED.get(vein).get()), "polished " + vein.id());
            equal(helper, 0, player.getInventory().countItem(MagiCrystals.RAW.get(vein).get()), "raw " + vein.id());
        }
        ItemStack polished = new ItemStack(MagiCrystals.POLISHED.get(Vein.VEIL).get());
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, polished);
        click(helper, player, altar, Direction.UP);
        equal(helper, 1, polished.getCount(), "standing, it is not broken");
        player.setShiftKeyDown(true);
        click(helper, player, altar, Direction.UP);
        player.setShiftKeyDown(false);
        equal(helper, 2, player.getInventory().countItem(MagiCrystals.PRECIOUS_SHARD.get()), "the shards");
        helper.setBlock(altar, Blocks.AIR);
        helper.succeed();
    }

    /** As the block itself answers, without what the item in the hand would do. */
    private static InteractionResult click(GameTestHelper helper, ServerPlayer player, BlockPos pos, Direction side) {
        BlockPos at = helper.absolutePos(pos);
        return helper.getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter(), side, at, false));
    }

    private static void staff(GameTestHelper helper, Vein vein, MobEffect effect) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        CrystalStaff staff = MagiCrystals.STAFFS.get(vein).get();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(staff));
        Husk husk = mob(helper, EntityType.HUSK, 0, 6);
        double mana = Reserves.get(player, Wizard.MANA).orElseThrow().value();
        Vec3 place = husk.position();
        staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        near(helper, mana - CrystalStaff.COST, Reserves.get(player, Wizard.MANA).orElseThrow().value(), "the mana with " + vein.id());
        helper.assertTrue(player.getCooldowns().isOnCooldown(staff), "it waits");
        equal(helper, 1, player.getMainHandItem().getDamageValue(), "it wears");
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), vein.id() + " hurts");
            if (effect != null) {
                helper.assertTrue(husk.hasEffect(effect), vein.id() + " leaves its mark");
            }
            if (vein == Vein.EMBER) {
                helper.assertTrue(husk.isOnFire(), "it burns");
            }
            if (vein == Vein.TIDE) {
                helper.assertTrue(husk.position().z > place.z + 1, "it pushes");
            }
            equal(helper, List.of(), helper.getLevel().getEntitiesOfClass(CrystalBolt.class, player.getBoundingBox().inflate(60)), "nothing is left flying");
            husk.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "staff_sap", timeoutTicks = 60)
    public static void theStaffOfSap(GameTestHelper helper) {
        staff(helper, Vein.SAP, MobEffects.MOVEMENT_SLOWDOWN);
    }

    @GameTest(template = "empty", batch = "staff_ember", timeoutTicks = 60)
    public static void theStaffOfEmber(GameTestHelper helper) {
        staff(helper, Vein.EMBER, null);
    }

    @GameTest(template = "empty", batch = "staff_frost", timeoutTicks = 60)
    public static void theStaffOfFrost(GameTestHelper helper) {
        staff(helper, Vein.FROST, MobEffects.MOVEMENT_SLOWDOWN);
    }

    @GameTest(template = "empty", batch = "staff_storm", timeoutTicks = 60)
    public static void theStaffOfStorm(GameTestHelper helper) {
        staff(helper, Vein.STORM, null);
    }

    @GameTest(template = "empty", batch = "staff_tide", timeoutTicks = 60)
    public static void theStaffOfTide(GameTestHelper helper) {
        staff(helper, Vein.TIDE, null);
    }

    @GameTest(template = "empty", batch = "staff_veil", timeoutTicks = 60)
    public static void theStaffOfVeil(GameTestHelper helper) {
        staff(helper, Vein.VEIL, MobEffects.WITHER);
    }

    @GameTest(template = "empty", batch = "staff_who")
    public static void onlyAWizardWithMana(GameTestHelper helper) {
        CrystalStaff staff = MagiCrystals.STAFFS.get(Vein.FROST).get();
        ServerPlayer other = join(helper);
        other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(staff));
        equal(helper, InteractionResult.FAIL, staff.use(helper.getLevel(), other, InteractionHand.MAIN_HAND).getResult(), "who is no wizard");
        ServerPlayer player = wizard(helper, Wood.OAK);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(staff));
        Reserves.set(player, Wizard.MANA, Wizard.MANA, 3);
        equal(helper, InteractionResult.FAIL, staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult(), "without mana");
        near(helper, 3, Reserves.get(player, Wizard.MANA).orElseThrow().value(), "the mana stays");
        equal(helper, List.of(), helper.getLevel().getEntitiesOfClass(CrystalBolt.class, player.getBoundingBox().inflate(20)), "nothing was shot");
        helper.succeed();
    }

    private static void wear(ServerPlayer player, Vein vein) {
        MagiCrystals.ARMORS.get(vein).forEach((type, piece) -> player.setItemSlot(type.getSlot(), new ItemStack(piece.get())));
    }

    @GameTest(template = "empty", batch = "crystal_armor")
    public static void eachArmorHelpsItsSchool(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.BIRCH);
        double recovers = Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA);
        wear(player, Vein.EMBER);
        equal(helper, 15, MagiCrystals.ARMORS.get(Vein.EMBER).values().stream().mapToInt(one -> one.get().getDefense()).sum(), "protects as iron");
        near(helper, 8, Modifiers.of(player).apply(Stat.COST, 10, Spells.FIRE), "fire");
        near(helper, 10, Modifiers.of(player).apply(Stat.COST, 10, Spells.LEVITATE), "another spell");
        near(helper, 6.4, MagiCrystals.STAFFS.get(Vein.EMBER).get().cost(player), "its staff");
        near(helper, 8, MagiCrystals.STAFFS.get(Vein.FROST).get().cost(player), "another staff");
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        near(helper, 8.5, Modifiers.of(player).apply(Stat.COST, 10, Spells.FIRE), "three pieces");
        wear(player, Vein.TIDE);
        double breath = Reserves.get(player, Wizard.MANA).orElseThrow().value();
        Powers.use(player, Spells.BREATHING);
        near(helper, breath - 16, Reserves.get(player, Wizard.MANA).orElseThrow().value(), "breathing costs less");
        wear(player, Vein.STORM);
        near(helper, 12, Modifiers.of(player).apply(Stat.RANGE, 10, Vein.STORM.school()), "lightning");
        wear(player, Vein.SAP);
        near(helper, recovers * 1.2, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA), "sap");
        Combat.fight(player);
        near(helper, recovers, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA), "sap in a fight");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theToolsOfEachCrystalAreCommonOnes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Item none = Items.AIR;
        Item stick = Items.STICK;
        for (Vein vein : Vein.values()) {
            Item gem = MagiCrystals.POLISHED.get(vein).get();
            Map<String, ItemStack> made = Map.of("sword", make(helper, player, gem, none, none, gem, none, none, stick),
                    "pickaxe", make(helper, player, gem, gem, gem, none, stick, none, none, stick),
                    "axe", make(helper, player, gem, gem, none, gem, stick, none, none, stick),
                    "shovel", make(helper, player, gem, none, none, stick, none, none, stick),
                    "hoe", make(helper, player, gem, gem, none, none, stick, none, none, stick));
            Map<String, Double> hits = Map.of("sword", 5.5, "pickaxe", 3.5, "axe", 8.0, "shovel", 4.0, "hoe", 0.5);
            made.forEach((name, tool) -> {
                equal(helper, Magi.id("crystal_" + vein.id() + "_" + name), ForgeRegistries.ITEMS.getKey(tool.getItem()), "the recipe");
                equal(helper, 500, tool.getMaxDamage(), vein + " " + name + " lasts");
                near(helper, hits.get(name), tool.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE).stream()
                        .mapToDouble(AttributeModifier::getAmount).sum(), vein + " " + name + " hits");
                helper.assertTrue(tool.is(ItemTags.create(new ResourceLocation(name + "s"))), vein + " " + name + " is not one of them");
                helper.assertTrue(tool.getItem().isValidRepairItem(tool, new ItemStack(gem)), vein + " mends its " + name);
                helper.assertTrue(!tool.getItem().isValidRepairItem(tool, new ItemStack(Items.DIAMOND)), "a diamond does not");
            });
            ItemStack pickaxe = made.get("pickaxe");
            helper.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.DIAMOND_ORE.defaultBlockState()), vein + " takes diamonds");
            helper.assertTrue(!pickaxe.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), vein + " takes obsidian");
            near(helper, 7, pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()), vein + " digs");

            Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 2, 1);
            made.get("sword").hurtEnemy(husk, player);
            helper.assertTrue(husk.getActiveEffects().isEmpty() && !husk.isOnFire(), vein + " only cuts");
            husk.discard();
        }
        helper.succeed();
    }

    // The woods.

    @GameTest(template = "empty")
    public static void theWoodsAreWorked(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        for (Timber timber : Timber.values()) {
            MagiWoods.Set set = MagiWoods.SETS.get(timber);
            ItemStack planks = make(helper, player, set.log().get());
            helper.assertTrue(planks.is(set.planks().get().asItem()) && planks.getCount() == 4, timber + " planks: " + planks);
            equal(helper, Items.CRAFTING_TABLE, make(helper, player, set.planks().get(), set.planks().get(), Items.AIR, set.planks().get(), set.planks().get()).getItem(), "a table");
            BlockState log = set.log().get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
            helper.setBlock(new BlockPos(0, 1, 0), log);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
            BlockPos at = helper.absolutePos(new BlockPos(0, 1, 0));
            var context = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter(), Direction.UP, at, false));
            player.getMainHandItem().useOn(context);
            equal(helper, set.strippedLog().get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X), helper.getBlockState(new BlockPos(0, 1, 0)), "stripped");
            equal(helper, set.strippedWood().get().defaultBlockState(), set.wood().get().defaultBlockState().getToolModifiedState(context, ToolActions.AXE_STRIP, true), "the wood");
            helper.assertTrue(log.isFlammable(helper.getLevel(), at, Direction.UP), "it burns");
            helper.assertTrue(set.planks().get().defaultBlockState().getFireSpreadSpeed(helper.getLevel(), at, Direction.UP) == 20
                    || set.planks().get().defaultBlockState().getFlammability(helper.getLevel(), at, Direction.UP) == 20, "the planks burn");
        }
        helper.setBlock(new BlockPos(0, 1, 0), Blocks.AIR);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trees")
    public static void theSaplingsGrow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Timber timber : Timber.values()) {
            if (timber == Timber.COCONUT || !timber.isTree()) {
                // Its palm has no common log nor leaves: it is in ReefGameTests. That of the ship does not grow.
                continue;
            }
            MagiWoods.Set set = MagiWoods.SETS.get(timber);
            BlockPos ground = BlockPos.containing(at(helper, timber.ordinal() * 40, 40));
            BlockPos.betweenClosed(ground.offset(-2, 0, -2), ground.offset(2, 0, 2)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState()));
            boolean grew = false;
            for (int tries = 0; tries < 40 && !grew; tries++) {
                level.setBlockAndUpdate(ground.above(), set.sapling().get().defaultBlockState());
                set.sapling().get().growAtNight(level, ground.above(), level.getBlockState(ground.above()));
                BlockState grown = level.getBlockState(ground.above());
                if (grown.is(set.sapling().get())) {
                    set.sapling().get().growAtNight(level, ground.above(), grown);
                }
                grew = !level.getBlockState(ground.above()).is(set.sapling().get());
            }
            helper.assertTrue(grew, "the tree of " + timber);
            AABB box = new AABB(ground).inflate(12, 24, 12);
            long logs = level.getBlockStates(box).filter(state -> state.is(BlockTags.LOGS)).count();
            long leaves = level.getBlockStates(box).filter(state -> state.is(set.leaves().get())).count();
            helper.assertTrue(logs >= 5 && leaves >= 20, timber + ": " + logs + " logs, " + leaves + " leaves");
            BlockPos.betweenClosedStream(box).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16));
        }
        level.getEntitiesOfClass(ItemEntity.class, new AABB(BlockPos.containing(at(helper, 40, 40))).inflate(80)).forEach(Entity::discard);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theWillowBleeds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos pos = new BlockPos(0, 1, 0);
        BlockPos at = helper.absolutePos(pos);
        helper.setBlock(pos, MagiWoods.BLOOD_WILLOW_LOG_SAP.get().defaultBlockState());
        click(helper, player, pos, Direction.NORTH);
        BlockState dry = helper.getBlockState(pos);
        helper.assertTrue(dry.getBlock() instanceof BleedingLogBlock && dry.getValue(BleedingLogBlock.TAPPED), "tapped: " + dry);
        AABB around = new AABB(at).inflate(3);
        var sap = level.getEntitiesOfClass(ItemEntity.class, around, one -> one.getItem().is(MagiWoods.BLOODY_SAP.get()));
        equal(helper, 1, sap.size(), "the sap");
        sap.forEach(Entity::discard);
        ((BleedingLogBlock) dry.getBlock()).fill(dry, level, at);
        helper.assertTrue(helper.getBlockState(pos).is(MagiWoods.BLOOD_WILLOW_LOG_SAP.get()), "it is full again");
        helper.setBlock(pos, Blocks.AIR);
        helper.succeed();
    }

    // The wands. That of the gloom wood is in GloomGameTests.

    @GameTest(template = "empty", batch = "wood_fairy")
    public static void theFairyWoodBreaksNoBones(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        player.causeFallDamage(12, 1, player.damageSources().fall());
        float hurt = player.getHealth();
        helper.assertTrue(hurt < player.getMaxHealth(), "with oak it hurts");
        hold(player, Wood.FAIRY);
        player.invulnerableTime = 0;
        player.causeFallDamage(12, 1, player.damageSources().fall());
        near(helper, hurt, player.getHealth(), "with fairy it does not");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wood_ancient", timeoutTicks = 120)
    public static void theAncientWoodThrowsFar(GameTestHelper helper) {
        double[] oak = {0};
        thrown(helper, Wood.OAK, far -> {
            oak[0] = far;
            thrown(helper, Wood.ANCIENT, farther -> {
                helper.assertTrue(farther > oak[0] * 3 && farther > 3, "oak " + oak[0] + ", ancient " + farther);
                helper.succeed();
            });
        });
    }

    private static void thrown(GameTestHelper helper, Wood wand, DoubleConsumer then) {
        ServerPlayer player = wizard(helper, wand);
        Husk husk = mob(helper, EntityType.HUSK, 0, 5);
        double from = husk.getZ();
        Powers.use(player, Spells.FIRE);
        helper.runAfterDelay(35, () -> {
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), "it was hit");
            double far = husk.getZ() - from;
            husk.discard();
            then.accept(far);
        });
    }

    @GameTest(template = "empty", batch = "wood_blood", timeoutTicks = 60)
    public static void theBloodWillowDrinks(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        player.getFoodData().setFoodLevel(10);
        player.setHealth(8);
        Husk first = mob(helper, EntityType.HUSK, 0, 3);
        Powers.use(player, Spells.REPULSE);
        first.discard();
        near(helper, 8, player.getHealth(), "with oak");
        ServerPlayer other = wizard(helper, Wood.BLOOD_WILLOW);
        other.getFoodData().setFoodLevel(10);
        other.setHealth(8);
        Husk husk = mob(helper, EntityType.HUSK, 0, 4);
        Powers.use(other, Spells.FIRE);
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), "it was hit");
            helper.assertTrue(other.getHealth() >= 9 && other.getHealth() <= 10, "with blood willow: " + other.getHealth());
            husk.discard();
            helper.succeed();
        });
    }

    // The plants.

    @GameTest(template = "empty")
    public static void thePlantsKnowTheirGrounds(GameTestHelper helper) {
        Map<Block, Block> likes = Map.of(MagiPlants.BLUEBELL.get(), Blocks.GRASS_BLOCK, MagiPlants.FROST_FLOWER.get(), Blocks.SNOW_BLOCK, MagiPlants.SALT_CACTUS.get(), Blocks.SAND,
                MagiPlants.ACID_FUNGUS.get(), Blocks.WARPED_NYLIUM, MagiPlants.SOUL_EMBER.get(), Blocks.SOUL_SOIL, MagiPlants.THUNDER_HERB.get(), Blocks.STONE,
                MagiPlants.FAIRY_ORCHID.get(), Blocks.GRASS_BLOCK, MagiPlants.CLOVER_PATCH.get(), Blocks.GRASS_BLOCK, MagiPlants.FOXGLOVE.get(), Blocks.PODZOL);
        BlockPos ground = new BlockPos(0, 1, 0);
        likes.forEach((plant, liked) -> {
            helper.setBlock(ground, liked);
            helper.assertTrue(plant.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(ground.above())), plant + " on " + liked);
            helper.setBlock(ground, Blocks.OAK_PLANKS);
            helper.assertTrue(!plant.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(ground.above())), plant + " on planks");
        });
        helper.setBlock(ground, Blocks.AIR);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theFruitRipensAndIsTaken(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos pos = new BlockPos(0, 1, 0);
        BlockPos at = helper.absolutePos(pos);
        helper.setBlock(pos.above(), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        helper.setBlock(pos, MagiPlants.FOREST_FRUIT.get());
        equal(helper, InteractionResult.PASS, click(helper, player, pos, Direction.NORTH), "it is not ripe");
        for (int night = 0; night < 3; night++) {
            MagiPlants.FOREST_FRUIT.get().growAtNight(level, at, level.getBlockState(at));
        }
        equal(helper, ForestFruitBlock.RIPE, helper.getBlockState(pos).getValue(ForestFruitBlock.AGE), "ripe");
        click(helper, player, pos, Direction.NORTH);
        equal(helper, 0, helper.getBlockState(pos).getValue(ForestFruitBlock.AGE), "a flower again");
        var fruits = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3), one -> one.getItem().is(MagiPlants.FOREST_FRUIT_ITEM.get()));
        helper.assertTrue(!fruits.isEmpty(), "the fruit");
        fruits.forEach(Entity::discard);
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.assertTrue(helper.getBlockState(pos).isAir(), "it needs the leaves");
        player.getFoodData().setFoodLevel(10);
        helper.assertTrue(new ItemStack(MagiPlants.FOREST_FRUIT_ITEM.get()).isEdible(), "it is eaten");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void whatHangsAndWhatStands(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos top = BlockPos.containing(at(helper, 0, 0)).above(10);
        level.setBlockAndUpdate(top, Blocks.OAK_PLANKS.defaultBlockState());
        HangingPlantBlock vine = MagiPlants.MIST_VINE.get();
        level.setBlockAndUpdate(top.below(), vine.defaultBlockState());
        for (int night = 1; night < 9; night++) {
            BlockPos.betweenClosedStream(top.below(8), top.below()).map(BlockPos::immutable).filter(one -> level.getBlockState(one).is(vine) && level.getBlockState(one).getValue(HangingPlantBlock.TIP))
                    .findFirst().ifPresent(tip -> vine.growAtNight(level, tip, level.getBlockState(tip)));
        }
        equal(helper, (long) HangingPlantBlock.LONGEST, BlockPos.betweenClosedStream(top.below(8), top).filter(one -> level.getBlockState(one).is(vine)).count(), "how long");
        level.setBlockAndUpdate(top, Blocks.AIR.defaultBlockState());
        equal(helper, 0L, BlockPos.betweenClosedStream(top.below(8), top).filter(one -> level.getBlockState(one).is(vine)).count(), "all fall");

        MailReedBlock reed = MagiPlants.MAIL_REED.get();
        level.setBlockAndUpdate(top, Blocks.SAND.defaultBlockState());
        level.setBlockAndUpdate(top.below(), Blocks.STONE.defaultBlockState());
        helper.assertTrue(!reed.defaultBlockState().canSurvive(level, top.above()), "without water");
        level.setBlock(top.east(), Blocks.WATER.defaultBlockState(), 2);
        level.setBlockAndUpdate(top.above(), reed.defaultBlockState());
        for (int night = 1; night < 6; night++) {
            for (int up = 1; up <= 4; up++) {
                if (level.getBlockState(top.above(up)).is(reed)) {
                    reed.growAtNight(level, top.above(up), level.getBlockState(top.above(up)));
                }
            }
        }
        equal(helper, (long) MailReedBlock.TALLEST, BlockPos.betweenClosedStream(top, top.above(6)).filter(one -> level.getBlockState(one).is(reed)).count(), "how tall");
        BlockPos.betweenClosedStream(top.offset(-1, -1, -1), top.offset(8, 6, 8)).forEach(one -> level.setBlock(one, Blocks.AIR.defaultBlockState(), 2 | 16));
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "weather")
    public static void theThunderHerbWantsRain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockState herb = MagiPlants.THUNDER_HERB.get().defaultBlockState();
        level.setWeatherParameters(6000, 0, false, false);
        level.getLevelData().setRaining(false);
        equal(helper, List.of(), drops(helper, herb, ItemStack.EMPTY), "with a clear sky");
        level.setWeatherParameters(0, 6000, true, false);
        level.setRainLevel(1);
        equal(helper, List.of(MagiPlants.THUNDER_HERB.get().asItem()), drops(helper, herb, ItemStack.EMPTY), "in the rain");
        level.setWeatherParameters(6000, 0, false, false);
        level.setRainLevel(0);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "lotus")
    public static void theLotusOpensAtNight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, Blocks.SAND);
        helper.setBlock(pos.above(), MagiPlants.ABYSS_LOTUS.get());
        BlockPos at = helper.absolutePos(pos.above());
        for (long now : new long[] {18000, 6000}) {
            level.setDayTime(now);
            level.updateSkyBrightness();
            level.getBlockState(at).randomTick(level, at, level.random);
            equal(helper, now == 18000, level.getBlockState(at).getValue(AbyssLotusBlock.OPEN), "open at " + now);
        }
        level.setDayTime(time);
        level.updateSkyBrightness();
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.succeed();
    }

    // The craft.

    @GameTest(template = "empty")
    public static void theMortarGrindsAndStays(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Map<Item, ItemStack> ground = new LinkedHashMap<>();
        for (Vein vein : Vein.values()) {
            ground.put(MagiCrystals.RAW.get(vein).get(), new ItemStack(MagiCrystals.DUSTS.get(vein).get()));
        }
        ground.put(MagiItems.PRECIOUS_STONE.get(), new ItemStack(MagiCrystals.PRECIOUS_SHARD.get(), 4));
        ground.put(Items.GOLD_NUGGET, new ItemStack(MagiCraft.GOLD_DUST.get()));
        ground.put(MagiItems.UNICORN_HORN.get(), new ItemStack(MagiCraft.HORN_DUST.get()));
        ground.forEach((from, to) -> {
            TransientCraftingContainer table = table(player, MagiCraft.MORTAR.get(), from);
            CraftingRecipe recipe = recipe(helper, table);
            ItemStack made = recipe.assemble(table, helper.getLevel().registryAccess());
            helper.assertTrue(ItemStack.matches(to, made), from + " gives " + made);
            helper.assertTrue(recipe.getRemainingItems(table).get(0).is(MagiCraft.MORTAR.get()), "the mortar stays");
            helper.assertTrue(recipe.getRemainingItems(table).get(1).isEmpty(), from + " does not");
        });
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theFlasks(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack left = new ItemStack(MagiCraft.TIDE_FLASK.get()).finishUsingItem(helper.getLevel(), player);
        equal(helper, Items.GLASS_BOTTLE, left.getItem(), "the bottle");
        equal(helper, 200, player.getEffect(MobEffects.WATER_BREATHING).getDuration(), "ten seconds");
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 400));
        player.setHealth(2);
        new ItemStack(MagiCraft.HORN_FLASK.get()).finishUsingItem(helper.getLevel(), player);
        near(helper, player.getMaxHealth(), player.getHealth(), "the whole life");
        helper.assertTrue(player.getActiveEffects().isEmpty(), "no effect");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "slime_flask")
    public static void theSlimeGivesOneElixirADay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ElixirSlime slime = mob(helper, MagiEntities.ELIXIR_SLIME.get(), 0, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 3));
        player.interactOn(slime, InteractionHand.MAIN_HAND);
        equal(helper, 0, player.getInventory().countItem(MagiCraft.ELIXIR_FLASK.get()), "without a hoe");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_HOE));
        player.interactOn(slime, InteractionHand.MAIN_HAND);
        player.interactOn(slime, InteractionHand.MAIN_HAND);
        equal(helper, 1, player.getInventory().countItem(MagiCraft.ELIXIR_FLASK.get()), "one a day");
        equal(helper, 2, player.getMainHandItem().getCount(), "the bottles");
        equal(helper, 1, player.getOffhandItem().getDamageValue(), "the hoe wears");
        helper.assertTrue(slime.isAlive() && slime.getTarget() == null, "it does not mind");
        slime.discard();
        helper.succeed();
    }

    private static BlockPos fire(GameTestHelper helper, ServerPlayer player, FireColor color) {
        BlockPos at = BlockPos.containing(at(helper, 2, 0));
        helper.getLevel().setBlockAndUpdate(at, MagiCraft.CAMPFIRES.get(color).get().defaultBlockState());
        return at;
    }

    @GameTest(template = "empty", batch = "fire_dye")
    public static void aDyeChangesTheFire(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = helper.getLevel();
        BlockPos at = BlockPos.containing(at(helper, 2, 0));
        level.setBlockAndUpdate(at, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.FACING, Direction.EAST));
        BlockHitResult hit = new BlockHitResult(at.getCenter(), Direction.UP, at, false);
        Map<Item, Block> dyes = new LinkedHashMap<>();
        MagiCraft.CAMPFIRES.forEach((color, fire) -> dyes.put(DyeItem.byColor(color.dye()), fire.get()));
        dyes.put(Items.ORANGE_DYE, Blocks.CAMPFIRE);
        dyes.forEach((dye, fire) -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(dye, 2));
            player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
            BlockState state = level.getBlockState(at);
            helper.assertTrue(state.is(fire) && state.getValue(CampfireBlock.FACING) == Direction.EAST && state.getValue(CampfireBlock.LIT), dye + ": " + state);
            equal(helper, 1, player.getMainHandItem().getCount(), "one dye");
        });
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fire_light", timeoutTicks = 200)
    public static void whatTheFiresDo(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.BIRCH);
        ServerLevel level = helper.getLevel();
        double before = Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA);
        BlockPos at = fire(helper, player, FireColor.WHITE);
        near(helper, before * 2, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA), "white");
        level.setBlockAndUpdate(at, level.getBlockState(at).setValue(CampfireBlock.LIT, false));
        near(helper, before, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA), "white and out");
        level.setBlockAndUpdate(at, level.getBlockState(at).setValue(CampfireBlock.LIT, true));
        put(helper, player, 12);
        near(helper, before, Modifiers.of(player).apply(Stat.RESERVE_RECOVERY, 10, Wizard.MANA), "far from white");
        put(helper, player, 0);
        fire(helper, player, FireColor.RED);
        helper.assertTrue(!ColorFires.isLit(level, player.position(), FireColor.WHITE), "the white one is gone");
        player.getFoodData().setFoodLevel(10);
        player.setHealth(10);
        helper.runAfterDelay(130, () -> {
            helper.assertTrue(player.getHealth() >= 12 && player.getHealth() <= 13, "red: " + player.getHealth());
            level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            helper.assertTrue(!ColorFires.isLit(level, player.position(), FireColor.RED), "no fire is left");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "fire_black", timeoutTicks = 400)
    public static void noGhostGrabsInTheBlackLight(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        BlockPos at = fire(helper, player, FireColor.BLACK);
        Ghost ghost = MagiEntities.LOST_GHOST.get().create(helper.getLevel());
        Vec3 from = at(helper, 0, 2);
        ghost.moveTo(from.x, from.y, from.z, 180, 0);
        ghost.setPersistenceRequired();
        helper.getLevel().addFreshEntity(ghost);
        float life = player.getHealth();
        helper.onEachTick(() -> {
            if (player.isAlive()) {
                player.doTick();
                ghost.setTarget(player);
            }
        });
        helper.runAfterDelay(160, () -> {
            near(helper, life, player.getHealth(), "in the black light");
            helper.getLevel().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        });
        helper.runAfterDelay(170, () -> helper.succeedWhen(() -> {
            helper.assertTrue(player.getHealth() < life, "without it");
            ghost.discard();
        }));
    }

    @GameTest(template = "empty", batch = "fire_green", timeoutTicks = 200)
    public static void theGreenFireGrowsOncePerNight(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        level.setDayTime(18000);
        level.updateSkyBrightness();
        BlockPos at = fire(helper, player, FireColor.GREEN);
        BlockPos leaves = at.offset(3, 3, 0);
        level.setBlockAndUpdate(leaves, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        level.setBlockAndUpdate(leaves.below(), MagiPlants.FOREST_FRUIT.get().defaultBlockState());
        helper.runAfterDelay(100, () -> {
            equal(helper, 1, level.getBlockState(leaves.below()).getValue(ForestFruitBlock.AGE), "one stage in one night");
            level.setBlockAndUpdate(leaves.below(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(leaves, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            level.setDayTime(time);
            level.updateSkyBrightness();
            helper.succeed();
        });
    }

    /** Half of the 600 ticks of the game. */
    @GameTest(template = "empty", batch = "fire_blue", timeoutTicks = 400)
    public static void theBlueFireCooksInHalfTheTime(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = helper.getLevel();
        BlockPos at = fire(helper, player, FireColor.BLUE);
        CampfireBlockEntity fire = (CampfireBlockEntity) level.getBlockEntity(at);
        helper.assertTrue(fire.placeFood(player, new ItemStack(Items.BEEF), 600), "the meat");
        helper.runAfterDelay(290, () -> helper.assertTrue(!fire.getItems().get(0).isEmpty(), "not yet"));
        helper.runAfterDelay(305, () -> {
            helper.assertTrue(fire.getItems().get(0).isEmpty(), "it is done");
            var meat = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(4, 250, 4), one -> one.getItem().is(Items.COOKED_BEEF));
            equal(helper, 1, meat.size(), "the meat");
            meat.forEach(Entity::discard);
            level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            helper.succeed();
        });
    }

    // The world.

    /** Each vein in a cube of its stone. What grows is looked for in the world itself, by the test of the client. */
    @GameTest(template = "empty", batch = "veins")
    public static void theVeinsAreMade(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var features = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        BlockPos middle = BlockPos.containing(at(helper, 30, -30));
        List<String> names = new ArrayList<>(Arrays.stream(Vein.values()).map(vein -> "crystal_ore_" + vein.id()).toList());
        names.add("jet_ore");
        for (String name : names) {
            Block ore = ForgeRegistries.BLOCKS.getValue(Magi.id(name));
            List<Block> stones = name.endsWith("ember") ? List.of(Blocks.BASALT) : List.of(Blocks.STONE, Blocks.DEEPSLATE);
            for (Block stone : stones) {
                BlockPos.betweenClosedStream(middle.offset(-8, -8, -8), middle.offset(8, 8, 8)).forEach(pos -> level.setBlock(pos, stone.defaultBlockState(), 2 | 16));
                Block made = stone == Blocks.DEEPSLATE ? ForgeRegistries.BLOCKS.getValue(Magi.id("deepslate_" + name)) : ore;
                for (int tries = 0; tries < 10; tries++) {
                    features.getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, Magi.id(name))).place(level, level.getChunkSource().getGenerator(), level.random, middle);
                }
                long all = BlockPos.betweenClosedStream(middle.offset(-8, -8, -8), middle.offset(8, 8, 8)).filter(pos -> level.getBlockState(pos).is(made)).count();
                helper.assertTrue(all > 5, name + " in " + stone + ": " + all);
            }
        }
        BlockPos.betweenClosedStream(middle.offset(-8, -8, -8), middle.offset(8, 8, 8)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16));
        helper.succeed();
    }
}
