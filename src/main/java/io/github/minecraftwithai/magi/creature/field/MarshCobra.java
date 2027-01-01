package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Rises and opens its hood when someone comes near, and only bites who does not listen. */
public final class MarshCobra extends Beast {
    private static final String WARN = "warn";
    private static final Act BITE = Act.of("attack", 18, 9);
    private static final double WARNS = 4;
    private static final double BITES = 1.9;
    private static final int PATIENCE = 30;
    private static final float HURRIES = 0.12f;

    public MarshCobra(EntityType<? extends MarshCobra> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.ATTACK_DAMAGE, 4);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 12, List.of(
                Attack.near(BITE, 1.4, 10, Blows.bite(1, 1.4, Blows.effect(MobEffects.POISON, 100, 0))))));
        goalSelector.addGoal(2, new WarnGoal());
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    @Override
    protected List<String> colors() {
        return List.of("sand", "black", "teal");
    }

    @Override
    public Stance stance() {
        if (isInWater()) {
            return Stance.of("swim");
        }
        if (mover().has(WARN) || isAggressive() && !mover().isMoving()) {
            return Stance.of(WARN);
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > HURRIES ? "slither_fast" : "slither");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH, 1.7f).loud(0.6f);
    }

    @Override
    protected int deathTicks() {
        return 36;
    }

    private final class WarnGoal extends Goal {
        private Player near;
        private int warned;

        WarnGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean isTooNear() {
            return near != null && near.isAlive() && !near.isCreative() && !near.isSpectator() && near.distanceTo(MarshCobra.this) < WARNS && hasLineOfSight(near);
        }

        @Override
        public boolean canUse() {
            near = level().getNearestPlayer(MarshCobra.this, WARNS);
            return getTarget() == null && isTooNear() && !near.isCrouching();
        }

        @Override
        public boolean canContinueToUse() {
            return getTarget() == null && isTooNear();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            warned = 0;
            getNavigation().stop();
            mover().habit(WARN);
            playSound(SoundEvents.CAT_HISS, 0.8f, 0.8f);
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(near);
            mover().face(near);
            if (++warned > PATIENCE && near.distanceTo(MarshCobra.this) < BITES) {
                setTarget(near);
            }
        }

        @Override
        public void stop() {
            mover().habit("");
        }
    }
}
