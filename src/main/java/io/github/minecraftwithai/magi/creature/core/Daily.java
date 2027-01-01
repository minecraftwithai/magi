package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

/** What a creature gives only once in each day of the world. */
public final class Daily {
    private static final int DAY = 24000;

    private final String tag;
    private long last = -1;

    public Daily(String tag) {
        this.tag = tag;
    }

    public boolean isReady(Level level) {
        return last != level.getDayTime() / DAY;
    }

    public void use(Level level) {
        last = level.getDayTime() / DAY;
    }

    public void save(CompoundTag saved) {
        saved.putLong(tag, last);
    }

    public void load(CompoundTag saved) {
        last = saved.contains(tag) ? saved.getLong(tag) : -1;
    }
}
