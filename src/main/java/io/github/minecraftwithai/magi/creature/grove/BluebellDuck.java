package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Pet;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.Tags;

/** Floats on the lagoons, runs from people who have no seeds, and lays eggs as a chicken. */
public final class BluebellDuck extends Pet {
    private static final int EGG = 6000;
    private static final float RUNS = 0.16f;

    private int untilEgg = EGG + random.nextInt(EGG);

    public BluebellDuck(EntityType<? extends BluebellDuck> type, Level level) {
        super(type, level);
        setPathfindingMalus(BlockPathTypes.WATER, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 6).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new BreedGoal(this, 1));
        goalSelector.addGoal(3, new TemptGoal(this, 1, Ingredient.of(Tags.Items.SEEDS), false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        goalSelector.addGoal(5, new AvoidEntityGoal<>(this, Player.class, 5, 1, 1.4, player -> !player.isCrouching() && !likes(player.getMainHandItem())));
        goalSelector.addGoal(6, new HabitGoal<>(this, "eat", 400, 64, this::onGround));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected List<String> colors() {
        return List.of("brown", "mandarin", "white");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(Tags.Items.SEEDS);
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
    protected void live(ServerLevel level) {
        if (!isBaby() && --untilEgg <= 0) {
            playSound(SoundEvents.CHICKEN_EGG, 1, getVoicePitch());
            spawnAtLocation(Items.EGG);
            untilEgg = EGG + random.nextInt(EGG);
        }
    }

    @Override
    public Stance stance() {
        if (isInWater()) {
            return Stance.of("swim");
        }
        if (mover().has("eat")) {
            return Stance.still("eat");
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "flee" : "walk");
    }

    /** It opens its wings. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("UntilEgg", untilEgg);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("UntilEgg")) {
            untilEgg = tag.getInt("UntilEgg");
        }
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.CHICKEN_AMBIENT, SoundEvents.CHICKEN_HURT, SoundEvents.CHICKEN_DEATH, 0.7f);
    }

    @Override
    protected int deathTicks() {
        return 28;
    }
}
