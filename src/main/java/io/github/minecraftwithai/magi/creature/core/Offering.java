package io.github.minecraftwithai.magi.creature.core;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What one of them takes in exchange for a gift: what is held, and for some of them also something that is carried. They are the tags
 * {@code offerings/<who>} and {@code offerings/<who>_with}.
 */
public record Offering(TagKey<Item> held, TagKey<Item> carried) {
    public static Offering of(String who) {
        return new Offering(ItemTags.create(Magi.id("offerings/" + who)), ItemTags.create(Magi.id("offerings/" + who + "_with")));
    }

    private boolean isOne() {
        return !ForgeRegistries.ITEMS.tags().isKnownTagName(carried) || ForgeRegistries.ITEMS.tags().getTag(carried).isEmpty();
    }

    private ItemStack found(Player player) {
        return player.getInventory().items.stream().filter(stack -> stack.is(carried)).findFirst()
                .orElseGet(() -> player.getOffhandItem().is(carried) ? player.getOffhandItem() : ItemStack.EMPTY);
    }

    /** Takes it all, or tells what is missing and takes nothing. */
    public boolean take(Player player, ItemStack stack) {
        ItemStack other = isOne() ? ItemStack.EMPTY : found(player);
        boolean free = player.getAbilities().instabuild;
        if (!isOne() && other.isEmpty() && !free) {
            player.displayClientMessage(Component.translatable("magi.offering.missing", ForgeRegistries.ITEMS.tags().getTag(carried).stream()
                    .findFirst().orElseThrow().getDescription()), true);
            return false;
        }
        if (!free) {
            stack.shrink(1);
            other.shrink(1);
        }
        return true;
    }
}
