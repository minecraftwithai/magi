package io.github.minecraftwithai.magi.triangle;

import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.TakesOfferings;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;

/** In front of a nest. What is put on it is for who lives there, and until the next day the mark of the claw shines. */
public final class OfferingStoneBlock extends SeaPieceBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final double HEARD = 24;
    private static final int DAY = 24000;

    public OfferingStoneBlock(Properties properties) {
        super(Shapes.or(box(0, 0, 0, 16, 3, 16), box(2, 3, 2, 14, 12, 14), box(0, 12, 0, 16, 16, 16)), properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return InteractionResult.PASS;
        }
        Optional<Guardian> near = level.getEntitiesOfClass(Guardian.class, new AABB(pos).inflate(HEARD), one -> one.isAlive() && one instanceof TakesOfferings)
                .stream().min(Comparator.comparingDouble(one -> one.distanceToSqr(pos.getCenter())));
        if (near.isEmpty() || !held.is(((TakesOfferings) near.get()).offering().held())) {
            if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
                player.displayClientMessage(Component.translatable(near.isEmpty() ? "magi.offering.nobody" : "magi.offering.refused"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level instanceof ServerLevel server && ((TakesOfferings) near.get()).offer(player, held)) {
            server.setBlockAndUpdate(pos, state.setValue(LIT, true));
            server.scheduleTick(pos, this, (int) (DAY - server.getDayTime() % DAY));
            server.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1, 1.2f);
            server.sendParticles(ParticleTypes.GLOW, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 16, 0.3, 0.2, 0.3, 0.02);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, state.setValue(LIT, false));
    }
}
