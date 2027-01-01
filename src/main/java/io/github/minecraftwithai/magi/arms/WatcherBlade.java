package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.spell.Spells;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The sword that turns around its owner and strikes who is after them. Never an animal, a villager or a player. */
public final class WatcherBlade extends Entity implements TraceableEntity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(WatcherBlade.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> PREY = SynchedEntityData.defineId(WatcherBlade.class, EntityDataSerializers.INT);
    private static final double REACH = 4;
    private static final float DAMAGE = 5;
    private static final int WAIT = 12;
    /** To go to who it strikes; it takes as long to come back. */
    private static final int STRIKE = 4;
    private static final double RING = 1.3;
    private static final float TURN = 0.14f;

    private int since;

    public WatcherBlade(EntityType<? extends WatcherBlade> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void around(Player player) {
        WatcherBlade blade = new WatcherBlade(MagiEntities.WATCHER_BLADE.get(), player.level());
        blade.entityData.set(OWNER, Optional.of(player.getUUID()));
        blade.setPos(blade.home(player));
        player.level().addFreshEntity(blade);
    }

    public static Optional<WatcherBlade> of(Player player) {
        return player.level().getEntitiesOfClass(WatcherBlade.class, player.getBoundingBox().inflate(16), blade -> blade.getOwner() == player).stream()
                .findFirst();
    }

    @Override
    public Player getOwner() {
        return entityData.get(OWNER).map(level()::getPlayerByUUID).orElse(null);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(OWNER, Optional.empty());
        entityData.define(PREY, -1);
    }

    private Vec3 home(Player owner) {
        float turn = tickCount * TURN;
        return owner.position().add(Mth.cos(turn) * RING, 1.05 + Mth.sin(turn * 0.7f) * 0.15, Mth.sin(turn) * RING);
    }

    public boolean isStriking() {
        return entityData.get(PREY) >= 0;
    }

    /** Both games know where it goes, or it would be late behind who runs. */
    @Override
    public void tick() {
        super.tick();
        Player owner = getOwner();
        if (owner == null) {
            if (!level().isClientSide) {
                discard();
            }
            return;
        }
        if (level() instanceof ServerLevel level) {
            watch(level, (ServerPlayer) owner);
        }
        if (isRemoved()) {
            return;
        }
        Vec3 home = home(owner);
        Entity prey = level().getEntity(entityData.get(PREY));
        Vec3 goal = prey == null ? home : prey.getBoundingBox().getCenter();
        double far = goal.distanceTo(position());
        // Near its ring it is stuck to it; from a strike, it comes flying.
        setPos(prey == null && far < 1.2 || far > 12 ? goal : position().lerp(goal, 0.5));
        Vec3 way = position().subtract(xo, yo, zo);
        if (way.horizontalDistanceSqr() > 1.0E-5) {
            setYRot((float) (Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG));
        }
    }

    private void watch(ServerLevel level, ServerPlayer owner) {
        ItemStack sword = WatcherSword.resting(owner);
        if (sword.isEmpty() || !owner.isAlive() || owner.isSpectator()) {
            level.sendParticles(ParticleTypes.PORTAL, getX(), getY(), getZ(), 12, 0.2, 0.2, 0.2, 0.2);
            discard();
            return;
        }
        since++;
        if (isStriking()) {
            if (since == STRIKE && level.getEntity(entityData.get(PREY)) instanceof LivingEntity prey && prey.isAlive()) {
                strike(level, owner, prey, sword);
            } else if (since > STRIKE) {
                entityData.set(PREY, -1);
            }
        } else if (since >= WAIT) {
            level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(REACH), one -> isFoe(owner, one) && Blows.gap(owner, one) <= REACH
                    && owner.hasLineOfSight(one)).stream().min(Comparator.comparingDouble(owner::distanceToSqr)).ifPresent(one -> {
                        entityData.set(PREY, one.getId());
                        since = 0;
                    });
        }
    }

    private void strike(ServerLevel level, ServerPlayer owner, LivingEntity prey, ItemStack sword) {
        DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DamageTypes.PLAYER_ATTACK), this, owner);
        if (prey.hurt(source, DAMAGE)) {
            // It does not take the place of the blows of its owner.
            prey.invulnerableTime = 0;
            sword.hurtAndBreak(1, owner, one -> playSound(SoundEvents.ITEM_BREAK, 1, 1));
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, 1.4f);
        }
    }

    /** Who is always after people, or is now after this one. */
    static boolean isFoe(ServerPlayer owner, Mob one) {
        if (!Spells.canHit(owner, one) || one instanceof OwnableEntity pet && pet.getOwnerUUID() != null) {
            return false;
        }
        return one.getTarget() == owner || one instanceof Enemy && !(one instanceof NeutralMob) && !(one instanceof AbstractPiglin);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
