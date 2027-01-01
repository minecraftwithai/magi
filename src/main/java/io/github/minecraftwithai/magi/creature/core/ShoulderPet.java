package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** So small that it goes on the shoulder of its friend. They crouch for a moment to put it down. */
public abstract class ShoulderPet extends Pet {
    private static final int CROUCHED = 15;
    private static final double SIDE = 0.36;
    private static final double UP = 1.42;
    private static final double LOWER = 0.3;

    private int crouched;

    protected ShoulderPet(EntityType<? extends ShoulderPet> type, Level level) {
        super(type, level);
    }

    @Nullable
    public Player bearer() {
        return getVehicle() instanceof Player player ? player : null;
    }

    @Override
    protected InteractionResult play(Player player, InteractionHand hand) {
        if (player.isCrouching()) {
            return super.play(player, hand);
        }
        if (!level().isClientSide && player.getPassengers().isEmpty()) {
            climb(player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    public void climb(Player player) {
        setOrderedToSit(false);
        setTarget(null);
        if (startRiding(player, true)) {
            playSound(SoundEvents.ITEM_PICKUP, 0.4f, 1.4f);
            tell(player);
        }
    }

    /** The game tells everyone who rides whom, but not the one who is ridden. */
    private static void tell(Entity bearer) {
        if (bearer instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetPassengersPacket(player));
        }
    }

    @Override
    public void stopRiding() {
        Entity before = getVehicle();
        super.stopRiding();
        if (before != null && !level().isClientSide && getVehicle() == null) {
            tell(before);
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        Player player = bearer();
        if (player == null) {
            return;
        }
        Vec3 side = Vec3.directionFromRotation(0, player.yBodyRot + 90).scale(SIDE);
        setPos(player.getX() + side.x, player.getY() + UP - (player.isCrouching() ? LOWER : 0), player.getZ() + side.z);
        setDeltaMovement(Vec3.ZERO);
        yRotO = getYRot();
        mover().turnTo(player.yBodyRot);
        fallDistance = 0;
    }

    @Override
    protected void live(ServerLevel level) {
        Player player = bearer();
        if (player == null) {
            return;
        }
        crouched = player.isCrouching() && player.onGround() ? crouched + 1 : 0;
        if (crouched > CROUCHED || player.isSpectator() || player.isSleeping()) {
            crouched = 0;
            stopRiding();
            setPos(player.position());
        } else {
            ride(level, player);
        }
    }

    /** What it does for who carries it. */
    protected void ride(ServerLevel level, Player player) {
    }

    @Override
    public boolean isInWall() {
        return !isPassenger() && super.isInWall();
    }
}
