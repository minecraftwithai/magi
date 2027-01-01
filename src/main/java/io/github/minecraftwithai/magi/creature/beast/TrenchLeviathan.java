package io.github.minecraftwithai.magi.creature.beast;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.BoatGoal;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Its light is the last thing that many boats saw. */
public final class TrenchLeviathan extends Guardian implements Enemy {
    private static final Act BITE = Act.of("attack_bite", 40, 25);
    private static final Act LURE = Act.during("attack_lure", 76, 20, 56, 4);
    private static final Act WAVE = Act.of("attack_wave", 52, 31);
    private static final Act TAIL = Act.of("attack_tail", 38, 19);
    private static final Act ROAR = Act.of("roar", 72, 20);

    public TrenchLeviathan(EntityType<? extends TrenchLeviathan> type, Level level) {
        super(type, level, BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 350).add(Attributes.MOVEMENT_SPEED, 1.15).add(Attributes.ATTACK_DAMAGE, 20)
                .add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected Way way() {
        return Way.WATER;
    }

    @Override
    protected boolean dries() {
        return false;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new BoatGoal<>(this, "pull_boat"));
        goalSelector.addGoal(2, new FightGoal<>(this, 1.25, 0, 16, List.of(
                Attack.near(BITE, 4, 10, Blows.bite(1, 4.5)),
                Attack.far(LURE, 4, 18, 160, this::lure),
                Attack.near(WAVE, 7, 120, Blows.around(0.5, 10, 2.5).and(Blows.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3, 0.4f))),
                Attack.near(TAIL, 5, 40, Blows.around(0.8, 5.5, 2)))));
        goalSelector.addGoal(3, new GoHomeGoal(24));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.8, 40));
        Hunter.hunts(this, Hunter::isInReachOfWater);
    }

    /** The light draws them, and then it closes its mouth. */
    private void lure(Mob me, LivingEntity target) {
        if (mover().ticks() < LURE.to()) {
            if (mover().ticks() == LURE.from()) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60), this);
            }
            Blows.pull(0.35).land(me, target);
        } else {
            Blows.bite(1.4, 5).land(me, target);
        }
    }

    @Override
    protected void angered(LivingEntity target) {
        mover().begin(ROAR, target, () -> playSound(SoundEvents.ENDER_DRAGON_GROWL, 2, 0.5f));
    }

    @Override
    public Stance stance() {
        return mover().has("pull_boat") ? Stance.still("pull_boat") : Stance.of(mover().isMoving() ? "swim" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 7;
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundEvents.ELDER_GUARDIAN_HURT, SoundEvents.ELDER_GUARDIAN_DEATH, 0.45f);
    }

    @Override
    protected int deathTicks() {
        return 112;
    }
}
