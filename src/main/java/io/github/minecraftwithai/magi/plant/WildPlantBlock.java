package io.github.minecraftwithai.magi.plant;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A small plant that only lives on its own grounds. Some do something to who walks through them. */
public final class WildPlantBlock extends BushBlock {
    private static final BiConsumer<BlockState, LivingEntity> NOTHING = (state, who) -> { };

    private final TagKey<Block> grounds;
    private final VoxelShape shape;
    private final BiConsumer<BlockState, LivingEntity> touch;

    public WildPlantBlock(TagKey<Block> grounds, int width, int height, Properties properties) {
        this(grounds, width, height, NOTHING, properties);
    }

    public WildPlantBlock(TagKey<Block> grounds, int width, int height, BiConsumer<BlockState, LivingEntity> touch, Properties properties) {
        super(properties);
        this.grounds = grounds;
        this.touch = touch;
        double side = (16 - width) / 2.0;
        shape = box(side, 0, side, 16 - side, height, 16 - side);
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.is(grounds);
    }

    /** Not what Forge lets every plant grow on. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(grounds);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity who) {
        if (!level.isClientSide && who instanceof LivingEntity living) {
            touch.accept(state, living);
        }
    }
}
