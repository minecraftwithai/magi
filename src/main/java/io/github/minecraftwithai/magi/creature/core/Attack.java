package io.github.minecraftwithai.magi.creature.core;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;

/** One of the ways a creature fights: from and to how far, how long before it does it again, and when. */
public record Attack(Act act, double from, double to, int rest, Blow blow, Predicate<LivingEntity> when) {
    public static Attack near(Act act, double reach, int rest, Blow blow) {
        return new Attack(act, 0, reach, rest, blow, target -> true);
    }

    public static Attack far(Act act, double from, double to, int rest, Blow blow) {
        return new Attack(act, from, to, rest, blow, target -> true);
    }

    public Attack when(Predicate<LivingEntity> when) {
        return new Attack(act, from, to, rest, blow, when);
    }
}
