package io.github.minecraftwithai.magi.creature.nether;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Takes hold as a ghost does, but it burns instead of drinking. */
public final class SoulWraith extends Beast implements Enemy {
    private static final Act GRAB = Act.of("grab", 28, 13);
    private static final Act BURN = Act.during("burn", 60, 10, 50, 10);
    private static final Act SCREAM = Act.of("scream", 36, 10);
    private static final double REACH = 1.2;

    public SoulWraith(EntityType<? extends SoulWraith> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.FLYING_SPEED, 0.14)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected Way way() {
        return Way.HOVER;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 12, List.of(
                Attack.near(GRAB, REACH, 10, Blows.bite(1, REACH, one -> one.setSecondsOnFire(4))),
                Attack.near(BURN, REACH, 60, this::burn),
                Attack.near(SCREAM, 6, 140, this::scream))));
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    private void flames(int many, double wide) {
        ((ServerLevel) level()).sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(0.5), getZ(), many, wide, 0.6, wide, 0.02);
    }

    private void burn(Mob me, LivingEntity target) {
        flames(12, 0.5);
        if (Blows.gap(this, target) <= REACH + 1 && Blows.hit(this, target, 0.3)) {
            target.setSecondsOnFire(3);
        }
    }

    /** The fire goes out to all sides. */
    private void scream(Mob me, LivingEntity target) {
        flames(70, 2);
        playSound(SoundEvents.GHAST_SCREAM, 1, 0.6f);
        level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6), one -> Blows.mayHit(this, one) && hasLineOfSight(one))
                .forEach(one -> {
                    Blows.hit(this, one, 0.4);
                    one.setSecondsOnFire(5);
                });
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && isAlive() && random.nextInt(4) == 0) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0.03, 0);
        }
    }

    @Override
    protected List<String> colors() {
        return List.of("fire", "green", "violet");
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public Stance stance() {
        return Stance.of(mover().speed() > 0.04f ? "move" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.SOUL_ESCAPE, SoundEvents.BLAZE_HURT, SoundEvents.BLAZE_DEATH, 0.6f);
    }

    @Override
    protected int deathTicks() {
        return 44;
    }
}
