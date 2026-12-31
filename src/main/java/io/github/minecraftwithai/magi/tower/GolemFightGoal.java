package io.github.minecraftwithai.magi.tower;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Near, the two fists. Far, or where it cannot go, a boulder. */
final class GolemFightGoal extends Goal {
    private static final double SLAM_FROM = 3.6;
    private static final double THROW_FROM = 6;
    private static final int REST_AFTER_SLAM = 20;
    private static final int REST_AFTER_THROW = 70;

    private final TowerGolem golem;
    private long nextSlam;
    private long nextThrow;
    private int untilPath;

    GolemFightGoal(TowerGolem golem) {
        this.golem = golem;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return golem.getTarget() != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        golem.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = golem.getTarget();
        if (target == null || !golem.mayFight(target)) {
            golem.setTarget(null);
            return;
        }
        golem.getLookControl().setLookAt(target, 30, 30);
        long now = golem.level().getGameTime();
        double far = target.position().subtract(golem.position()).horizontalDistance();
        boolean sees = golem.hasLineOfSight(target);
        if (sees && far <= SLAM_FROM && Math.abs(target.getY() - golem.getY()) <= 2) {
            golem.getNavigation().stop();
            if (now >= nextSlam) {
                nextSlam = now + TowerGolem.Act.SLAM.ticks + REST_AFTER_SLAM;
                golem.begin(TowerGolem.Act.SLAM);
            }
            return;
        }
        if (--untilPath <= 0) {
            untilPath = 10;
            golem.getNavigation().moveTo(target, 1);
        }
        boolean cannotReach = golem.getNavigation().getPath() == null || !golem.getNavigation().getPath().canReach();
        if (sees && now >= nextThrow && (far >= THROW_FROM || cannotReach)) {
            nextThrow = now + TowerGolem.Act.THROW.ticks + REST_AFTER_THROW;
            golem.begin(TowerGolem.Act.THROW);
        }
    }
}
