package io.github.minecraftwithai.magi.creature.nether;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;

/** Swims in the lava as others do in the water. */
public final class Salamander extends Beast {
    private static final String HAPPY = "happy";
    private static final Act BITE = Act.of("attack_bite", 16, 9);
    private static final Act SPIT = Act.of("attack_fire", 32, 12);
    private static final float RUNS = 0.13f;

    public Salamander(EntityType<? extends Salamander> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 5);
    }

    @Override
    protected Way way() {
        return Way.LAVA;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 10, List.of(
                Attack.near(BITE, 1.3, 8, Blows.bite(1, 1.3)),
                Attack.far(SPIT, 3, 12, 50, Blows.spit(Spit.Kind.FIRE, 0.8, 1)))));
        goalSelector.addGoal(4, new HabitGoal<>(this, HAPPY, 240, 130, () -> isInLava() || onGround()));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9));
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    protected List<String> colors() {
        return List.of("soul", "crimson", "warped");
    }

    @Override
    public Stance stance() {
        if (isInLava() && mover().isMoving()) {
            return Stance.of("swim");
        }
        if (mover().has(HAPPY)) {
            return Stance.still(HAPPY);
        }
        if (isAggressive() && !mover().isMoving()) {
            return Stance.of("angry");
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.FROG_AMBIENT, SoundEvents.FROG_HURT, SoundEvents.FROG_DEATH, 0.6f);
    }

    @Override
    protected int deathTicks() {
        return 34;
    }
}
