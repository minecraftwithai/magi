package io.github.minecraftwithai.magi.tree;

import java.util.function.Supplier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

/** A log that loses its bark to an axe. */
public class StrippableBlock extends RotatedPillarBlock {
    private final Supplier<? extends Block> stripped;

    public StrippableBlock(Supplier<? extends Block> stripped, Properties properties) {
        super(properties);
        this.stripped = stripped;
    }

    @Override
    @Nullable
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        return action == ToolActions.AXE_STRIP ? stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS))
                : super.getToolModifiedState(state, context, action, simulate);
    }
}
