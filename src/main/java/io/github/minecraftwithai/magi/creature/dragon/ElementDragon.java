package io.github.minecraftwithai.magi.creature.dragon;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Offering;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.TakesOfferings;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Stays at its home, and sleeps while nobody comes. It gives a scale for an offering, a warning to who comes too near, and no
 * second one.
 */
public final class ElementDragon extends Guardian implements TakesOfferings {
    private static final String SLEEP = "sleep";
    private static final String AIR = "air";
    private static final String BLOWS = "breath_air";
    private static final double HEARS = 10;
    private static final double NEAR = 6;
    private static final int ALONE = 15;
    private static final int WARNS = 2;
    private static final int PATIENCE = 8;
    private static final int FLIGHT = 320;
    /** How long it stays within the reach of a sword before it flies again. */
    private static final int GROUND = 500;
    private static final double HIGH = 7;
    private static final double ROUND = 9;

    private final DragonKind kind = DragonKind.of(getType());
    private final Act wake = kind.act("wake", 52, 26);
    private final Act offering = kind.act("offering", 84, 50);
    private final Act roar = kind.act("roar", 60, 16);
    private final Act land = kind.act("land", 44, 29);
    private final Daily offered = new Daily("Offered");
    private boolean gavePearl;
    private int offerings;
    private int alone;
    private int intruded;
    private int flown;

