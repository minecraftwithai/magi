package io.github.minecraftwithai.magi.creature.core;

/**
 * Something a creature does once, as a bite: the name of the move, how many ticks it takes, and when what matters happens
 * ({@code from}), or from when to when and how often.
 */
public record Act(String move, int ticks, int from, int to, int every) {
    public static Act of(String move, int ticks, int moment) {
        return new Act(move, ticks, moment, moment, 1);
    }

    /** As a breath, that hurts from one moment to another. */
    public static Act during(String move, int ticks, int from, int to, int every) {
        return new Act(move, ticks, from, to, every);
    }

    boolean matters(int tick) {
        return tick >= from && tick <= to && (tick - from) % every == 0;
    }
}
