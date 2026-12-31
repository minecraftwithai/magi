package io.github.minecraftwithai.magi;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/** The four witch roses. The effect is the one of a suspicious stew made with it. */
public enum RoseColor {
    VIOLET(() -> MobEffects.NIGHT_VISION),
    BLACK(() -> MobEffects.BLINDNESS),
    WINE(() -> MobEffects.REGENERATION),
    EMBER(() -> MobEffects.FIRE_RESISTANCE);

    private final Supplier<MobEffect> stew;

    RoseColor(Supplier<MobEffect> stew) {
        this.stew = stew;
    }

    Supplier<MobEffect> stew() {
        return stew;
    }

    public String blockName() {
        return name().toLowerCase(Locale.ROOT) + "_witch_rose";
    }
}
