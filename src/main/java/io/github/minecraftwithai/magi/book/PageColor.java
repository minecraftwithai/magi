package io.github.minecraftwithai.magi.book;

import java.util.Locale;

/** The kind of a spell, which is the color of its page. */
public enum PageColor {
    /** Fire and explosions. */
    FIRE(0x3a0f06),
    /** Water and breathing. */
    WATER(0x0c2450),
    ICE(0x174a70),
    /** Thunder, wind and time. */
    STORM(0x5e3806),
    /** Creatures and their size. */
    BEAST(0x142409),
    /** Force, spectres, protection and jumps. */
    FORCE(0x240b3e),
    DARK(0xd8a0a8),
    /** No spell: something about the world. */
    SECRET(0x6a4210);

    private final int ink;

    PageColor(int ink) {
        this.ink = ink;
    }

    public int ink() {
        return ink;
    }

    /** The state of the pieces of the screen. */
    public String state() {
        return name().toLowerCase(Locale.ROOT);
    }
}
