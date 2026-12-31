package io.github.minecraftwithai.magi.spell;

import io.github.minecraftwithai.japi.api.PowerType;
import io.github.minecraftwithai.japi.api.PowerUse;
import net.minecraft.sounds.SoundEvents;

/** Throws a ball of fire where the player looks. */
final class Fire implements PowerType {
    @Override
    public void start(PowerUse use) {
        use.level().addFreshEntity(new FireBolt(use.player(), use.value("strength", 4), use.value("range", 24)));
        Spells.sound(use, SoundEvents.BLAZE_SHOOT, 1.3f);
    }
}
