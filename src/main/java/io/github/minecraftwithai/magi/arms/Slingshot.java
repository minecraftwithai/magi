package io.github.minecraftwithai.magi.arms;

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

/** Pulled as a bow. It finds its own pebbles. */
public final class Slingshot extends Item {
    private static final int FULL = 15;
    private static final int LEAST = 5;
    private static final float DAMAGE = 3;
    private static final float SPEED = 1.8f;

    private final Supplier<? extends ItemLike> mends;

    public Slingshot(Supplier<? extends ItemLike> mends, Properties properties) {
        super(properties);
        this.mends = mends;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity who, int left) {
        int pulled = getUseDuration(stack) - left;
        if (pulled < LEAST) {
            return;
        }
        float force = Math.min(1, (float) pulled / FULL);
        level.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.5f, 1.5f + force * 0.3f);
        if (!level.isClientSide) {
            Pebble pebble = new Pebble(who, DAMAGE * force);
            pebble.shootFromRotation(who, who.getXRot(), who.getYRot(), 0, SPEED * force, 1);
            level.addFreshEntity(pebble);
            stack.hurtAndBreak(1, who, one -> one.broadcastBreakEvent(one.getUsedItemHand()));
        }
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
