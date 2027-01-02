package io.github.minecraftwithai.magi.client.triangle;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiNetwork;
import io.github.minecraftwithai.magi.triangle.AbyssalArmor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/** The key of the visor, and how the water looks through it: without mist, as far as the game draws. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT)
public final class VisorView {
    public static final KeyMapping KEY = new KeyMapping("key.magi.visor", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V,
            "key.categories.magi");
    private static final float NEAR = -8;
    private static final float FARTHEST = 192;

    private VisorView() {
    }

    @SubscribeEvent
    static void onTick(TickEvent.ClientTickEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (event.phase == TickEvent.Phase.END && player != null) {
            while (KEY.consumeClick()) {
                MagiNetwork.turnVisor();
            }
        }
    }

    private static boolean looks(Object who) {
        return who instanceof LivingEntity living && AbyssalArmor.seesThroughVisor(living);
    }

    @SubscribeEvent
    static void onFog(ViewportEvent.RenderFog event) {
        if (event.getType() == FogType.WATER && looks(event.getCamera().getEntity())) {
            event.setNearPlaneDistance(NEAR);
            event.setFarPlaneDistance(Math.min(FARTHEST, event.getRenderer().getRenderDistance()));
            event.setCanceled(true);
        }
    }

    /** The stain of the water over the eyes. */
    @SubscribeEvent
    static void onOverlay(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.WATER && looks(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    static final class Keys {
        private Keys() {
        }

        @SubscribeEvent
        static void onKeys(RegisterKeyMappingsEvent event) {
            event.register(KEY);
        }
    }
}
