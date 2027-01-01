package io.github.minecraftwithai.magi.creature.haunted;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.craft.ColorFires;
import io.github.minecraftwithai.magi.craft.FireColor;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Goes through the walls, takes hold of someone and drinks their life. The ancient ones also call the others. */
public final class Ghost extends Beast implements Enemy {
    private static final double REACH = 1.2;
    private static final double CALLS = 24;
    private static final int TURN = 120;

    private final Act grab;
    private final Act drain;

    public Ghost(EntityType<? extends Ghost> type, Level level) {
        super(type, level);
        grab = isAncient() ? Act.of("grab", 38, 27) : Act.of("grab", 30, 22);
        drain = Act.during("drain", 60, 10, 50, 10);
        xpReward = isAncient() ? 15 : 5;
        addFights();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.16)
                .add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 20);
    }

    public static AttributeSupplier.Builder createAncientAttributes() {
        return createAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ATTACK_DAMAGE, 6);
    }

    public boolean isAncient() {
        return getType() == MagiEntities.ANCIENT_GHOST.get();
    }

    @Override
    protected Way way() {
        return Way.DRIFT;
    }

    private void addFights() {
        Attack holds = Attack.near(grab, REACH, 10, Blows.bite(1, REACH)).when(this::mayHold);
        Attack drinks = Attack.near(drain, REACH, 60, this::drink).when(this::mayHold);
        Attack wails = Attack.far(Act.of("wail", 52, 16), 0, 16, 300, this::wail);
        goalSelector.addGoal(1, new FightGoal<>(this, 1.2, 0, 12, isAncient() ? List.of(holds, drinks, wails) : List.of(holds, drinks)));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(5, new DriftGoal());
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    /** Not who is in the light of a black campfire. */
    private boolean mayHold(LivingEntity target) {
        return !ColorFires.isLit(level(), target.position(), FireColor.BLACK);
    }

    private void drink(Mob me, LivingEntity target) {
        if (Blows.gap(this, target) <= REACH + 1 && Blows.mayHit(this, target) && target.hurt(damageSources().indirectMagic(this, this), 1)) {
            heal(1);
            ((ServerLevel) level()).sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.6), target.getZ(), 3, 0.2, 0.3, 0.2, 0.02);
        }
    }

    private void wail(Mob me, LivingEntity target) {
        playSound(SoundEvents.SOUL_ESCAPE, 2, 0.5f);
        level().getEntitiesOfClass(Ghost.class, getBoundingBox().inflate(CALLS), one -> one != this && one.getTarget() == null)
                .forEach(one -> one.setTarget(target));
        if (distanceTo(target) < CALLS) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80), this);
        }
    }

    @Override
    protected List<String> colors() {
        return isAncient() ? List.of("abyss", "moss", "wine") : List.of("blue", "rose", "white");
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !source.is(DamageTypeTags.IS_FALL) && super.hurt(source, amount);
    }

    @Override
    public Stance stance() {
        return Stance.of(mover().speed() > 0.04f ? "move" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.SOUL_ESCAPE, SoundEvents.VEX_HURT, SoundEvents.VEX_DEATH, isAncient() ? 0.55f : 0.9f);
    }

    @Override
    protected int deathTicks() {
        return isAncient() ? 45 : 36;
    }

    /** Somewhere near, and never far from the ground. */
    private final class DriftGoal extends Goal {
        DriftGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() == null && getNavigation().isDone() && random.nextInt(reducedTickDelay(TURN)) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            BlockPos to = blockPosition().offset(random.nextIntBetweenInclusive(-8, 8), 0, random.nextIntBetweenInclusive(-8, 8));
            int ground = level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, to.getX(), to.getZ());
            // In a cave, or inside a house, it stays at its height.
            double y = Math.abs(ground - getY()) < 6 ? ground + 0.5 + random.nextDouble() : getY();
            getNavigation().moveTo(to.getX() + 0.5, y, to.getZ() + 0.5, 0.6);
        }
    }
}
