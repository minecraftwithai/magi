package io.github.minecraftwithai.magi.altar;

import io.github.minecraftwithai.japi.api.Effects;
import io.github.minecraftwithai.japi.api.Trees;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.crystal.Polishing;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cracked, it asks for shards. Mended, it opens the tree of the wizard to be changed, and polishes crystals. */
public final class WitchAltarBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty REPAIRED = BooleanProperty.create("repaired");
    public static final int SHARDS = 3;
    private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 0, 16, 4, 16), box(2, 4, 2, 14, 12, 14), box(0, 12, 0, 16, 16, 16));

    public WitchAltarBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(REPAIRED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, REPAIRED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player who, InteractionHand hand, BlockHitResult hit) {
        if (who instanceof ServerPlayer player) {
            if (state.getValue(REPAIRED)) {
                if (!Polishing.use(player, pos, player.getItemInHand(hand))) {
                    open(player, pos);
                }
            } else {
                repair(state, player, pos, player.getItemInHand(hand));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void open(ServerPlayer player, BlockPos pos) {
        Predicate<ServerPlayer> near = Trees.near(player, pos);
        boolean opened = Trees.openToChange(player, Wizard.PATH, who -> near.test(who) && isRepaired(who.level(), pos));
        if (!opened) {
            player.displayClientMessage(Component.translatable("magi.altar.not_a_wizard"), true);
        }
    }

    private boolean isRepaired(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(this) && state.getValue(REPAIRED);
    }

    private void repair(BlockState state, ServerPlayer player, BlockPos pos, ItemStack shards) {
        if (!shards.is(MagiItems.ALTAR_SHARDS) || shards.getCount() < SHARDS) {
            player.displayClientMessage(Component.translatable("magi.altar.needs_shards", SHARDS), true);
            return;
        }
        if (!player.mayBuild() || !player.level().mayInteract(player, pos)) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            shards.shrink(SHARDS);
        }
        player.level().setBlockAndUpdate(pos, state.setValue(REPAIRED, true));
        player.level().playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5f, 0.8f);
        Effects.play(player.serverLevel(), Magi.id("grove_sparkle"), pos.getCenter().add(0, 0.8, 0), 30);
        Wizard.first(player, Wizard.MEND_ALTAR);
        TowerGolem.altarMended(player.level(), pos, player);
    }
}
