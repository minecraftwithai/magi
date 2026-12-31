package io.github.minecraftwithai.magi.tower;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

/** With nobody to fight, back to its place in the tower. */
final class GolemGoHomeGoal extends Goal {
    private static final double LAST_STEPS = 3;

    private final TowerGolem golem;
    private int untilPath;

    GolemGoHomeGoal(TowerGolem golem) {
        this.golem = golem;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return golem.getTarget() == null && !golem.isHome();
    }

    @Override
    public void start() {
        untilPath = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BlockPos home = golem.home();
        if (home.closerToCenterThan(golem.position(), LAST_STEPS)) {
            // It is too wide for a path to end just there.
            golem.getNavigation().stop();
            golem.getMoveControl().setWantedPosition(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.9);
        } else if (--untilPath <= 0 || golem.getNavigation().isDone()) {
            untilPath = 40;
            golem.getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.9);
        }
    }

    @Override
    public void stop() {
        golem.getNavigation().stop();
    }
}
