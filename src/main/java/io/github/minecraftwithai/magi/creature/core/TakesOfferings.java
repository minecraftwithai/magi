package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Someone who stays neutral, and gives something back. In the hand, or on the stone of its nest. */
public interface TakesOfferings {
    Offering offering();

    /** @return if it took it */
    boolean offer(Player player, ItemStack held);
}
