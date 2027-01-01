package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Pet;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sleeps by day and flies by night. A fruit may win its trust. */
public final class StarOwl extends Pet {
    public static final TagKey<Item> TREATS = ItemTags.create(Magi.id("owl_treats"));
    private static final String SLEEP = "sleep";

    public StarOwl(EntityType<? extends StarOwl> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.16);
    }

    @Override
    protected Way way() {
        return Way.WINGS;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new HabitGoal<>(this, SLEEP, 200, 1200, () -> level().isDay() && onGround() && !isTame()));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2, 8, 3, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected List<String> colors() {
        return List.of("barn", "gray", "snow");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(TREATS);
    }

    @Override
    public Stance stance() {
        if (mover().has(SLEEP)) {
            return Stance.still(SLEEP);
        }
        if (mover().isInTheAir()) {
            return Stance.of(getY() < yo - 0.02 ? "glide" : "fly");
        }
        return Stance.of(mover().isMoving() ? "walk" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(level().isNight() ? SoundEvents.PARROT_AMBIENT : null, SoundEvents.PARROT_HURT, SoundEvents.PARROT_DEATH, 0.45f);
    }

    @Override
    protected int deathTicks() {
        return 30;
    }
}
