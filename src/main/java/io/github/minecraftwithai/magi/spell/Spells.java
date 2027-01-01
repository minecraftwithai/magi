package io.github.minecraftwithai.magi.spell;

import io.github.minecraftwithai.japi.api.PowerTypes;
import io.github.minecraftwithai.japi.api.PowerUse;
import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.magi.Magi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;

/** What the spells do. Cost, waiting and numbers are in {@code data/magi/japi/power}. */
public final class Spells {
    public static final ResourceLocation LEVITATE = Magi.id("levitate");
    public static final ResourceLocation REPULSE = Magi.id("repulse");
    public static final ResourceLocation FIRE = Magi.id("fire");
    public static final ResourceLocation BREATHING = Magi.id("breathing");

    private Spells() {
    }

    public static void register() {
        PowerTypes.register(LEVITATE, new Levitate());
        PowerTypes.register(REPULSE, new Repulse());
        PowerTypes.register(FIRE, new Fire());
        PowerTypes.register(BREATHING, new Breathing());
    }

    /** Not oneself, nor one's pets, nor a player the server or the team protects. */
    public static boolean canHit(ServerPlayer wizard, Entity target) {
        return target != wizard && target.isAlive() && !target.isSpectator() && !wizard.isAlliedTo(target)
                && !(target instanceof OwnableEntity pet && wizard.getUUID().equals(pet.getOwnerUUID()))
                && WorldRules.canHarm(wizard, target);
    }

    static void sound(PowerUse use, SoundEvent sound, float pitch) {
        use.level().playSound(null, use.player().blockPosition(), sound, SoundSource.PLAYERS, 0.8f, pitch);
    }
}
