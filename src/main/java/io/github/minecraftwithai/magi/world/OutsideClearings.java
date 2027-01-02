package io.github.minecraftwithai.magi.world;

import com.mojang.serialization.Codec;
import io.github.minecraftwithai.magi.MagiWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/** For the trees: none of them in the middle of a village. */
public final class OutsideClearings extends PlacementFilter {
    public static final Codec<OutsideClearings> CODEC = Codec.intRange(0, 16).fieldOf("margin").xmap(OutsideClearings::new, filter -> filter.margin).codec();

    private final int margin;

    private OutsideClearings(int margin) {
        this.margin = margin;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return !Lands.isInClearing(context.getLevel(), pos, margin);
    }

    @Override
    public PlacementModifierType<?> type() {
        return MagiWorld.OUTSIDE_CLEARINGS.get();
    }
}
