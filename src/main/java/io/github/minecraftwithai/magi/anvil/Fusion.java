package io.github.minecraftwithai.magi.anvil;

import io.github.minecraftwithai.magi.wand.Wand;
import io.github.minecraftwithai.magi.wand.WandItem;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Two wands made into one: the wood of the first, and the best core and thread of the two.
 *
 * @param wand      the result
 * @param leftovers the other core and the other thread, as new
 */
public record Fusion(ItemStack wand, List<ItemStack> leftovers) {
    private static final Comparator<Wand> BY_CORE = Comparator.comparingInt(Wand::attunement).thenComparingInt(Wand::progress);

    /** Empty if one of them is not a wand. */
    public static Optional<Fusion> of(ItemStack stays, ItemStack goes) {
        if (!(stays.getItem() instanceof WandItem) || !(goes.getItem() instanceof WandItem)) {
            return Optional.empty();
        }
        Wand first = Wand.in(stays);
        Wand second = Wand.in(goes);
        boolean firstCore = BY_CORE.compare(first, second) >= 0;
        boolean firstThread = first.thread().compareTo(second.thread()) >= 0;
        Wand core = firstCore ? first : second;
        Wand thread = firstThread ? first : second;
        Item otherCore = (firstCore ? second : first).core().item();
        Item otherThread = (firstThread ? second : first).thread().item();
        Wand result = new Wand(core.core(), thread.thread(), core.attunement(), core.progress(), thread.spells());
        return Optional.of(new Fusion(result.putIn(stays.copy()), Stream.of(otherCore, otherThread).map(ItemStack::new).toList()));
    }
}
