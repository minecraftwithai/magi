package io.github.minecraftwithai.magi.triangle;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.creature.sea.MotherOfTides;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The lotuses of the cave of the mother of tides are hers. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class TrianglePeace {
    private static final double SEEN = 32;

    private TrianglePeace() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && event.getState().is(MagiPlants.ABYSS_LOTUS.get()) && !player.isCreative()) {
            player.serverLevel().getEntitiesOfClass(MotherOfTides.class, new AABB(event.getPos()).inflate(SEEN)).forEach(mother -> mother.seesHerLotusTaken(player));
        }
    }
}
