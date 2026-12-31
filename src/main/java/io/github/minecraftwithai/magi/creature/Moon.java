package io.github.minecraftwithai.magi.creature;

import java.util.Locale;
import net.minecraft.world.level.LevelTimeAccess;

/** The four looks of the moon. The game has eight phases: the ones between new and full are the same moon growing. */
public enum Moon {
    NEW, WAXING, FULL, WANING;

    private static final int GAME_FULL = 0;
    private static final int GAME_NEW = 4;

    public static Moon of(LevelTimeAccess level) {
        return ofPhase(level.getMoonPhase());
    }

    /** @param phase of the game, from 0, which is full, to 7 */
    static Moon ofPhase(int phase) {
        if (phase == GAME_FULL) {
            return FULL;
        }
        if (phase == GAME_NEW) {
            return NEW;
        }
        return phase < GAME_NEW ? WANING : WAXING;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
