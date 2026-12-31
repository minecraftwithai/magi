package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.Moon;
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
        event.registerEntityRenderer(MagiEntities.MOON_RABBIT.get(), MoonRabbitRenderer::new);
        event.registerEntityRenderer(MagiEntities.RAVEN.get(), RavenRenderer::new);
        event.registerEntityRenderer(MagiEntities.WITCH_TOAD.get(), WitchToadRenderer::new);
        event.registerEntityRenderer(MagiEntities.RUNE_CIRCLE.get(), RuneCircleRenderer::new);
        event.registerEntityRenderer(MagiEntities.TOWER_GOLEM.get(), TowerGolemRenderer::new);
        event.registerEntityRenderer(MagiEntities.BOULDER.get(), BoulderRenderer::new);
    }

    @SubscribeEvent
    static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Moon moon : Moon.values()) {
            event.registerLayerDefinition(MoonRabbitRenderer.layer(moon), () -> MoonRabbitModel.create(moon));
        }
        event.registerLayerDefinition(RavenModel.LAYER, RavenModel::create);
        event.registerLayerDefinition(ToadMushrooms.LAYER, ToadMushrooms::create);
        event.registerLayerDefinition(TowerGolemModel.LAYER, TowerGolemModel::create);
    }
}
