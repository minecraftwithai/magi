package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Mount;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The jump key takes it off the ground; then it goes where its rider looks, until it is out of breath. */
public final class StormGriffin extends Mount {
    public static final TagKey<Item> MEAT = ItemTags.create(Magi.id("griffin_food"));
    public static final int BREATH = 900;
    private static final int RECOVERS = 4;
    private static final int LITTLE = 200;
    private static final Act STRIKE = Act.of("attack", 20, 10);
    private static final Act GUARD = Act.of("guard_nest", 40, 8);
    private static final double PERSONAL = 5;
    private static final int WARNS_AGAIN = 400;
    /** One feather in so many days. */
    private static final int MOLTS = 3;
    private static final float RUNS = 0.2f;
    private static final double FLIES = 0.055;

    private final Daily molt = new Daily("Molted");
    private int breath = BREATH;
    private int takingOff;
    private long warned;

    public StormGriffin(EntityType<? extends StormGriffin> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FLYING_SPEED, 0.17)
                .add(Attributes.ATTACK_DAMAGE, 8);
    }

    @Override
    protected Way way() {
        return Way.WINGS;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new FightGoal<>(this, 1.3, 0, 8, List.of(Attack.near(STRIKE, 1.8, 6, Blows.bite(1, 1.8)))));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2, 12, 4, true));
        goalSelector.addGoal(4, new HabitGoal<>(this, "sleep", 300, 1200, () -> level().isNight() && onGround() && !isTame()));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1));
        Hunter.watches(this, 7);
        Hunter.answers(this);
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(MEAT);
    }

    @Override
    protected int trust() {
        return 6;
    }

    @Override
    protected void live(ServerLevel level) {
        if (isTame() && molt.isReady(level)) {
            molt.use(level);
            if (random.nextInt(MOLTS) == 0) {
                spawnAtLocation(MagiItems.GRIFFIN_FEATHER.get());
            }
        }
        if (!isTame() && tickCount % 20 == 0 && getTarget() == null && !mover().isBusy() && level.getGameTime() - warned > WARNS_AGAIN) {
            Player near = level.getNearestPlayer(this, PERSONAL);
            if (near != null && !near.isCreative() && !near.isSpectator() && !likes(near.getMainHandItem()) && hasLineOfSight(near)) {
                warned = level.getGameTime();
                mover().habit("");
                mover().begin(GUARD, near, () -> playSound(SoundEvents.PHANTOM_SWOOP, 1.5f, 0.7f));
            }
        }
    }

    // ------------------------------------------------------------------ riding

    public int breath() {
        return breath;
    }

    private boolean isFlying() {
        return !onGround() && !isInWater();
    }

    @Override
    protected double seat() {
        return 1.76;
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void onPlayerJump(int power) {
        if (onGround() && breath > LITTLE) {
            takingOff = 12;
        }
    }

    @Override
    public void handleStartJump(int power) {
        playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.6f, 1.3f);
    }

    @Override
    protected void tickRidden(Player player, Vec3 input) {
        super.tickRidden(player, input);
        boolean flying = isFlying() || takingOff > 0;
        setNoGravity(flying);
        int before = breath;
        breath = Mth.clamp(breath + (flying ? -1 : RECOVERS), 0, BREATH);
        if (!level().isClientSide && before > LITTLE && breath == LITTLE && flying) {
            player.displayClientMessage(Component.translatable("magi.griffin.tired"), true);
        }
        fallDistance = 0;
        player.fallDistance = 0;
    }

    @Override
    public void travel(Vec3 to) {
        if (!(getControllingPassenger() instanceof Player player) || !isNoGravity()) {
            super.travel(to);
            return;
        }
        if (isControlledByLocalInstance()) {
            Vec3 now = getDeltaMovement().scale(0.9);
            if (player.zza > 0) {
                now = now.add(player.getLookAngle().scale(FLIES));
            }
            if (takingOff > 0) {
                takingOff--;
                now = now.add(0, 0.07, 0);
            } else if (breath == 0) {
                now = new Vec3(now.x, -0.25, now.z);
            } else if (player.zza <= 0) {
                now = now.add(0, -0.006, 0);
            }
            setDeltaMovement(now);
            move(MoverType.SELF, now);
        }
        calculateEntityAnimation(true);
    }

    @Override
    protected void removePassenger(net.minecraft.world.entity.Entity one) {
        super.removePassenger(one);
        setNoGravity(false);
        takingOff = 0;
    }

    /** Who falls with it, falls on its wings. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return !isVehicle() && super.wantsToAttack(target, owner);
    }

    // ------------------------------------------------------------------

    @Override
    public Stance stance() {
        if (mover().has("sleep")) {
            return Stance.still("sleep");
        }
        boolean flying = mover().isInTheAir();
        if (flying && isVehicle()) {
            return Stance.still("ridden_fly");
        }
        if (flying) {
            return Stance.of(getY() < yo - 0.03 ? "glide" : "fly");
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    protected double drawnBeyond() {
        return 2.5;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        molt.save(tag);
        tag.putInt("Breath", breath);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        molt.load(tag);
        breath = tag.contains("Breath") ? tag.getInt("Breath") : BREATH;
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.PARROT_IMITATE_PHANTOM, SoundEvents.PHANTOM_HURT, SoundEvents.PHANTOM_DEATH, 0.8f);
    }

    @Override
    protected int deathTicks() {
        return 38;
    }
}
