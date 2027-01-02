package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

/** When it is night, and where it always is. */
public final class Nights {
    private static final TagKey<Biome> ENDLESS = TagKey.create(Registries.BIOME, Magi.id("endless_night"));

    private Nights() {
    }

    /** The sun never comes to these lands. */
    public static boolean isEndless(LevelReader level, BlockPos pos) {
        return level.getBiome(pos).is(ENDLESS);
    }

    public static boolean isNight(Level level, BlockPos pos) {
        return level.isNight() || isEndless(level, pos);
    }

    public static boolean isNight(Entity who) {
        return isNight(who.level(), who.blockPosition());
    }

    public static boolean isFullMoon(Entity who) {
        return who.level().getMoonPhase() == 0 && isNight(who);
    }
}
