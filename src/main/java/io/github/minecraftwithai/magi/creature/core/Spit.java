package io.github.minecraftwithai.magi.creature.core;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiItems;
import java.util.function.Supplier;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What a creature throws from its mouth or its hands. */
public final class Spit extends ThrowableProjectile implements ItemSupplier {
    public enum Kind {
        WATER(ParticleTypes.SPLASH, () -> Items.AIR, SoundEvents.PLAYER_SPLASH) {
            @Override
            void touch(Spit spit, LivingEntity one) {
                one.clearFire();
                one.knockback(0.8, -spit.getDeltaMovement().x, -spit.getDeltaMovement().z);
            }
        },
        FIRE(ParticleTypes.FLAME, () -> Items.FIRE_CHARGE, SoundEvents.BLAZE_SHOOT) {
            @Override
            void touch(Spit spit, LivingEntity one) {
                one.setSecondsOnFire(4);
            }
        },
        MAGMA(ParticleTypes.LAVA, () -> Items.MAGMA_BLOCK, SoundEvents.LAVA_POP) {
            @Override
            void touch(Spit spit, LivingEntity one) {
                one.setSecondsOnFire(6);
            }
        },
        WEB(ParticleTypes.POOF, () -> MagiItems.THICK_WEB.get(), SoundEvents.SPIDER_STEP) {
            @Override
            void touch(Spit spit, LivingEntity one) {
                one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
            }
        },
        FAIRY(ParticleTypes.WAX_OFF, () -> Items.AIR, SoundEvents.AMETHYST_BLOCK_CHIME) {
            @Override
            void touch(Spit spit, LivingEntity one) {
                one.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30));
            }
        };

        private final ParticleOptions look;
        private final Supplier<Item> item;
        private final SoundEvent sound;

        Kind(ParticleOptions look, Supplier<Item> item, SoundEvent sound) {
            this.look = look;
            this.item = item;
            this.sound = sound;
        }

        abstract void touch(Spit spit, LivingEntity one);
    }

    private static final EntityDataAccessor<Byte> KIND = SynchedEntityData.defineId(Spit.class, EntityDataSerializers.BYTE);
    private static final int LIFE = 80;

    private float damage;

    public Spit(EntityType<? extends Spit> type, Level level) {
        super(type, level);
    }

    public static void throwAt(Mob me, LivingEntity target, Kind kind, float damage, double speed) {
        Spit spit = new Spit(MagiEntities.SPIT.get(), me.level());
        spit.setOwner(me);
        spit.entityData.set(KIND, (byte) kind.ordinal());
        spit.damage = damage;
        Vec3 mouth = me instanceof Moving moving ? moving.mouth() : me.getEyePosition();
        spit.setPos(mouth);
        Vec3 way = target.getEyePosition().subtract(0, target.getBbHeight() * 0.25, 0).subtract(mouth);
        // A little up, for what it falls on the way.
        double falls = spit.getGravity() * Math.pow(way.length() / speed, 2) / 2;
        spit.shoot(way.x, way.y + falls, way.z, (float) speed, 2);
        me.level().addFreshEntity(spit);
        me.playSound(kind.sound, 1, 0.8f + me.getRandom().nextFloat() * 0.3f);
    }

    public Kind kind() {
        return Kind.values()[entityData.get(KIND)];
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, (byte) 0);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(kind().item.get());
    }

    @Override
    protected float getGravity() {
        return 0.02f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(kind().look, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0, 0);
            }
        } else if (tickCount > LIFE) {
            discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && (!(getOwner() instanceof Mob me) || target instanceof LivingEntity one && Blows.mayHit(me, one));
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (getOwner() instanceof Mob me && hit.getEntity() instanceof LivingEntity one && one.hurt(damageSources().mobProjectile(this, me), damage)) {
            kind().touch(this, one);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            ItemStack item = getItem();
            level.sendParticles(item.isEmpty() ? kind().look : new ItemParticleOption(ParticleTypes.ITEM, item), getX(), getY(), getZ(), 14, 0.2, 0.2, 0.2, 0.1);
            discard();
        }
    }
}
