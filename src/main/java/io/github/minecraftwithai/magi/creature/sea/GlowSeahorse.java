package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.ShoulderPet;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.SwimAfterGoal;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lights the water. On the shoulder of its friend, the mana comes back a little faster while they are in the water. */
public final class GlowSeahorse extends ShoulderPet {
    private static final Act HAPPY = Act.of("happy", 28, 1);

    public GlowSeahorse(EntityType<? extends GlowSeahorse> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.6);
    }

    public static boolean helps(Player player) {
        return player.isInWater() && player.getFirstPassenger() instanceof GlowSeahorse;
    }

    @Override
    protected Way way() {
        return Way.WATER;
    }

    @Override
    protected boolean dries() {
        return !isPassenger();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new SwimAfterGoal(this, 1.3, 6, 2));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1, 40));
        Hunter.watches(this, 6);
    }

    @Override
    protected List<String> colors() {
        return List.of("amber", "forest", "violet");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(MagiItems.MOON_KELP.get());
    }

    @Override
    public void tame(Player player) {
        super.tame(player);
        mover().begin(HAPPY, () -> { });
    }

    @Override
    public Stance stance() {
        return bearer() != null ? Stance.still("shoulder") : Stance.of(mover().isMoving() ? "swim" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.TROPICAL_FISH_HURT, SoundEvents.TROPICAL_FISH_DEATH, 1.3f);
    }

    @Override
    protected int deathTicks() {
        return 40;
    }
}
