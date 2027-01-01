package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.client.gear.GearLooks;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.spell.Spells;
import java.util.function.Consumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Held up and let go, it hits the ground and throws up everyone around. */
public final class OgreClub extends Weapon {
    public static final int CHARGE = 20;
    private static final int WAIT = 80;
    private static final double REACH = 4;
    private static final float SLAM = 8;
    private static final double UP = 0.75;
    private static final int WEAR = 3;

    public OgreClub(Make make) {
        super(make);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearLooks.solid());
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
        return UseAnim.SPEAR;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity who, int left) {
        if (!(who instanceof Player player) || getUseDuration(stack) - left < CHARGE || !player.onGround()) {
            return;
        }
        player.swing(player.getUsedItemHand());
        player.getCooldowns().addCooldown(this, WAIT);
        if (player instanceof ServerPlayer server) {
            slam(server);
            stack.hurtAndBreak(WEAR, player, one -> one.broadcastBreakEvent(one.getUsedItemHand()));
        }
    }

    private static void slam(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(REACH, 1, REACH), one -> Spells.canHit(player, one)
                && Blows.gap(player, one) <= REACH).forEach(one -> {
                    if (one.hurt(level.damageSources().playerAttack(player), SLAM)) {
                        double up = UP * (1 - one.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                        one.setDeltaMovement(one.getDeltaMovement().multiply(1, 0, 1).add(0, up, 0));
                        one.hasImpulse = true;
                        one.hurtMarked = true;
                    }
                });
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8f, 1.3f);
        BlockState under = player.getBlockStateOn();
        for (int i = 0; i < 28 && !under.isAir(); i++) {
            double turn = i * Mth.TWO_PI / 28;
            double ring = REACH * (i % 2 == 0 ? 0.45 : 0.85);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), player.getX() + Math.cos(turn) * ring, player.getY() + 0.1,
                    player.getZ() + Math.sin(turn) * ring, 5, 0.25, 0.1, 0.25, 0.15);
        }
    }
}
