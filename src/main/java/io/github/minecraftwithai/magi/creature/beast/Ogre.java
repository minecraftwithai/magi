package io.github.minecraftwithai.magi.creature.beast;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Slow, strong, and always in a bad mood. */
public final class Ogre extends Beast implements Enemy {
    private static final Act SLAM = Act.of("attack_slam", 38, 22);
    private static final Act SWEEP = Act.of("attack_sweep", 32, 15);
    private static final Act STOMP = Act.of("attack_stomp", 28, 15);
    private static final Act ROAR = Act.of("roar", 52, 14);
    private static final float RUNS = 0.13f;

    public Ogre(EntityType<? extends Ogre> type, Level level) {
        super(type, level);
        setMaxUpStep(1);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 120).add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 16, List.of(
                Attack.near(SLAM, 2.2, 10, Blows.bite(1.2, 2.5).and(Blows.sound(SoundEvents.ANVIL_LAND, 0.5f, 0.5f))),
                Attack.near(SWEEP, 2.5, 20, Blows.sweep(0.9, 2.8, 1.5)),
                Attack.near(STOMP, 3, 80, Blows.slam(0.6, 4.5)))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    @Override
    protected void angered(LivingEntity target) {
        mover().begin(ROAR, target, () -> playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 0.9f));
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    protected double drawnBeyond() {
        return 1.5;
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.HOGLIN_AMBIENT, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH, 0.8f);
    }

    @Override
    protected int deathTicks() {
        return 52;
    }
}
