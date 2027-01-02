package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Pet;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

/** Walks in the shallow water, sleeps on one leg, and dances when there are others. */
public final class CoralFlamingo extends Pet {
    private static final String FEED = "feed";
    private static final String SLEEP = "sleep";
    private static final String DANCE = "dance";
    private static final int LEAVING = 120;

    private int leaving;

    public CoralFlamingo(EntityType<? extends CoralFlamingo> type, Level level) {
        super(type, level);
        setPathfindingMalus(BlockPathTypes.WATER, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.16);
    }

    @Override
    protected Way way() {
        return Way.WINGS;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new BreedGoal(this, 1));
        goalSelector.addGoal(3, new HabitGoal<>(this, SLEEP, 200, 1200, () -> level().isNight() && onGround()));
        goalSelector.addGoal(4, new HabitGoal<>(this, FEED, 240, 160, () -> isInWater() && onGround()));
        goalSelector.addGoal(5, new HabitGoal<>(this, DANCE, 600, 160, () -> level().isDay() && onGround() && hasCompany()));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.9));
        goalSelector.addGoal(7, new WaterAvoidingRandomFlyingGoal(this, 1));
        Hunter.watches(this, 8);
    }

    /** The reef is not in peace any more. One that someone fed only flies to a distance. */
    public void goAway() {
        if (leaving == 0) {
            leaving = LEAVING;
            getNavigation().stop();
            mover().habit("");
        }
    }

    @Override
    protected void live(ServerLevel level) {
        if (leaving == 0) {
            return;
        }
        Vec3 way = Vec3.directionFromRotation(0, getYRot());
        setDeltaMovement(way.x * 0.35, leaving > LEAVING / 2 ? 0.3 : 0.1, way.z * 0.35);
        hasImpulse = true;
        if (--leaving == 0 && !isPersistenceRequired() && !hasCustomName()) {
            discard();
        }
    }

    private boolean hasCompany() {
        return level().getEntitiesOfClass(CoralFlamingo.class, getBoundingBox().inflate(8)).size() > 1;
    }

    @Override
    protected List<String> colors() {
        return List.of("orange", "scarlet", "white");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(ItemTags.FISHES);
    }

    @Override
    protected int trust() {
        return 0;
    }

    @Override
    protected boolean hasYoung() {
        return true;
    }

    @Override
    public Stance stance() {
        for (String habit : List.of(SLEEP, FEED, DANCE)) {
            if (mover().has(habit)) {
                return Stance.still(habit);
            }
        }
        if (mover().isInTheAir()) {
            return Stance.of(getY() < yo - 0.02 ? "glide" : "fly");
        }
        return Stance.of(mover().isMoving() ? "walk" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.PARROT_AMBIENT, SoundEvents.PARROT_HURT, SoundEvents.PARROT_DEATH, 0.7f);
    }

    @Override
    protected int deathTicks() {
        return 36;
    }
}
