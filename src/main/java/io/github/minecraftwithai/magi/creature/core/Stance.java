package io.github.minecraftwithai.magi.creature.core;

/** How a creature is while it does nothing in particular: the move, how fast it plays, and if its head follows what it sees. */
public record Stance(String move, float rate, boolean looks) {
    public static Stance of(String move) {
        return new Stance(move, 1, true);
    }

    /** With its head in its place. */
    public static Stance still(String move) {
        return new Stance(move, 1, false);
    }

    /** As it is when a move begins, without going on with it. */
    public static Stance before(String move) {
        return new Stance(move, 0, false);
    }

    public Stance at(float rate) {
        return new Stance(move, rate, looks);
    }
}
