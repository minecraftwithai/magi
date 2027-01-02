package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.ShoulderPet;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.SwimAfterGoal;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lights the water. On the shoulder of its friend, the mana comes back a little faster while they are in the water. */
public final class GlowSeahorse extends ShoulderPet implements Bucketable {
    private static final Act HAPPY = Act.of("happy", 28, 1);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(GlowSeahorse.class, EntityDataSerializers.BOOLEAN);
    private static final String FRIEND = "Friend";

    public GlowSeahorse(EntityType<? extends GlowSeahorse> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.6);
    }

    public static boolean helps(Player player) {
        return player.isInWater() && player.getFirstPassenger() instanceof GlowSeahorse;
    }

    @Override
    protected Way way() {
        return Way.WATER;
    }

    @Override
    protected boolean dries() {
        return !isPassenger();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FROM_BUCKET, false);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
    }

    @Override
    public boolean fromBucket() {
        return entityData.get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        entityData.set(FROM_BUCKET, fromBucket);
    }

    /** In the bucket it is still of the same color, and of the same friend. */
    @Override
    @SuppressWarnings("deprecation")
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        CompoundTag tag = bucket.getOrCreateTag();
        mover().save(tag);
        if (getOwnerUUID() != null) {
            tag.putUUID(FRIEND, getOwnerUUID());
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        // A new bucket, as that of the creative tab, has nothing of it.
        if (tag.contains("Health")) {
            mover().load(tag);
        }
        if (tag.hasUUID(FRIEND)) {
            setOwnerUUID(tag.getUUID(FRIEND));
            setTame(true);
        }
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(MagiReef.GLOW_SEAHORSE_BUCKET.get());
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || fromBucket();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FromBucket", fromBucket());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFromBucket(tag.getBoolean("FromBucket"));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new SwimAfterGoal(this, 1.3, 6, 2));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1, 40));
        Hunter.watches(this, 6);
    }

    @Override
    protected List<String> colors() {
        return List.of("amber", "forest", "violet");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(MagiItems.MOON_KELP.get());
    }

    @Override
    public void tame(Player player) {
        super.tame(player);
        mover().begin(HAPPY, () -> { });
    }

    @Override
    public Stance stance() {
        return bearer() != null ? Stance.still("shoulder") : Stance.of(mover().isMoving() ? "swim" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.TROPICAL_FISH_HURT, SoundEvents.TROPICAL_FISH_DEATH, 1.3f);
    }

    @Override
    protected int deathTicks() {
        return 40;
    }
}
