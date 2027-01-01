package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** What an attack does when it lands. */
@FunctionalInterface
public interface Blow {
    void land(Mob me, LivingEntity target);

    default Blow and(Blow other) {
        return (me, target) -> {
            land(me, target);
            other.land(me, target);
        };
    }
}
