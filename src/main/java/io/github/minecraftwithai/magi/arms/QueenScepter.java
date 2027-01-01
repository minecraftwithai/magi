package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.haunted.CrownSpiderling;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** Calls three of the brood of the crown spider, for a while. */
public final class QueenScepter extends Item {
    private static final int BROOD = 3;
    private static final int STAY = 600;
    private static final int WAIT = 900;

    private final Supplier<? extends ItemLike> mends;

    public QueenScepter(Supplier<? extends ItemLike> mends, Properties properties) {
        super(properties);
        this.mends = mends;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            for (int i = 0; i < BROOD; i++) {
                float turn = player.getYRot() * Mth.DEG_TO_RAD + (i - 1) * 1.1f;
                CrownSpiderling one = MagiEntities.CROWN_SPIDERLING.get().create(server);
                one.moveTo(player.getX() - Mth.sin(turn) * 1.5, player.getY() + 0.1, player.getZ() + Mth.cos(turn) * 1.5, player.getYRot(), 0);
                if (!server.noCollision(one)) {
                    one.setPos(player.position());
                }
                one.finalizeSpawn(server, server.getCurrentDifficultyAt(BlockPos.containing(one.position())), MobSpawnType.MOB_SUMMONED, null, null);
                one.serve(player, STAY);
                server.addFreshEntity(one);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 0.8f, 1.5f);
            stack.hurtAndBreak(1, player, one -> one.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, WAIT);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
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
