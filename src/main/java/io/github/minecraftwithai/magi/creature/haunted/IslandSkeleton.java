package io.github.minecraftwithai.magi.creature.haunted;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Arrows;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Came out of the sea, so the sun does not burn it. */
public final class IslandSkeleton extends Beast implements Enemy {
    private static final Act AIM = Act.of("aim", 20, 20);
    /** It begins as the other one ends. */
    private static final Act SHOOT = Act.of("shoot", 26, 4);

    public IslandSkeleton(EntityType<? extends IslandSkeleton> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 4);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.1, 10, 40, List.of(Attack.near(AIM, 15, 0, (me, target) ->
                mover().begin(SHOOT, target, () -> Arrows.shoot(this, target, 1.6f))))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    @Override
    protected List<String> colors() {
        return List.of("coral", "drowned", "sand");
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : isAggressive() ? "strafe" : "walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.SKELETON_AMBIENT, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH, 0.85f);
    }

    @Override
    protected int deathTicks() {
        return 36;
    }
}
