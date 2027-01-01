package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.spell.Spells;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** From the staff of the salamander mother: a jet of fire. It burns who it hits, and sets on fire the ground where it ends. */
public final class StaffFlame extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> SOUL = SynchedEntityData.defineId(StaffFlame.class, EntityDataSerializers.BOOLEAN);
    private static final float SPEED = 1.1f;
    private static final int BURN = 4;
    /** Particles in each tick. */
    private static final int SPARKS = 14;
    private static final double ASIDE = 0.35;

    private float damage;
    private int life = 20;

    public StaffFlame(EntityType<? extends StaffFlame> type, Level level) {
        super(type, level);
    }

    static void from(LivingEntity who, boolean soul, float damage, double reach) {
        StaffFlame flame = new StaffFlame(MagiEntities.STAFF_FLAME.get(), who.level());
        flame.setOwner(who);
        flame.entityData.set(SOUL, soul);
        flame.damage = damage;
        flame.life = (int) Math.ceil(reach / SPEED);
        flame.setPos(who.getEyePosition().subtract(0, 0.25, 0).add(who.getLookAngle().scale(0.6)));
        flame.shootFromRotation(who, who.getXRot(), who.getYRot(), 0, SPEED, 3);
        who.level().addFreshEntity(flame);
    }

    public boolean isOfSoul() {
        return entityData.get(SOUL);
    }

    private ParticleOptions look() {
        return isOfSoul() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SOUL, false);
    }

    @Override
    protected float getGravity() {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            burn();
        } else if (tickCount >= life || isInWater()) {
            end();
        }
    }

    /** Thin where it leaves the staff, and wide at the end. */
    private void burn() {
        Vec3 way = position().subtract(xo, yo, zo);
        Vec3 start = new Vec3(xo, yo + getBbHeight() / 2, zo);
        int side = getOwner() instanceof LivingEntity who && who.getMainArm() == HumanoidArm.LEFT ? -1 : 1;
        Vec3 right = way.cross(new Vec3(0, 1, 0)).normalize().scale(side * ASIDE);
        for (int i = 0; i < SPARKS; i++) {
            double part = (i + random.nextDouble()) / SPARKS;
            double age = tickCount - 1 + part;
            double wide = Math.min(0.05 + age * 0.035, 0.35);
            // It comes from the hand, and not from the eyes.
            Vec3 at = start.add(way.scale(part)).add(right.scale(Math.max(0, 1 - age / 5)))
                    .add(random.nextGaussian() * wide, random.nextGaussian() * wide, random.nextGaussian() * wide);
            Vec3 goes = way.scale(0.12).add(0, 0.015, 0);
            level().addParticle(random.nextInt(12) == 0 ? ParticleTypes.SMOKE : look(), at.x, at.y, at.z, goes.x, goes.y, goes.z);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && (!(getOwner() instanceof ServerPlayer player) || Spells.canHit(player, target));
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level().isClientSide) {
            return;
        }
        Entity one = hit.getEntity();
        // They come one after the other, and all of them burn.
        one.invulnerableTime = 0;
        DamageSource source = new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FIREBALL),
                this, getOwner());
        if (one.hurt(source, damage)) {
            one.setSecondsOnFire(BURN);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        BlockPos beside = hit.getBlockPos().relative(hit.getDirection());
        if (getOwner() instanceof ServerPlayer player && WorldRules.canGrief(player)) {
            BlockState fire = fire(beside, hit.getDirection());
            if (fire != null) {
                WorldRules.placeBlock(player, beside, fire);
            }
        }
    }

    /** That of souls is always blue, and only on a floor. */
    private BlockState fire(BlockPos pos, Direction side) {
        if (!isOfSoul()) {
            return BaseFireBlock.canBePlacedAt(level(), pos, side) ? BaseFireBlock.getState(level(), pos) : null;
        }
        BlockState fire = (SoulFireBlock.canSurviveOnBlock(level().getBlockState(pos.below())) ? Blocks.SOUL_FIRE : MagiBlocks.SOUL_FLAME.get())
                .defaultBlockState();
        return level().isEmptyBlock(pos) && fire.canSurvive(level(), pos) ? fire : null;
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        end();
    }

    private void end() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(look(), getX(), getY(), getZ(), 8, 0.1, 0.1, 0.1, 0.04);
            discard();
        }
    }
}
