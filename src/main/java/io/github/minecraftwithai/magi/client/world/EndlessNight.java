package io.github.minecraftwithai.magi.client.world;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.world.Nights;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Whoever goes into the haunted forest sees the night fall, and the day come back at the way out. Only in the eyes: for the world it is still day. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT)
public final class EndlessNight {
    private static final long DAY = 24000;
    private static final long MIDNIGHT = 18000;
    /** In ticks. */
    private static final int FALLS = 80;
    /** The game can be late by this many ticks between two looks at the clock. */
    private static final int LATE = 1;
    private static final float[] MIST = {0.2f, 0.19f, 0.39f};
    private static final float MIST_NEAR = 0;
    private static final float MIST_FAR = 84;

    private static ClientLevel where;
    /** The clock of the world, and the one that is shown. */
    private static long real;
    private static long shown;
    private static int fallen;

    private EndlessNight() {
    }

    /** @return from 0, the sky of the world, to 1, midnight */
    public static float darkness() {
        float part = fallen / (float) FALLS;
        return part * part * (3 - 2 * part);
    }

    @SubscribeEvent
    static void onTick(TickEvent.ClientTickEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) {
            return;
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        boolean night = level != null && camera.isInitialized() && level.dimensionType().hasSkyLight() && !level.dimensionType().hasFixedTime()
                && Nights.isEndless(level, camera.getBlockPosition());
        if (level != where) {
            where = level;
            fallen = night ? FALLS : 0;
            real = shown = level == null ? 0 : level.getDayTime();
        }
        fallen = Mth.clamp(fallen + (night ? 1 : -1), 0, FALLS);
        turnTheClock();
    }

    /** The world tells its time once a second, and that must not be seen as a flash of day. */
    @SubscribeEvent
    static void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            turnTheClock();
        }
    }

    private static void turnTheClock() {
        if (where == null || where != Minecraft.getInstance().level) {
            return;
        }
        long now = where.getDayTime();
        boolean told = now < shown || now > shown + LATE;
        real = told ? now : real + now - shown;
        shown = real + Math.round((MIDNIGHT - Math.floorMod(real, DAY)) * (double) darkness());
        if (shown != now) {
            // Not through the level, which would also change its rule of the daylight.
            where.getLevelData().setDayTime(shown);
        }
    }

    @SubscribeEvent
    static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float much = darkness();
        if (much > 0 && event.getCamera().getFluidInCamera() == FogType.NONE) {
            event.setRed(Mth.lerp(much, event.getRed(), MIST[0]));
            event.setGreen(Mth.lerp(much, event.getGreen(), MIST[1]));
            event.setBlue(Mth.lerp(much, event.getBlue(), MIST[2]));
        }
    }

    @SubscribeEvent
    static void onFog(ViewportEvent.RenderFog event) {
        float much = darkness();
        if (much > 0 && event.getType() == FogType.NONE && event.getMode() == FogRenderer.FogMode.FOG_TERRAIN && event.getFarPlaneDistance() > MIST_FAR) {
            event.setNearPlaneDistance(Mth.lerp(much, event.getNearPlaneDistance(), MIST_NEAR));
            event.setFarPlaneDistance(Mth.lerp(much, event.getFarPlaneDistance(), MIST_FAR));
            event.setCanceled(true);
        }
    }
}
