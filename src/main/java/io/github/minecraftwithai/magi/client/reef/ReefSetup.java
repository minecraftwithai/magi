package io.github.minecraftwithai.magi.client.reef;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiReef;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** How the net is drawn. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class ReefSetup {
    private ReefSetup() {
    }

    @SubscribeEvent
    static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MagiReef.NET.get(), NetRenderer::new);
    }
}
