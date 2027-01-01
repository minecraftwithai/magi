package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Every wall is a ladder to who has them in a hand. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class SpiderGloves extends Weapon {
    private static final double UP = 0.2;
    private static final double DOWN = -0.15;
    private static final double NEAR = 0.06;

    public SpiderGloves(Make make) {
        super(make);
    }

    private static boolean holds(Player player) {
        return player.getMainHandItem().getItem() instanceof SpiderGloves || player.getOffhandItem().getItem() instanceof SpiderGloves;
    }

    /** If a wall is at arm's length, at any height of the body but not under it. */
    static boolean isAtWall(Player player) {
        AABB body = player.getBoundingBox();
        return !player.level().noCollision(player, new AABB(body.minX - NEAR, body.minY + 0.1, body.minZ - NEAR, body.maxX + NEAR, body.maxY - 0.1,
                body.maxZ + NEAR));
    }

    /** Who plays moves in their own game; the server only forgets how far they fell. */
    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || !holds(player) || player.isSpectator() || player.getAbilities().flying || player.isInWater()
                || player.isInLava() || player.isPassenger() || player.isFallFlying() || !isAtWall(player)) {
            return;
        }
        player.resetFallDistance();
        if (player.level().isClientSide && player.isLocalPlayer()) {
            climb(player);
        }
    }

    static void climb(Player player) {
        Vec3 way = player.getDeltaMovement();
        if (player.horizontalCollision && player.zza > 0) {
            player.setDeltaMovement(way.x, UP, way.z);
        } else if (!player.onGround() && way.y < 0) {
            player.setDeltaMovement(way.x, player.isCrouching() ? 0 : Math.max(way.y, DOWN), way.z);
        }
    }
}
