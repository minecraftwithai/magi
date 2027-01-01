package io.github.minecraftwithai.magi.creature.haunted;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hunts by night with its pack. Under the full moon it is another one, and only then its heart is worth something. */
public final class NightWerewolf extends Beast implements Enemy {
    public static final String MOON = "moon";
    private static final UUID STRONGER = UUID.fromString("5b0d8a0e-7c7b-4b53-9a56-1d2a3a0b7f11");
    private static final Act CLAWS = Act.during("attack_claws", 24, 7, 13, 6);
    private static final Act POUNCE = Act.during("pounce", 26, 9, 17, 8);
    private static final Act HOWL = Act.of("howl", 68, 20);
    private static final double PACK = 32;
    private static final int OFTEN = 40;
    private static final double UNSEEN = 20;
    private static final float RUNS = 0.17f;

    private String own = "";
    private long howled = -1200;

    public NightWerewolf(EntityType<? extends NightWerewolf> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.4, 0, 10, List.of(
                Attack.near(CLAWS, 1.6, 6, Blows.bite(0.6, 1.6)),
                Attack.far(POUNCE, 3, 7, 80, this::pounce))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    /** First it jumps, then it lands over them. */
    private void pounce(Mob me, LivingEntity target) {
        if (mover().ticks() == POUNCE.from()) {
            Vec3 way = target.position().subtract(position()).multiply(1, 0, 1);
            setDeltaMovement(way.normalize().scale(Math.min(1.1, way.length() * 0.17)).add(0, 0.35, 0));
        } else {
            Blows.bite(1.2, 1.8).land(me, target);
        }
    }

    @Override
    protected void angered(LivingEntity target) {
        if (level().getGameTime() - howled < 1200) {
            return;
        }
        // One howls for all of them.
        List<NightWerewolf> pack = level().getEntitiesOfClass(NightWerewolf.class, getBoundingBox().inflate(PACK));
        pack.forEach(one -> one.howled = level().getGameTime());
        mover().begin(HOWL, () -> {
            playSound(SoundEvents.WOLF_HOWL, 3, isMoonlit() ? 0.6f : 0.8f);
            pack.stream().filter(one -> one.isAlive() && one.getTarget() == null).forEach(one -> one.setTarget(getTarget()));
        });
    }

    public boolean isMoonlit() {
        return mover().color().equals(MOON);
    }

    public static boolean isFullMoon(Level level) {
        return level.isNight() && level.getMoonPhase() == 0;
    }

    private void change(boolean moonlit) {
        if (moonlit) {
            own = mover().color();
        }
        mover().color(moonlit ? MOON : own);
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        damage.removeModifier(STRONGER);
        health.removeModifier(STRONGER);
        if (moonlit) {
            damage.addPermanentModifier(new AttributeModifier(STRONGER, "Full moon", 0.4, AttributeModifier.Operation.MULTIPLY_BASE));
            health.addPermanentModifier(new AttributeModifier(STRONGER, "Full moon", 0.5, AttributeModifier.Operation.MULTIPLY_BASE));
            setHealth(getMaxHealth());
        }
        setHealth(Math.min(getHealth(), getMaxHealth()));
    }

    @Override
    protected void live(ServerLevel level) {
        if (tickCount % OFTEN != 1) {
            return;
        }
        if (isMoonlit() != isFullMoon(level)) {
            change(!isMoonlit());
        }
        // By day nobody finds it.
        if (level.isDay() && getTarget() == null && !isPersistenceRequired() && !hasCustomName() && level.getNearestPlayer(this, UNSEEN) == null) {
            discard();
        }
    }

    @Override
    protected List<String> colors() {
        return List.of("brown", "red", "sand");
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("OwnColor", own);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        own = tag.getString("OwnColor");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.WOLF_GROWL, SoundEvents.WOLF_HURT, SoundEvents.WOLF_DEATH, 0.6f);
    }

    @Override
    protected int deathTicks() {
        return 40;
    }
}
