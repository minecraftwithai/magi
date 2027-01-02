package io.github.minecraftwithai.magi.crystal;

import io.github.minecraftwithai.magi.Magi;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.MapColor;

/** The six crystals, each one of a school of magic, and what a staff of each one shoots. */
public enum Vein {
    SAP("sap", 0xbac92a, MapColor.COLOR_LIGHT_GREEN, 3, 1.1, 20, ParticleTypes.ITEM_SLIME, () -> SoundEvents.SLIME_ATTACK),
    EMBER("fire", 0xf66d08, MapColor.COLOR_ORANGE, 4, 1.2, 20, ParticleTypes.FLAME, () -> SoundEvents.BLAZE_SHOOT),
    FROST("ice", 0x9fd6e4, MapColor.ICE, 4, 1.2, 20, ParticleTypes.SNOWFLAKE, () -> SoundEvents.GLASS_BREAK),
    STORM("lightning", 0xf0d83a, MapColor.COLOR_YELLOW, 5, 2.6, 28, ParticleTypes.ELECTRIC_SPARK, () -> SoundEvents.TRIDENT_RETURN),
    TIDE("water", 0x47c4b4, MapColor.COLOR_CYAN, 3, 1.3, 22, ParticleTypes.SPLASH, () -> SoundEvents.DOLPHIN_SPLASH),
    VEIL("darkness", 0x8141a3, MapColor.COLOR_PURPLE, 4, 0.9, 22, ParticleTypes.WITCH, () -> SoundEvents.SOUL_ESCAPE);

    private final ResourceLocation school;
    private final int color;
    private final MapColor mapColor;
    private final float damage;
    private final double speed;
    private final double range;
    private final ParticleOptions sparks;
    private final Supplier<SoundEvent> sound;

    Vein(String school, int color, MapColor mapColor, float damage, double speed, double range, ParticleOptions sparks, Supplier<SoundEvent> sound) {
        this.school = Magi.id(school);
        this.color = color;
        this.mapColor = mapColor;
        this.damage = damage;
        this.speed = speed;
        this.range = range;
        this.sparks = sparks;
        this.sound = sound;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The tag of the spells of its school: what changes the school asks for this name. */
    public ResourceLocation school() {
        return school;
    }

    public int color() {
        return color;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    float damage() {
        return damage;
    }

    /** In blocks for each tick. */
    double speed() {
        return speed;
    }

    double range() {
        return range;
    }

    ParticleOptions sparks() {
        return sparks;
    }

    SoundEvent sound() {
        return sound.get();
    }
}
