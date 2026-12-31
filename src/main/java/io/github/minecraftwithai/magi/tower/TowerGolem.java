package io.github.minecraftwithai.magi.tower;

import io.github.minecraftwithai.magi.MagiItems;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Sleeps while the precious stone is on its pedestal. It wakes up and fights if someone hits it, takes the stone or breaks the
 * pedestal. Who mends the altar of the tower gets its token, and it sleeps again.
 */
public final class TowerGolem extends PathfinderMob {
    /** What it is doing, and for how many ticks. The animations have the same names and times. */
    public enum Act {
        SLEEP(0), WAKE(64), AWAKE(0), SLAM(32), THROW(44), GIVE(88), LIE_DOWN(50);

        final int ticks;

        Act(int ticks) {
            this.ticks = ticks;
        }
    }

    /** When, in each act, what matters happens. */
    static final int EYES_OPEN = 14;
    static final int FISTS_LAND = 18;
    public static final int BOULDER_IN_HAND = 8;
    public static final int BOULDER_FLIES = 26;
    public static final int TOKEN_IN_HAND = 10;
    public static final int TOKEN_GIVEN = 32;
    private static final int STONES_LAND = 21;
    private static final int DEATH = 56;

    /** How far from its place it follows someone. */
    static final double LEASH = 32;
    private static final double SLAM_REACH = 4;
    private static final int CALM = 100;
    private static final int LOST = 300;

    private static final EntityDataAccessor<Byte> ACT = SynchedEntityData.defineId(TowerGolem.class, EntityDataSerializers.BYTE);

    private int actTicks;
    private int quietTicks;
    /** Used in place of the one of the game, which would paint it red until the end. */
    private int fallingApart;
    private BlockPos home;
    private float homeYaw;
    /** The player it is angry with, also after losing sight of them. */
    private UUID enemy;
    /** The one to be given the token, as soon as it stands. */
    private UUID friend;
    private boolean tokenGiven;

