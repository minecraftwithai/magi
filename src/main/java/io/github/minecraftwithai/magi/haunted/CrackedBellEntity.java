package io.github.minecraftwithai.magi.haunted;

import io.github.minecraftwithai.magi.MagiHaunted;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** How the bell swings. Nothing of it is kept with the world. */
public final class CrackedBellEntity extends BlockEntity {
    private static final int RING = 1;
    private static final int SWINGS = 50;

    private int left;
    private Direction side = Direction.NORTH;

    public CrackedBellEntity(BlockPos pos, BlockState state) {
        super(MagiHaunted.CRACKED_BELL_ENTITY.get(), pos, state);
    }

    void ring(Direction side) {
        level.blockEvent(getBlockPos(), getBlockState().getBlock(), RING, side.get3DDataValue());
    }

    @Override
    public boolean triggerEvent(int event, int value) {
        if (event == RING) {
            side = Direction.from3DDataValue(value);
            left = SWINGS;
            return true;
        }
        return super.triggerEvent(event, value);
    }

    void tick() {
        if (left > 0) {
            left--;
        }
    }

    public boolean isSwinging() {
        return left > 0;
    }

    /** From where it was hit. */
    public Direction side() {
        return side;
    }

    /** How long it has been swinging, in ticks. */
    public float swung(float part) {
        return SWINGS - left + part;
    }
}
