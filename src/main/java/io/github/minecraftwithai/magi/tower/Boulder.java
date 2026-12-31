package io.github.minecraftwithai.magi.tower;

import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiEntities;
import java.util.function.Supplier;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What the golem of the tower throws. It breaks on what it hits, and the world stays as it was. */
public final class Boulder extends ThrowableProjectile {
    /** The block it looks like, also in the hand of the golem. */
    public static final Supplier<? extends Block> LOOK = MagiBlocks.MARBLE_BRICKS;
    private static final float DAMAGE = 8;
    private static final float SPEED = 1.1f;
    private static final float GRAVITY = 0.05f;

    public Boulder(EntityType<? extends Boulder> type, Level level) {
        super(type, level);
    }

    Boulder(TowerGolem golem, LivingEntity target) {
        super(MagiEntities.BOULDER.get(), golem, golem.level());
        // Where the hand opens; under a low ceiling, in front of the face.
        Vec3 hand = golem.at(0.8, 3.9, 2);
        moveTo(hand.x, hand.y, hand.z, golem.getYRot(), 0);
        if (!golem.level().noCollision(this)) {
            Vec3 face = golem.at(0, 1.9, 1.2);
            setPos(face.x, face.y, face.z);
        }
        Vec3 way = target.position().add(0, target.getBbHeight() * 0.5 - getBbHeight() * 0.5, 0).subtract(position());
        // It falls on the way: aimed higher the farther it goes.
        double far = way.horizontalDistance();
        shoot(way.x, way.y + far * far * GRAVITY / (2 * SPEED * SPEED), way.z, SPEED, 1);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected float getGravity() {
        return GRAVITY;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !(target instanceof TowerGolem);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        LivingEntity golem = getOwner() instanceof LivingEntity owner ? owner : null;
        if (!level().isClientSide && hit.getEntity().hurt(damageSources().mobProjectile(this, golem), DAMAGE)
                && hit.getEntity() instanceof LivingEntity living) {
            living.knockback(1, -getDeltaMovement().x, -getDeltaMovement().z);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            playSound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2, 0.6f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, LOOK.get().defaultBlockState()), getX(), getY() + 0.4, getZ(),
                    40, 0.4, 0.4, 0.4, 0.15);
            discard();
        }
    }
}
