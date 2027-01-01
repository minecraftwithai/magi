package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** With a saddle, its friend rides it. */
public abstract class Mount extends Pet implements Saddleable, PlayerRideableJumping {
    private static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(Mount.class, EntityDataSerializers.BOOLEAN);
    private static final String SADDLE = "saddled";
    /** From where the seat is to where the game counts from. */
    private static final double SITS = 0.27;

    protected Mount(EntityType<? extends Mount> type, Level level) {
        super(type, level);
        setMaxUpStep(1);
    }

    /** How high the seat is, and how far behind the middle. */
    protected abstract double seat();

    protected double seatBehind() {
        return 0.25;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SADDLED, false);
    }

    @Override
    public boolean isSaddleable() {
        return isAlive() && !isBaby() && isTame();
    }

    @Override
    public boolean isSaddled() {
        return entityData.get(SADDLED);
    }

    @Override
    public void equipSaddle(@Nullable SoundSource source) {
        entityData.set(SADDLED, true);
        if (source != null) {
            level().playSound(null, this, SoundEvents.HORSE_SADDLE, source, 0.5f, 1);
        }
    }

    @Override
    public String form() {
        return isSaddled() ? SADDLE : "";
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (isSaddled()) {
            spawnAtLocation(Items.SADDLE);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        // The saddle does it by itself.
        ItemStack held = player.getItemInHand(hand);
        return held.is(Items.SADDLE) && isSaddleable() && !isSaddled() ? InteractionResult.PASS : super.mobInteract(player, hand);
    }

    @Override
    protected InteractionResult play(Player player, InteractionHand hand) {
        if (!isSaddled() || isBaby() || isVehicle() || player.isSecondaryUseActive()) {
            return super.play(player, hand);
        }
        if (!level().isClientSide) {
            setOrderedToSit(false);
            player.setYRot(getYRot());
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    // ------------------------------------------------------------------ riding

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return isSaddled() && getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return seat() - SITS;
    }

    @Override
    protected void positionRider(Entity rider, MoveFunction move) {
        super.positionRider(rider, move);
        Vec3 behind = Vec3.directionFromRotation(0, yBodyRot).scale(-seatBehind());
        move.accept(rider, rider.getX() + behind.x, rider.getY(), rider.getZ() + behind.z);
    }

    @Override
    protected void tickRidden(Player player, Vec3 input) {
        super.tickRidden(player, input);
        setRot(player.getYRot(), player.getXRot() * 0.5f);
        yRotO = yBodyRot = yHeadRot = getYRot();
    }

    /** A little to the sides, and slowly backwards. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 input) {
        return new Vec3(player.xxa * 0.5, 0, player.zza > 0 ? player.zza : player.zza * 0.3);
    }

    @Override
    protected boolean canAddPassenger(Entity one) {
        return super.canAddPassenger(one) && one instanceof Player;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return distance > 5 && super.causeFallDamage(distance - 2, multiplier, source);
    }

    // ------------------------------------------------------------------ the jump key

    @Override
    public boolean canJump() {
        return isSaddled() && !mover().isBusy();
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddle", isSaddled());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(SADDLED, tag.getBoolean("Saddle"));
    }
}
