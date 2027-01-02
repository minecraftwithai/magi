package io.github.minecraftwithai.magi.spell;

import io.github.minecraftwithai.japi.api.PowerType;
import io.github.minecraftwithai.japi.api.PowerUse;
import io.github.minecraftwithai.magi.wand.WandEffects;
import io.github.minecraftwithai.magi.wand.WoodEffects;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Pulls the item or the small creature that is looked at. Sneaking, pushes it away. */
final class Levitate implements PowerType {
    /** A chicken, a cat, a wolf. */
    private static final double SMALL = 1;

    @Override
    public Optional<Component> refuse(PowerUse use) {
        return target(use).isPresent() ? Optional.empty() : Optional.of(Component.translatable("magi.levitate.nothing"));
    }

    @Override
    public void start(PowerUse use) {
        target(use).ifPresent(target -> {
            // Items that lie together come together.
            List<? extends Entity> moved = target instanceof ItemEntity
                    ? use.level().getEntitiesOfClass(ItemEntity.class, target.getBoundingBox().inflate(1)) : List.of(target);
            Vec3 away = away(use.player());
            double strength = use.value("strength", 1);
            for (Entity one : moved) {
                one.setDeltaMovement((use.player().isShiftKeyDown() ? away : towards(use.player(), one)).scale(strength));
                one.hasImpulse = true;
                one.hurtMarked = true;
            }
            if (target instanceof LivingEntity living) {
                WoodEffects.mark(use.player(), living);
                WandEffects.touch(use.player(), living);
            }
            WandEffects.worked(use.player());
            use.hit(target);
            Spells.sound(use, SoundEvents.ALLAY_ITEM_GIVEN, 1);
        });
    }

    private static Vec3 towards(ServerPlayer player, Entity target) {
        Vec3 way = player.position().add(0, 0.5, 0).subtract(target.position());
        double speed = Math.min(0.25 + way.length() * 0.12, 1.8);
        return way.normalize().scale(speed).add(0, 0.2, 0);
    }

    private static Vec3 away(ServerPlayer player) {
        return player.getLookAngle().scale(0.9 * WoodEffects.push(player)).add(0, 0.2, 0);
    }

    private static Optional<Entity> target(PowerUse use) {
        ServerPlayer player = use.player();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().scale(use.value("range", 8));
        Vec3 end = use.level().clip(new ClipContext(eye, eye.add(look), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                .getLocation();
        AABB around = player.getBoundingBox().expandTowards(look).inflate(1);
        return Optional.ofNullable(ProjectileUtil.getEntityHitResult(use.level(), player, eye, end, around,
                entity -> canMove(player, entity), 0.4f)).map(EntityHitResult::getEntity);
    }

    private static boolean canMove(ServerPlayer player, Entity entity) {
        return entity instanceof ItemEntity || entity instanceof LivingEntity && !(entity instanceof Player)
                && entity.getBbWidth() <= SMALL && entity.getBbHeight() <= SMALL && Spells.canHit(player, entity);
    }
}
