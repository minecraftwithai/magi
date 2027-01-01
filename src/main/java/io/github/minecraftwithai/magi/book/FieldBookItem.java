package io.github.minecraftwithai.magi.book;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A book that writes itself while it is carried. What is written is of the player: another copy of it says the same. */
public final class FieldBookItem extends Item {
    private final FieldBook book;

    public FieldBookItem(FieldBook book, Properties properties) {
        super(properties);
        this.book = book;
    }

    public FieldBook book() {
        return book;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer reader) {
            FieldNotes.open(reader, book);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
