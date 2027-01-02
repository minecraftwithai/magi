package io.github.minecraftwithai.magi.craft;

import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.plant.NightGrower;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Cooks as that of the game, and does to who is in its light what its color says. */
public final class ColorCampfireEntity extends CampfireBlockEntity {
    /** How often a red one gives half a heart. */
    private static final int HEALS = 60;

    private final Daily grown = new Daily("Grown");

    public ColorCampfireEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return MagiCraft.CAMPFIRE_ENTITY.get();
    }

    FireColor color() {
        return ((ColorCampfireBlock) getBlockState().getBlock()).color();
    }

    void tick(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(CampfireBlock.LIT)) {
            cooldownTick(level, pos, state, this);
            return;
        }
        cookTick(level, pos, state, this);
        switch (color()) {
            // Twice as fast.
            case BLUE -> cookTick(level, pos, state, this);
            case RED -> {
                if (isTurn(level, HEALS)) {
                    level.getEntitiesOfClass(ServerPlayer.class, ColorFires.around(pos), one -> one.isAlive() && ColorFires.reaches(pos, one.position()))
                            .forEach(one -> one.heal(1));
                }
            }
            case GREEN -> {
                if (isTurn(level, 40) && level.isNight() && grown.isReady(level)) {
                    grown.use(level);
                    setChanged();
                    grow(level, pos);
                }
            }
            default -> { }
        }
    }

    private boolean isTurn(ServerLevel level, int each) {
        return Math.floorMod(level.getGameTime() + worldPosition.hashCode(), each) == 0;
    }

    /** First it sees them all: what has just grown does not grow again. */
    private static void grow(ServerLevel level, BlockPos pos) {
        List<BlockPos> plants = new ArrayList<>();
        int range = ColorFires.RANGE;
        for (BlockPos one : BlockPos.betweenClosed(pos.offset(-range, -range, -range), pos.offset(range, range, range))) {
            if (one.closerThan(pos, range) && level.getBlockState(one).getBlock() instanceof NightGrower) {
                plants.add(one.immutable());
            }
        }
        for (BlockPos one : plants) {
            BlockState state = level.getBlockState(one);
            if (state.getBlock() instanceof NightGrower plant) {
                plant.growAtNight(level, one, state);
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        ColorFires.add(level, this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        ColorFires.remove(level, this);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        ColorFires.remove(level, this);
    }

    @Override
    protected void saveAdditional(CompoundTag saved) {
        super.saveAdditional(saved);
        grown.save(saved);
    }

    @Override
    public void load(CompoundTag saved) {
        super.load(saved);
        grown.load(saved);
    }
}
