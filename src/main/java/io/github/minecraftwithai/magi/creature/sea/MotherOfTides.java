package io.github.minecraftwithai.magi.creature.sea;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Offering;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.TakesOfferings;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Rests on the bottom of the sea, and nobody has to wake her. She gives a scale for an offering, and the lotuses around her are hers. */
public final class MotherOfTides extends Guardian implements TakesOfferings {
    private static final Act ROAR = Act.of("roar", 48, 12);
    private static final Act GRAB = Act.of("attack_grab", 36, 17);
    private static final Act WAVE = Act.of("attack_wave", 44, 23);
    private static final Act TAIL = Act.of("attack_tail", 32, 17);
    private static final Offering OFFERING = Offering.of("mother_of_tides");

    private final Daily offered = new Daily("Offered");

    public MotherOfTides(EntityType<? extends MotherOfTides> type, Level level) {
        super(type, level, BossBarColor.BLUE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 350).add(Attributes.MOVEMENT_SPEED, 1.05).add(Attributes.ATTACK_DAMAGE, 16)
                .add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 32);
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
        goalSelector.addGoal(1, new FightGoal<>(this, 1.2, 0, 14, List.of(
                Attack.near(GRAB, 4, 30, Blows.pull(1).and(Blows.bite(1, 4))),
                Attack.near(TAIL, 3, 20, Blows.sweep(0.8, 3.5, 1.5)),
                Attack.far(WAVE, 2, 16, 90, this::wave))));
        goalSelector.addGoal(3, new GoHomeGoal(10));
        goalSelector.addGoal(4, new HabitGoal<>(this, "rest", 200, 800, this::isInWater));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.7, 60));
        Hunter.answers(this);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(OFFERING.held())) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            offer(player, held);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public Offering offering() {
        return OFFERING;
    }

    @Override
    public boolean offer(Player player, ItemStack held) {
        if (getTarget() != null) {
            return false;
        }
        if (!offered.isReady(level())) {
            player.displayClientMessage(Component.translatable("magi.mother_of_tides.tomorrow"), true);
            return false;
        }
        if (!OFFERING.take(player, held)) {
            return false;
        }
        offered.use(level());
        BehaviorUtils.throwItem(this, new ItemStack(MagiItems.ROYAL_SCALE.get()), player.position());
        playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 1, 1.1f);
        ((ServerLevel) level()).sendParticles(ParticleTypes.BUBBLE, getX(), getY(0.7), getZ(), 40, 1.5, 0.5, 1.5, 0.1);
        return true;
    }

    /** Who gave her something may take some for the rest of the day. */
    public void seesHerLotusTaken(Player player) {
        if (offered.isReady(level()) && hasLineOfSight(player)) {
            setTarget(player);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        offered.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        offered.load(tag);
    }

    private void wave(Mob me, LivingEntity target) {
        playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.5f);
        ((ServerLevel) level()).sendParticles(ParticleTypes.BUBBLE, getX(), getY(0.5), getZ(), 150, 4, 1, 4, 0.2);
        Blows.slam(0.6, 9).land(me, target);
    }

    @Override
    protected void angered(LivingEntity target) {
        mover().habit("");
        mover().begin(ROAR, target, () -> playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2, 0.7f));
    }

    @Override
    public Stance stance() {
        return mover().has("rest") ? Stance.still("rest") : Stance.of(mover().isMoving() ? "swim" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 4;
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundEvents.ELDER_GUARDIAN_HURT, SoundEvents.ELDER_GUARDIAN_DEATH, 0.7f);
    }

    @Override
    protected int deathTicks() {
        return 72;
    }
}
