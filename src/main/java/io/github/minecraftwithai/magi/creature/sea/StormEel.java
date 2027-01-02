package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import io.github.minecraftwithai.magi.world.Storms;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** In the rain, and always in the Triangle, it fills itself with lightning, and lets it go in the water around it. */
public final class StormEel extends Beast implements Enemy {
    private static final String CHARGED = "charged";
    private static final Act BITE = Act.of("attack_bite", 20, 11);
    private static final Act DISCHARGE = Act.of("discharge", 32, 16);
    private static final double SPREADS = 5;

    public StormEel(EntityType<? extends StormEel> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 1.15).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    protected Way way() {
        return Way.WATER;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 12, List.of(
                Attack.near(BITE, 1.5, 10, Blows.bite(1, 1.5)),
                Attack.near(DISCHARGE, 4, 100, this::discharge).when(target -> isCharged()))));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1, 20));
        Hunter.hunts(this, Hunter::isInReachOfWater);
    }

    public boolean isCharged() {
        return mover().has(CHARGED);
    }

    private void discharge(Mob me, LivingEntity target) {
        playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 1.4f);
        ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(0.5), getZ(), 80, SPREADS / 3, 0.8, SPREADS / 3, 0.3);
        level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SPREADS), one -> Blows.mayHit(this, one)
                && (one.isInWater() || Blows.gap(this, one) < 1.5)).forEach(one -> Blows.hit(this, one, 1.4));
    }

    @Override
    protected void live(ServerLevel level) {
        if (tickCount % 20 == 0) {
            mover().habit(level.isRaining() || Storms.isEndless(level, blockPosition()) ? CHARGED : "");
        }
    }

    /** It is its own. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !source.is(DamageTypeTags.IS_LIGHTNING) && super.hurt(source, amount);
    }

    @Override
    protected List<String> colors() {
        return List.of("violet", "red", "abyss");
    }

    @Override
    public Stance stance() {
        return Stance.of(isCharged() ? CHARGED : mover().isMoving() ? "swim" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 2.5;
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.GUARDIAN_HURT, SoundEvents.GUARDIAN_DEATH, 1.2f);
    }

    @Override
    protected int deathTicks() {
        return 44;
    }
}
