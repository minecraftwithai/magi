package io.github.minecraftwithai.magi.creature.beast;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Whoever looks into its eyes cannot run. A good hit makes it close them. */
public final class Basilisk extends Beast implements Enemy {
    private static final String COILED = "coiled";
    private static final Act BITE = Act.of("attack_bite", 26, 15);
    private static final Act GAZE = Act.during("gaze", 60, 28, 50, 4);
    private static final Act BREAK = Act.of("gaze_break", 60, 1);
    private static final Act UNCOIL = Act.of("uncoil", 24, 10);
    private static final double SEES = 16;
    private static final double EYE_TO_EYE = 0.6;
    private static final float HARD = 6;

    public Basilisk(EntityType<? extends Basilisk> type, Level level) {
        super(type, level);
        setMaxUpStep(1);
        xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 150).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 12, List.of(
                Attack.near(BITE, 2.5, 8, Blows.bite(1, 2.8, Blows.effect(MobEffects.POISON, 120, 1))),
                Attack.far(GAZE, 3, SEES, 140, this::gaze))));
        goalSelector.addGoal(4, new HabitGoal<>(this, COILED, 300, 900, this::onGround));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    /** Only who looks back at it. */
    private void gaze(Mob me, LivingEntity target) {
        if (mover().ticks() == GAZE.from()) {
            playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.8f, 1.4f);
        }
        Vec3 way = mouth().subtract(target.getEyePosition());
        if (way.length() < SEES + 4 && hasLineOfSight(target) && target.getViewVector(1).dot(way.normalize()) > EYE_TO_EYE) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3), this);
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 1), this);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && isAlive() && amount >= HARD && mover().isDoing(GAZE) && !level().isClientSide) {
            mover().begin(BREAK, () -> { });
        }
        return hurt;
    }

    @Override
    protected void angered(LivingEntity target) {
        if (mover().has(COILED)) {
            mover().habit("");
            mover().begin(UNCOIL, target, () -> playSound(SoundEvents.CAT_HISS, 2, 0.4f));
        }
    }

    @Override
    public Vec3 mouth() {
        return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(1.6)).add(0, 3.1, 0);
    }

    @Override
    public Stance stance() {
        if (mover().has(COILED)) {
            return Stance.before("uncoil");
        }
        return Stance.of(mover().isMoving() ? "slither" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 4;
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH, 1.3f);
    }

    @Override
    protected int deathTicks() {
        return 56;
    }
}
