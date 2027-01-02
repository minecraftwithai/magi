package io.github.minecraftwithai.magi.reef;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.creature.sea.CoralFlamingo;
import io.github.minecraftwithai.magi.creature.sea.ReefMermaid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Who breaks what the mermaids keep has all of them against them: the flame goes out and the flamingos go away. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class ReefPeace {
    /** What they see someone break. */
    public static final TagKey<Block> KEPT = BlockTags.create(Magi.id("mermaids_keep"));
    private static final int SEEN = 32;
    private static final int HEARD = 48;
    private static final int FLAME = 16;

    private ReefPeace() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && event.getState().is(KEPT) && !player.isCreative()) {
            end(player, event.getPos());
        }
    }

    /** Only where there is a mermaid to see it: a coral that someone planted at home is theirs. */
    private static void end(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        var mermaids = level.getEntitiesOfClass(ReefMermaid.class, new AABB(pos).inflate(SEEN));
        if (mermaids.isEmpty()) {
            return;
        }
        mermaids.forEach(mermaid -> mermaid.setTarget(player));
        level.getEntitiesOfClass(CoralFlamingo.class, new AABB(pos).inflate(HEARD)).forEach(CoralFlamingo::goAway);
        BlockPos.betweenClosedStream(pos.offset(-FLAME, -FLAME, -FLAME), pos.offset(FLAME, FLAME, FLAME))
                .filter(one -> !one.equals(pos) && level.getBlockState(one).is(MagiReef.CORAL_ALTAR.get())).map(BlockPos::immutable).toList()
                .forEach(one -> MagiReef.CORAL_ALTAR.get().goOut(level, one, level.getBlockState(one)));
    }
}
