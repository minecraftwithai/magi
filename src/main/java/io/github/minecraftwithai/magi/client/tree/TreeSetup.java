package io.github.minecraftwithai.magi.client.tree;

import com.mojang.datafixers.util.Pair;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiWoodcraft;
import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.tree.TimberVessel;
import java.util.stream.Stream;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** How the signs and the boats of the woods of the mod are drawn. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class TreeSetup {
    private TreeSetup() {
    }

    @SubscribeEvent
    static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> Stream.of(Timber.values()).map(Timber::type).forEach(Sheets::addWoodType));
    }

    @SubscribeEvent
    static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MagiWoodcraft.BOAT.get(), context -> new Renderer(context, false));
        event.registerEntityRenderer(MagiWoodcraft.CHEST_BOAT.get(), context -> new Renderer(context, true));
    }

    private static final class Renderer extends BoatRenderer {
        private final ListModel<Boat> model;
        private final String folder;

        private Renderer(EntityRendererProvider.Context context, boolean chest) {
            super(context, chest);
            model = chest ? new ChestBoatModel(context.bakeLayer(ModelLayers.createChestBoatModelName(Boat.Type.OAK)))
                    : new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
            folder = chest ? "chest_boat" : "boat";
        }

        @Override
        public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
            return Pair.of(Magi.id("textures/entity/" + folder + "/" + ((TimberVessel) boat).timber().id() + ".png"), model);
        }
    }
}
