package io.github.minecraftwithai.magi.plant;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Grows on the stones that came out of the fire, and hangs a little over their sides. */
public final class EmberMossBlock extends BushBlock {
    public static final TagKey<Block> GROUNDS = BlockTags.create(Magi.id("ember_moss_grounds"));
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 5, 15);

    public EmberMossBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.is(GROUNDS);
    }

    /** Not what Forge lets every plant grow on. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(GROUNDS);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
