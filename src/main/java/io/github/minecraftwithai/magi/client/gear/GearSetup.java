package io.github.minecraftwithai.magi.client.gear;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.arms.FlyingAnchor;
import io.github.minecraftwithai.magi.arms.FlyingRay;
import io.github.minecraftwithai.magi.arms.Tethered;
import io.github.minecraftwithai.magi.client.body.Piece;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class GearSetup {
    private GearSetup() {
    }

    @SubscribeEvent
    static void onReload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new Piece.Loader());
    }

    /** The models of the items choose by these numbers. */
    @SubscribeEvent
    static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation blocking = ResourceLocation.withDefaultNamespace("blocking");
            for (Item shield : new Item[] {MagiGear.TUSK_SHIELD.get(), MagiGear.GIANT_SHIELD.get()}) {
                ItemProperties.register(shield, blocking, (stack, level, holder, seed) -> holder != null && holder.isUsingItem()
                        && holder.getUseItem() == stack ? 1 : 0);
            }
            thrown(MagiGear.TRENCH_ANCHOR.get(), FlyingAnchor.class);
            thrown(MagiGear.CRYSTAL_RAY.get(), FlyingRay.class);
        });
    }

    private static void thrown(Item item, Class<? extends Tethered> type) {
        ItemProperties.register(item, Magi.id("thrown"), (stack, level, holder, seed) -> holder != null
                && (holder.getMainHandItem() == stack || holder.getOffhandItem() == stack) && Tethered.of(holder, type).isPresent() ? 1 : 0);
    }

    @SubscribeEvent
    static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MagiEntities.PEBBLE.get(), context -> new ThrownItemRenderer<>(context, 0.5f, false));
        event.registerEntityRenderer(MagiEntities.STAFF_FLAME.get(), NoopRenderer::new);
        event.registerEntityRenderer(MagiEntities.CRYSTAL_BOLT.get(), NoopRenderer::new);
        event.registerBlockEntityRenderer(MagiCraft.CAMPFIRE_ENTITY.get(), CampfireRenderer::new);
        event.registerEntityRenderer(MagiEntities.FLYING_ANCHOR.get(), context -> new TetheredRenderer<>(context, true));
        event.registerEntityRenderer(MagiEntities.FLYING_RAY.get(), context -> new TetheredRenderer<>(context, false));
        event.registerEntityRenderer(MagiEntities.WATCHER_BLADE.get(), BladeRenderer::new);
        event.registerEntityRenderer(MagiEntities.MAGIC_ARROW.get(), MagicArrowRenderer::new);
    }

    /** On everyone with the body of a person: also the zombies and the armor stands wear it. */
    @SubscribeEvent
    static void onLayers(EntityRenderersEvent.AddLayers event) {
        event.getSkins().forEach(skin -> wear(event.getPlayerSkin(skin)));
        ForgeRegistries.ENTITY_TYPES.getValues().stream().filter(type -> type != EntityType.PLAYER).forEach(type -> wear(event.getEntityRenderer(type)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void wear(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer one && one.getModel() instanceof HumanoidModel) {
            one.addLayer(new WornLayer(one));
        }
    }
}
