package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.MagiWoods;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Where the blood willow lets its sap out. Taken, it leaves a common log, that lets it out again with time. */
public final class SapLogBlock extends StrippableBlock {
    private final Supplier<? extends BleedingLogBlock> dry;

    public SapLogBlock(Supplier<? extends Block> stripped, Supplier<? extends BleedingLogBlock> dry, Properties properties) {
        super(stripped, properties);
        this.dry = dry;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // Only the hand: with an axe or a block, one does what they came to do.
        if (!player.getItemInHand(hand).isEmpty() || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, dry.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS)).setValue(BleedingLogBlock.TAPPED, true));
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.BLOCKS, 1, 0.8f);
            popResourceFromFace(level, pos, hit.getDirection(), new ItemStack(MagiWoods.BLOODY_SAP.get()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
