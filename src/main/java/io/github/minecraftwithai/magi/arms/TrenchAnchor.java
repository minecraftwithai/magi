package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.client.gear.GearLooks;
import java.util.function.Consumer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Thrown, it is {@link FlyingAnchor}. */
public final class TrenchAnchor extends Weapon {
    private static final int WAIT = 60;

    public TrenchAnchor(Make make) {
        super(make);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearLooks.solid());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (Tethered.of(player, FlyingAnchor.class).isPresent()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            FlyingAnchor.from(player);
            stack.hurtAndBreak(1, player, one -> one.broadcastBreakEvent(hand));
        }
        level.playSound(player, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1, 0.7f);
        player.getCooldowns().addCooldown(this, WAIT);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
