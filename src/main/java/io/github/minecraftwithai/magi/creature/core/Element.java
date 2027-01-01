package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** What the dragons and the other creatures blow, and what it does to who is in the way. */
public enum Element {
    FIRE(ParticleTypes.FLAME, SoundEvents.BLAZE_SHOOT) {
        @Override
        void touch(Mob me, LivingEntity one) {
            one.setSecondsOnFire(5);
        }
    },
    ICE(ParticleTypes.SNOWFLAKE, SoundEvents.PLAYER_HURT_FREEZE) {
        @Override
        void touch(Mob me, LivingEntity one) {
            one.setTicksFrozen(Math.min(one.getTicksRequiredToFreeze() + 100, one.getTicksFrozen() + 60));
            one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        }
    },
    LIGHTNING(ParticleTypes.ELECTRIC_SPARK, SoundEvents.LIGHTNING_BOLT_IMPACT) {
        @Override
        void touch(Mob me, LivingEntity one) {
            one.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60));
        }
    },
    WATER(ParticleTypes.SPLASH, SoundEvents.PLAYER_SPLASH_HIGH_SPEED) {
        @Override
        void touch(Mob me, LivingEntity one) {
            one.clearFire();
            one.knockback(0.9, me.getX() - one.getX(), me.getZ() - one.getZ());
        }
    };

    private static final int RAYS = 7;
    /** How close to the middle of the breath: the cosine of the angle. */
    private static final double WIDE = 0.86;

    private final ParticleOptions look;
    private final SoundEvent sound;

    Element(ParticleOptions look, SoundEvent sound) {
        this.look = look;
        this.sound = sound;
    }

    public ParticleOptions look() {
        return look;
    }

    abstract void touch(Mob me, LivingEntity one);

    void blow(Mob me, LivingEntity target, double strength, double reach) {
        if (!(me.level() instanceof ServerLevel level) || !(me instanceof Moving moving)) {
            return;
        }
        Vec3 mouth = moving.mouth();
        Vec3 way = target.getBoundingBox().getCenter().subtract(mouth);
        // It cannot blow behind it.
        Vec3 front = Vec3.directionFromRotation(0, me.yBodyRot);
        way = way.normalize().dot(front) < 0.3 ? front : way.normalize();
        for (int i = 0; i < RAYS; i++) {
            Vec3 ray = way.add(me.getRandom().nextGaussian() * 0.12, me.getRandom().nextGaussian() * 0.12, me.getRandom().nextGaussian() * 0.12);
            for (double far = 0.5; far < reach; far += 1.6) {
                Vec3 at = mouth.add(ray.scale(far));
                // With no amount, the numbers are where it goes.
                level.sendParticles(look, at.x, at.y, at.z, 0, ray.x, ray.y, ray.z, 0.35);
            }
        }
        me.playSound(sound, 1, 0.7f + me.getRandom().nextFloat() * 0.2f);
        Vec3 middle = way;
        level.getEntitiesOfClass(LivingEntity.class, me.getBoundingBox().inflate(reach), one -> Blows.mayHit(me, one)).forEach(one -> {
            Vec3 to = one.getBoundingBox().getCenter().subtract(mouth);
            boolean inside = to.length() <= reach && (to.length() < 1.5 || to.normalize().dot(middle) > WIDE);
            float damage = (float) (me.getAttributeValue(Attributes.ATTACK_DAMAGE) * strength);
            if (inside && me.hasLineOfSight(one) && one.hurt(me.damageSources().indirectMagic(me, me), damage)) {
                touch(me, one);
            }
        });
    }
}
