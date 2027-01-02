package io.github.minecraftwithai.magi.client.world;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/** Wanders near the ground by night, and its light comes and goes. */
final class Firefly extends TextureSheetParticle {
    /** How far over the ground they go, in blocks. */
    private static final int HIGH = 6;
    private static final float SPEED = 0.03f;
    private static final float TURN = 0.35f;

    private final float beat;
    private float heading;

    private Firefly(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        pickSprite(sprites);
        lifetime = 120 + random.nextInt(120);
        quadSize = 0.09f + random.nextFloat() * 0.05f;
        beat = 0.12f + random.nextFloat() * 0.1f;
        heading = random.nextFloat() * Mth.TWO_PI;
        setColor(1, 0.86f, 0.35f);
        alpha = 0;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        heading += (random.nextFloat() - 0.5f) * 2 * TURN;
        xd = Mth.cos(heading) * SPEED;
        zd = Mth.sin(heading) * SPEED;
        yd = Mth.clamp(yd + (random.nextFloat() - 0.5f) * 0.008f, -0.02f, 0.02f);
        move(xd, yd, zd);
        float born = Math.min(1, Math.min(age, lifetime - age) / 20f);
        alpha = born * Mth.clamp(0.55f + 0.6f * Mth.sin(age * beat), 0.05f, 1);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        /** None by day, in the rain, in the caves nor high in the sky. */
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            double over = y - level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            return isDark(level) && !level.isRaining() && over > 0 && over < HIGH ? new Firefly(level, x, y, z, sprites) : null;
        }

        /** In the client the game never says that it is night. */
        private static boolean isDark(ClientLevel level) {
            float sun = Mth.cos(level.getTimeOfDay(1) * Mth.TWO_PI);
            return sun < 0;
        }
    }
}
