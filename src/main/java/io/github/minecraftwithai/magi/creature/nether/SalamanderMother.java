package io.github.minecraftwithai.magi.creature.nether;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;

/** Rests over the magma, and the magma is also what she answers with. */
public final class SalamanderMother extends Guardian {
    private static final String REST = "rest";
    private static final Act WAKE = Act.of("wake", 40, 20);
    private static final Act ROAR = Act.of("roar", 48, 12);
    private static final Act BITE = Act.of("attack_bite", 24, 13);
    private static final Act STOMP = Act.of("attack_stomp", 34, 19);
    private static final Act MAGMA = Act.during("attack_magma", 40, 18, 30, 3);
    private static final Act TAIL = Act.of("attack_tail", 30, 14);
    private static final double CALLS = 32;
    private static final float CHARGES = 0.12f;

    public SalamanderMother(EntityType<? extends SalamanderMother> type, Level level) {
        super(type, level, BossBarColor.RED);
        setMaxUpStep(1.5f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.ATTACK_DAMAGE, 18)
                .add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected Way way() {
        return Way.LAVA;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.35, 0, 12, List.of(
                Attack.near(BITE, 2.5, 6, Blows.bite(1, 2.5)),
                Attack.near(TAIL, 3, 30, Blows.around(0.8, 3.5, 1.5)),
                Attack.near(STOMP, 3, 60, Blows.slam(0.8, 6)),
                Attack.far(MAGMA, 4, 20, 80, Blows.spit(Spit.Kind.MAGMA, 0.5, 1)))));
        goalSelector.addGoal(3, new GoHomeGoal(10));
        goalSelector.addGoal(4, new HabitGoal<>(this, REST, 200, 900, () -> onGround() || isInLava()));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7));
        Hunter.answers(this);
    }

    @Override
    protected void angered(LivingEntity target) {
        boolean resting = mover().has(REST);
        mover().habit("");
        mover().begin(resting ? WAKE : ROAR, target, () -> {
            playSound(SoundEvents.RAVAGER_ROAR, 2, 0.7f);
            level().getEntitiesOfClass(Salamander.class, getBoundingBox().inflate(CALLS), one -> one.getTarget() == null)
                    .forEach(one -> one.setTarget(target));
        });
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return super.isAlliedTo(other) || other instanceof Salamander;
    }

    @Override
    public Stance stance() {
        if (mover().has(REST)) {
            return Stance.still(REST);
        }
        return Stance.of(!mover().isMoving() ? "idle" : isAggressive() && mover().speed() > CHARGES ? "charge" : "walk");
    }

    @Override
    protected double drawnBeyond() {
        return 3;
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.RAVAGER_AMBIENT, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH, 0.7f);
    }

    @Override
    protected int deathTicks() {
        return 60;
    }
}
