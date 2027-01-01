package io.github.minecraftwithai.magi.creature.core;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;

/** The goals that most of them have. */
public final class Hunter {
    private Hunter() {
    }

    /** Looks at the players and around. */
    public static void watches(PathfinderMob me, int priority) {
        me.goalSelector.addGoal(priority, new LookAtPlayerGoal(me, Player.class, 8));
        me.goalSelector.addGoal(priority + 1, new RandomLookAroundGoal(me));
    }

    /** Peaceful until someone hits it: then all of its kind near answer. */
    public static void answers(PathfinderMob me) {
        me.targetSelector.addGoal(1, new HurtByTargetGoal(me).setAlertOthers());
    }

    public static void hunts(PathfinderMob me, Predicate<LivingEntity> whom) {
        answers(me);
        me.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(me, Player.class, 10, true, false, whom));
    }

    public static void hunts(PathfinderMob me) {
        hunts(me, one -> true);
    }

    /** Who a creature of the water can reach. */
    public static boolean isInReachOfWater(LivingEntity one) {
        return one.isInWater() || one.getVehicle() instanceof Boat;
    }
}
