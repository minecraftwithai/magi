package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.spell.Spells;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What is thrown and always comes back to the hand. The item stays in the hand all the time, so it is never lost. */
public abstract class Tethered extends Projectile {
    private static final EntityDataAccessor<Boolean> BACK = SynchedEntityData.defineId(Tethered.class, EntityDataSerializers.BOOLEAN);
    private static final double HAND = 1.4;
    private static final double LOST = 64;
    private static final int LIFE = 200;

    protected Tethered(EntityType<? extends Tethered> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** From the face of someone, where they look. */
    final void leave(Player player) {
        setOwner(player);
        Vec3 from = player.getEyePosition().subtract(0, 0.25, 0);
        Vec3 way = player.getLookAngle();
        setDeltaMovement(way.scale(speed()));
        setYRot((float) (Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG));
        setXRot((float) (Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG));
        setPos(from);
        setOldPosAndRot();
        level().addFreshEntity(this);
    }

    /** The one that someone threw and is not back yet. */
    public static <T extends Tethered> Optional<T> of(LivingEntity who, Class<T> type) {
        return who.level().getEntitiesOfClass(type, who.getBoundingBox().inflate(LOST), one -> one.getOwner() == who).stream().findFirst();
    }

    abstract double speed();

    /** How far it goes, in blocks. */
    abstract double reach();

    /** It went over this one; on the way back too. */
    abstract void meet(ServerPlayer thrower, LivingEntity one);

    /** @return if it did all there was to do this tick */
    boolean isBusy(ServerPlayer thrower) {
        return false;
    }

    public final boolean isBack() {
        return entityData.get(BACK);
    }

    void turnBack() {
        entityData.set(BACK, true);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(BACK, false);
    }

    @Override
    public void tick() {
        super.tick();
        // The game of each player only draws it where the server says.
        if (level().isClientSide) {
            return;
        }
        if (!(getOwner() instanceof ServerPlayer thrower) || !thrower.isAlive() || thrower.level() != level() || distanceTo(thrower) > LOST
                || tickCount > LIFE) {
            discard();
            return;
        }
        if (isBusy(thrower)) {
            return;
        }
        Vec3 from = position();
        if (isBack()) {
            Vec3 way = thrower.getEyePosition().subtract(0, 0.5, 0).subtract(from);
            if (way.length() < HAND) {
                discard();
                return;
            }
            setDeltaMovement(way.normalize().scale(speed()));
        }
        Vec3 to = from.add(getDeltaMovement());
        if (!isBack()) {
            HitResult wall = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (wall.getType() != HitResult.Type.MISS) {
                to = wall.getLocation().subtract(getDeltaMovement().normalize().scale(0.1));
                hitWall();
                turnBack();
            }
        }
        for (Entity one : level().getEntities(this, getBoundingBox().expandTowards(to.subtract(from)).inflate(0.25), one -> one instanceof LivingEntity
                && Spells.canHit(thrower, one))) {
            meet(thrower, (LivingEntity) one);
            if (isBusy(thrower)) {
                return;
            }
        }
        setPos(to);
        if (!isBack() && to.distanceTo(thrower.getEyePosition()) >= reach()) {
            turnBack();
        }
    }

    void hitWall() {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96 * 96;
    }
}
