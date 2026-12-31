package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MagiEntities.FIRE_BOLT.get(), context -> new ThrownItemRenderer<>(context, 0.75f, true));
    }
}
