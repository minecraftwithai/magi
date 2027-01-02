package io.github.minecraftwithai.magi.book;

import io.github.minecraftwithai.magi.client.ReadingScreens;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** One of the five volumes that teach to prepare things. */
public final class RecipeBookItem extends Item {
    private final Volume volume;

    public RecipeBookItem(Volume volume, Properties properties) {
        super(properties);
        this.volume = volume;
    }

    public Volume volume() {
        return volume;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            ReadingScreens.open(volume);
        } else if (player instanceof ServerPlayer reader) {
            FieldNotes.read(reader, volume);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
