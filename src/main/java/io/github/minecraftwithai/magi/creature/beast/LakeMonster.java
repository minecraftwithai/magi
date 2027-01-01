package io.github.minecraftwithai.magi.creature.beast;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.BoatGoal;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Waits at the bottom of the lake for the boats. */
public final class LakeMonster extends Beast implements Enemy {
    private static final Act BITE = Act.of("attack_bite", 26, 16);
    private static final Act WAVE = Act.of("attack_wave", 34, 21);
    private static final Act ROAR = Act.of("roar", 48, 14);

    public LakeMonster(EntityType<? extends LakeMonster> type, Level level) {
        super(type, level);
        xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 160).add(Attributes.MOVEMENT_SPEED, 1.05).add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.ARMOR, 4).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected Way way() {
        return Way.WATER;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new BoatGoal<>(this, "pull_boat"));
        goalSelector.addGoal(2, new FightGoal<>(this, 1.25, 0, 12, List.of(
                Attack.near(BITE, 3, 8, Blows.bite(1, 3)),
                Attack.near(WAVE, 5, 90, Blows.around(0.5, 7, 2).and(Blows.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.6f))))));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.8, 40));
        Hunter.hunts(this, Hunter::isInReachOfWater);
    }

    @Override
    protected void angered(LivingEntity target) {
        mover().begin(ROAR, target, () -> playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 2, 0.5f));
    }

    @Override
    public Vec3 mouth() {
        return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(2)).add(0, 3.6, 0);
    }

    @Override
    public Stance stance() {
        return mover().has("pull_boat") ? Stance.still("pull_boat") : Stance.of(mover().isMoving() ? "swim" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 4;
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.ELDER_GUARDIAN_HURT, SoundEvents.ELDER_GUARDIAN_DEATH, 0.8f);
    }

    @Override
    protected int deathTicks() {
        return 64;
    }
}
