package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.at;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.equal;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.join;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.mob;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.near;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.put;
import static io.github.minecraftwithai.magi.testmod.TestPlayers.wizard;

import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiCrystals;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.MagiTriangle;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.Homecomings;
import io.github.minecraftwithai.magi.creature.dragon.DragonKind;
import io.github.minecraftwithai.magi.creature.dragon.ElementDragon;
import io.github.minecraftwithai.magi.creature.sea.MotherOfTides;
import io.github.minecraftwithai.magi.creature.sea.ReefMermaid;
import io.github.minecraftwithai.magi.crystal.Vein;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.triangle.AbyssalArmor;
import io.github.minecraftwithai.magi.triangle.AbyssalEffects;
import io.github.minecraftwithai.magi.triangle.OfferingStoneBlock;
import io.github.minecraftwithai.magi.triangle.SeaPieceBlock;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.world.Currents;
import io.github.minecraftwithai.magi.world.Lands;
import io.github.minecraftwithai.magi.world.trench.TrenchStructure;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** What is made of the abyssal crystal, and who lives under the trench. How it looks is in the parts {@code abyss} and {@code triangle} of the client. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class TriangleGameTests {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int DAY = 24000;

    private TriangleGameTests() {
    }

    private static ItemStack craft(ServerPlayer player, ItemStack... grid) {
        TransientCraftingContainer table = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i = 0; i < grid.length; i++) {
            table.setItem(i, grid[i]);
        }
        return player.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, player.level())
                .map(found -> found.assemble(table, player.level().registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack craft(ServerPlayer player, Item... grid) {
        return craft(player, Stream.of(grid).map(ItemStack::new).toArray(ItemStack[]::new));
    }

    private static int dropped(ServerLevel level, Vec3 near, Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(near, near).inflate(12), one -> one.getItem().is(item)).stream().mapToInt(one -> one.getItem().getCount()).sum();
    }

    private static void sweep(ServerLevel level, Vec3 near) {
        level.getEntities((Entity) null, new AABB(near, near).inflate(24), one -> !(one instanceof ServerPlayer)).forEach(Entity::discard);
    }

    private static void wear(ServerPlayer player, int pieces) {
        int i = 0;
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            player.setItemSlot(type.getSlot(), i++ < pieces ? new ItemStack(MagiTriangle.ARMOR.get(type).get()) : ItemStack.EMPTY);
        }
    }

    /** On all its sides, in the water or out of it, and from the smallest to the one that gives shards. */
    @GameTest(template = "empty")
    public static void theCrystalGrows(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = BlockPos.containing(at(helper, 0, 24));
        BlockState mother = MagiTriangle.BUDDING_ABYSSAL_CRYSTAL.get().defaultBlockState();
        level.setBlock(pos, mother, QUIET);
        for (Direction side : Direction.values()) {
            for (var size : List.of(MagiTriangle.SMALL_ABYSSAL_BUD, MagiTriangle.MEDIUM_ABYSSAL_BUD, MagiTriangle.LARGE_ABYSSAL_BUD, MagiTriangle.ABYSSAL_CLUSTER)) {
                helper.assertTrue(MagiTriangle.BUDDING_ABYSSAL_CRYSTAL.get().grow(level, pos, side), "it grows to " + side);
                BlockState grown = level.getBlockState(pos.relative(side));
                helper.assertTrue(grown.is(size.get()) && grown.getValue(AmethystClusterBlock.FACING) == side, side + ": " + grown);
            }
            helper.assertTrue(!MagiTriangle.BUDDING_ABYSSAL_CRYSTAL.get().grow(level, pos, side), "it is grown");
            BlockState cluster = level.getBlockState(pos.relative(side));
            equal(helper, true, Block.getDrops(cluster, level, pos.relative(side), null, null, new ItemStack(Items.IRON_PICKAXE)).stream()
                    .anyMatch(stack -> stack.is(MagiTriangle.ABYSSAL_SHARD.get()) && stack.getCount() == 4), "its shards");
        }
        equal(helper, List.of(), Block.getDrops(mother, level, pos, null, null, new ItemStack(Items.NETHERITE_PICKAXE)), "the mother crystal is not taken");
        BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).forEach(one -> level.setBlock(one, Blocks.AIR.defaultBlockState(), QUIET));
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theGemIsMadeIntoTools(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Item shard = MagiTriangle.ABYSSAL_SHARD.get();
        Item gem = MagiTriangle.ABYSSAL_GEM.get();
        Item handle = MagiCrystals.REINFORCED_HANDLE.get();
        Item no = Items.AIR;
        equal(helper, gem, craft(player, no, shard, no, Items.AMETHYST_SHARD, Items.DIAMOND, Items.AMETHYST_SHARD, no, shard, no).getItem(), "the gem");
        ItemStack pickaxe = craft(player, gem, gem, gem, no, handle, no, no, handle, no);
        equal(helper, Magi.id("abyssal_pickaxe"), net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(pickaxe.getItem()), "the pickaxe");
        equal(helper, Items.NETHERITE_PICKAXE.getMaxDamage(), pickaxe.getMaxDamage(), "it lasts as the netherite");
        equal(helper, new ItemStack(Items.DIAMOND_PICKAXE).getDestroySpeed(Blocks.STONE.defaultBlockState()), pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()), "as fast as the diamond");
        helper.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), "obsidian");
        int defense = 0;
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            AbyssalArmor piece = MagiTriangle.ARMOR.get(type).get();
            defense += piece.getDefense();
            equal(helper, ((ArmorItem) (type == ArmorItem.Type.HELMET ? Items.NETHERITE_HELMET : type == ArmorItem.Type.CHESTPLATE ? Items.NETHERITE_CHESTPLATE
                    : type == ArmorItem.Type.LEGGINGS ? Items.NETHERITE_LEGGINGS : Items.NETHERITE_BOOTS)).getMaxDamage(), new ItemStack(piece).getMaxDamage(), type + " lasts");
        }
        equal(helper, 20, defense, "the defense of the diamond");
        ItemStack helmet = craft(player, gem, gem, gem, gem, no, gem);
        helper.assertTrue(helmet.is(MagiTriangle.ARMOR.get(ArmorItem.Type.HELMET).get()), "the helmet: " + helmet);
        ItemStack visor = craft(player, shard, Items.GLASS, shard, Items.GLASS, no, Items.GLASS);
        helper.assertTrue(visor.is(MagiTriangle.ABYSSAL_VISOR.get()), "the visor: " + visor);
        helmet.enchant(Enchantments.RESPIRATION, 3);
        helmet.setDamageValue(70);
        ItemStack both = craft(player, visor, ItemStack.EMPTY, ItemStack.EMPTY, helmet);
        helper.assertTrue(both.is(MagiTriangle.HELMET_WITH_VISOR.get()), "one on the other: " + both);
        equal(helper, 3, EnchantmentHelper.getTagEnchantmentLevel(Enchantments.RESPIRATION, both), "its enchantment");
        equal(helper, 70, both.getDamageValue(), "its damage");
        equal(helper, MagiTriangle.LONG_BREATH_FLASK.get(), craft(player, MagiReef.SHELL_FLASK.get(), MagiReef.SEA_TEAR.get()).getItem(), "the flask");
        Item planks = MagiWoods.SETS.get(Timber.SHIPWRECK).planks().get().asItem();
        for (Item[] grid : List.of(new Item[] {planks, Items.MAP, no, planks, planks}, new Item[] {Items.STRING, no, Items.STRING, Items.WHITE_WOOL, Items.WHITE_WOOL, Items.WHITE_WOOL})) {
            helper.assertTrue(!craft(player, grid).isEmpty(), "what is in the ship can be made: " + List.of(grid));
        }
        helper.succeed();
    }

    /** With the four pieces, all breaks in the water as out of it. */
    @GameTest(template = "empty", batch = "abyssal_water")
    public static void theArmorDigsInTheWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos pos = player.blockPosition();
        BlockState stone = Blocks.STONE.defaultBlockState();
        player.setItemInHand(HAND, new ItemStack(Items.IRON_PICKAXE));
        player.setOnGround(true);
        float dry = player.getDigSpeed(stone, pos);
        BlockPos.betweenClosed(pos, pos.above(2)).forEach(one -> level.setBlock(one, Blocks.WATER.defaultBlockState(), QUIET));
        for (int i = 0; i < 3; i++) {
            player.baseTick();
        }
        helper.assertTrue(player.isInWater() && player.isUnderWater(), "in the water");
        for (boolean ground : new boolean[] {true, false}) {
            player.setOnGround(ground);
            wear(player, 3);
            near(helper, dry / (ground ? 5 : 25), player.getDigSpeed(stone, pos), "with three pieces it is slow");
            wear(player, 4);
            near(helper, dry, player.getDigSpeed(stone, pos), "with the four it is as out of the water");
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MagiTriangle.HELMET_WITH_VISOR.get()));
            near(helper, dry, player.getDigSpeed(stone, pos), "and also with the visor");
            player.getItemBySlot(EquipmentSlot.HEAD).enchant(Enchantments.AQUA_AFFINITY, 1);
            near(helper, dry, player.getDigSpeed(stone, pos), "the enchantment does not add to it");
        }
        BlockPos.betweenClosed(pos, pos.above(2)).forEach(one -> level.setBlock(one, Blocks.AIR.defaultBlockState(), QUIET));
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theVisorSeesInTheDark(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MagiTriangle.ARMOR.get(ArmorItem.Type.HELMET).get()));
        player.doTick();
        helper.assertTrue(!player.hasEffect(MobEffects.NIGHT_VISION), "the helmet alone sees nothing");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MagiTriangle.HELMET_WITH_VISOR.get()));
        for (int i = 0; i < 700; i++) {
            player.doTick();
            helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION) && player.getEffect(MobEffects.NIGHT_VISION).getDuration() > 200, "it sees, and does not blink, at " + i);
        }
        AbyssalEffects.turnVisor(player);
        helper.assertTrue(AbyssalArmor.isVisorUp(player.getItemBySlot(EquipmentSlot.HEAD)) && !player.hasEffect(MobEffects.NIGHT_VISION), "up, it is over");
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 3600));
        player.doTick();
        helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "that of a potion is left alone");
        AbyssalEffects.turnVisor(player);
        player.doTick();
        helper.assertTrue(player.getEffect(MobEffects.NIGHT_VISION).getDuration() > 3000, "and it is not made shorter");
        helper.succeed();
    }

    private static void use(ServerLevel level, ServerPlayer player, BlockPos pos) {
        level.getBlockState(pos).use(level, player, HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
    }

    @GameTest(template = "empty", batch = "days")
    public static void theStoneTakesTheOffering(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        sweep(level, player.position());
        BlockPos stone = BlockPos.containing(at(helper, 0, 2));
        level.setBlock(stone, MagiTriangle.OFFERING_STONE.get().defaultBlockState(), QUIET);
        Item lotus = MagiPlants.ABYSS_LOTUS.get().asItem();
        player.setItemInHand(HAND, new ItemStack(lotus, 3));
        use(level, player, stone);
        equal(helper, 3, player.getMainHandItem().getCount(), "with nobody near it is not taken");
        ElementDragon dragon = mob(helper, MagiEntities.WATER_DRAGON.get(), 0, 7);
        use(level, player, stone);
        helper.assertTrue(player.getMainHandItem().getCount() == 3 && !level.getBlockState(stone).getValue(OfferingStoneBlock.LIT), "the kelp is missing");
        player.getInventory().add(new ItemStack(Items.KELP, 4));
        use(level, player, stone);
        helper.assertTrue(level.getBlockState(stone).getValue(OfferingStoneBlock.LIT), "the stone is lit");
        equal(helper, 2, player.getMainHandItem().getCount(), "the lotus");
        equal(helper, 3, player.getInventory().countItem(Items.KELP), "the kelp");
        use(level, player, stone);
        equal(helper, 2, player.getMainHandItem().getCount(), "only one each day");
        for (int i = 0; i < 90; i++) {
            dragon.aiStep();
        }
        equal(helper, 1, dropped(level, dragon.position(), DragonKind.WATER.scale()), "its scale");
        MagiTriangle.OFFERING_STONE.get().tick(level.getBlockState(stone), level, stone, level.random);
        helper.assertTrue(!level.getBlockState(stone).getValue(OfferingStoneBlock.LIT), "another day, the stone is out");
        level.setBlock(stone, Blocks.AIR.defaultBlockState(), QUIET);
        sweep(level, player.position());
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "days")
    public static void theMotherOfTidesTakesCrystalAndKelp(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        sweep(level, player.position());
        MotherOfTides mother = mob(helper, MagiEntities.MOTHER_OF_TIDES.get(), 0, 5);
        player.setItemInHand(HAND, new ItemStack(MagiCrystals.POLISHED.get(Vein.TIDE).get(), 2));
        mother.interact(player, HAND);
        equal(helper, 2, player.getMainHandItem().getCount(), "the kelp is missing");
        player.getInventory().add(new ItemStack(Items.KELP, 2));
        mother.interact(player, HAND);
        for (int i = 0; i < 90; i++) {
            mother.aiStep();
        }
        equal(helper, 1, player.getMainHandItem().getCount(), "the crystal");
        equal(helper, 1, dropped(level, mother.position(), MagiItems.ROYAL_SCALE.get()), "her scale");
        helper.assertTrue(mother.isAlive() && mother.getTarget() == null, "she stays in peace");
        sweep(level, player.position());
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "abyssal_egg")
    public static void theEggStaysInTheNest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        BlockPos pos = BlockPos.containing(at(helper, 0, 2));
        for (DragonKind kind : DragonKind.values()) {
            BlockState egg = MagiTriangle.EGGS.get(kind).get().defaultBlockState();
            helper.assertTrue(egg.getDestroySpeed(level, pos) < 0 && egg.getBlock().getExplosionResistance() > 3000000, kind + " does not break");
            equal(helper, List.of(), Block.getDrops(egg, level, pos, null), "nothing of " + kind);
        }
        level.setBlock(pos, MagiTriangle.EGGS.get(DragonKind.WATER).get().defaultBlockState(), QUIET);
        ElementDragon water = mob(helper, MagiEntities.WATER_DRAGON.get(), 0, 9);
        ElementDragon fire = mob(helper, MagiEntities.FIRE_DRAGON.get(), 9, 9);
        level.getBlockState(pos).attack(level, pos, player);
        helper.assertTrue(water.getTarget() == player && fire.getTarget() == null, "it is after who touched its egg: " + water.getTarget() + ", " + fire.getTarget());
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET);
        sweep(level, player.position());
        helper.succeed();
    }

    /** Seven days later. But who takes the heart of a dragon leaves the nest empty. */
    @GameTest(template = "empty", batch = "homecoming")
    public static void theyComeBackToTheirNests(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        Homecomings homes = Homecomings.of(level);
        Item heart = MagiItems.WATER_DRAGON_HEART.get();
        BlockPos nest = BlockPos.containing(at(helper, 0, 5));
        for (var type : List.of(MagiEntities.WATER_DRAGON, MagiEntities.MOTHER_OF_TIDES, MagiEntities.TRENCH_LEVIATHAN)) {
            for (boolean byPlayer : new boolean[] {false, true}) {
                sweep(level, player.position());
                Guardian one = mob(helper, type.get(), 0, 5);
                one.nestsAt(nest);
                one.hurt(byPlayer ? level.damageSources().playerAttack(player) : level.damageSources().genericKill(), 100000);
                helper.assertTrue(one.isDeadOrDying(), type.getId() + " died");
                boolean returns = type != MagiEntities.WATER_DRAGON || !byPlayer;
                equal(helper, returns, homes.isExpected(nest), type.getId() + ", by a player " + byPlayer);
                if (type == MagiEntities.WATER_DRAGON) {
                    equal(helper, byPlayer, dropped(level, one.position(), heart) > 0, "its heart, by a player " + byPlayer);
                }
                one.discard();
                homes.bringBack(level, level.getGameTime() + Homecomings.AFTER - 1);
                equal(helper, returns, homes.isExpected(nest), "not before its day");
                homes.bringBack(level, level.getGameTime() + Homecomings.AFTER);
                List<? extends Guardian> back = level.getEntitiesOfClass(Guardian.class, new AABB(nest).inflate(4), who -> who.getType() == type.get());
                equal(helper, returns ? 1 : 0, back.size(), type.getId() + " is back");
                helper.assertTrue(back.stream().allMatch(who -> nest.equals(who.home())) && !homes.isExpected(nest), "at home");
            }
        }
        sweep(level, player.position());
        // One that was born of an egg has no nest.
        Guardian other = mob(helper, MagiEntities.WATER_DRAGON.get(), 0, 5);
        other.hurt(level.damageSources().genericKill(), 100000);
        helper.assertTrue(!homes.isExpected(nest) && !homes.isExpected(other.blockPosition()), "it does not come back");
        sweep(level, player.position());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theMermaidPaysForTheReed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        ReefMermaid mermaid = mob(helper, MagiEntities.REEF_MERMAID.get(), 0, 3);
        player.setItemInHand(HAND, new ItemStack(MagiPlants.MAIL_REED.get()));
        mermaid.interact(player, HAND);
        equal(helper, 0, dropped(level, mermaid.position(), MagiReef.SEA_TEAR.get()), "a common reed");
        player.setItemInHand(HAND, new ItemStack(MagiTriangle.MARKED_MAIL_REED.get()));
        mermaid.interact(player, HAND);
        equal(helper, 1, dropped(level, mermaid.position(), MagiReef.SEA_TEAR.get()), "the one that was hers");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "she keeps it");
        mermaid.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void anyoneDrinksTheLongBreath(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack flask = new ItemStack(MagiTriangle.LONG_BREATH_FLASK.get());
        ItemStack left = flask.finishUsingItem(player.level(), player);
        equal(helper, 10 * 60 * 20, player.getEffect(MobEffects.WATER_BREATHING).getDuration(), "ten minutes");
        helper.assertTrue(!left.is(MagiTriangle.LONG_BREATH_FLASK.get()), "only once");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wood_shipwreck", timeoutTicks = 100)
    public static void theShipwreckWandPulls(GameTestHelper helper) {
        ServerPlayer oak = wizard(helper, Wood.OAK);
        Husk husk = mob(helper, EntityType.HUSK, 0, 7);
        double began = husk.getZ();
        put(helper, oak, 0);
        oak.tick();
        Powers.use(oak, Spells.FIRE);
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth() && husk.getZ() >= began, "the others push: " + (husk.getZ() - began));
            oak.discard();
            ServerPlayer player = wizard(helper, Wood.SHIPWRECK);
            Husk other = mob(helper, EntityType.HUSK, 0, 7);
            put(helper, player, 0);
            player.tick();
            Powers.use(player, Spells.FIRE);
            helper.runAfterDelay(25, () -> {
                helper.assertTrue(other.getHealth() < other.getMaxHealth() && other.getZ() < began - 1.5, "this one pulls: " + (other.getZ() - began));
                helper.assertTrue(other.getZ() > player.getZ() + 0.5, "but not through them");
                other.discard();
                helper.succeed();
            });
        });
    }

    /** All that looks to a side turns with the ship, and the two halves of a hammock are together. */
    @GameTest(template = "empty")
    public static void theHammockIsWhole(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = BlockPos.containing(at(helper, 0, 16));
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState half = MagiTriangle.HAMMOCK.get().defaultBlockState().setValue(SeaPieceBlock.FACING, side);
            level.setBlock(pos, half, QUIET);
            MagiTriangle.HAMMOCK.get().setPlacedBy(level, pos, half, null, ItemStack.EMPTY);
            equal(helper, half.setValue(SeaPieceBlock.FACING, side.getOpposite()), level.getBlockState(pos.relative(side)), "the other half");
            level.destroyBlock(pos.relative(side), false);
            helper.assertTrue(level.getBlockState(pos).isAir(), "one goes with the other, to " + side);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theSeaTakesToTheShip(GameTestHelper helper) {
        Vec3 ship = new Vec3(100, 40, -60);
        Vec3 push = Currents.towards(new Vec3(40, 63, 20), ship);
        helper.assertTrue(push.x > 0 && push.z < 0 && push.y == 0, "to the ship: " + push);
        near(helper, 60.0 / 80, push.x / -push.z, "straight");
        helper.assertTrue(push.length() < 0.04 / 2, "rowing is stronger");
        equal(helper, Vec3.ZERO, Currents.towards(ship.add(3, 20, 3), ship), "over it, it is calm");
        equal(helper, Vec3.ZERO, Currents.towards(ship.add(900, 0, 0), ship), "and far away");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theTriangleIsWhole(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var triangle = registries.registryOrThrow(Registries.BIOME).getOrThrow(MagiWorld.BERMUDA_TRIANGLE);
        var holder = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(MagiWorld.BERMUDA_TRIANGLE);
        for (String one : List.of("triangle_ground", "triangle_seagrass", "triangle_kelp", "triangle_nettles", "abyss_lotus", "crystal_ore_tide")) {
            var feature = registries.registryOrThrow(Registries.PLACED_FEATURE).getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Magi.id(one)));
            helper.assertTrue(triangle.getGenerationSettings().hasFeature(feature), one + " is not in the triangle");
        }
        List<String> born = Stream.of(MobCategory.values()).flatMap(kind -> triangle.getMobSettings().getMobs(kind).unwrap().stream()).map(one -> EntityType.getKey(one.type).toString()).toList();
        equal(helper, 1L, born.stream().filter("magi:storm_eel"::equals).count(), "the eels");
        helper.assertTrue(born.stream().noneMatch(List.of("minecraft:dolphin", "magi:reef_mermaid", "magi:coral_flamingo")::contains), "nobody in peace: " + born);
        helper.assertTrue(holder.tags().anyMatch(tag -> tag.location().equals(Magi.id("endless_storm"))), "the lightning");
        var ship = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(Lands.LOST_SHIP);
        helper.assertTrue(ship instanceof TrenchStructure && ship.biomes().stream().allMatch(biome -> biome.is(MagiWorld.BERMUDA_TRIANGLE)), "the ship is in the triangle");
        GroveGameTests.lives(helper, "lost_ship", "magi:storm_eel", 0, "magi:chests/ship_cabin", 1);
        GroveGameTests.lives(helper, "lost_ship", "magi:storm_eel", 0, "magi:chests/ship_deck", 1);
        GroveGameTests.lives(helper, "lost_ship", "magi:storm_eel", 0, "magi:chests/ship_hold", 2);
        helper.succeed();
    }
}