    public ElementDragon(EntityType<? extends ElementDragon> type, Level level) {
        super(type, level, DragonKind.of(type).color());
        setMaxUpStep(1.5f);
        addFights();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 16)
                .add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40);
    }

    /** That of the water swims: there its speed is another one. */
    public static AttributeSupplier.Builder createWaterAttributes() {
        return createAttributes().add(Attributes.MOVEMENT_SPEED, 0.4);
    }

    public DragonKind kind() {
        return kind;
    }

    @Override
    protected Way way() {
        return DragonKind.of(getType()).flies() ? Way.GROUND : Way.SHORE;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FlightGoal());
        goalSelector.addGoal(3, new GoHomeGoal(12));
        goalSelector.addGoal(4, new GoHomeGoal(2.5) {
            @Override
            public boolean canUse() {
                return hasNest() && super.canUse();
            }
        });
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6) {
            @Override
            public boolean canUse() {
                return !hasNest() && super.canUse();
            }
        });
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    private void addFights() {
        List<Attack> attacks = new ArrayList<>(List.of(
                Attack.near(kind.act("attack_bite", 26, 18), 3, 6, Blows.bite(1, 3.5)),
                Attack.near(kind.act(kind.strike(), 30, 18), 2.5, 16, Blows.sweep(0.9, 3, 1)),
                Attack.near(kind.act("attack_tail", 34, 20), 3.5, 40, Blows.around(0.7, 4.5, 2)),
                Attack.far(kind.act("breath", 64, 20, 50, 5), 2, 11, 100, Blows.breath(kind.element(), 0.25, 13))));
        if (kind.flies()) {
            Act takeoff = kind.act("takeoff", 40, 38);
            attacks.add(Attack.far(takeoff, 3, 40, FLIGHT + GROUND, (me, target) -> rise()));
        }
        goalSelector.addGoal(2, new FightGoal<>(this, 1.35, 0, 14, attacks));
    }

    // ------------------------------------------------------------------ at home

    private static boolean counts(Player player) {
        return !player.isCreative() && !player.isSpectator();
    }

    @Override
    protected void live(ServerLevel level) {
        super.live(level);
        if (tickCount % 20 != 0 || getTarget() != null || isFlying() || mover().isBusy()) {
            return;
        }
        Player near = level.getNearestPlayer(this, HEARS * 2);
        alone = near == null ? alone + 1 : 0;
        if (mover().has(SLEEP)) {
            if (near != null && !near.isSpectator() && distanceTo(near) < (near.isCrouching() ? HEARS / 2 : HEARS)) {
                wakeUp();
            }
            return;
        }
        if (alone >= ALONE && onGround() && isHome(12)) {
            getNavigation().stop();
            mover().habit(SLEEP);
            return;
        }
        guard(near);
    }

    private void guard(@Nullable Player near) {
        // Who gave it something is welcome for the day.
        boolean intruder = near != null && counts(near) && Blows.gap(this, near) < NEAR && offered.isReady(level())
                && !near.getMainHandItem().is(offering().held()) && hasLineOfSight(near);
        intruded = intruder ? intruded + 1 : Math.max(0, intruded - 1);
        if (intruded == WARNS && intruder) {
            roar(near);
        } else if (intruded >= PATIENCE) {
            intruded = 0;
            setTarget(near);
        }
    }

    private void roar(LivingEntity at) {
        mover().begin(roar, at, () -> playSound(SoundEvents.ENDER_DRAGON_GROWL, 2, voice().pitch()));
    }

    private void wakeUp() {
        mover().habit("");
        mover().begin(wake, () -> playSound(SoundEvents.ENDER_DRAGON_AMBIENT, 1, voice().pitch()));
    }

    public boolean isAsleep() {
        return mover().has(SLEEP);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || mover() != null && isAsleep();
    }

    @Override
    protected void angered(LivingEntity target) {
        if (isAsleep()) {
            wakeUp();
        } else if (!isFlying()) {
            roar(target);
        }
    }

    // ------------------------------------------------------------------ offerings

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(offering().held())) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            offer(player, held);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public Offering offering() {
        return kind.offering();
    }

    @Override
    public boolean offer(Player player, ItemStack held) {
        if (getTarget() != null || mover().isBusy()) {
            return false;
        }
        if (!offered.isReady(level())) {
            player.displayClientMessage(Component.translatable("magi.dragon.tomorrow"), true);
            return false;
        }
        if (!offering().take(player, held)) {
            return false;
        }
        offered.use(level());
        offerings++;
        intruded = 0;
        mover().habit("");
        mover().begin(offering, player, () -> {
            BehaviorUtils.throwItem(this, new ItemStack(gift()), player.position());
            playSound(SoundEvents.ENDER_DRAGON_AMBIENT, 1, voice().pitch() * 1.2f);
        });
        return true;
    }

    /** Who killed it has its heart, and that nest stays empty. */
    @Override
    protected boolean isFollowed(DamageSource source) {
        return !(source.getEntity() instanceof Player) && !(getKillCredit() instanceof Player);
    }

    private Item gift() {
        if (kind == DragonKind.LIGHTNING && level().isThundering()) {
            return MagiItems.DRAGON_FANG.get();
        }
        if (kind == DragonKind.WATER && offerings > 1 && !gavePearl) {
            gavePearl = true;
            return MagiItems.DRAGON_PEARL.get();
        }
        return kind.scale();
    }

    // ------------------------------------------------------------------ flying

    public boolean isFlying() {
        return mover().has(AIR) || mover().has(BLOWS);
    }

    private void rise() {
        flown = 0;
        mover().habit(AIR);
        setNoGravity(true);
        setDeltaMovement(getDeltaMovement().add(0, 0.5, 0));
        playSound(SoundEvents.ENDER_DRAGON_FLAP, 2, 0.8f);
    }

    private void comeDown() {
        mover().habit("");
        setNoGravity(false);
        mover().begin(land, () -> Blows.slam(0.5, 4).land(this, this));
    }

    @Override
    public void travel(Vec3 to) {
        if (isFlying() && isControlledByLocalInstance()) {
            move(MoverType.SELF, getDeltaMovement());
            calculateEntityAnimation(true);
        } else {
            super.travel(to);
        }
    }

    @Override
    protected void tickDeath() {
        setNoGravity(false);
        super.tickDeath();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    /** Turns around its enemy, stops to blow from above, and comes down. */
    private final class FlightGoal extends Goal {
        private static final int TURN = 90;
        private static final int BLOW = 50;

        FlightGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isFlying();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            // The game only asks every other tick if this is over: it would land again, and never stop landing.
            if (!isFlying()) {
                return;
            }
            flown++;
            LivingEntity target = getTarget();
            if (flown % 15 == 0) {
                playSound(SoundEvents.ENDER_DRAGON_FLAP, 2, 0.8f);
            }
            if (target == null || flown > FLIGHT) {
                down();
                return;
            }
            boolean blowing = flown % TURN > TURN - BLOW && distanceTo(target) < 22 && hasLineOfSight(target);
            if (blowing != mover().has(BLOWS)) {
                mover().habit(blowing ? BLOWS : AIR);
            }
            if (blowing) {
                steer(new Vec3(getX(), target.getY() + HIGH, getZ()), 0.08);
                mover().face(target);
                if (flown % 5 == 0) {
                    Blows.breath(kind.element(), 0.25, 18).land(ElementDragon.this, target);
                }
                return;
            }
            double angle = flown * 0.06 + getId();
            steer(target.position().add(Math.cos(angle) * ROUND, HIGH, Math.sin(angle) * ROUND), 0.45);
            Vec3 way = getDeltaMovement();
            if (way.horizontalDistance() > 0.05) {
                mover().turnTo(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90, 9));
            }
        }

        private void steer(Vec3 to, double speed) {
            Vec3 way = to.subtract(position());
            Vec3 wanted = way.length() < 0.5 ? Vec3.ZERO : way.normalize().scale(Math.min(speed, way.length() * 0.2));
            // Over what is in its way.
            setDeltaMovement(getDeltaMovement().lerp(horizontalCollision ? wanted.add(0, 0.3, 0) : wanted, 0.12));
        }

        private void down() {
            if (mover().has(BLOWS)) {
                mover().habit(AIR);
            }
            setDeltaMovement(getDeltaMovement().lerp(new Vec3(0, -0.35, 0), 0.12));
            boolean low = !level().noCollision(ElementDragon.this, getBoundingBox().expandTowards(0, -1.5, 0)) || isInWater();
            if (low || flown > FLIGHT * 3) {
                comeDown();
            }
        }
    }

    // ------------------------------------------------------------------

    @Override
    public Vec3 mouth() {
        double ahead = isFlying() ? 3 : 2.6;
        return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(ahead)).add(0, isFlying() ? 1.8 : 2.9, 0);
    }

    @Override
    public Stance stance() {
        if (isAsleep()) {
            return Stance.still(SLEEP);
        }
        if (mover().has(BLOWS)) {
            return Stance.still(BLOWS);
        }
        if (mover().has(AIR)) {
            return Stance.still(getY() < yo - 0.1 ? "glide" : "fly");
        }
        if (!kind.flies() && isInWater() && !onGround()) {
            return Stance.of("swim");
        }
        return Stance.of(mover().isMoving() ? "walk" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 5;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        offered.save(tag);
        tag.putInt("Offerings", offerings);
        tag.putBoolean("GavePearl", gavePearl);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        offered.load(tag);
        offerings = tag.getInt("Offerings");
        gavePearl = tag.getBoolean("GavePearl");
        // It is not saved that it was in the air.
        setNoGravity(false);
    }

    @Override
    protected Voice voice() {
        float pitch = kind == DragonKind.LIGHTNING ? 1.2f : kind == DragonKind.ICE ? 0.8f : 1;
        return Voice.of(null, SoundEvents.ENDER_DRAGON_HURT, SoundEvents.ENDER_DRAGON_GROWL, pitch);
    }

    @Override
    protected int deathTicks() {
        return kind.act("death", 84, 0).ticks();
    }
}
