package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.arms.FlyingAnchor;
import io.github.minecraftwithai.magi.arms.FlyingRay;
import io.github.minecraftwithai.magi.arms.InvisibilityCloak;
import io.github.minecraftwithai.magi.arms.MagicArrow;
import io.github.minecraftwithai.magi.arms.MagicArrowItem;
import io.github.minecraftwithai.magi.arms.StaffFlame;
import io.github.minecraftwithai.magi.arms.WatcherBlade;
import io.github.minecraftwithai.magi.creature.haunted.CrownSpiderling;
import io.github.minecraftwithai.magi.gear.Kit;
import io.github.minecraftwithai.magi.gear.KitArmor;
import io.github.minecraftwithai.magi.tower.Boulder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The armors, the tools and the weapons. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class GearGameTests {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private static final Item NONE = Items.AIR;

    private GearGameTests() {
    }

    // ------------------------------------------------------------------ helpers

    private static Item item(String name) {
        Item item = ForgeRegistries.ITEMS.getValue(Magi.id(name));
        if (item == null || item == Items.AIR) {
            throw new IllegalArgumentException("there is no " + name);
        }
        return item;
    }

    private static ItemStack craft(ServerPlayer player, ItemStack... grid) {
        ServerLevel level = player.serverLevel();
        TransientCraftingContainer table = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i = 0; i < grid.length; i++) {
            table.setItem(i, grid[i]);
        }
        Optional<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, table, level);
        return recipe.map(found -> found.assemble(table, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack craft(ServerPlayer player, Item... grid) {
        ItemStack[] stacks = new ItemStack[grid.length];
        for (int i = 0; i < grid.length; i++) {
            stacks[i] = new ItemStack(grid[i]);
        }
        return craft(player, stacks);
    }

    private static void wear(LivingEntity who, String armor) {
        Map.of(EquipmentSlot.HEAD, "helmet", EquipmentSlot.CHEST, "chestplate", EquipmentSlot.LEGS, "leggings", EquipmentSlot.FEET, "boots")
                .forEach((slot, piece) -> who.setItemSlot(slot, armor.isEmpty() ? ItemStack.EMPTY : new ItemStack(item(armor + "_" + piece))));
    }

    /** The server waits for the game of each player to do this. */
    private static void live(ServerPlayer player, int ticks) {
        for (int i = 0; i < ticks; i++) {
            player.tickCount++;
            player.doTick();
        }
    }

    private static ItemStack hold(ServerPlayer player, Item item) {
        ItemStack stack = new ItemStack(item);
        player.setItemInHand(HAND, stack);
        live(player, 30);
        return stack;
    }

    /** As with a click, at full strength. */
    private static float hit(ServerPlayer player, LivingEntity one) {
        live(player, 30);
        one.invulnerableTime = 0;
        float before = one.getHealth();
        player.attack(one);
        player.resetAttackStrengthTicker();
        return before - one.getHealth();
    }

    private static Husk husk(GameTestHelper helper, double east, double south) {
        Husk husk = mob(helper, EntityType.HUSK, east, south);
        husk.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80);
        husk.getAttribute(Attributes.ARMOR).setBaseValue(0);
        husk.setHealth(80);
        return husk;
    }

    private static <T extends Entity> List<T> around(ServerPlayer player, Class<T> type) {
        return player.level().getEntitiesOfClass(type, player.getBoundingBox().inflate(48));
    }

    private static void clear(ServerPlayer player) {
        player.level().getEntities(player, player.getBoundingBox().inflate(48), one -> !(one instanceof ServerPlayer)).forEach(Entity::discard);
    }

    private static void run(Entity one, int ticks) {
        for (int i = 0; i < ticks && !one.isRemoved(); i++) {
            one.tick();
        }
    }

    // ------------------------------------------------------------------ recipes

    @GameTest(template = "empty", batch = "gear_recipes")
    public static void everythingIsMadeOfSomething(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item item : MagiGear.all()) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
            boolean colored = List.of("_sand", "_black", "_teal", "_violet", "_red", "_abyss", "_soul_", "_crimson", "_warped").stream()
                    .anyMatch(id.getPath()::contains);
            helper.assertTrue(colored || level.getRecipeManager().byKey(id).isPresent(), "a recipe of " + id);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_recipes")
    public static void theHidesGiveTheirColor(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        for (Kit kit : Kit.values()) {
            if (kit.isBest()) {
                continue;
            }
            String hide = kit == Kit.SALAMANDER ? "salamander_hide" : kit.id();
            Item blade = kit == Kit.SNAKE ? MagiItems.SNAKE_FANG.get() : kit == Kit.EEL ? MagiItems.EEL_TOOTH.get() : MagiGear.REINFORCED_GOLD_INGOT.get();
            Item middle = kit == Kit.SALAMANDER ? blade : NONE;
            for (String color : kit.colors()) {
                Item skin = item(hide + color);
                equal(helper, item(kit.id() + color + "_boots"), craft(player, skin, middle, skin, skin, NONE, skin).getItem(), "the boots");
                equal(helper, item(kit.id() + color + "_chestplate"), craft(player, skin, middle, skin, skin, skin, skin, skin, skin, skin).getItem(), "the chestplate");
                equal(helper, item(kit.toolId() + color + "_hoe"), craft(player, blade, blade, NONE, NONE, skin, NONE, NONE, skin).getItem(), "the hoe");
            }
            Item one = item(hide + kit.colors().get(1));
            Item other = item(hide + kit.colors().get(2));
            equal(helper, item(kit.id() + "_helmet"), craft(player, one, one, other, one, middle, one).getItem(), "the helmet of more than one color");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_recipes")
    public static void whatIsMadeBetterKeepsItsEnchantments(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack old = new ItemStack(Items.DIAMOND_CHESTPLATE);
        old.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 3);
        old.setDamageValue(40);
        ItemStack hide = new ItemStack(MagiGear.ICE_DRAGON_HIDE.get());
        ItemStack made = craft(player, hide, old, hide.copy());
        equal(helper, item("ice_dragon_chestplate"), made.getItem(), "the chestplate of ice");
        equal(helper, 3, made.getEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION), "its protection");
        equal(helper, 40, made.getDamageValue(), "its damage");
        helper.assertTrue(craft(player, hide, old, new ItemStack(MagiGear.FIRE_DRAGON_HIDE.get())).isEmpty(), "not of two dragons");
        Item scale = MagiItems.FIRE_DRAGON_SCALE.get();
        equal(helper, MagiGear.FIRE_DRAGON_HIDE.get(), craft(player, scale, scale, NONE, scale, scale).getItem(), "the hide");
        ItemStack staff = new ItemStack(MagiGear.SALAMANDER_STAFF.get());
        staff.setDamageValue(100);
        ItemStack ash = new ItemStack(MagiItems.SOUL_ASH.get());
        ItemStack none = ItemStack.EMPTY;
        ItemStack blue = craft(player, none, ash, none, ash, staff, ash, none, ash, none);
        equal(helper, MagiGear.SALAMANDER_STAFF_SOUL.get(), blue.getItem(), "the blue staff");
        equal(helper, 100, blue.getDamageValue(), "as used as it was");
        Item arrow = Items.ARROW;
        equal(helper, 8, craft(player, arrow, arrow, arrow, arrow, MagiItems.GRIFFIN_FEATHER.get(), arrow, arrow, arrow, arrow).getCount(), "arrows of griffin");
        helper.succeed();
    }

    // ------------------------------------------------------------------ the kits

    @GameTest(template = "empty", batch = "gear_numbers")
    public static void theNumbersAreTheOnesOfTheBook(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Map<Kit, double[]> expected = Map.of(Kit.SNAKE, new double[] {17, 4, 352, 6.5, 500}, Kit.EEL, new double[] {17, 4, 352, 6.5, 500},
                Kit.SALAMANDER, new double[] {20, 8, 528, 6.5, 500}, Kit.BASILISK, new double[] {20, 8, 528, 7, 1200},
                Kit.FIRE_DRAGON, new double[] {20, 12, 592, 7.5, 1800}, Kit.WATER_DRAGON, new double[] {20, 12, 592, 7.5, 1800});
        expected.forEach((kit, numbers) -> {
            wear(player, kit.id());
            ItemStack sword = hold(player, item(kit.toolId() + "_sword"));
            near(helper, numbers[0], player.getAttributeValue(Attributes.ARMOR), kit + " defense");
            near(helper, numbers[1], player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), kit + " toughness");
            equal(helper, (int) numbers[2], player.getItemBySlot(EquipmentSlot.CHEST).getMaxDamage(), kit + " chestplate");
            near(helper, numbers[3], player.getAttributeValue(Attributes.ATTACK_DAMAGE), kit + " sword");
            equal(helper, (int) numbers[4], sword.getMaxDamage(), kit + " uses");
            ItemStack pickaxe = new ItemStack(item(kit.toolId() + "_pickaxe"));
            equal(helper, kit.isBest(), pickaxe.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), kit + " and the obsidian");
            helper.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.DIAMOND_ORE.defaultBlockState()), kit + " and the diamond");
            helper.assertTrue(kit.isWhole(player), kit + " is whole");
        });
        helper.succeed();
    }

    private static List<ItemStack> mined(ServerPlayer player, Block block) {
        BlockState state = block.defaultBlockState();
        return Block.getDrops(state, player.serverLevel(), player.blockPosition(), null, player, player.getMainHandItem());
    }

    @GameTest(template = "empty", batch = "gear_smelts")
    public static void whatTheSalamanderBreaksComesOutSmelted(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        hold(player, item("salamander_pickaxe"));
        equal(helper, Items.IRON_INGOT, mined(player, Blocks.IRON_ORE).get(0).getItem(), "the iron");
        equal(helper, Items.STONE, mined(player, Blocks.STONE).get(0).getItem(), "the stone");
        equal(helper, Items.DIRT, mined(player, Blocks.DIRT).get(0).getItem(), "the furnace does nothing to this");
        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        equal(helper, Items.RAW_IRON, mined(player, Blocks.IRON_ORE).get(0).getItem(), "the iron, crouching");
        player.setShiftKeyDown(false);
        player.setPose(Pose.STANDING);
        hold(player, item("salamander_soul_axe"));
        equal(helper, Items.CHARCOAL, mined(player, Blocks.OAK_LOG).get(0).getItem(), "the log");
        hold(player, Items.IRON_PICKAXE);
        equal(helper, Items.RAW_IRON, mined(player, Blocks.IRON_ORE).get(0).getItem(), "with another one");
        hold(player, item("salamander_sword"));
        Cow cow = mob(helper, EntityType.COW, 0, 2);
        cow.setHealth(1);
        hit(player, cow);
        List<Item> left = around(player, ItemEntity.class).stream().map(one -> one.getItem().getItem()).toList();
        helper.assertTrue(left.contains(Items.COOKED_BEEF) && !left.contains(Items.BEEF), "the cow left " + left);
        clear(player);
        helper.succeed();
    }

    private static int poisoned(LivingEntity who) {
        who.removeAllEffects();
        who.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        return who.hasEffect(MobEffects.POISON) ? who.getEffect(MobEffects.POISON).getDuration() : 0;
    }

    /** How much air goes away in ninety ticks. */
    private static int breath(ServerPlayer player) {
        player.setAirSupply(player.getMaxAirSupply());
        live(player, 90);
        return player.getMaxAirSupply() - player.getAirSupply();
    }

    @GameTest(template = "empty", batch = "gear_sets")
    public static void eachSetProtectsInItsOwnWay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = player.serverLevel();
        player.setHealth(20);
        equal(helper, 200, poisoned(player), "the poison, with nothing");
        wear(player, "snake_skin_teal");
        equal(helper, 100, poisoned(player), "the poison, with the snake");
        wear(player, "basilisk");
        equal(helper, 0, poisoned(player), "the poison, with the basilisk");
        player.removeAllEffects();

        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item("salamander_helmet")));
        wear(player, "");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item("salamander_helmet")));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(item("salamander_warped_boots")));
        player.invulnerableTime = 0;
        player.setHealth(20);
        player.hurt(level.damageSources().onFire(), 5);
        near(helper, 17, player.getHealth(), "the fire, with two pieces");
        for (String safe : List.of("salamander", "fire_dragon")) {
            wear(player, safe);
            player.invulnerableTime = 0;
            helper.assertTrue(!player.hurt(level.damageSources().lava(), 5), "no lava hurts " + safe);
        }
        wear(player, "ice_dragon");
        helper.assertTrue(!player.hurt(level.damageSources().freeze(), 5), "the cold does not hurt");
        player.setTicksFrozen(100);
        live(player, 1);
        equal(helper, 0, player.getTicksFrozen(), "the ice");
        Husk husk = husk(helper, 0, 1.5);
        player.invulnerableTime = 0;
        husk.doHurtTarget(player);
        helper.assertTrue(husk.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "who hits the ice is slow");
        wear(player, "lightning_dragon");
        helper.assertTrue(!player.hurt(level.damageSources().lightningBolt(), 5), "the lightning does not hurt");
        player.invulnerableTime = 0;
        husk.doHurtTarget(player);
        near(helper, 78, husk.getHealth(), "who hits the lightning");
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_sea")
    public static void theOnesOfTheSeaBreathe(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        BlockPos at = player.blockPosition();
        BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 2, 1)).forEach(pos -> player.level().setBlock(pos, Blocks.WATER.defaultBlockState(), 2));
        live(player, 2);
        equal(helper, 90, breath(player), "with nothing");
        wear(player, "eel_skin_abyss");
        equal(helper, 10, breath(player), "with four pieces of eel");
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        equal(helper, 18, breath(player), "with two");
        near(helper, 1.2, player.getAttributeValue(ForgeMod.SWIM_SPEED.get()), "it swims faster");
        wear(player, "water_dragon");
        equal(helper, 0, breath(player), "with the dragon");
        near(helper, 2, player.getAttributeValue(ForgeMod.SWIM_SPEED.get()), "the dragon swims");
        hold(player, item("eel_skin_pickaxe"));
        float eel = player.getDigSpeed(Blocks.STONE.defaultBlockState(), at);
        hold(player, item("snake_fang_pickaxe"));
        near(helper, 5, eel / player.getDigSpeed(Blocks.STONE.defaultBlockState(), at), "it digs as on land");
        BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 2, 1)).forEach(pos -> player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 2));
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_blows")
    public static void eachBladeHasItsTouch(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        hold(player, item("basilisk_axe"));
        Cow cow = mob(helper, EntityType.COW, 0, 2);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        cow.setHealth(100);
        hit(player, cow);
        helper.assertTrue(cow.hasEffect(MobEffects.POISON), "the basilisk poisons");
        cow.removeAllEffects();
        hold(player, item("fire_dragon_sword"));
        hit(player, cow);
        helper.assertTrue(cow.isOnFire(), "the fire burns");
        cow.clearFire();
        hold(player, item("ice_dragon_sword"));
        hit(player, cow);
        helper.assertTrue(cow.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "the ice slows");
        hold(player, item("lightning_dragon_sword"));
        for (int i = 1; i <= 10; i++) {
            cow.setHealth(100);
            near(helper, i % 5 == 0 ? 11.5 : 7.5, hit(player, cow), "the blow " + i);
        }
        hold(player, MagiGear.POISON_DAGGER.get());
        cow.removeAllEffects();
        near(helper, 3, hit(player, cow), "the dagger");
        equal(helper, 80, cow.getEffect(MobEffects.POISON).getDuration(), "the poison of the dagger");
        hold(player, MagiGear.SNAKE_SPEAR.get());
        near(helper, 4, player.getEntityReach(), "the reach of the spear");
        clear(player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ shields, arrows and what is worn

    private static ItemStack block(ServerPlayer player, Item shield) {
        ItemStack stack = hold(player, shield);
        player.startUsingItem(HAND);
        live(player, 8);
        player.invulnerableTime = 0;
        player.setHealth(20);
        return stack;
    }

    @GameTest(template = "empty", batch = "gear_shields")
    public static void theShieldsHoldAndAnswer(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = player.serverLevel();
        Husk husk = husk(helper, 0, 1.5);
        husk.setItemInHand(HAND, new ItemStack(Items.IRON_AXE));
        block(player, MagiGear.TUSK_SHIELD.get());
        husk.doHurtTarget(player);
        near(helper, 20, player.getHealth(), "behind the tusks");
        near(helper, 77, husk.getHealth(), "who hits the tusks");
        for (int i = 0; i < 12; i++) {
            ItemStack shield = block(player, MagiGear.GIANT_SHIELD.get());
            husk.doHurtTarget(player);
            near(helper, 20, player.getHealth(), "behind the giant");
            helper.assertTrue(player.isBlocking() && !player.getCooldowns().isOnCooldown(shield.getItem()), "no axe takes it down");
            helper.assertTrue(shield.getDamageValue() > 0, "it wears out");
        }
        near(helper, 0.06, player.getAttributeValue(Attributes.MOVEMENT_SPEED), "it is heavy");
        player.stopUsingItem();
        live(player, 1);
        near(helper, 0.1, player.getAttributeValue(Attributes.MOVEMENT_SPEED), "only while blocking");

        for (Item arrow : List.of(MagiGear.GHOST_ARROW.get(), MagiGear.GRIFFIN_ARROW.get())) {
            block(player, MagiGear.GIANT_SHIELD.get());
            AbstractArrow shot = ((MagicArrowItem) arrow).createArrow(level, new ItemStack(arrow), husk);
            shot.setPos(player.getX(), player.getY() + 1, player.getZ() + 3);
            shot.shoot(0, 0, -1, 2, 0);
            level.addFreshEntity(shot);
            run(shot, 4);
            equal(helper, arrow == MagiGear.GHOST_ARROW.get(), player.getHealth() < 20, "through the shield: " + arrow);
        }
        clear(player);
        helper.succeed();
    }

    private static AbstractArrow shoot(ServerPlayer player, Item arrow) {
        AbstractArrow shot = ((MagicArrowItem) arrow).createArrow(player.level(), new ItemStack(arrow), player);
        shot.shoot(0, 0, 1, 2, 0);
        player.level().addFreshEntity(shot);
        return shot;
    }

    @GameTest(template = "empty", batch = "gear_arrows")
    public static void theArrowsFlyAsTheyShould(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        AbstractArrow griffin = shoot(player, MagiGear.GRIFFIN_ARROW.get());
        double height = griffin.getY();
        run(griffin, 20);
        near(helper, height, griffin.getY(), "it does not fall");
        griffin.discard();
        ServerLevel level = player.serverLevel();
        BlockPos wall = BlockPos.containing(at(helper, 0, 4)).above();
        level.setBlock(wall, Blocks.STONE.defaultBlockState(), 2);
        Husk behind = husk(helper, 0, 6.5);
        AbstractArrow ghost = shoot(player, MagiGear.GHOST_ARROW.get());
        ghost.setNoGravity(true);
        run(ghost, 8);
        helper.assertTrue(behind.getHealth() < 80, "through one wall");
        behind.setHealth(80);
        behind.invulnerableTime = 0;
        level.setBlock(wall.south(), Blocks.STONE.defaultBlockState(), 2);
        ghost = shoot(player, MagiGear.GHOST_ARROW.get());
        ghost.setNoGravity(true);
        run(ghost, 8);
        near(helper, 80, behind.getHealth(), "not through two");
        equal(helper, MagicArrow.Kind.GHOST, ((MagicArrow) ghost).kind(), "what it is");
        level.setBlock(wall, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(wall.south(), Blocks.AIR.defaultBlockState(), 2);
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_worn")
    public static void theHoodAndTheCloak(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerLevel level = player.serverLevel();
        long time = level.getDayTime();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MagiGear.WOLF_HOOD.get()));
        level.setDayTime(18000);
        level.updateSkyBrightness();
        live(player, 6);
        near(helper, 0.115, player.getAttributeValue(Attributes.MOVEMENT_SPEED), "it runs at night");
        near(helper, 4, player.getAttributeValue(Attributes.ATTACK_DAMAGE), "under the full moon");
        level.setDayTime(24000 + 18000);
        live(player, 6);
        near(helper, 1, player.getAttributeValue(Attributes.ATTACK_DAMAGE), "under another moon");
        level.setDayTime(6000);
        level.updateSkyBrightness();
        live(player, 6);
        near(helper, 0.1, player.getAttributeValue(Attributes.MOVEMENT_SPEED), "by day");
        level.setDayTime(time);
        level.updateSkyBrightness();
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);

        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(MagiGear.INVISIBILITY_CLOAK.get()));
        Husk far = husk(helper, 0, 8);
        far.setTarget(player);
        live(player, 12);
        helper.assertTrue(!InvisibilityCloak.isHidden(player) && far.getTarget() == player, "standing, it hides nobody");
        player.setShiftKeyDown(true);
        live(player, 12);
        helper.assertTrue(InvisibilityCloak.isHidden(player) && player.isInvisible(), "crouching, it does");
        helper.assertTrue(far.getTarget() == null, "the one that came after them does not see them");
        near(helper, 0, player.getVisibilityPercent(far), "how much a far one sees");
        Husk near = husk(helper, 0, 2);
        helper.assertTrue(player.getVisibilityPercent(near) > 0, "a near one does");
        player.attack(near);
        live(player, 1);
        helper.assertTrue(!InvisibilityCloak.isHidden(player) && !player.isInvisible(), "to hit ends it");
        player.setShiftKeyDown(false);
        clear(player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ the heavy weapons

    private static void release(ServerPlayer player, ItemStack stack, int ticks) {
        stack.getItem().releaseUsing(stack, player.level(), player, stack.getUseDuration() - ticks);
    }

    @GameTest(template = "empty", batch = "gear_heavy")
    public static void theClubTheScytheAndTheGauntlet(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack club = hold(player, MagiGear.OGRE_CLUB.get());
        Husk ahead = husk(helper, 0, 2);
        Husk side = husk(helper, 1.5, 2);
        Husk behind = husk(helper, 0, -2);
        near(helper, 10, hit(player, ahead), "the club");
        List<Husk> all = List.of(ahead, side, behind);
        all.forEach(one -> one.invulnerableTime = 0);
        player.setOnGround(true);
        release(player, club, 10);
        near(helper, 80, behind.getHealth(), "too soon");
        release(player, club, 25);
        near(helper, 72, behind.getHealth(), "the slam");
        all.forEach(one -> helper.assertTrue(one.getDeltaMovement().y > 0.5, "up they go"));
        helper.assertTrue(player.getCooldowns().isOnCooldown(club.getItem()), "it waits");

        all.forEach(one -> {
            one.setHealth(80);
            one.invulnerableTime = 0;
            one.setDeltaMovement(Vec3.ZERO);
        });
        hold(player, MagiGear.GHOST_SCYTHE.get());
        // Or the food would give some of it back.
        player.getFoodData().setFoodLevel(10);
        player.setHealth(10);
        near(helper, 8, hit(player, ahead), "the scythe");
        near(helper, 72, side.getHealth(), "who is beside");
        near(helper, 80, behind.getHealth(), "who is behind");
        near(helper, 13.2, player.getHealth(), "a fifth of it");

        all.forEach(Entity::discard);
        ItemStack gauntlet = hold(player, MagiGear.GOLEM_GAUNTLET.get());
        BlockPos ground = player.blockPosition().below();
        // The floor of another test may be there.
        BlockPos.betweenClosed(ground.below(3), ground).forEach(pos -> player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 2));
        gauntlet.use(player.level(), player, HAND);
        helper.assertTrue(!player.isUsingItem(), "there is no ground");
        player.level().setBlock(ground, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
        Husk target = husk(helper, 0, 6);
        release(player, gauntlet, 20);
        Boulder boulder = around(player, Boulder.class).get(0);
        equal(helper, Blocks.MOSSY_COBBLESTONE, boulder.stone().getBlock(), "what it throws");
        run(boulder, 12);
        near(helper, 70, target.getHealth(), "the stone");
        equal(helper, Blocks.MOSSY_COBBLESTONE, player.level().getBlockState(ground).getBlock(), "the ground stays");
        player.level().setBlock(ground, Blocks.AIR.defaultBlockState(), 2);
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_thrown")
    public static void theAnchorPullsWhoIsLighter(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack stack = hold(player, MagiGear.TRENCH_ANCHOR.get());
        Husk husk = husk(helper, 0, 10);
        stack.use(player.level(), player, HAND);
        FlyingAnchor anchor = around(player, FlyingAnchor.class).get(0);
        run(anchor, 8);
        near(helper, 72, husk.getHealth(), "its bite");
        helper.assertTrue(anchor.holdsSomeone() && husk.getDeltaMovement().z < -0.5, "it comes: " + husk.getDeltaMovement());
        husk.moveTo(at(helper, 0, 2));
        run(anchor, 20);
        helper.assertTrue(anchor.isRemoved(), "back in the hand");
        helper.assertTrue(stack.is(player.getMainHandItem().getItem()) && stack.getDamageValue() == 1, "the item never left");

        player.getCooldowns().removeCooldown(stack.getItem());
        husk.moveTo(at(helper, 0, 10));
        husk.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        husk.setDeltaMovement(Vec3.ZERO);
        husk.invulnerableTime = 0;
        player.setDeltaMovement(Vec3.ZERO);
        stack.use(player.level(), player, HAND);
        run(around(player, FlyingAnchor.class).get(0), 8);
        helper.assertTrue(player.getDeltaMovement().z > 0.5 && Math.abs(husk.getDeltaMovement().z) < 0.1, "to who is heavy, the player goes");
        for (var boss : List.of(MagiEntities.CROWN_SPIDER, MagiEntities.TRENCH_LEVIATHAN, MagiEntities.FIRE_DRAGON)) {
            helper.assertTrue(FlyingAnchor.isHeavy(boss.get().create(player.level())), boss.getId() + " is heavy");
        }
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_thrown")
    public static void theRayGoesAndComesBack(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack stack = hold(player, MagiGear.CRYSTAL_RAY.get());
        Husk one = husk(helper, 0, 5);
        Husk other = husk(helper, 0, 9);
        stack.use(player.level(), player, HAND);
        FlyingRay ray = around(player, FlyingRay.class).get(0);
        run(ray, 10);
        near(helper, 73, one.getHealth(), "the first");
        near(helper, 73, other.getHealth(), "the second");
        one.invulnerableTime = 0;
        other.invulnerableTime = 0;
        run(ray, 60);
        near(helper, 66, one.getHealth(), "once more on the way back");
        helper.assertTrue(ray.isRemoved(), "back in the hand");
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_staff")
    public static void theStaffBurnsInBursts(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        for (boolean soul : new boolean[] {false, true}) {
            ItemStack staff = hold(player, soul ? MagiGear.SALAMANDER_STAFF_SOUL.get() : MagiGear.SALAMANDER_STAFF.get());
            Husk husk = husk(helper, 0, 5);
            // It would also lose life by burning.
            husk.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200));
            staff.use(player.level(), player, HAND);
            live(player, 13);
            List<StaffFlame> flames = around(player, StaffFlame.class);
            equal(helper, 4, flames.size(), "flames");
            flames.forEach(flame -> run(flame, 20));
            helper.assertTrue(husk.getHealth() <= 80 - 3 * (soul ? 6 : 4) && husk.isOnFire(), "it burns: " + husk.getHealth());
            helper.assertTrue(player.getCooldowns().isOnCooldown(staff.getItem()) && !player.isUsingItem(), "it waits");
            clear(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_staff_ground")
    public static void theStaffSetsTheGroundOnFire(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        for (boolean soul : new boolean[] {false, true}) {
            ItemStack staff = hold(player, soul ? MagiGear.SALAMANDER_STAFF_SOUL.get() : MagiGear.SALAMANDER_STAFF.get());
            BlockPos feet = player.blockPosition();
            BlockPos.betweenClosed(feet.offset(-2, -1, -2), feet.offset(2, -1, 4)).forEach(pos ->
                    player.level().setBlock(pos, Blocks.STONE.defaultBlockState(), 2));
            player.setXRot(45);
            staff.use(player.level(), player, HAND);
            live(player, 13);
            around(player, StaffFlame.class).forEach(flame -> run(flame, 20));
            List<BlockPos> fires = BlockPos.betweenClosedStream(feet.offset(-2, 0, -2), feet.offset(2, 0, 4)).map(BlockPos::immutable)
                    .filter(pos -> player.level().getBlockState(pos).is(soul ? MagiBlocks.SOUL_FLAME.get() : Blocks.FIRE)).toList();
            helper.assertTrue(!fires.isEmpty(), "the ground burns");
            if (soul) {
                BlockPos one = fires.get(0);
                player.level().getBlockState(one).tick(player.serverLevel(), one, player.getRandom());
                helper.assertTrue(player.level().isEmptyBlock(one), "and it ends");
                player.level().setBlock(one.below(), Blocks.SOUL_SAND.defaultBlockState(), 2);
                player.level().setBlock(one, MagiBlocks.SOUL_FLAME.get().defaultBlockState(), 3);
                player.level().removeBlock(one.below(), false);
                helper.assertTrue(player.level().isEmptyBlock(one), "nothing to be on");
            }
            fires.forEach(pos -> player.level().removeBlock(pos, false));
            player.setXRot(0);
            clear(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_brood")
    public static void theScepterCallsTheBrood(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack scepter = hold(player, MagiGear.QUEEN_SCEPTER.get());
        scepter.use(player.level(), player, HAND);
        List<CrownSpiderling> brood = around(player, CrownSpiderling.class);
        equal(helper, 3, brood.size(), "spiderlings");
        CrownSpiderling one = brood.get(0);
        helper.assertTrue(one.isAlliedTo(player) && one.isAlliedTo(brood.get(1)), "they are on the same side");
        Husk husk = husk(helper, 0, 4);
        Cow cow = mob(helper, EntityType.COW, 1, 4);
        brood.forEach(each -> {
            each.setNoGravity(true);
            run(each, 40);
            helper.assertTrue(each.getTarget() != player && each.getTarget() != cow, "never these");
        });
        helper.assertTrue(brood.stream().anyMatch(each -> each.getTarget() == husk), "they go after the husk");
        husk.discard();
        run(one, 620);
        helper.assertTrue(one.isRemoved(), "they leave");
        CrownSpiderling wild = MagiEntities.CROWN_SPIDERLING.get().create(player.level());
        helper.assertTrue(wild.getOwnerUUID() == null && !wild.isAlliedTo(player), "the ones of the den serve nobody");
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_blade")
    public static void theWatcherChoosesWhoItStrikes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ItemStack sword = new ItemStack(MagiGear.WATCHER_SWORD.get());
        player.getInventory().selected = 0;
        player.getInventory().setItem(4, sword);
        player.getInventory().setItem(5, sword.copy());
        live(player, 25);
        equal(helper, 1, around(player, WatcherBlade.class).size(), "only one at a time");
        WatcherBlade blade = around(player, WatcherBlade.class).get(0);
        Cow cow = mob(helper, EntityType.COW, 2, 0);
        Mob villager = mob(helper, EntityType.VILLAGER, -2, 0);
        Mob enderman = mob(helper, EntityType.ENDERMAN, 0, -2);
        run(blade, 40);
        helper.assertTrue(cow.getHealth() == cow.getMaxHealth() && villager.getHealth() == villager.getMaxHealth()
                && enderman.getHealth() == enderman.getMaxHealth(), "who does no harm");
        Husk husk = husk(helper, 0, 2.5);
        run(blade, 40);
        helper.assertTrue(husk.getHealth() < 80, "the husk");
        helper.assertTrue(sword.getDamageValue() > 0, "it wears out");
        Husk far = husk(helper, 0, 9);
        husk.discard();
        run(blade, 40);
        near(helper, 80, far.getHealth(), "too far");
        player.getInventory().selected = 4;
        player.getInventory().setItem(5, ItemStack.EMPTY);
        run(blade, 2);
        helper.assertTrue(blade.isRemoved(), "in the hand it does not fly");
        player.getInventory().setItem(4, ItemStack.EMPTY);
        clear(player);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "gear_numbers")
    public static void thePiecesSayWhatTheyAre(GameTestHelper helper) {
        for (Item item : MagiGear.all()) {
            if (item instanceof KitArmor armor) {
                equal(helper, Magi.ID + ":" + armor.look(), armor.getMaterial().getName(), "where its images are");
            }
        }
        equal(helper, 17 * 9 + 7 + 19 + 6 * 10, MagiGear.all().size(), "all of them");
        helper.succeed();
    }
}
