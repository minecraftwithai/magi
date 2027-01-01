package io.github.minecraftwithai.magi.creature.core;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/** Goes after who it is angry with and chooses, among its attacks, one that reaches from where it is. */
public final class FightGoal<T extends PathfinderMob & Moving> extends Goal {
    private static final int NEW_PATH = 8;

    private final T me;
    private final double speed;
    private final double distance;
    private final int pause;
    private final List<Attack> attacks;
    private final long[] ready;
    private long next;
    private int untilPath;

    /** {@code distance} is how far it likes to fight from, 0 if as near as it can; {@code pause}, what it waits after any attack. */
    public FightGoal(T me, double speed, double distance, int pause, List<Attack> attacks) {
        this.me = me;
        this.speed = speed;
        this.distance = distance;
        this.pause = pause;
        this.attacks = attacks;
        ready = new long[attacks.size()];
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = me.getTarget();
        return target != null && target.isAlive() && !(target instanceof Player player && (player.isCreative() || player.isSpectator()));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        untilPath = 0;
    }

    @Override
    public void stop() {
        me.getNavigation().stop();
        if (!canUse()) {
            me.setTarget(null);
        }
    }

    @Override
    public void tick() {
        LivingEntity target = me.getTarget();
        if (target == null) {
            return;
        }
        me.getLookControl().setLookAt(target, 30, 30);
        long now = me.level().getGameTime();
        double gap = Blows.gap(me, target);
        boolean sees = me.getSensing().hasLineOfSight(target);
        if (now >= next && sees && !me.mover().isBusy()) {
            List<Integer> fit = new ArrayList<>();
            for (int i = 0; i < attacks.size(); i++) {
                Attack one = attacks.get(i);
                if (now >= ready[i] && gap >= one.from() && gap <= one.to() && one.when().test(target)) {
                    fit.add(i);
                }
            }
            if (!fit.isEmpty()) {
                int chosen = fit.get(me.getRandom().nextInt(fit.size()));
                Attack attack = attacks.get(chosen);
                next = now + attack.act().ticks() + pause;
                ready[chosen] = now + attack.act().ticks() + attack.rest();
                me.mover().begin(attack.act(), target, () -> {
                    if (target.isAlive()) {
                        attack.blow().land(me, target);
                    }
                });
                return;
            }
        }
        if (--untilPath > 0) {
            return;
        }
        untilPath = NEW_PATH;
        if (distance > 0 && sees && gap <= distance) {
            if (gap < distance * 0.5) {
                var away = me.position().subtract(target.position()).normalize().scale(4).add(me.position());
                me.getNavigation().moveTo(away.x, away.y, away.z, speed);
            } else {
                me.getNavigation().stop();
            }
        } else {
            me.getNavigation().moveTo(target, speed);
        }
    }
}
