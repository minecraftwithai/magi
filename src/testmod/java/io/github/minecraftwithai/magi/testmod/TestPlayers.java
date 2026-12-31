package io.github.minecraftwithai.magi.testmod;

import com.mojang.authlib.GameProfile;
import io.github.minecraftwithai.japi.api.Nodes;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wizard.Wizard;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** What every game test needs. */
final class TestPlayers {
    /** The place of the tests is under the ground: what needs room is played over the land. */
    private static final int HEIGHT = 200;

    private TestPlayers() {
    }

    /** A player that came in as any other, in the test, looking to the south. */
    static ServerPlayer join(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.getGameRules().getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(0, level.getServer());
        UUID id = UUID.randomUUID();
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(id, "t" + id.toString().substring(0, 8)));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        player.setGameMode(GameType.SURVIVAL);
        player.setNoGravity(true);
        put(helper, player, 0);
        // Who has just come in cannot be hurt for three seconds.
        for (int tick = 0; tick < 60; tick++) {
            player.tick();
        }
        return player;
    }

    /** So many blocks to the south of the beginning of the test. */
    static void put(GameTestHelper helper, ServerPlayer player, double south) {
        Vec3 at = at(helper, 0, south);
        player.moveTo(at.x, at.y, at.z, 0, 0);
        player.setYHeadRot(0);
    }

    static Vec3 at(GameTestHelper helper, double east, double south) {
        return Vec3.atBottomCenterOf(helper.absolutePos(BlockPos.ZERO).atY(HEIGHT)).add(east, 0, south);
    }

    /** With every spell ready to be used. */
    static ServerPlayer wizard(GameTestHelper helper, Wood wand) {
        ServerPlayer player = join(helper);
        // The ones of the tests before.
        helper.getLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64)).forEach(Mob::discard);
        Progression.enter(player, Wizard.PATH);
        Progression.setLevel(player, Wizard.MAGIC, 10);
        for (ResourceLocation spell : List.of(Spells.LEVITATE, Spells.REPULSE, Spells.FIRE, Spells.BREATHING)) {
            Nodes.give(player, spell);
            Nodes.prepare(player, spell);
        }
        hold(player, wand);
        return player;
    }

    static void hold(ServerPlayer player, Wood wand) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.WANDS.get(wand).get()));
    }

    /** One that stays where it is put, but may be pushed. */
    static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, double east, double south) {
        T mob = type.create(helper.getLevel());
        Vec3 at = at(helper, east, south);
        mob.moveTo(at.x, at.y, at.z, 0, 0);
        mob.setNoGravity(true);
        mob.goalSelector.removeAllGoals(goal -> true);
        mob.targetSelector.removeAllGoals(goal -> true);
        mob.setPersistenceRequired();
        helper.getLevel().addFreshEntity(mob);
        return mob;
    }

    static void equal(GameTestHelper helper, Object expected, Object actual, String what) {
        helper.assertTrue(expected.equals(actual), what + ": expected " + expected + ", got " + actual);
    }

    static void near(GameTestHelper helper, double expected, double actual, String what) {
        helper.assertTrue(Math.abs(expected - actual) < 0.01, what + ": expected " + expected + ", got " + actual);
    }
}
