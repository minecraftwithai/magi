package io.github.minecraftwithai.magi.brew;

import io.github.minecraftwithai.japi.api.Effects;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** The moment of becoming a wizard: runes on the ground, sparks that go up around the player, and a burst of stars. */
public final class RuneCircle extends Entity {
    private static final ResourceLocation SPARK = Magi.id("witch_spark");
    private static final ResourceLocation STAR = Magi.id("witch_star");

    private static final int DRAWN = 8;
    private static final int BURST = 40;
    private static final int FADING = 46;
    public static final int END = 60;
    private static final double OVER_THE_HEAD = 2.2;

    public RuneCircle(EntityType<? extends RuneCircle> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void under(ServerPlayer player) {
        RuneCircle circle = new RuneCircle(MagiEntities.RUNE_CIRCLE.get(), player.level());
        circle.setPos(player.position());
        player.level().addFreshEntity(circle);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (tickCount == 1) {
            playSound(SoundEvents.BEACON_ACTIVATE, 0.8f, 1.4f);
        } else if (tickCount == DRAWN) {
            Effects.play(level, SPARK, position().add(0, 0.1, 0), BURST - DRAWN);
        } else if (tickCount == BURST) {
            Effects.play(level, STAR, position().add(0, OVER_THE_HEAD, 0));
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 1.2f);
            playSound(SoundEvents.PLAYER_LEVELUP, 0.6f, 0.9f);
        } else if (tickCount >= END) {
            discard();
        }
    }

    /** From 0 to 1: it comes, stays, and goes. */
    public float strength(float partialTick) {
        float age = tickCount + partialTick;
        return Mth.clamp(age < FADING ? age / DRAWN : (END - age) / (END - FADING), 0, 1);
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.PLAYERS;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
