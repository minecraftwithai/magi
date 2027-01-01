package io.github.minecraftwithai.magi.creature.core;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** What the animals have in common: some of them may trust a player. */
@SuppressWarnings("deprecation")
public abstract class Pet extends TamableAnimal implements Moving {
    private static final Mover.Keys KEYS = new Mover.Keys(SynchedEntityData.defineId(Pet.class, EntityDataSerializers.STRING),
            SynchedEntityData.defineId(Pet.class, EntityDataSerializers.STRING),
            SynchedEntityData.defineId(Pet.class, EntityDataSerializers.STRING));

    private static final int MOISTURE = 600;
    private static final int WITHOUT_WATER = 20;

    private final Mover mover = new Mover(this, KEYS);
    private int dry = MOISTURE;

    protected Pet(EntityType<? extends Pet> type, Level level) {
        super(type, level);
        MoveControl control = way().control(this);
        if (control != null) {
            moveControl = control;
        }
        way().prepare(this);
    }

    /** Asked before it is ready: always the same answer. */
    protected Way way() {
        return Way.GROUND;
    }

    protected abstract Voice voice();

    /** In ticks, as long as the move of its end. */
    protected abstract int deathTicks();

    /** The colors it may be born with; the empty one is the most common. */
    protected List<String> colors() {
        return List.of();
    }

    @Override
    public Mover mover() {
        return mover;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        Mover.define(entityData, KEYS);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        // The game also asks before it is ready.
        if (mover != null) {
            mover.changed(data);
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return way().navigation(this, level);
    }

    @Override
    public void tick() {
        noPhysics = way() == Way.DRIFT && isAlive();
        super.tick();
        if (way() == Way.DRIFT) {
            setNoGravity(true);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        mover.tick();
        if (way() == Way.LAVA) {
            Way.floats(this);
        } else if (way() == Way.WINGS && !onGround() && !isVehicle() && getDeltaMovement().y < 0) {
            setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
        }
        if (isEffectiveAi() && isAlive()) {
            // So that the client also knows that it is angry.
            if (isAggressive() != (getTarget() != null)) {
                setAggressive(getTarget() != null);
                if (getTarget() != null) {
                    angered(getTarget());
                }
            }
            if (dries() && !isInWaterRainOrBubble()) {
                if (--dry <= -WITHOUT_WATER) {
                    dry = 0;
                    hurt(damageSources().dryOut(), 2);
                }
            } else {
                dry = MOISTURE;
            }
            live((ServerLevel) level());
        }
    }

    /** It has just found who to fight with. */
    protected void angered(LivingEntity target) {
    }

    /** If it cannot be out of the water for long. */
    protected boolean dries() {
        return way() == Way.WATER;
    }

    /** What is its own, in each tick, only in the server. */
    protected void live(ServerLevel level) {
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || mover != null && mover.isBusy();
    }

    @Override
    public void travel(Vec3 to) {
        if (!way().travel(this, to)) {
            super.travel(to);
        }
    }

    @Override
    protected void tickDeath() {
        if (way() == Way.WINGS || way() == Way.HOVER) {
            setNoGravity(false);
        }
        mover.die(deathTicks());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData group, @Nullable CompoundTag tag) {
        mover.color(pickColor(level));
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }

    protected String pickColor(ServerLevelAccessor level) {
        // Half of them are of the common color.
        return colors().isEmpty() || random.nextBoolean() ? "" : colors().get(random.nextInt(colors().size()));
    }

    /** How much larger what is drawn is than what is hit, to all sides. */
    protected double drawnBeyond() {
        return 1;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(drawnBeyond());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        mover.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        mover.load(tag);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return way() == Way.WATER || way() == Way.SHORE || super.canBreatheUnderwater();
    }

    @Override
    public MobType getMobType() {
        return way() == Way.WATER ? MobType.WATER : super.getMobType();
    }

    @Override
    public boolean isPushedByFluid() {
        return way() != Way.WATER && way() != Way.DRIFT;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return !way().flies() && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (!way().flies()) {
            super.checkFallDamage(y, onGround, state, pos);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return voice().ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return voice().hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return voice().death();
    }

    @Override
    public float getVoicePitch() {
        return voice().pitch() + (random.nextFloat() - 0.5f) * 0.15f;
    }

    @Override
    protected float getSoundVolume() {
        return voice().volume();
    }

    // ------------------------------------------------------------------ trust

    /** What wins its trust and heals it. */
    protected abstract boolean likes(ItemStack food);

    /** One gift in so many wins it; 0 if it never trusts anyone. */
    protected int trust() {
        return 3;
    }

    /** What else it asks of who wants its trust. When there is not, it also has to say what is missing. */
    protected boolean mayTrust(Player player) {
        return true;
    }

    /** With a friend that does not give it anything. */
    protected InteractionResult play(Player player, InteractionHand hand) {
        if (!level().isClientSide) {
            setOrderedToSit(!isOrderedToSit());
            getNavigation().stop();
            setTarget(null);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (likes(held) && (!isTame() && trust() > 0 || getHealth() < getMaxHealth())) {
            if (!level().isClientSide && (isTame() || trust() == 0 || mayTrust(player))) {
                feed(player, held);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        InteractionResult before = super.mobInteract(player, hand);
        if (before.consumesAction() || hand != InteractionHand.MAIN_HAND || !isTame() || !isOwnedBy(player)) {
            return before;
        }
        return play(player, hand);
    }

    private void feed(Player player, ItemStack food) {
        usePlayerItem(player, InteractionHand.MAIN_HAND, food);
        playSound(SoundEvents.GENERIC_EAT, 1, getVoicePitch());
        setPersistenceRequired();
        if (isTame() || trust() == 0) {
            heal(4);
        } else if (random.nextInt(trust()) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
            tame(player);
            setTarget(null);
            level().broadcastEntityEvent(this, (byte) 7);
        } else {
            level().broadcastEntityEvent(this, (byte) 6);
        }
    }

    /** If two of them may have a young one. */
    protected boolean hasYoung() {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return hasYoung() && likes(stack);
    }

    @Override
    public boolean canMate(Animal other) {
        return hasYoung() && super.canMate(other);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        AgeableMob young = (AgeableMob) getType().create(level);
        if (young instanceof Pet pet) {
            pet.mover().color((random.nextBoolean() || !(other instanceof Pet mate) ? this : mate).mover().color());
        }
        return young;
    }

    @Override
    public float bodyScale() {
        return isBaby() ? 0.5f : 1;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return way() == Way.WATER ? level.isUnobstructed(this) : super.checkSpawnObstruction(level);
    }
}
