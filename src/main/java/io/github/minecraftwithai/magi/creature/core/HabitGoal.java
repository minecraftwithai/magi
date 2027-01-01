package io.github.minecraftwithai.magi.creature.core;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/** Now and then it stops and does something for a while, as eating the grass. */
public final class HabitGoal<T extends PathfinderMob & Moving> extends Goal {
    private final T me;
    private final String habit;
    private final int seldom;
    private final int ticks;
    private final BooleanSupplier when;
    private int left;

    /** In each tick that it may, one chance in {@code seldom}. */
    public HabitGoal(T me, String habit, int seldom, int ticks, BooleanSupplier when) {
        this.me = me;
        this.habit = habit;
        this.seldom = seldom;
        this.ticks = ticks;
        this.when = when;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private boolean may() {
        return me.getTarget() == null && me.hurtTime == 0 && !me.isVehicle() && !me.isPassenger() && when.getAsBoolean();
    }

    @Override
    public boolean canUse() {
        return me.mover().habit().isEmpty() && me.getRandom().nextInt(reducedTickDelay(seldom)) == 0 && may();
    }

    @Override
    public boolean canContinueToUse() {
        return left > 0 && may();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        left = ticks / 2 + me.getRandom().nextInt(ticks);
        me.getNavigation().stop();
        me.mover().habit(habit);
    }

    @Override
    public void tick() {
        left--;
    }

    @Override
    public void stop() {
        me.mover().habit("");
    }
}
