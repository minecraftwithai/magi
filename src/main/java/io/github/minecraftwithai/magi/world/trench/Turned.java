package io.github.minecraftwithai.magi.world.trench;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** From the numbers of the trench to the blocks of the world. */
record Turned(BlockPos origin, Rotation turn) {
    static Turned read(CompoundTag tag) {
        return new Turned(BlockPos.of(tag.getLong("Origin")), Rotation.valueOf(tag.getString("Turn")));
    }

    void write(CompoundTag tag) {
        tag.putLong("Origin", origin.asLong());
        tag.putString("Turn", turn.name());
    }

    BlockPos toWorld(BlockPos here) {
        return here.rotate(turn).offset(origin);
    }

    /** What looks to the south there looks to here in the world, in degrees. */
    float yaw() {
        return Mth.wrapDegrees(turn.ordinal() * 90);
    }

    BlockPos fromWorld(BlockPos pos) {
        Rotation back = switch (turn) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            default -> turn;
        };
        return pos.subtract(origin).rotate(back);
    }

    BoundingBox box(BlockPos from, BlockPos to) {
        return BoundingBox.fromCorners(toWorld(from), toWorld(to));
    }
}
