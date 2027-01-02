package io.github.minecraftwithai.magi.spell;

import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.wand.WandEffects;
import io.github.minecraftwithai.magi.wand.Wood;
import io.github.minecraftwithai.magi.wand.WoodEffects;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Goes straight until its range ends. From a birch wand it bends a little towards who is ahead. */
public final class FireBolt extends ThrowableItemProjectile {
    private static final double SPEED = 1.1;
    private static final int BURNING_SECONDS = 4;
    /** How far it sees who to bend to, and how close to its way they must be. */
    private static final double SIGHT = 8;
    private static final double AHEAD = 0.8;
    private static final double BEND = 0.15;

    private double damage;
    private double left;
    private boolean bends;
    private boolean swims;

    public FireBolt(EntityType<? extends FireBolt> type, Level level) {
        super(type, level);
    }

    FireBolt(ServerPlayer wizard, double damage, double range) {
        super(MagiEntities.FIRE_BOLT.get(), wizard, wizard.level());
        this.damage = damage;
        this.left = range;
        this.bends = WoodEffects.has(wizard, Wood.BIRCH);
        this.swims = WoodEffects.crossesWater(wizard);
        setDeltaMovement(wizard.getLookAngle().scale(SPEED));
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    protected float getGravity() {
        return 0;
    }

    @Override
    public void tick() {
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.15, getZ(), 0, 0, 0);
        } else if (left <= 0 || isInWater() && !swims) {
            fade();
            return;
        } else {
            if (bends && getOwner() instanceof ServerPlayer wizard) {
                bend(wizard);
            }
            left -= getDeltaMovement().length();
        }
        Vec3 way = getDeltaMovement();
        super.tick();
        if (swims && isInWater() && !isRemoved()) {
            setDeltaMovement(way);
            hasImpulse = true;
        }
    }

    private void fade() {
        ((ServerLevel) level()).sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 6, 0.1, 0.1, 0.1, 0.01);
        if (isInWater()) {
            playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, 1.4f);
        }
        discard();
    }

    private void bend(ServerPlayer wizard) {
        Vec3 way = getDeltaMovement().normalize();
        level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SIGHT), one -> Spells.canHit(wizard, one)
                        && towards(one).dot(way) > AHEAD && one.hasLineOfSight(this)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).ifPresent(target -> {
                    setDeltaMovement(way.lerp(towards(target), BEND).normalize().scale(getDeltaMovement().length()));
                    hasImpulse = true;
                });
    }

    private Vec3 towards(Entity target) {
        return target.getBoundingBox().getCenter().subtract(position()).normalize();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && (!(getOwner() instanceof ServerPlayer wizard) || Spells.canHit(wizard, target));
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (getOwner() instanceof ServerPlayer wizard) {
            Entity target = hit.getEntity();
            DamageSource fire = new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(DamageTypes.FIREBALL), this, wizard);
            float before = target instanceof LivingEntity living ? living.getHealth() : 0;
            if (target.hurt(fire, (float) damage)) {
                target.setSecondsOnFire(BURNING_SECONDS);
                if (target instanceof LivingEntity living) {
                    WoodEffects.shotPush(wizard, living, getDeltaMovement(), 0.4);
                    WoodEffects.drink(wizard, living, before - living.getHealth());
                    WoodEffects.mark(wizard, living);
                    WandEffects.touch(wizard, living);
                }
                WandEffects.worked(wizard);
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (getOwner() instanceof ServerPlayer wizard && WorldRules.canGrief(wizard)) {
            BlockPos beside = hit.getBlockPos().relative(hit.getDirection());
            if (BaseFireBlock.canBePlacedAt(level(), beside, hit.getDirection())
                    && WorldRules.placeBlock(wizard, beside, BaseFireBlock.getState(level(), beside))) {
                WandEffects.worked(wizard);
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 12, 0.15, 0.15, 0.15, 0.04);
            discard();
        }
    }
}
