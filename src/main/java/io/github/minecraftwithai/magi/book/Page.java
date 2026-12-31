package io.github.minecraftwithai.magi.book;

import io.github.minecraftwithai.magi.MagiItems;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/**
 * The loose pages: one for each spell, and some that tell a secret. A page only explains; who teaches is the altar. The
 * ones without a catalyst here are of spells to come: they are written, but are not in any chest yet.
 */
public enum Page {
    LEVITATE(PageColor.FORCE, 2, () -> MagiItems.RAVEN_FEATHER.get()),
    REPULSE(PageColor.FORCE, 3, () -> MagiItems.ELIXIR_JELLY.get()),
    FIRE(PageColor.FIRE, 4, () -> MagiItems.EMBER_MOSS.get()),
    BREATHING(PageColor.WATER, 5, () -> MagiItems.MOON_KELP.get()),
    TOWER_SECRET,
    ROSE_SECRET,

    SMOKE(PageColor.DARK, 3),
    WATER(PageColor.WATER, 4),
    SHRINK(PageColor.BEAST, 6),
    HARM(PageColor.FORCE, 6),
    BRIDGE(PageColor.FORCE, 6),
    WIND_CLOUD(PageColor.STORM, 7),
    BEWITCHED_FOOD(PageColor.DARK, 7),
    BANISH(PageColor.FORCE, 8),
    ICE(PageColor.ICE, 8),
    SONIC(PageColor.STORM, 8),
    SPECTRAL_TOOLS(PageColor.FORCE, 9),
    PROTECTION(PageColor.FORCE, 10),
    ENCHANT(PageColor.FORCE, 10),
    BLOOD(PageColor.DARK, 11),
    SPECTRAL_BLOCKS(PageColor.FORCE, 11),
    DEATH(PageColor.DARK, 12),
    THUNDER(PageColor.STORM, 12),
    EXPLOSION(PageColor.FIRE, 13),
    TELEPORT(PageColor.FORCE, 14),
    SUMMON(PageColor.BEAST, 15),
    POSSESS(PageColor.DARK, 16),
    MAGIC_PISTOL(PageColor.FORCE, 16),
    SMOKE_FLIGHT(PageColor.DARK, 17),
    LAY_EGGS(PageColor.DARK, 18),
    TURN_TIME(PageColor.STORM, 18);

    private final PageColor color;
    private final int level;
    private final Supplier<Item> catalyst;

    /** A secret. */
    Page() {
        this(PageColor.SECRET, 0);
    }

    Page(PageColor color, int level) {
        this(color, level, null);
    }

    Page(PageColor color, int level, Supplier<Item> catalyst) {
        this.color = color;
        this.level = level;
        this.catalyst = catalyst;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String itemName() {
        return id() + "_page";
    }

    public PageColor color() {
        return color;
    }

    /** Of Magic, to learn the spell; 0 for a secret. */
    public int level() {
        return level;
    }

    /** What the altar takes to teach it. Empty for a secret, and for a spell whose catalyst is still to come. */
    public Optional<Item> catalyst() {
        return Optional.ofNullable(catalyst).map(Supplier::get);
    }

    public Component title() {
        return Component.translatable("magi.page." + id());
    }

    public Component text() {
        Component text = Component.translatable("magi.page." + id() + ".text");
        if (color == PageColor.SECRET) {
            return text;
        }
        Component wanted = catalyst().map(Item::getDescription).orElseGet(() -> Component.translatable("magi.page." + id() + ".catalyst"));
        return Component.empty().append(text).append("\n").append(Component.translatable("magi.page.needs", level, wanted));
    }
}
