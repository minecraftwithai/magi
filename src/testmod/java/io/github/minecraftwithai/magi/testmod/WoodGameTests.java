package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.*;

import io.github.minecraftwithai.japi.api.Cooldowns;
import io.github.minecraftwithai.japi.api.Modifiers;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The habit of each wood, with it and with another. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class WoodGameTests {
    private WoodGameTests() {
    }

    @GameTest(template = "empty", batch = "wood_numbers")
    public static void woodsThatChangeNumbers(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.BIRCH);
        ServerLevel level = helper.getLevel();
        near(helper, 130, Reserves.get(player, Wizard.MANA).orElseThrow().max(), "mana with birch");
        hold(player, Wood.OAK);
        near(helper, 140, Reserves.get(player, Wizard.MANA).orElseThrow().max(), "mana with oak");
        hold(player, Wood.WARPED);
        near(helper, 10, Modifiers.of(player).apply(Stat.RANGE, 8, Spells.LEVITATE), "levitate with warped");
        near(helper, 8, Modifiers.of(player).apply(Stat.RANGE, 8, Spells.FIRE), "fire with warped");
        hold(player, Wood.BAMBOO);
        Powers.use(player, Spells.BREATHING);
        equal(helper, 95, Cooldowns.left(player, Spells.BREATHING), "the wait with bamboo");
        hold(player, Wood.DARK_OAK);
        long time = level.getDayTime();
        level.setDayTime(6000);
        level.updateSkyBrightness();
        near(helper, 24, Modifiers.of(player).apply(Stat.RANGE, 24, Spells.FIRE), "dark oak in the day");
        level.setDayTime(18000);
        level.updateSkyBrightness();
        near(helper, 26.4, Modifiers.of(player).apply(Stat.RANGE, 24, Spells.FIRE), "dark oak at night");
        level.setDayTime(time);
        level.updateSkyBrightness();
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "wood_wolf")
    public static void wolvesBiteHarderWithSpruce(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        Wolf wolf = mob(helper, EntityType.WOLF, 1, 1);
        wolf.tame(player);
        float before = damage(helper, wolf);
        hold(player, Wood.SPRUCE);
        helper.assertTrue(damage(helper, wolf) > before, "with spruce");
        put(helper, player, 30);
        near(helper, before, damage(helper, wolf), "from far");
        helper.succeed();
    }

    private static float damage(GameTestHelper helper, Wolf wolf) {
        Husk husk = mob(helper, EntityType.HUSK, 1, 2);
        wolf.doHurtTarget(husk);
        float damage = husk.getMaxHealth() - husk.getHealth();
        husk.discard();
        return damage;
    }

    @GameTest(template = "empty", batch = "wood_thorn")
    public static void acaciaGivesAThornBack(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        near(helper, 0, thorn(helper, player, false), "with oak");
        hold(player, Wood.ACACIA);
        near(helper, 1, thorn(helper, player, false), "with acacia");
        near(helper, 0, thorn(helper, player, true), "from magic");
        Progression.leave(player, Wizard.PATH);
        near(helper, 0, thorn(helper, player, false), "who is no longer a wizard");
        helper.succeed();
    }

    private static float thorn(GameTestHelper helper, ServerPlayer player, boolean magic) {
        // The enemy has no armor, and the player was not hurt just now.
        var enemy = mob(helper, EntityType.SPIDER, 1, 0);
        player.invulnerableTime = 0;
        player.setHealth(player.getMaxHealth());
        player.hurt(magic ? player.damageSources().indirectMagic(enemy, enemy) : player.damageSources().mobAttack(enemy), 3);
        helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the player was hurt");
        float damage = enemy.getMaxHealth() - enemy.getHealth();
        enemy.discard();
        return damage;
    }

    @GameTest(template = "empty", batch = "wood_push")
    public static void mangroveHoldsAndCrimsonPushes(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.OAK);
        double pushed = pushed(player, player);
        hold(player, Wood.MANGROVE);
        near(helper, pushed * 0.7, pushed(player, player), "with mangrove");
        double push = repulsed(helper, player);
        hold(player, Wood.CRIMSON);
        near(helper, push * 1.25, repulsed(helper, player), "with crimson");
        helper.succeed();
    }

    private static double pushed(ServerPlayer player, LivingEntity who) {
        who.setDeltaMovement(Vec3.ZERO);
        who.knockback(1, 0, -1);
        return who.getDeltaMovement().z;
    }

    private static double repulsed(GameTestHelper helper, ServerPlayer player) {
        Cooldowns.clearAll(player);
        Husk husk = mob(helper, EntityType.HUSK, 0, 3);
        // What hurts does not push it, so that only the push of the spell counts.
        husk.setInvulnerable(true);
        Powers.use(player, Spells.REPULSE);
        double speed = husk.getDeltaMovement().z;
        husk.discard();
        return speed;
    }

    @GameTest(template = "empty", batch = "wood_oak_fire", timeoutTicks = 60)
    public static void fireGoesStraightWithOak(GameTestHelper helper) {
        Husk husk = shootBeside(helper, Wood.OAK);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(husk.getHealth() == husk.getMaxHealth(), "it passed beside");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "wood_birch_fire", timeoutTicks = 60)
    public static void fireBendsWithBirch(GameTestHelper helper) {
        Husk husk = shootBeside(helper, Wood.BIRCH);
        helper.succeedWhen(() -> helper.assertTrue(husk.isOnFire(), "it was hit"));
    }

    /** The husk is a little out of the way. */
    private static Husk shootBeside(GameTestHelper helper, Wood wand) {
        ServerPlayer player = wizard(helper, wand);
        Husk husk = mob(helper, EntityType.HUSK, 1.6, 10);
        Powers.use(player, Spells.FIRE);
        return husk;
    }

    @GameTest(template = "empty", batch = "wood_jungle")
    public static void theParrotCallsOncePerMonster(GameTestHelper helper) {
        ServerPlayer player = wizard(helper, Wood.JUNGLE);
        helper.onEachTick(player::doTick);
        Husk husk = mob(helper, EntityType.HUSK, 0, 6);
        long[] next = {0};
        helper.runAfterDelay(30, () -> {
            next[0] = player.getPersistentData().getLong("magi:jungle_next");
            helper.assertTrue(next[0] > 0, "it called");
        });
        helper.runAfterDelay(60, () -> {
            equal(helper, next[0], player.getPersistentData().getLong("magi:jungle_next"), "it does not call again");
            husk.discard();
        });
        helper.runAfterDelay(90, () -> {
            equal(helper, false, player.getPersistentData().getBoolean("magi:jungle_near"), "with no monster");
            helper.succeed();
        });
    }
}
