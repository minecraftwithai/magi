package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.Arrays;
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

/**
 * Shows the bar of the wizard while it is in a hand. Using it casts the selected spell, as the key of jAPI does. What is
 * inside it is a {@link Wand}.
 */
public final class WandItem extends Item {
    private final Wood wood;

    public WandItem(Wood wood, Properties properties) {
        super(properties);
        this.wood = wood;
    }

    public Wood wood() {
        return wood;
    }

    /** The wand that counts: with one in each hand, the one of the main hand. */
    public static Optional<ItemStack> held(Player player) {
        return Arrays.stream(InteractionHand.values()).map(player::getItemInHand).filter(stack -> stack.getItem() instanceof WandItem)
                .findFirst();
    }

    public static Optional<Wood> heldWood(Player player) {
        return held(player).map(stack -> ((WandItem) stack.getItem()).wood);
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

    /** The hand does not go down and up each time the wand learns. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem()) || Wand.in(before).thread() != Wand.in(after).thread();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".effect").withStyle(ChatFormatting.GRAY));
        Wand wand = Wand.in(stack);
        lines.add(line("magi.wand.core", wand.core().item().getDescription(), wand.core().color()));
        lines.add(line("magi.wand.thread", wand.thread().item().getDescription(), wand.thread().color()));
        lines.add(line("magi.wand.attunement", Component.translatable("magi.wand.attunement.of", wand.attunement(),
                wand.core().highest()), wand.core().color()));
    }

    private static Component line(String name, Component value, int color) {
        return Component.translatable(name, value.copy().withStyle(style -> style.withColor(color))).withStyle(ChatFormatting.GRAY);
    }
}
