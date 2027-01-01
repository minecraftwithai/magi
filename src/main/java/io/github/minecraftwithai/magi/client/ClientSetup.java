package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiMenus;
import io.github.minecraftwithai.magi.client.body.Body;
import io.github.minecraftwithai.magi.client.body.CreatureRenderer;
import io.github.minecraftwithai.magi.creature.Moon;
import io.github.minecraftwithai.magi.creature.core.Moving;
import io.github.minecraftwithai.magi.wand.Wand;
import io.github.minecraftwithai.magi.wand.WandThread;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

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
        event.registerEntityRenderer(MagiEntities.SUN_COW.get(), SunCowRenderer::new);
        event.registerEntityRenderer(MagiEntities.RAVEN.get(), RavenRenderer::new);
        event.registerEntityRenderer(MagiEntities.WITCH_TOAD.get(), WitchToadRenderer::new);
        event.registerEntityRenderer(MagiEntities.RUNE_CIRCLE.get(), RuneCircleRenderer::new);
        event.registerEntityRenderer(MagiEntities.TOWER_GOLEM.get(), TowerGolemRenderer::new);
        event.registerEntityRenderer(MagiEntities.BOULDER.get(), BoulderRenderer::new);
        event.registerEntityRenderer(MagiEntities.SPIT.get(), context -> new ThrownItemRenderer<>(context, 0.8f, true));
        creature(event, MagiEntities.ELIXIR_SLIME, 1, 0.6f);
        creature(event, MagiEntities.STAR_OWL, 1, 0.35f);
        creature(event, MagiEntities.BLUEBELL_DUCK, 1, 0.3f);
        creature(event, MagiEntities.ORCHID_FAIRY, 1, 0.25f);
        creature(event, MagiEntities.GROVE_ELF, 1, 0.4f);
        creature(event, MagiEntities.PEARL_UNICORN, 1, 0.75f);
        creature(event, MagiEntities.FIELD_GOBLIN, 1, 0.35f);
        creature(event, MagiEntities.PLAINS_CENTAUR, 1, 0.8f);
        creature(event, MagiEntities.FARMER_GIANT, 1.5f, 1.5f);
        creature(event, MagiEntities.MARSH_COBRA, 1, 0.35f);
        creature(event, MagiEntities.WITCH_RAT, 1, 0.25f);
        creature(event, MagiEntities.MOSS_BOAR, 1, 0.7f);
        creature(event, MagiEntities.STORM_GRIFFIN, 1, 0.8f);
        creature(event, MagiEntities.LOST_GHOST, 1, 0);
        creature(event, MagiEntities.ANCIENT_GHOST, 1.25f, 0);
        creature(event, MagiEntities.NIGHT_WEREWOLF, 1, 0.6f);
        creature(event, MagiEntities.CROWN_SPIDER, 1.25f, 1.6f);
        creature(event, MagiEntities.CROWN_SPIDERLING, 1, 0.3f);
        creature(event, MagiEntities.DARK_SORCERER, 1, 0.45f);
        creature(event, MagiEntities.ISLAND_SKELETON, 1, 0.45f);
        creature(event, MagiEntities.REEF_MERMAID, 1, 0.5f);
        creature(event, MagiEntities.CORAL_FLAMINGO, 1, 0.35f);
        creature(event, MagiEntities.GLOW_SEAHORSE, 1, 0.2f);
        creature(event, MagiEntities.TIDE_CRAB, 1, 0.45f);
        creature(event, MagiEntities.STORM_EEL, 1, 0.5f);
        creature(event, MagiEntities.MOTHER_OF_TIDES, 1.5f, 2);
        creature(event, MagiEntities.SALAMANDER, 1, 0.5f);
        creature(event, MagiEntities.SALAMANDER_MOTHER, 1.5f, 1.8f);
        creature(event, MagiEntities.SOUL_WRAITH, 1, 0);
        creature(event, MagiEntities.FIRE_DRAGON, 1, 1.6f);
        creature(event, MagiEntities.ICE_DRAGON, 1, 1.6f);
        creature(event, MagiEntities.LIGHTNING_DRAGON, 1, 1.6f);
        creature(event, MagiEntities.WATER_DRAGON, 1, 1.6f);
        creature(event, MagiEntities.OGRE, 1, 1.1f);
        creature(event, MagiEntities.BASILISK, 1, 1.5f);
        creature(event, MagiEntities.LAKE_MONSTER, 1, 1.5f);
        creature(event, MagiEntities.TRENCH_LEVIATHAN, 1, 3);
    }

    /** From its file; the ones that are larger than their drawing have a {@code scale}. */
    private static <T extends Mob & Moving> void creature(EntityRenderersEvent.RegisterRenderers event, RegistryObject<EntityType<T>> type,
                                                          float scale, float shadow) {
        event.registerEntityRenderer(type.get(), context -> new CreatureRenderer<>(context, type.getId().getPath(), scale, shadow));
    }

    @SubscribeEvent
    static void onReload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new Body.Loader());
    }

    @SubscribeEvent
    static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Moon moon : Moon.values()) {
            event.registerLayerDefinition(MoonRabbitRenderer.layer(moon), () -> MoonRabbitModel.create(moon));
        }
        event.registerLayerDefinition(SunCowModel.LAYER, SunCowModel::create);
        event.registerLayerDefinition(RavenModel.LAYER, RavenModel::create);
        event.registerLayerDefinition(ToadMushrooms.LAYER, ToadMushrooms::create);
        event.registerLayerDefinition(TowerGolemModel.LAYER, TowerGolemModel::create);
    }
}
