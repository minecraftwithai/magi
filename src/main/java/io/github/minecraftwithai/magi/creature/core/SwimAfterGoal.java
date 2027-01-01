package io.github.minecraftwithai.magi.creature.core;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

/** As a wolf goes after its friend, but in the water, where the one of the game does not work. */
public final class SwimAfterGoal extends Goal {
    private static final double LOST = 20;
    private static final int OFTEN = 10;

    private final Pet me;
    private final double speed;
    private final double far;
    private final double near;
    @Nullable
    private LivingEntity friend;

    public SwimAfterGoal(Pet me, double speed, double far, double near) {
        this.me = me;
        this.speed = speed;
        this.far = far;
        this.near = near;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean mayGo() {
        return friend != null && friend.isAlive() && friend.isInWater() && !me.isOrderedToSit() && !me.isPassenger();
    }

    @Override
    public boolean canUse() {
        friend = me.getOwner();
        return mayGo() && me.distanceTo(friend) > far;
    }

    @Override
    public boolean canContinueToUse() {
        return mayGo() && me.distanceTo(friend) > near;
    }

    @Override
    public void tick() {
        me.getLookControl().setLookAt(friend);
        if (me.distanceTo(friend) > LOST) {
            me.moveTo(friend.getX(), friend.getY(), friend.getZ());
            me.getNavigation().stop();
        } else if (me.tickCount % OFTEN == 0 || me.getNavigation().isDone()) {
            me.getNavigation().moveTo(friend, speed);
        }
    }

    @Override
    public void stop() {
        me.getNavigation().stop();
    }
}
