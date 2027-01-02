package io.github.minecraftwithai.magi.craft;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Grinds what is beside it in the crafting grid, and stays there. */
public final class MortarItem extends Item {
    public MortarItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copyWithCount(1);
    }
}
