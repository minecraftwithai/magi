package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.client.gear.GearLooks;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** While it is held, flames in bursts. */
public final class SalamanderStaff extends Item {
    private static final int FLAMES = 4;
    /** Between one flame and the next. */
    private static final int STEP = 3;
    private static final int WAIT = 40;

    private final boolean soul;
    private final float damage;
    private final double reach;
    private final Supplier<? extends ItemLike> mends;

    public SalamanderStaff(boolean soul, float damage, double reach, Supplier<? extends ItemLike> mends, Properties properties) {
        super(properties);
        this.soul = soul;
        this.damage = damage;
        this.reach = reach;
        this.mends = mends;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearLooks.staff());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return FLAMES * STEP;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity who, ItemStack stack, int left) {
        if (!level.isClientSide && left % STEP == 0) {
            StaffFlame.from(who, soul, damage, reach);
            level.playSound(null, who.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.5f, soul ? 1.1f : 1.4f);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        rest(stack, who);
        return stack;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity who, int left) {
        rest(stack, who);
    }

    /** Also when it is let go in the middle of a burst. */
    private void rest(ItemStack stack, LivingEntity who) {
        if (who instanceof Player player) {
            player.getCooldowns().addCooldown(this, WAIT);
        }
        stack.hurtAndBreak(1, who, one -> one.broadcastBreakEvent(one.getUsedItemHand()));
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 1;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return with.is(mends.get().asItem());
    }
}
