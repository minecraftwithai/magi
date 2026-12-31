package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.magi.MagiItems;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** What gives a wand its strength, from the weakest to the strongest. Each one has ten points of attunement. */
public enum Core {
    GROVE_BRANCH(() -> MagiItems.GROVE_BRANCH.get(), 0x7ad65a),
    PALE_BONE(() -> MagiItems.PALE_BONE.get(), 0xe6f0fa),
    BASILISK_FANG(() -> MagiItems.BASILISK_FANG.get(), 0xb978ff),
    GOLEM_CORE(() -> MagiItems.GOLEM_CORE.get(), 0xffb935),
    DRAGON_HEART(() -> MagiItems.DRAGON_HEART.get(), 0xff6a4a);

    private static final int POINTS = 10;
    /** The attunement of the best wand. */
    public static final int HIGHEST = POINTS * values().length;

    private final Supplier<Item> item;
    private final int color;

    Core(Supplier<Item> item, int color) {
        this.item = item;
        this.color = color;
    }

    public Item item() {
        return item.get();
    }

    /** Of its aura. */
    public int color() {
        return color;
    }

    public int lowest() {
        return ordinal() * POINTS + 1;
    }

    public int highest() {
        return (ordinal() + 1) * POINTS;
    }

    /** How many spells one point of attunement asks for. */
    public int spellsForAPoint() {
        return 20 + 10 * ordinal();
    }

    String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Optional<Core> of(ItemStack stack) {
        return Arrays.stream(values()).filter(core -> stack.is(core.item())).findFirst();
    }

    static Optional<Core> byId(String id) {
        return Arrays.stream(values()).filter(core -> core.id().equals(id)).findFirst();
    }
}
