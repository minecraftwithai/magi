package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.magi.MagiItems;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** How the mana goes through a wand, from the simplest to the most evolved. What each one does is in {@link WandEffects}. */
public enum WandThread {
    STRING(() -> Items.STRING, 0xc8c8c8),
    MOON_THREAD(() -> MagiItems.MOON_THREAD.get(), 0x8fc4ff),
    WEB_BALL(() -> MagiItems.WEB_BALL.get(), 0xa6e8cc),
    UNICORN_LOCK(() -> MagiItems.UNICORN_LOCK.get(), 0xf4b4dc),
    ROYAL_SILK(() -> MagiItems.ROYAL_SILK.get(), 0xffd24a);

    private final Supplier<Item> item;
    private final int color;

    WandThread(Supplier<Item> item, int color) {
        this.item = item;
        this.color = color;
    }

    public Item item() {
        return item.get();
    }

    public int color() {
        return color;
    }

    String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Optional<WandThread> of(ItemStack stack) {
        return Arrays.stream(values()).filter(thread -> stack.is(thread.item())).findFirst();
    }

    static Optional<WandThread> byId(String id) {
        return Arrays.stream(values()).filter(thread -> thread.id().equals(id)).findFirst();
    }
}
