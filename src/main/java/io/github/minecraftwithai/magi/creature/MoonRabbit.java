package io.github.minecraftwithai.magi.creature;

import io.github.minecraftwithai.magi.MagiEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Lives as the rabbit of the game, but its fur and its tail are of the moon of the sky. Nothing is stored: when the moon
 * changes, every one of them changes.
 */
public final class MoonRabbit extends Rabbit {
    /** By day it comes out this many times less. */
    private static final int SHY = 5;

    /** Only in the client, to notice the change. */
    private Moon seen;

    public MoonRabbit(EntityType<? extends MoonRabbit> type, Level level) {
        super(type, level);
    }

    public Moon moon() {
        return Moon.of(level());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            Moon now = moon();
            if (seen != null && seen != now) {
                for (int i = 0; i < 8; i++) {
                    level().addParticle(ParticleTypes.END_ROD, getRandomX(0.8), getRandomY(), getRandomZ(0.8), 0, 0.03, 0);
                }
            }
            seen = now;
        }
    }

    @Override
    public Rabbit getBreedOffspring(ServerLevel level, AgeableMob other) {
        return MagiEntities.MOON_RABBIT.get().create(level);
    }

    public static boolean canSpawn(EntityType<MoonRabbit> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos,
                                   RandomSource random) {
        return checkAnimalSpawnRules(type, level, reason, pos, random)
                && (reason != MobSpawnType.NATURAL || level.getLevel().isNight() || random.nextInt(SHY) == 0);
    }
}
