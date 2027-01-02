package io.github.minecraftwithai.magi.triangle;

import io.github.minecraftwithai.magi.creature.dragon.DragonKind;
import io.github.minecraftwithai.magi.creature.dragon.ElementDragon;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** It never leaves its nest: nothing breaks it, and who tries has the dragon against them. */
public final class NestEggBlock extends SeaPieceBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);
    private static final double SEEN = 32;

    private final DragonKind kind;

    public NestEggBlock(DragonKind kind, Properties properties) {
        super(SHAPE, properties);
        this.kind = kind;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide || player.isCreative()) {
            return;
        }
        for (ElementDragon dragon : level.getEntitiesOfClass(ElementDragon.class, new AABB(pos).inflate(SEEN), one -> one.isAlive() && one.kind() == kind)) {
            dragon.setTarget(player);
            player.displayClientMessage(Component.translatable("magi.dragon.egg"), true);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
