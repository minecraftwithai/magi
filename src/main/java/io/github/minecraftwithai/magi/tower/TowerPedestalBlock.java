package io.github.minecraftwithai.magi.tower;

import io.github.minecraftwithai.magi.MagiItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Holds the precious stone of the tower: a click takes it, and another puts it back. */
public final class TowerPedestalBlock extends Block {
    public static final BooleanProperty STONE = BooleanProperty.create("stone");
    private static final VoxelShape EMPTY = Shapes.or(box(0, 0, 0, 16, 3, 16), box(2, 3, 2, 14, 12, 14), box(0, 12, 0, 16, 16, 16));
    private static final VoxelShape FULL = Shapes.or(EMPTY, box(6.5, 16, 6.5, 9.5, 17, 9.5));

    public TowerPedestalBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(STONE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STONE);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(STONE) ? FULL : EMPTY;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean full = state.getValue(STONE);
        if (!player.mayBuild() || !full && !held.is(MagiItems.PRECIOUS_STONE.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(STONE, !full));
            if (full) {
                player.getInventory().placeItemBackInInventory(new ItemStack(MagiItems.PRECIOUS_STONE.get()));
            } else if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            level.playSound(null, pos, full ? SoundEvents.AMETHYST_CLUSTER_BREAK : SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.BLOCKS, 1, 0.8f);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            if (full) {
                TowerGolem.robbed(level, pos, player);
            } else {
                TowerGolem.calm(level, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        super.playerWillDestroy(level, pos, state, player);
        if (!level.isClientSide) {
            TowerGolem.robbed(level, pos, player);
        }
    }
}
