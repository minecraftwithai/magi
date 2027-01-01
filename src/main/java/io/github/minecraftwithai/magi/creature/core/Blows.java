package io.github.minecraftwithai.magi.creature.core;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The blows of the creatures. {@code strength} is how much of their damage each one does. */
public final class Blows {
    /** Who steps back while the blow comes is only reached if it is this near. */
    private static final double FORGIVING = 0.8;

    private Blows() {
    }

    /** Between their sides, and not their middles. */
    public static double gap(LivingEntity one, LivingEntity other) {
        AABB a = one.getBoundingBox();
        AABB b = other.getBoundingBox();
        double x = Math.max(0, Math.max(a.minX - b.maxX, b.minX - a.maxX));
        double y = Math.max(0, Math.max(a.minY - b.maxY, b.minY - a.maxY));
        double z = Math.max(0, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ));
        return Math.sqrt(x * x + y * y + z * z);
    }

    /** It never hurts its own kind, its friends or who cannot be hurt. */
    public static boolean mayHit(Mob me, LivingEntity one) {
        return one != me && one.isAlive() && one.isAttackable() && !(one instanceof Player player && (player.isCreative() || player.isSpectator()))
                && one.getType() != me.getType() && !me.isAlliedTo(one) && !(me instanceof TamableAnimal pet && pet.isOwnedBy(one))
                && !me.hasPassenger(one);
    }

    public static boolean hit(Mob me, LivingEntity one, double strength) {
        return mayHit(me, one) && one.hurt(me.damageSources().mobAttack(me), (float) (me.getAttributeValue(Attributes.ATTACK_DAMAGE) * strength));
    }

    private static boolean isAhead(Mob me, LivingEntity one) {
        Vec3 way = one.position().subtract(me.position()).multiply(1, 0, 1);
        return way.lengthSqr() < 1 || way.normalize().dot(Vec3.directionFromRotation(0, me.yBodyRot)) > 0.2;
    }

    /** One bite, if the target is still there. */
    public static Blow bite(double strength, double reach, Consumer<LivingEntity> then) {
        return (me, target) -> {
            if (gap(me, target) <= reach + FORGIVING && isAhead(me, target) && hit(me, target, strength)) {
                target.knockback(0.4, me.getX() - target.getX(), me.getZ() - target.getZ());
                then.accept(target);
            }
        };
    }

    public static Blow bite(double strength, double reach) {
        return bite(strength, reach, target -> { });
    }

    /** Everyone ahead of it, as with a tail or a club. */
    public static Blow sweep(double strength, double reach, double push) {
        return (me, target) -> others(me, reach).stream().filter(one -> isAhead(me, one)).forEach(one -> {
            if (hit(me, one, strength)) {
                one.knockback(push, me.getX() - one.getX(), me.getZ() - one.getZ());
            }
        });
    }

    /** Everyone near, also behind it. */
    public static Blow around(double strength, double reach, double push) {
        return (me, target) -> others(me, reach).forEach(one -> {
            if (hit(me, one, strength)) {
                one.knockback(push, me.getX() - one.getX(), me.getZ() - one.getZ());
            }
        });
    }

    /** Everyone around it, and the ground shakes. */
    public static Blow slam(double strength, double reach) {
        return (me, target) -> {
            others(me, reach).forEach(one -> {
                // At the edge, half of it.
                double less = gap(me, one) > reach / 2 ? 0.5 : 1;
                if (hit(me, one, strength * less)) {
                    one.knockback(1, me.getX() - one.getX(), me.getZ() - one.getZ());
                    one.setDeltaMovement(one.getDeltaMovement().add(0, 0.25, 0));
                    one.hurtMarked = true;
                }
            });
            if (me.level() instanceof ServerLevel level) {
                me.playSound(SoundEvents.GENERIC_EXPLODE, 0.7f, 1.4f);
                BlockState under = level.getBlockState(me.getOnPos());
                double ring = me.getBbWidth() / 2 + reach * 0.6;
                for (int i = 0; i < 20 && !under.isAir(); i++) {
                    double turn = i * Mth.TWO_PI / 20;
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), me.getX() + Math.cos(turn) * ring, me.getY() + 0.1,
                            me.getZ() + Math.sin(turn) * ring, 4, 0.3, 0.1, 0.3, 0.1);
                }
            }
        };
    }

    /** Pulls the target to it. */
    public static Blow pull(double strength) {
        return (me, target) -> {
            Vec3 way = me.position().subtract(target.position());
            target.setDeltaMovement(target.getDeltaMovement().add(way.normalize().scale(Math.min(strength, way.length() * 0.3))));
            target.hurtMarked = true;
        };
    }

    public static Blow spit(Spit.Kind kind, double strength, double speed) {
        return (me, target) -> Spit.throwAt(me, target, kind, (float) (me.getAttributeValue(Attributes.ATTACK_DAMAGE) * strength), speed);
    }

    /** What comes out of the mouth reaches everyone in its way. */
    public static Blow breath(Element element, double strength, double reach) {
        return (me, target) -> element.blow(me, target, strength, reach);
    }

    public static Blow sound(SoundEvent sound, float volume, float pitch) {
        return (me, target) -> me.playSound(sound, volume, pitch);
    }

    public static Consumer<LivingEntity> effect(MobEffect effect, int ticks, int level) {
        return target -> target.addEffect(new MobEffectInstance(effect, ticks, level));
    }

    private static List<LivingEntity> others(Mob me, double reach) {
        return me.level().getEntitiesOfClass(LivingEntity.class, me.getBoundingBox().inflate(reach), one -> mayHit(me, one)
                && gap(me, one) <= reach && me.hasLineOfSight(one));
    }
}
