package io.github.minecraftwithai.magi.crystal;

import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.spell.Spells;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What a staff shoots: a light of the color of the crystal, that goes straight until its range ends. */
public final class CrystalBolt extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> VEIN = SynchedEntityData.defineId(CrystalBolt.class, EntityDataSerializers.INT);
    /** For each block of its way. */
    private static final int SPARKS = 5;
    private static final int BURN = 4;
    private static final int SLOW = 80;
    private static final int STUCK = 40;
    private static final int WITHER = 80;
    private static final int COLD = 140;
    private static final double WAVE = 1.4;

    private float damage;
    private double left;

    public CrystalBolt(EntityType<? extends CrystalBolt> type, Level level) {
        super(type, level);
    }

    static void from(ServerPlayer wizard, Vein vein, float damage, double range) {
        CrystalBolt bolt = new CrystalBolt(MagiEntities.CRYSTAL_BOLT.get(), wizard.level());
        bolt.setOwner(wizard);
        bolt.entityData.set(VEIN, vein.ordinal());
        bolt.damage = damage;
        bolt.left = range;
        Vec3 look = wizard.getLookAngle();
        bolt.setPos(wizard.getEyePosition().subtract(0, 0.2, 0).add(look.scale(0.6)));
        bolt.shoot(look.x, look.y, look.z, (float) vein.speed(), 0);
        wizard.level().addFreshEntity(bolt);
    }

    public Vein vein() {
        return Vein.values()[Math.floorMod(entityData.get(VEIN), Vein.values().length)];
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(VEIN, 0);
    }

    @Override
    protected float getGravity() {
        return 0;
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            // It is never kept with the world: without who shot it there is no one to answer for it.
            if (left <= 0 || getOwner() == null || vein() == Vein.EMBER && isInWater()) {
                end();
                return;
            }
            left -= getDeltaMovement().length();
        }
        Vec3 from = position();
        Vec3 way = getDeltaMovement();
        super.tick();
        // The air does not slow it, nor the water.
        setDeltaMovement(way);
        if (level().isClientSide) {
            shine(from, way);
        }
    }

    private void shine(Vec3 from, Vec3 way) {
        DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(vein().color()).toVector3f(), 1);
        int count = (int) Math.ceil(way.length() * SPARKS);
        for (int i = 0; i < count; i++) {
            Vec3 at = from.add(way.scale((double) i / count)).add(random.nextGaussian() * 0.06, getBbHeight() / 2 + random.nextGaussian() * 0.06,
                    random.nextGaussian() * 0.06);
            level().addParticle(dust, at.x, at.y, at.z, 0, 0, 0);
            if (i % 2 == 0) {
                level().addParticle(vein().sparks(), at.x, at.y, at.z, way.x * 0.05, 0.01, way.z * 0.05);
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && (!(getOwner() instanceof ServerPlayer wizard) || Spells.canHit(wizard, target));
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (getOwner() instanceof ServerPlayer wizard && hit.getEntity().hurt(source(wizard), damage)) {
            mark(wizard, hit.getEntity());
        }
    }

    private DamageSource source(ServerPlayer wizard) {
        ResourceKey<DamageType> type = vein() == Vein.EMBER ? DamageTypes.FIREBALL : DamageTypes.INDIRECT_MAGIC;
        return new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), this, wizard);
    }

    private void mark(ServerPlayer wizard, Entity target) {
        if (vein() == Vein.EMBER) {
            target.setSecondsOnFire(BURN);
        } else if (target instanceof LivingEntity living) {
            switch (vein()) {
                case SAP -> give(wizard, living, MobEffects.MOVEMENT_SLOWDOWN, STUCK, 4);
                case FROST -> {
                    give(wizard, living, MobEffects.MOVEMENT_SLOWDOWN, SLOW, 1);
                    if (living.canFreeze()) {
                        living.setTicksFrozen(Math.max(living.getTicksFrozen(), COLD));
                    }
                }
                case TIDE -> {
                    Vec3 way = getDeltaMovement();
                    living.clearFire();
                    living.knockback(WAVE, -way.x, -way.z);
                    living.hurtMarked = true;
                }
                case VEIL -> give(wizard, living, MobEffects.WITHER, WITHER, 0);
                default -> { }
            }
        }
    }

    private static void give(ServerPlayer wizard, LivingEntity target, MobEffect effect, int ticks, int level) {
        target.addEffect(new MobEffectInstance(effect, ticks, level), wizard);
    }

    /** The ember sets on fire, and the tide puts out. */
    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!(getOwner() instanceof ServerPlayer wizard) || !WorldRules.canGrief(wizard)) {
            return;
        }
        BlockPos beside = hit.getBlockPos().relative(hit.getDirection());
        if (vein() == Vein.EMBER && BaseFireBlock.canBePlacedAt(level(), beside, hit.getDirection())) {
            WorldRules.placeBlock(wizard, beside, BaseFireBlock.getState(level(), beside));
        } else if (vein() == Vein.TIDE) {
            BlockPos.betweenClosedStream(beside.offset(-1, -1, -1), beside.offset(1, 1, 1))
                    .filter(pos -> level().getBlockState(pos).is(Blocks.FIRE)).map(BlockPos::immutable).toList()
                    .forEach(pos -> WorldRules.breakBlock(wizard, pos, false));
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        end();
    }

    private void end() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(vein().sparks(), getX(), getY(), getZ(), 14, 0.15, 0.15, 0.15, 0.06);
            level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT, getSoundSource(), 0.6f, 1.4f);
            discard();
        }
    }
}
