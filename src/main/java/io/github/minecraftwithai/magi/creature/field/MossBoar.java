package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Mount;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Likes roots. Its friend rides it, and the jump key makes it charge. */
public final class MossBoar extends Mount {
    public static final TagKey<Item> ROOTS = ItemTags.create(Magi.id("boar_food"));
    /** It scrapes the ground first. */
    private static final Act CHARGE = Act.during("charge", 40, 22, 36, 1);
    private static final int EVERY = 4;
    private static final double HURRY = 0.55;
    private static final float RUNS = 0.14f;

    public MossBoar(EntityType<? extends MossBoar> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new FightGoal<>(this, 1.4, 0, 20, List.of(Attack.far(CHARGE, 0, 6, 20, (me, target) -> rush()))));
        goalSelector.addGoal(3, new BreedGoal(this, 1));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2, 10, 3, false));
        goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        goalSelector.addGoal(6, new HabitGoal<>(this, "dig", 400, 88, () -> !isBaby() && level().getBlockState(getOnPos()).is(BlockTags.DIRT)));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 8);
        Hunter.answers(this);
    }

    /** In each tick of the run. */
    private void rush() {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        if (!isVehicle()) {
            setDeltaMovement(ahead.x * HURRY, getDeltaMovement().y, ahead.z * HURRY);
        }
        if (mover().ticks() % EVERY == 0) {
            Blows.sweep(1, 1.2, 1.5).land(this, this);
        }
    }

    @Override
    protected List<String> colors() {
        return List.of("gray", "red", "snow");
    }

    @Override
    protected boolean likes(ItemStack food) {
        return food.is(ROOTS);
    }

    @Override
    protected boolean hasYoung() {
        return true;
    }

    // ------------------------------------------------------------------ riding

    @Override
    protected double seat() {
        return 1.46;
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float speed = (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
        return mover().isDoing(CHARGE) && mover().ticks() >= CHARGE.from() ? speed * 2 : speed;
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 input) {
        return mover().isDoing(CHARGE) ? new Vec3(0, 0, mover().ticks() >= CHARGE.from() ? 1 : 0) : super.getRiddenInput(player, input);
    }

    @Override
    public void onPlayerJump(int power) {
    }

    @Override
    public void handleStartJump(int power) {
        if (canJump()) {
            playSound(SoundEvents.HOGLIN_ANGRY, 0.8f, 1.2f);
            mover().begin(CHARGE, this::rush);
        }
    }

    // ------------------------------------------------------------------

    @Override
    public String form() {
        return isBaby() ? "piglet" : super.form();
    }

    /** The young one has its own shape. */
    @Override
    public float bodyScale() {
        return 1;
    }

    @Override
    public Stance stance() {
        if (isBaby()) {
            return mover().isMoving() ? Stance.of("piglet_trot") : Stance.before("piglet_trot");
        }
        if (mover().has("dig")) {
            return Stance.still("dig");
        }
        if (isVehicle() && mover().isMoving()) {
            return Stance.still("ridden");
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.PIG_AMBIENT, SoundEvents.HOGLIN_HURT, SoundEvents.HOGLIN_DEATH, isBaby() ? 1.6f : 0.9f);
    }

    @Override
    protected int deathTicks() {
        return 34;
    }
}
