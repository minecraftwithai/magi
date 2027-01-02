package io.github.minecraftwithai.magi.client.world;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;

/** A violet mist that creeps over the ground of the haunted forest. */
final class GloomMist extends TextureSheetParticle {
    private static final int HIGH = 2;
    /** Less light of the sky than this is a cave. */
    private static final int CAVE = 4;
    private static final int COMES = 50;
    private static final float THICK = 0.16f;
    private static final int OWN_LIGHT = 9;
    private static final float SPEED = 0.012f;

    private GloomMist(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        pickSprite(sprites);
        lifetime = 180 + random.nextInt(120);
        quadSize = 1.3f + random.nextFloat() * 1.2f;
        hasPhysics = false;
        float heading = random.nextFloat() * Mth.TWO_PI;
        xd = Mth.cos(heading) * SPEED;
        yd = 0;
        zd = Mth.sin(heading) * SPEED;
        setColor(0.52f, 0.5f, 0.86f);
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
        move(xd, yd, zd);
        alpha = THICK * Math.min(1, Math.min(age, lifetime - age) / (float) COMES);
    }

    /** It is seen even where no light comes. */
    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.pack(OWN_LIGHT, LightTexture.sky(super.getLightColor(partialTick)));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            BlockPos pos = BlockPos.containing(x, y, z);
            return level.getBrightness(LightLayer.SKY, pos) > CAVE ? overTheGround(level, pos, x, y, z) : null;
        }

        private Particle overTheGround(ClientLevel level, BlockPos pos, double x, double y, double z) {
            for (int down = 1; down <= HIGH; down++) {
                if (level.getBlockState(pos.below(down)).is(BlockTags.DIRT)) {
                    return new GloomMist(level, x, y, z, sprites);
                }
            }
            return null;
        }
    }
}
