package io.github.minecraftwithai.magi.spell;

import io.github.minecraftwithai.japi.api.PowerType;
import io.github.minecraftwithai.japi.api.PowerUse;
import io.github.minecraftwithai.magi.wand.WandEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** A bubble of air around the head, for a time. */
final class Breathing implements PowerType {
    @Override
    public void start(PowerUse use) {
        int ticks = (int) Math.round(use.value("duration", 600));
        use.player().addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, ticks, 0, false, false, true));
        WandEffects.worked(use.player());
        Spells.sound(use, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.2f);
    }
}
