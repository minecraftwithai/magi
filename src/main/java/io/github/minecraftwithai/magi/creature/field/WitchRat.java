package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.ShoulderPet;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.Tags;

/** From the shoulder of its friend, it squeaks when something that wants to hurt them is near. */
public final class WitchRat extends ShoulderPet {
    private static final String WARN = "warn";
    private static final Act BITE = Act.of("attack", 10, 6);
    private static final double SMELLS = 12;
    private static final int OFTEN = 20;
    private static final int SQUEAKS = 80;
    private static final float RUNS = 0.14f;

    private long squeaked;

    public WitchRat(EntityType<? extends WitchRat> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Cat.class, 8, 1, 1.4));
        goalSelector.addGoal(3, new FightGoal<>(this, 1.3, 0, 12, List.of(Attack.near(BITE, 0.8, 6, Blows.bite(1, 0.8)))));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2, 6, 2, false));
        goalSelector.addGoal(5, new HabitGoal<>(this, "eat", 300, 70, this::onGround));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        Hunter.watches(this, 7);
        Hunter.answers(this);
    }

    @Override
    protected List<String> colors() {
        return List.of("brown", "caramel", "white");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(Tags.Items.SEEDS);
    }

    @Override
    protected void ride(ServerLevel level, Player player) {
        if (tickCount % OFTEN != 0) {
            return;
        }
        boolean danger = !level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(SMELLS), one -> one instanceof Enemy && one.isAlive()).isEmpty();
        mover().habit(danger ? WARN : "");
        if (danger && level.getGameTime() - squeaked > SQUEAKS) {
            squeaked = level.getGameTime();
            playSound(SoundEvents.BAT_AMBIENT, 1, 1.4f);
        }
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
        mover().habit("");
    }

    @Override
    public Stance stance() {
        if (bearer() != null || isInSittingPose()) {
            return Stance.still(mover().has(WARN) ? WARN : "shoulder");
        }
        if (mover().has("eat")) {
            return Stance.still("eat");
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.SILVERFISH_AMBIENT, SoundEvents.SILVERFISH_HURT, SoundEvents.SILVERFISH_DEATH, 1.5f).loud(0.4f);
    }

    @Override
    protected int deathTicks() {
        return 24;
    }
}
