package io.github.minecraftwithai.magi.arms;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** In the hand it is a sword. Anywhere else in the inventory, it leaves as a {@link WatcherBlade}. */
public final class WatcherSword extends Weapon {
    public WatcherSword(Make make) {
        super(make);
    }

    /** The first one that is not in a hand. */
    static ItemStack resting(Player player) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (stack.getItem() instanceof WatcherSword && i != player.getInventory().selected) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (!level.isClientSide && holder instanceof Player player && player.tickCount % 10 == 0 && player.isAlive() && !player.isSpectator()
                && resting(player) == stack && WatcherBlade.of(player).isEmpty()) {
            WatcherBlade.around(player);
        }
    }
}
