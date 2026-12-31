package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiMenus;
import io.github.minecraftwithai.magi.creature.Moon;
import io.github.minecraftwithai.magi.wand.Wand;
import io.github.minecraftwithai.magi.wand.WandThread;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class ClientSetup {
    private ClientSetup() {
    }

    /** The wand shows its thread: the models of the wands choose by this number, from 0 to 1. */
    @SubscribeEvent
    static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(MagiMenus.FUSION.get(), FusionScreen::new);
            float last = WandThread.values().length - 1;
            MagiItems.WANDS.values().forEach(wand -> ItemProperties.register(wand.get(), Magi.id("thread"),
                    (stack, level, holder, seed) -> Wand.in(stack).thread().ordinal() / last));
        });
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
