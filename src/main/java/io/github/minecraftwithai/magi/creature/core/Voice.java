package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

/** Sounds of the game, in another pitch. */
public record Voice(@Nullable SoundEvent ambient, SoundEvent hurt, SoundEvent death, float pitch, float volume) {
    public static Voice of(@Nullable SoundEvent ambient, SoundEvent hurt, SoundEvent death, float pitch) {
        return new Voice(ambient, hurt, death, pitch, 1);
    }

    public Voice loud(float volume) {
        return new Voice(ambient, hurt, death, pitch, volume);
    }
}
