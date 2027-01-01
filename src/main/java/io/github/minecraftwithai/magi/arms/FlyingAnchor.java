package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.core.Blows;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

/** On its chain. Who it bites comes to the thrower; who is too heavy stays, and the thrower goes. */
public final class FlyingAnchor extends Tethered {
    private static final EntityDataAccessor<Integer> CAUGHT = SynchedEntityData.defineId(FlyingAnchor.class, EntityDataSerializers.INT);
    private static final float DAMAGE = 8;
    private static final double NEAR = 1.5;
    private static final double PULL = 0.9;
    private static final int LONGEST = 40;
    private static final double HEAVY_BODY = 0.8;
    private static final double HEAVY_LIFE = 100;

    private int pulled;

    public FlyingAnchor(EntityType<? extends FlyingAnchor> type, Level level) {
        super(type, level);
    }

    static void from(Player player) {
        new FlyingAnchor(MagiEntities.FLYING_ANCHOR.get(), player.level()).leave(player);
    }

    /** A boss, or who no blow moves. */
    public static boolean isHeavy(LivingEntity one) {
        return one.getType().is(Tags.EntityTypes.BOSSES) || one.getMaxHealth() >= HEAVY_LIFE
                || one.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= HEAVY_BODY;
    }

    @Override
    double speed() {
        return 1.5;
    }

    @Override
    double reach() {
        return 20;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CAUGHT, -1);
    }

    public boolean holdsSomeone() {
        return entityData.get(CAUGHT) >= 0;
    }

    @Override
    void meet(ServerPlayer thrower, LivingEntity one) {
        if (isBack() || holdsSomeone()) {
            return;
        }
        one.hurt(damageSources().thrown(this, thrower), DAMAGE);
        playSound(SoundEvents.TRIDENT_HIT, 1, 0.7f);
        if (one.isAlive()) {
            entityData.set(CAUGHT, one.getId());
        } else {
            turnBack();
        }
    }

    @Override
    boolean isBusy(ServerPlayer thrower) {
        if (!holdsSomeone()) {
            return false;
        }
        Entity caught = level().getEntity(entityData.get(CAUGHT));
        if (!(caught instanceof LivingEntity one) || !one.isAlive() || Blows.gap(thrower, one) <= NEAR || pulled++ > LONGEST) {
            entityData.set(CAUGHT, -1);
            turnBack();
            return false;
        }
        boolean heavy = isHeavy(one);
        LivingEntity moved = heavy ? thrower : one;
        Vec3 way = (heavy ? one : thrower).getBoundingBox().getCenter().subtract(moved.getBoundingBox().getCenter());
        // A little up, so that no step stops them.
        moved.setDeltaMovement(way.normalize().scale(PULL).add(0, moved.onGround() ? 0.25 : 0.04, 0));
        moved.hurtMarked = true;
        moved.resetFallDistance();
        setPos(one.getBoundingBox().getCenter());
        if (pulled % 6 == 1) {
            playSound(SoundEvents.CHAIN_PLACE, 1, 0.8f);
        }
        return true;
    }

    @Override
    void hitWall() {
        playSound(SoundEvents.ANVIL_LAND, 0.4f, 1.3f);
    }
}
