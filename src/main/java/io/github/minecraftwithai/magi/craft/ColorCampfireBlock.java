package io.github.minecraftwithai.magi.craft;

import io.github.minecraftwithai.magi.MagiCraft;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The campfire of the game with the fire dyed. */
public final class ColorCampfireBlock extends CampfireBlock {
    private final FireColor color;

    public ColorCampfireBlock(FireColor color, Properties properties) {
        super(false, 1, properties);
        this.color = color;
    }

    public FireColor color() {
        return color;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ColorCampfireEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return state.getValue(LIT) ? createTickerHelper(type, MagiCraft.CAMPFIRE_ENTITY.get(), CampfireBlockEntity::particleTick) : null;
        }
        return createTickerHelper(type, MagiCraft.CAMPFIRE_ENTITY.get(), (world, pos, now, fire) -> fire.tick((ServerLevel) world, pos, now));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".effect").withStyle(ChatFormatting.GRAY));
    }
}
