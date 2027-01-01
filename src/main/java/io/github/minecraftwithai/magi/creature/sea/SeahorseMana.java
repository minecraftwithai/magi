package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.japi.api.event.GatherModifiersEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.wizard.Wizard;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What a glow seahorse on the shoulder does for a wizard in the water. */
@Mod.EventBusSubscriber(modid = Magi.ID)
final class SeahorseMana {
    private static final double FASTER = 0.25;

    private SeahorseMana() {
    }

    @SubscribeEvent
    static void onModifiers(GatherModifiersEvent event) {
        if (GlowSeahorse.helps(event.getEntity())) {
            event.add(Modifier.percent(Magi.id("glow_seahorse"), Stat.RESERVE_RECOVERY, FASTER).onlyFor(Wizard.MANA));
        }
    }
}
