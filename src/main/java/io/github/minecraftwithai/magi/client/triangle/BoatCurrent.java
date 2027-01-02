package io.github.minecraftwithai.magi.client.triangle;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The boat is moved by the game of who steers it, and so the sea has to push it there. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT)
public final class BoatCurrent {
    private static float pushX;
    private static float pushZ;

    private BoatCurrent() {
    }

    public static void set(float x, float z) {
        pushX = x;
        pushZ = z;
    }

    @SubscribeEvent
    static void onTick(TickEvent.ClientTickEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (event.phase != TickEvent.Phase.START || player == null || Minecraft.getInstance().isPaused()) {
            return;
        }
        if (player.getVehicle() instanceof Boat boat && boat.isControlledByLocalInstance() && boat.isInWater()) {
            boat.setDeltaMovement(boat.getDeltaMovement().add(pushX, 0, pushZ));
        }
    }
}
