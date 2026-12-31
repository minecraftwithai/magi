package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Shows the bar of the wizard while it is in a hand. Using it casts the selected spell, as the key of jAPI does. */
public final class WandItem extends Item {
    private final Wood wood;

    public WandItem(Wood wood, Properties properties) {
        super(properties);
        this.wood = wood;
    }

    public Wood wood() {
        return wood;
    }

    /** The wood that counts: with a wand in each hand, the one of the main hand. */
    public static Optional<Wood> heldWood(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof WandItem wand) {
                return Optional.of(wand.wood);
            }
        }
        return Optional.empty();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player who, InteractionHand hand) {
        ItemStack wand = who.getItemInHand(hand);
        Optional<ResourceLocation> spell = Powers.selected(who, Wizard.PATH);
        if (spell.isEmpty()) {
            return InteractionResultHolder.pass(wand);
        }
        if (who instanceof ServerPlayer player) {
            Powers.press(player, spell.get()).reasons().stream().findFirst()
                    .ifPresent(reason -> player.displayClientMessage(reason, true));
        }
        return InteractionResultHolder.sidedSuccess(wand, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".effect").withStyle(ChatFormatting.GRAY));
    }
}
