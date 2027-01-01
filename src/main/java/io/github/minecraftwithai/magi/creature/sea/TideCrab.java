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
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Opens its claws to who comes near; when it is hit, it hides in its shell and waits. */
public final class TideCrab extends Beast {
    private static final Act THREAT = Act.of("threat", 44, 6);
    private static final Act PINCH = Act.of("attack_pinch", 22, 12);
    /** The move ends, and it stays as it is. */
    private static final Act HIDE = Act.of("hide", 90, 1);
    private static final Act EMERGE = Act.of("emerge", 36, 1);
    private static final float SHELL = 0.2f;
    private static final double NEAR = 3;
    private static final int AGAIN = 300;
    private static final float HURRIES = 0.1f;

    private long warned = -AGAIN;

    public TideCrab(EntityType<? extends TideCrab> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.ARMOR, 8);
    }

    @Override
    protected Way way() {
        return Way.SHORE;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 10, List.of(Attack.near(PINCH, 1, 10, Blows.bite(1, 1)))));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9));
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    public boolean isHidden() {
        return mover().isDoing(HIDE);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean safe = isHidden() && !source.is(DamageTypeTags.BYPASSES_ARMOR);
        boolean hurt = super.hurt(source, safe ? amount * SHELL : amount);
        if (hurt && isAlive() && !level().isClientSide && !isHidden() && random.nextBoolean()) {
            mover().begin(HIDE, () -> { });
        }
        return hurt;
    }

    @Override
    protected void live(ServerLevel level) {
        if (isHidden() && mover().ticks() == HIDE.ticks() - 1) {
            mover().begin(EMERGE, () -> { });
            return;
        }
        if (tickCount % 10 == 0 && !mover().isBusy() && getTarget() == null && level.getGameTime() - warned > AGAIN) {
            Player near = level.getNearestPlayer(this, NEAR);
            if (near != null && !near.isCrouching() && !near.isSpectator()) {
                warned = level.getGameTime();
                mover().begin(THREAT, near, () -> playSound(SoundEvents.TURTLE_EGG_CRACK, 0.8f, 1.2f));
            }
        }
    }

    @Override
    protected List<String> colors() {
        return List.of("sand", "teal", "violet");
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > HURRIES ? "scuttle" : "walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.TURTLE_HURT, SoundEvents.TURTLE_DEATH, 1.3f);
    }

    @Override
    protected int deathTicks() {
        return 32;
    }
}
