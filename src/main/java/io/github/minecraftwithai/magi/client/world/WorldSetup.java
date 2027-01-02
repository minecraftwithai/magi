package io.github.minecraftwithai.magi.client.world;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class WorldSetup {
    private WorldSetup() {
    }

    @SubscribeEvent
    static void onParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(MagiWorld.FIREFLY.get(), Firefly.Provider::new);
        event.registerSpriteSet(MagiWorld.GLOOM_MIST.get(), GloomMist.Provider::new);
    }
}
