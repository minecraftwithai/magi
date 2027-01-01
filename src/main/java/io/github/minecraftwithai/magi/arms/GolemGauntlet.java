package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.tower.Boulder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** Takes a stone from the ground and throws it, as the golem does. The ground stays as it was. */
public final class GolemGauntlet extends Weapon {
    public static final int CHARGE = 15;
    private static final int WAIT = 60;
    private static final float DAMAGE = 10;

    public GolemGauntlet(Make make) {
        super(make);
    }

    /** What is under the feet, or air if there is nothing to take. */
    public static BlockState ground(LivingEntity who) {
        for (int down = 0; down < 3; down++) {
            BlockPos pos = BlockPos.containing(who.getX(), who.getY() - 0.2 - down, who.getZ());
            BlockState state = who.level().getBlockState(pos);
            if (state.isCollisionShapeFullBlock(who.level(), pos) && state.getRenderShape() == RenderShape.MODEL) {
                return state;
            }
        }
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        BlockState ground = ground(player);
        if (ground.isAir()) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        player.startUsingItem(hand);
        level.playSound(player, player.blockPosition(), ground.getSoundType().getBreakSound(), SoundSource.PLAYERS, 1, 0.7f);
        for (int i = 0; i < 16 && level.isClientSide; i++) {
            level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), player.getRandomX(1), player.getY() + 0.1, player.getRandomZ(1), 0, 0.2, 0);
        }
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
        BlockState ground = ground(who);
        if (!(who instanceof Player player) || getUseDuration(stack) - left < CHARGE || ground.isAir()) {
            return;
        }
        player.swing(player.getUsedItemHand());
        player.getCooldowns().addCooldown(this, WAIT);
        if (!level.isClientSide) {
            level.addFreshEntity(new Boulder(player, ground, DAMAGE));
            level.playSound(null, player.blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1, 0.7f);
            stack.hurtAndBreak(1, player, one -> one.broadcastBreakEvent(one.getUsedItemHand()));
        }
    }
}
