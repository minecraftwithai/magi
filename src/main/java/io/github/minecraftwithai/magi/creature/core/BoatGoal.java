package io.github.minecraftwithai.magi.creature.core;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Comes under a boat and pulls it until it turns over. */
public final class BoatGoal<T extends Beast> extends Goal {
    private static final double SEES = 24;
    private static final int TURNS = 70;
    private static final double PULL = 0.06;

    private final T me;
    private final String habit;
    @Nullable
    private Boat boat;
    private int pulled;

    public BoatGoal(T me, String habit) {
        this.me = me;
        this.habit = habit;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isTaken(Boat one) {
        return one.isAlive() && one.getFirstPassenger() instanceof Player player && !player.isCreative() && !player.isSpectator();
    }

    @Override
    public boolean canUse() {
        if (me.getTarget() == null || !(me.getTarget().getVehicle() instanceof Boat under) || !isTaken(under) || me.distanceTo(under) > SEES) {
            return false;
        }
        boat = under;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return boat != null && isTaken(boat) && me.distanceTo(boat) < SEES && !me.mover().isBusy();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        pulled = 0;
    }

    @Override
    public void tick() {
        // The game only asks every other tick if this is over: the boat may be gone already.
        if (boat == null) {
            return;
        }
        me.getLookControl().setLookAt(boat);
        if (me.distanceTo(boat) > me.getBbWidth() * 0.5 + 3) {
            me.mover().habit("");
            me.getNavigation().moveTo(boat.getX(), boat.getY() - 1, boat.getZ(), 1.4);
            return;
        }
        me.getNavigation().stop();
        me.mover().habit(habit);
        Vec3 way = me.position().subtract(boat.position()).normalize().scale(PULL);
        // Who rows it moves it in their own game: it has to be told.
        boat.setDeltaMovement(boat.getDeltaMovement().add(way.x, -0.02, way.z));
        boat.hurtMarked = true;
        if (pulled % 10 == 0) {
            me.playSound(SoundEvents.BOAT_PADDLE_WATER, 1, 0.6f);
        }
        if (++pulled >= TURNS) {
            boat.ejectPassengers();
            boat.spawnAtLocation(boat.getDropItem());
            boat.discard();
            boat = null;
        }
    }

    @Override
    public void stop() {
        me.mover().habit("");
        boat = null;
    }
}
