package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.MagiWoods;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A long leaf of a palm, from the block beside the crown to the one after it. */
public final class PalmFrondBlock extends Block implements PalmPart {
    public static final int TURNS = 8;
    /** In eighths of a turn, from the north and by the west. */
    public static final IntegerProperty TURN = IntegerProperty.create("turn", 0, TURNS - 1);
    private static final int[][] WAYS = {{0, -1}, {-1, -1}, {-1, 0}, {-1, 1}, {0, 1}, {1, 1}, {1, 0}, {1, -1}};
    private static final VoxelShape SHAPE = box(0, 2, 0, 16, 16, 16);

    public PalmFrondBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TURN, 0));
    }

    /** Where the leaf of a crown is. */
    public static BlockPos from(BlockPos crown, int turn) {
        return crown.offset(WAYS[turn][0], 0, WAYS[turn][1]);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TURN);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(TURN, Math.floorMod(state.getValue(TURN) - rotation.ordinal() * 2, TURNS));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case NONE -> state;
            case LEFT_RIGHT -> state.setValue(TURN, Math.floorMod(TURNS / 2 - state.getValue(TURN), TURNS));
            case FRONT_BACK -> state.setValue(TURN, Math.floorMod(-state.getValue(TURN), TURNS));
        };
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(MagiWoods.SETS.get(Timber.COCONUT).leaves().get());
    }
}
