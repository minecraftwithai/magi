package io.github.minecraftwithai.magi.brew;

import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Who drinks it becomes a wizard. */
public final class WitchBrewItem extends Item {
    /** Written in the ones made with a witch rose: who drinks it begins with Magic at level 2. */
    public static final String WITCH_ROSE = "WitchRose";
    private static final int GULP = 32;

    public WitchBrewItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (Wizard.is(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("magi.brew.already"), true);
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        if (!(who instanceof ServerPlayer player)) {
            return stack;
        }
        if (!Wizard.become(player)) {
            player.displayClientMessage(Component.translatable("magi.brew.nothing"), true);
            return stack;
        }
        if (isStrong(stack)) {
            Progression.raiseLevel(player, Wizard.MAGIC, 2);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        player.displayClientMessage(Component.translatable("magi.brew.wizard"), true);
        RuneCircle.under(player);
        return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
    }

    private static boolean isStrong(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(WITCH_ROSE);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        if (isStrong(stack)) {
            lines.add(Component.translatable("magi.brew.witch_rose").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return GULP;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
}
