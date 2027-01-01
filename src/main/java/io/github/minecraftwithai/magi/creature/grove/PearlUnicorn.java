package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.HabitGoal;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lets itself be brushed once a day. Who heals an animal or a fairy near it may see it cry. */
public final class PearlUnicorn extends Beast {
    public static final int HAIRS = 2;
    /** One good deed in so many makes it cry, and only once a day. */
    private static final int MOVED = 4;
    private static final Act REAR = Act.of("attack_rear", 30, 21);
    private static final Act HORN = Act.of("attack_horn", 20, 11);
    private static final Act BRUSHED = Act.of("brushed", 60, 40);
    private static final Act HEAL = Act.of("heal", 52, 28);
    private static final float GALLOPS = 0.17f;

    private final Daily brushed = new Daily("Brushed");
    private final Daily cried = new Daily("Cried");

    public PearlUnicorn(EntityType<? extends PearlUnicorn> type, Level level) {
        super(type, level);
        setMaxUpStep(1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 7);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.5, 0, 8, List.of(
                Attack.near(REAR, 1.5, 30, Blows.bite(1, 1.5)),
                Attack.near(HORN, 2, 10, Blows.bite(1.2, 2)))));
        goalSelector.addGoal(4, new HabitGoal<>(this, "graze", 300, 160, () -> level().getBlockState(getOnPos()).is(BlockTags.DIRT)));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected List<String> colors() {
        return List.of("aqua", "night", "sunset");
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof BrushItem)) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide && getTarget() == null && !mover().isBusy()) {
            if (brushed.isReady(level())) {
                brushed.use(level());
                mover().habit("");
                setPersistenceRequired();
                held.hurtAndBreak(1, player, who -> who.broadcastBreakEvent(hand));
                playSound(SoundEvents.BRUSH_GENERIC, 1, 1);
                mover().begin(BRUSHED, () -> BehaviorUtils.throwItem(this, new ItemStack(MagiItems.UNICORN_HAIR.get(), HAIRS), player.position()));
            } else {
                player.displayClientMessage(Component.translatable("magi.unicorn.brushed"), true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** A player healed someone. */
    void saw(Player player) {
        if (getTarget() == null && !mover().isBusy() && cried.isReady(level()) && random.nextInt(MOVED) == 0) {
            cry(player);
        }
    }

    /** It touches with its horn who is near, and leaves a tear. */
    public void cry(Player player) {
        cried.use(level());
        mover().habit("");
        setPersistenceRequired();
        mover().begin(HEAL, player, () -> {
            BehaviorUtils.throwItem(this, new ItemStack(MagiItems.UNICORN_TEAR.get()), player.position());
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 1.2f);
            ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY(1), getZ(), 8, 1, 0.5, 1, 0);
            level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4), one -> one != getTarget()).forEach(one -> one.heal(6));
        });
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide) {
            Grove.mourn(this, source);
        }
    }

    @Override
    public Stance stance() {
        if (mover().has("graze")) {
            return Stance.still("graze");
        }
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > GALLOPS ? "gallop" : "walk");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        brushed.save(tag);
        cried.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        brushed.load(tag);
        cried.load(tag);
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.HORSE_AMBIENT, SoundEvents.HORSE_HURT, SoundEvents.HORSE_DEATH, 1.2f);
    }

    @Override
    protected int deathTicks() {
        return 36;
    }
}
