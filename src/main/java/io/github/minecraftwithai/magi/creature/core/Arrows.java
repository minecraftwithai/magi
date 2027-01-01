package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

/** Of those who have a bow in their drawing. */
public final class Arrows {
    private Arrows() {
    }

    public static void shoot(Mob me, LivingEntity target, float speed) {
        Arrow arrow = new Arrow(me.level(), me);
        Vec3 way = new Vec3(target.getX() - me.getX(), target.getY(0.33) - arrow.getY(), target.getZ() - me.getZ());
        double falls = 0.05 * Math.pow(way.length() / speed, 2) / 2;
        arrow.shoot(way.x, way.y + falls, way.z, speed, 5);
        // An arrow does its damage times its speed.
        arrow.setBaseDamage(me.getAttributeValue(Attributes.ATTACK_DAMAGE) / speed);
        me.playSound(SoundEvents.ARROW_SHOOT, 1, 1 / (me.getRandom().nextFloat() * 0.4f + 0.8f));
        me.level().addFreshEntity(arrow);
    }
}
