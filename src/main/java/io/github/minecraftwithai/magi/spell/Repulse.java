package io.github.minecraftwithai.magi.spell;

import io.github.minecraftwithai.japi.api.PowerType;
import io.github.minecraftwithai.japi.api.PowerUse;
import io.github.minecraftwithai.magi.wand.WandEffects;
import io.github.minecraftwithai.magi.wand.WoodEffects;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Pushes who is in front, and hurts a little. */
final class Repulse implements PowerType {
    /** Who is this near is pushed from any side. */
    private static final double TOUCHING = 1.5;

    @Override
    public void start(PowerUse use) {
        ServerPlayer player = use.player();
        double range = use.value("range", 5);
        float damage = (float) use.value("strength", 1);
        double push = use.value("push", 1.2) * WoodEffects.push(player);
        List<LivingEntity> targets = use.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                one -> Spells.canHit(player, one) && reaches(player, one, range));
        for (LivingEntity target : targets) {
            float before = target.getHealth();
            target.hurt(player.damageSources().indirectMagic(player, player), damage);
            WoodEffects.drink(player, target, before - target.getHealth());
            Vec3 from = player.position().subtract(target.position());
            if (!WoodEffects.pull(player, target)) {
                target.knockback(push, from.x, from.z);
            }
            target.hurtMarked = true;
            WoodEffects.mark(player, target);
            WandEffects.touch(player, target);
            use.hit(target);
        }
        if (!targets.isEmpty()) {
            WandEffects.worked(player);
        }
        Vec3 front = player.getEyePosition().add(player.getLookAngle().scale(2.5));
        use.level().sendParticles(ParticleTypes.POOF, front.x, front.y - 0.8, front.z, 7, 0.6, 0.2, 0.6, 0.05);
        Spells.sound(use, SoundEvents.ENDER_DRAGON_FLAP, 1.6f);
    }

    private static boolean reaches(ServerPlayer player, LivingEntity target, double range) {
        double distance = player.distanceTo(target);
        Vec3 way = target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize();
        return distance <= range && (distance <= TOUCHING || way.dot(player.getLookAngle()) > 0.5) && player.hasLineOfSight(target);
    }
}
