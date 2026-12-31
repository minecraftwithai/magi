package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Cooldowns;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.UseResult.Kind;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wand.Wood;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class SpellGameTests {
    private SpellGameTests() {
    }

    @GameTest(template = "empty", batch = "levitate")
    public static void levitatePullsAndPushes(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        equal(helper, Kind.CONDITION, Powers.use(player, Spells.LEVITATE).kind(), "with nothing there");
        Vec3 at = at(helper, 0, 5);
        ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y + 1.5, at.z, new ItemStack(Items.APPLE), 0, 0, 0);
        helper.getLevel().addFreshEntity(item);
        equal(helper, Kind.DONE, Powers.use(player, Spells.LEVITATE).kind(), "an item");
        helper.assertTrue(item.getDeltaMovement().z < -0.5, "the item comes: " + item.getDeltaMovement());
        item.discard();
        mob(helper, EntityType.HUSK, 0, 4);
        Cooldowns.clearAll(player);
        equal(helper, Kind.CONDITION, Powers.use(player, Spells.LEVITATE).kind(), "someone big");
        Chicken chicken = mob(helper, EntityType.CHICKEN, 0, 3);
        chicken.setPos(chicken.getX(), chicken.getY() + 1.2, chicken.getZ());
        player.setShiftKeyDown(true);
        equal(helper, Kind.DONE, Powers.use(player, Spells.LEVITATE).kind(), "a chicken");
        helper.assertTrue(chicken.getDeltaMovement().z > 0.5, "the chicken goes: " + chicken.getDeltaMovement());
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "repulse")
    public static void repulsePushesWhoIsInFront(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        Husk front = mob(helper, EntityType.HUSK, 0, 3);
        Husk behind = mob(helper, EntityType.HUSK, 0, -3);
        Wolf pet = mob(helper, EntityType.WOLF, 1, 3);
        pet.tame(player);
        equal(helper, Kind.DONE, Powers.use(player, Spells.REPULSE).kind(), "the use");
        helper.assertTrue(front.getDeltaMovement().z > 0.5 && front.getHealth() < front.getMaxHealth(), "in front: " + front.getDeltaMovement());
        equal(helper, Vec3.ZERO, behind.getDeltaMovement(), "behind");
        equal(helper, Vec3.ZERO, pet.getDeltaMovement(), "the pet");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fire")
    public static void fireBurnsWhoItHits(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        Husk husk = mob(helper, EntityType.HUSK, 0, 8);
        Wolf pet = mob(helper, EntityType.WOLF, 0, 4);
        pet.tame(player);
        pet.setPos(pet.getX(), pet.getY() + 1, pet.getZ());
        equal(helper, Kind.DONE, Powers.use(player, Spells.FIRE).kind(), "the use");
        helper.succeedWhen(() -> {
            helper.assertTrue(husk.isOnFire() && husk.getHealth() < husk.getMaxHealth(), "the husk burns");
            helper.assertTrue(!pet.isOnFire() && pet.getHealth() == pet.getMaxHealth(), "the pet does not");
        });
    }

    @GameTest(template = "empty", batch = "fire_block")
    public static void fireLightsABlock(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        ServerLevel level = helper.getLevel();
        BlockPos wall = BlockPos.containing(at(helper, 0, 6)).above();
        level.setBlockAndUpdate(wall, Blocks.NETHERRACK.defaultBlockState());
        level.setBlockAndUpdate(wall.north().below(), Blocks.NETHERRACK.defaultBlockState());
        Powers.use(player, Spells.FIRE);
        helper.succeedWhen(() -> helper.assertTrue(level.getBlockState(wall.north()).is(Blocks.FIRE), "the fire on the ground"));
    }

    @GameTest(template = "empty", batch = "breathing")
    public static void breathingLastsMoreWithCherry(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        Powers.use(player, Spells.BREATHING);
        equal(helper, 1200, player.getEffect(MobEffects.WATER_BREATHING).getDuration(), "with oak");
        player.removeAllEffects();
        hold(player, Wood.CHERRY);
        Cooldowns.clearAll(player);
        Powers.use(player, Spells.BREATHING);
        equal(helper, 1320, player.getEffect(MobEffects.WATER_BREATHING).getDuration(), "with cherry");
        helper.succeed();
    }
}
