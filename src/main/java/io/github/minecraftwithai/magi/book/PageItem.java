package io.github.minecraftwithai.magi.book;

import io.github.minecraftwithai.magi.client.ReadingScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A page to be read, as many times as one wants. */
public final class PageItem extends Item {
    private final Page page;

    public PageItem(Page page, Properties properties) {
        super(properties);
        this.page = page;
    }

    public Page page() {
        return page;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.magi.page", page.title());
    }

    @Override
    public Component getDescription() {
        return getName(ItemStack.EMPTY);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            ReadingScreens.open(page);
        } else if (player instanceof ServerPlayer reader) {
            FieldNotes.read(reader, page);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
