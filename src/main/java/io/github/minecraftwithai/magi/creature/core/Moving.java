package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** A creature that has a file with its shapes and moves. */
public interface Moving {
    Mover mover();

    /** Asked in every frame, in the client. */
    Stance stance();

    default String deathMove() {
        return "death";
    }

    /** If it stops what it was doing for a moment when it is hurt. */
    default boolean showsPain() {
        return true;
    }

    /** Another shape for the moves that do not have their own, as with a saddle; empty for the one it always has. */
    default String form() {
        return "";
    }

    /** Over the size of its kind. */
    default float bodyScale() {
        return 1;
    }

    /** From where it bites, spits and blows. */
    default Vec3 mouth() {
        Mob me = (Mob) this;
        return me.getEyePosition().add(Vec3.directionFromRotation(0, me.yBodyRot).scale(me.getBbWidth() * 0.6));
    }
}
