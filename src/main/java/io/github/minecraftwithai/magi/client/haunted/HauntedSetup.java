package io.github.minecraftwithai.magi.client.haunted;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiHaunted;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.Nullable;

/** How the bell swings and how the clock shows the moon. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class HauntedSetup {
    private static final int PHASES = 8;
    /** Where there is no moon the clock does not know which one to show. */
    private static final int LOST = 4;

    private HauntedSetup() {
    }

    @SubscribeEvent
    static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(MagiHaunted.LUNAR_CLOCK.get(), Magi.id("moon"), (stack, level, holder, seed) ->
                phase(level, holder == null ? stack.getEntityRepresentation() : holder) / (float) PHASES));
    }

    /** From 0, the full one. In a frame it is the frame that knows the world. */
    private static int phase(@Nullable ClientLevel level, @Nullable Entity holder) {
        ClientLevel world = level == null && holder != null && holder.level() instanceof ClientLevel own ? own : level;
        if (world == null) {
            return 0;
        }
        return world.dimensionType().natural() ? world.getMoonPhase() : (int) (world.getGameTime() / LOST % PHASES);
    }

    @SubscribeEvent
    static void onModels(ModelEvent.RegisterAdditional event) {
        event.register(CrackedBellRenderer.BODY);
    }

    @SubscribeEvent
    static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MagiHaunted.CRACKED_BELL_ENTITY.get(), CrackedBellRenderer::new);
    }
}
