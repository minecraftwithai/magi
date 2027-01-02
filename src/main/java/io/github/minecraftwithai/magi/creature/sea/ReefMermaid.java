package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.MagiTriangle;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sings for those who did the reef no harm, and they swim as dolphins. For the reed that was stolen from them she gives a tear of the sea. */
public final class ReefMermaid extends Beast {
    private static final String SING = "sing";
    private static final Act WATER = Act.of("attack_water", 28, 14);
    private static final double HEARD = 14;
    private static final int OFTEN = 40;
    private static final int GRACE = 200;

    public ReefMermaid(EntityType<? extends ReefMermaid> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 1).add(Attributes.ATTACK_DAMAGE, 5);
    }

    @Override
    protected Way way() {
        return Way.WATER;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 8, 10, List.of(Attack.near(WATER, 14, 20, Blows.spit(Spit.Kind.WATER, 1, 1.3)))));
        goalSelector.addGoal(4, new HabitGoal<>(this, SING, 160, 320, () -> isInWater() && level().getNearestPlayer(this, HEARD) != null));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.8, 40));
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(MagiTriangle.MARKED_MAIL_REED.get()) || getTarget() != null) {
            return InteractionResult.PASS;
        }
        if (level() instanceof ServerLevel level) {
            held.shrink(1);
            BehaviorUtils.throwItem(this, new ItemStack(MagiReef.SEA_TEAR.get()), player.position());
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 1.4f);
            level.sendParticles(ParticleTypes.HEART, getX(), getY(1.1), getZ(), 5, 0.4, 0.3, 0.4, 0);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void live(ServerLevel level) {
        if (!mover().has(SING) || tickCount % OFTEN != 0) {
            return;
        }
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 0.6f + random.nextInt(5) * 0.15f);
        level.sendParticles(ParticleTypes.NOTE, getX(), getY(1.1), getZ(), 1, 0.3, 0, 0.3, 1);
        level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(HEARD)).forEach(player -> player.addEffect(
                new MobEffectInstance(MobEffects.DOLPHINS_GRACE, GRACE, 0, true, true), this));
    }

    @Override
    protected List<String> colors() {
        return List.of("abyss", "coral", "golden");
    }

    @Override
    public Stance stance() {
        if (mover().isMoving()) {
            return Stance.of("swim");
        }
        return mover().has(SING) ? Stance.still(SING) : Stance.of(isAggressive() ? "angry_idle" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.DOLPHIN_HURT, SoundEvents.DOLPHIN_DEATH, 1.3f);
    }

    @Override
    protected int deathTicks() {
        return 56;
    }
}