    public TowerGolem(EntityType<? extends TowerGolem> type, Level level) {
        super(type, level);
        setMaxUpStep(1);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 12).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, LEASH);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new GolemFightGoal(this));
        goalSelector.addGoal(2, new GolemGoHomeGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ACT, (byte) Act.SLEEP.ordinal());
    }

    public Act act() {
        return Act.values()[entityData.get(ACT)];
    }

    public int actTicks() {
        return actTicks;
    }

    /** Ticks since it died. */
    public int fallingApart() {
        return fallingApart;
    }

    void begin(Act act) {
        entityData.set(ACT, (byte) act.ordinal());
        // The same act twice in a row does not change the data.
        actTicks = 0;
        getNavigation().stop();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (ACT.equals(data)) {
            actTicks = 0;
            refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions size = super.getDimensions(pose);
        return act() == Act.SLEEP ? size.scale(1, 0.8f) : size;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        actTicks++;
        if (!level().isClientSide && isAlive()) {
            if (home == null) {
                settle(blockPosition(), getYRot());
            }
            live((ServerLevel) level());
        }
    }

    /** Where it sleeps, and to where it looks. */
    private void settle(BlockPos place, float yaw) {
        home = place;
        homeYaw = yaw;
    }

    private void live(ServerLevel level) {
        Act act = act();
        switch (act) {
            // In a structure that was turned, only one of its three angles is.
            case SLEEP, LIE_DOWN -> turnTo(getYRot());
            case WAKE -> {
                if (actTicks == EYES_OPEN) {
                    playSound(SoundEvents.BEACON_ACTIVATE, 1, 0.6f);
                } else if (actTicks == 42) {
                    playSound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 1.5f, 0.5f);
                    dust(level, 30, 1.2);
                }
            }
            case SLAM -> {
                if (actTicks < FISTS_LAND - 4 && getTarget() != null) {
                    face(getTarget());
                } else if (actTicks == FISTS_LAND) {
                    slam(level);
                }
            }
            case THROW -> {
                if (actTicks < BOULDER_FLIES && getTarget() != null) {
                    face(getTarget());
                }
                if (actTicks == BOULDER_IN_HAND) {
                    playSound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 1.5f, 0.7f);
                    dust(level, 20, 0.8);
                } else if (actTicks == BOULDER_FLIES && getTarget() != null) {
                    playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.5f, 0.6f);
                    level.addFreshEntity(new Boulder(this, getTarget()));
                }
            }
            case GIVE -> give(level);
            case AWAKE -> beAwake(level);
        }
        if (act.ticks > 0 && act == act() && actTicks >= act.ticks) {
            begin(act == Act.GIVE || act == Act.LIE_DOWN ? Act.SLEEP : Act.AWAKE);
        }
    }

    private void beAwake(ServerLevel level) {
        if (getTarget() != null) {
            quietTicks = 0;
            return;
        }
        quietTicks++;
        // It gives the token in its place, where it sleeps afterwards, unless it cannot go there.
        if (friend != null && (isHome() || quietTicks > LOST)) {
            begin(Act.GIVE);
            return;
        }
        if (enemy != null && tickCount % 20 == 0) {
            Player player = level.getPlayerByUUID(enemy);
            if (player != null && player.isDeadOrDying()) {
                enemy = null;
            } else if (player != null && mayFight(player) && hasLineOfSight(player)) {
                setTarget(player);
            }
        }
        if (quietTicks < CALM || !isHome()) {
            return;
        }
        if (Mth.degreesDifferenceAbs(getYRot(), homeYaw) > 1) {
            turnTo(Mth.approachDegrees(getYRot(), homeYaw, 5));
        } else if (tickCount % 20 == 0 && stoneInPlace(level)) {
            enemy = null;
            begin(Act.LIE_DOWN);
        }
    }

    boolean isHome() {
        return home == null || home.closerToCenterThan(position(), 1);
    }

    BlockPos home() {
        return home;
    }

    /** Who runs far away is left alone. */
    boolean mayFight(LivingEntity who) {
        return who.isAlive() && canAttack(who) && !(who instanceof Player player && (player.isCreative() || player.isSpectator()))
                && (home == null || home.closerToCenterThan(who.position(), LEASH));
    }

    private boolean stoneInPlace(ServerLevel level) {
        return BlockPos.findClosestMatch(home, 8, 4, pos -> level.getBlockState(pos).getBlock() instanceof TowerPedestalBlock
                && level.getBlockState(pos).getValue(TowerPedestalBlock.STONE)).isPresent();
    }

    // ------------------------------------------------------------------ what happens in the tower

    private static void near(Level level, BlockPos pos, Consumer<TowerGolem> action) {
        level.getEntitiesOfClass(TowerGolem.class, new AABB(pos).inflate(LEASH + 16),
                golem -> golem.isAlive() && (golem.home == null ? golem.blockPosition() : golem.home).closerThan(pos, 16)).forEach(action);
    }

    /** The stone was taken, or the pedestal broken. */
    static void robbed(Level level, BlockPos pedestal, Player thief) {
        near(level, pedestal, golem -> golem.provoke(thief));
    }

    /** The stone is back: it goes to its place and sleeps. */
    static void calm(Level level, BlockPos pedestal) {
        near(level, pedestal, TowerGolem::forgive);
    }

    /** The altar of its tower is whole again. */
    public static void altarMended(Level level, BlockPos altar, Player wizard) {
        near(level, altar, golem -> golem.thank(wizard));
    }

    private void forgive() {
        enemy = null;
        setTarget(null);
        setLastHurtByMob(null);
    }

    private void thank(Player wizard) {
        forgive();
        quietTicks = 0;
        if (!tokenGiven) {
            friend = wizard.getUUID();
            if (act() == Act.SLEEP || act() == Act.LIE_DOWN) {
                begin(Act.WAKE);
            }
        }
    }

    private void provoke(LivingEntity who) {
        friend = null;
        quietTicks = 0;
        if (mayFight(who)) {
            setTarget(who);
            if (who instanceof Player) {
                enemy = who.getUUID();
            }
        }
        switch (act()) {
            case SLEEP, LIE_DOWN -> begin(Act.WAKE);
            // Already sitting down when it was hit.
            case GIVE -> begin(actTicks > 60 ? Act.WAKE : Act.AWAKE);
            default -> { }
        }
    }

    private void give(ServerLevel level) {
        Player to = friend == null ? null : level.getPlayerByUUID(friend);
        if (to != null && to.level() == level && actTicks < TOKEN_GIVEN) {
            face(to);
        }
        if (actTicks == TOKEN_IN_HAND) {
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 0.6f);
        } else if (actTicks == TOKEN_GIVEN && !tokenGiven) {
            tokenGiven = true;
            friend = null;
            Vec3 hand = at(0.6, 1.4, 1.7);
            ItemEntity token = new ItemEntity(level, hand.x, hand.y, hand.z, new ItemStack(MagiItems.GOLEM_TOKEN.get()));
            token.setDeltaMovement(getLookOfBody().scale(0.12).add(0, 0.1, 0));
            token.setPickUpDelay(10);
            level.addFreshEntity(token);
            playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1, 0.8f);
        }
    }

    // ------------------------------------------------------------------ the fight

    private void slam(ServerLevel level) {
        Vec3 middle = at(0, 0, 1.6);
        List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, new AABB(middle, middle).inflate(SLAM_REACH, 2.5, SLAM_REACH),
                one -> one != this && !(one instanceof TowerGolem) && one.isAlive() && hasLineOfSight(one));
        for (LivingEntity one : hit) {
            double far = one.position().subtract(middle).horizontalDistance();
            if (far > SLAM_REACH) {
                continue;
            }
            // Under the fists it is the whole blow; at the edge, half of it.
            float damage = (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * (far <= SLAM_REACH / 2 ? 1 : 0.5));
            if (one.hurt(damageSources().mobAttack(this), damage)) {
                one.knockback(1.2, getX() - one.getX(), getZ() - one.getZ());
                one.setDeltaMovement(one.getDeltaMovement().add(0, 0.25, 0));
                one.hurtMarked = true;
            }
        }
        playSound(SoundEvents.GENERIC_EXPLODE, 0.8f, 1.3f);
        playSound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2, 0.5f);
        for (int i = 0; i < 20; i++) {
            double turn = i * Mth.TWO_PI / 20;
            Vec3 ring = middle.add(Math.cos(turn) * 2.4, 0.1, Math.sin(turn) * 2.4);
            level.sendParticles(ground(), ring.x, ring.y, ring.z, 5, 0.3, 0.1, 0.3, 0.1);
        }
        level.sendParticles(ParticleTypes.POOF, middle.x, middle.y + 0.2, middle.z, 16, 1.2, 0.1, 1.2, 0.05);
    }

    private BlockParticleOption ground() {
        BlockState under = level().getBlockState(getOnPos());
        return new BlockParticleOption(ParticleTypes.BLOCK, under.isAir() ? Boulder.LOOK.get().defaultBlockState() : under);
    }

    private void dust(ServerLevel level, int amount, double wide) {
        level.sendParticles(ground(), getX(), getY() + 0.2, getZ(), amount, wide, 0.2, wide, 0.1);
    }

    /** A point near it: to its right, up and ahead. */
    Vec3 at(double right, double up, double ahead) {
        Vec3 front = getLookOfBody();
        return position().add(front.scale(ahead)).add(-front.z * right, up, front.x * right);
    }

    private Vec3 getLookOfBody() {
        return Vec3.directionFromRotation(0, yBodyRot);
    }

    private void face(Entity who) {
        float wanted = (float) (Mth.atan2(who.getZ() - getZ(), who.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        turnTo(Mth.approachDegrees(getYRot(), wanted, 12));
    }

    private void turnTo(float yaw) {
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || act() != Act.AWAKE;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && isAlive() && source.getEntity() instanceof LivingEntity attacker && attacker != this) {
            provoke(attacker);
        }
        return hurt;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CACTUS);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    /** Others are pushed by it, and it stays. */
    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ------------------------------------------------------------------ the end

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean byPlayer) {
        super.dropCustomDeathLoot(source, looting, byPlayer);
        // There is only one in each golem.
        if (!tokenGiven) {
            spawnAtLocation(MagiItems.GOLEM_TOKEN.get());
        }
    }

    @Override
    protected void tickDeath() {
        fallingApart++;
        if (!(level() instanceof ServerLevel level) || isRemoved()) {
            return;
        }
        if (fallingApart == STONES_LAND) {
            playSound(SoundEvents.GENERIC_EXPLODE, 0.6f, 1.5f);
            playSound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2, 0.5f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Boulder.LOOK.get().defaultBlockState()), getX(), getY() + 0.4, getZ(),
                    80, 1.4, 0.3, 1.4, 0.1);
            level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.2, getZ(), 25, 1.4, 0.1, 1.4, 0.03);
        } else if (fallingApart >= DEATH) {
            level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.4, getZ(), 30, 1.4, 0.3, 1.4, 0.02);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DEEPSLATE_BRICKS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected float getSoundVolume() {
        return 1.5f;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 1, 0.6f);
    }

    /** The arms go up and to the sides. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(1.5, 2, 1.5);
    }

    // ------------------------------------------------------------------ with the world

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Awake", act() != Act.SLEEP && act() != Act.LIE_DOWN);
        tag.putBoolean("TokenGiven", tokenGiven);
        if (home != null) {
            tag.putLong("Home", home.asLong());
            tag.putFloat("HomeYaw", homeYaw);
        }
        if (enemy != null) {
            tag.putUUID("Enemy", enemy);
        }
        if (friend != null) {
            tag.putUUID("Friend", friend);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        begin(tag.getBoolean("Awake") ? Act.AWAKE : Act.SLEEP);
        tokenGiven = tag.getBoolean("TokenGiven");
        if (tag.contains("Home")) {
            settle(BlockPos.of(tag.getLong("Home")), tag.getFloat("HomeYaw"));
        }
        enemy = tag.hasUUID("Enemy") ? tag.getUUID("Enemy") : null;
        friend = tag.hasUUID("Friend") ? tag.getUUID("Friend") : null;
    }
}
