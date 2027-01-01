package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import io.github.minecraftwithai.magi.creature.core.Way;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Flies from flower to flower. Once a day it gives its dust to who asks with an empty hand; hit one, and all of them get angry. */
public final class OrchidFairy extends Beast {
    private static final Act GIVE = Act.of("give_dust", 44, 30);
    private static final Act ATTACK = Act.of("attack", 18, 9);
    private static final String SIT = "sit";

    private final Daily gave = new Daily("Gave");

    public OrchidFairy(EntityType<? extends OrchidFairy> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.13)
                .add(Attributes.ATTACK_DAMAGE, 3);
    }

    @Override
    protected Way way() {
        return Way.HOVER;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FightGoal<>(this, 1.4, 6, 12, List.of(
                Attack.near(ATTACK, 1, 10, Blows.bite(1, 1)),
                Attack.far(ATTACK, 2, 12, 20, Blows.spit(Spit.Kind.FAIRY, 1, 0.9)))));
        goalSelector.addGoal(4, new SitOnFlowerGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected List<String> colors() {
        return List.of("blue", "gold", "rose");
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && isAlive() && random.nextInt(6) == 0) {
            level().addParticle(isAggressive() ? ParticleTypes.WITCH : ParticleTypes.WAX_OFF, getRandomX(0.8), getRandomY(), getRandomZ(0.8), 0, -0.5, 0);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide && getTarget() == null && !mover().isBusy()) {
            if (gave.isReady(level())) {
                gave.use(level());
                mover().habit("");
                setPersistenceRequired();
                mover().begin(GIVE, player, () -> {
                    BehaviorUtils.throwItem(this, new ItemStack(MagiItems.FAIRY_DUST.get()), player.position());
                    playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.5f);
                });
            } else {
                playSound(SoundEvents.ALLAY_ITEM_TAKEN, 0.6f, 1.6f);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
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
        if (isAggressive()) {
            return Stance.of("angry");
        }
        return mover().has(SIT) ? Stance.of(SIT) : Stance.of(mover().speed() > 0.05f ? "fly" : "idle");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        gave.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        gave.load(tag);
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundEvents.ALLAY_HURT, SoundEvents.ALLAY_DEATH, 1.5f).loud(0.5f);
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    /** It rests over a small flower. */
    private final class SitOnFlowerGoal extends Goal {
        private BlockPos flower;
        private int left;

        SitOnFlowerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        private boolean isFlower(BlockPos pos) {
            return level().getBlockState(pos).is(BlockTags.SMALL_FLOWERS) && level().getBlockState(pos.above()).isAir();
        }

        @Override
        public boolean canUse() {
            if (getTarget() != null || random.nextInt(reducedTickDelay(200)) != 0) {
                return false;
            }
            flower = BlockPos.findClosestMatch(blockPosition(), 8, 5, this::isFlower).orElse(null);
            return flower != null;
        }

        @Override
        public boolean canContinueToUse() {
            return left > 0 && getTarget() == null && hurtTime == 0 && isFlower(flower);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            left = 400 + random.nextInt(400);
            getNavigation().moveTo(flower.getX() + 0.5, flower.getY() + 1, flower.getZ() + 0.5, 1);
        }

        @Override
        public void tick() {
            left--;
            Vec3 seat = Vec3.atBottomCenterOf(flower).add(0, 0.45, 0);
            if (mover().has(SIT)) {
                setDeltaMovement(Vec3.ZERO);
                setPos(seat);
            } else if (position().distanceTo(seat) < 1.2) {
                getNavigation().stop();
                mover().habit(SIT);
            } else if (getNavigation().isDone()) {
                left = 0;
            }
        }

        @Override
        public void stop() {
            mover().habit("");
            getNavigation().stop();
        }
    }
}
