package io.github.minecraftwithai.magi.creature.dragon;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Element;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/** What makes each dragon another one. */
public enum DragonKind {
    FIRE(Element.FIRE, 1, "attack_claw", BossBarColor.RED, () -> MagiItems.FIRE_DRAGON_SCALE.get()),
    /** Slower, and heavier. */
    ICE(Element.ICE, 1.125, "attack_claw", BossBarColor.WHITE, () -> MagiItems.ICE_DRAGON_SCALE.get()),
    LIGHTNING(Element.LIGHTNING, 0.85, "attack_slam", BossBarColor.YELLOW, () -> MagiItems.LIGHTNING_DRAGON_SCALE.get()),
    WATER(Element.WATER, 1, "attack_claw", BossBarColor.BLUE, () -> MagiItems.WATER_DRAGON_SCALE.get());

    private final Element element;
    private final double tempo;
    private final String strike;
    private final BossBarColor color;
    private final Supplier<Item> scale;
    private final TagKey<Item> offerings;

    DragonKind(Element element, double tempo, String strike, BossBarColor color, Supplier<Item> scale) {
        this.element = element;
        this.tempo = tempo;
        this.strike = strike;
        this.color = color;
        this.scale = scale;
        offerings = ItemTags.create(Magi.id("offerings/" + name().toLowerCase(Locale.ROOT) + "_dragon"));
    }

    static DragonKind of(EntityType<?> type) {
        return type == MagiEntities.FIRE_DRAGON.get() ? FIRE : type == MagiEntities.ICE_DRAGON.get() ? ICE
                : type == MagiEntities.LIGHTNING_DRAGON.get() ? LIGHTNING : WATER;
    }

    public Element element() {
        return element;
    }

    BossBarColor color() {
        return color;
    }

    public Item scale() {
        return scale.get();
    }

    /** What it takes in exchange for a scale. */
    public TagKey<Item> offerings() {
        return offerings;
    }

    boolean flies() {
        return this != WATER;
    }

    String strike() {
        return strike;
    }

    private int time(int ticks) {
        return (int) Math.round(ticks * tempo);
    }

    /** The moves of all of them were made over those of the fire one. */
    Act act(String move, int ticks, int moment) {
        return Act.of(move, time(ticks), time(moment));
    }

    Act act(String move, int ticks, int from, int to, int every) {
        return Act.during(move, time(ticks), time(from), time(to), every);
    }
}
