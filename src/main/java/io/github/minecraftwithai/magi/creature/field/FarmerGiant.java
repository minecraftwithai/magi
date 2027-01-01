package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Waters the crops that it finds, and they grow. Whoever hits it finds out how strong its feet are. */
public final class FarmerGiant extends Beast {
    private static final Act SLAM = Act.of("attack_slam", 38, 19);
    private static final Act STOMP = Act.of("attack_stomp", 34, 19);
    private static final Act WATER = Act.during("water", 72, 20, 56, 6);
    private static final int GARDEN = 2;

    public FarmerGiant(EntityType<? extends FarmerGiant> type, Level level) {
        super(type, level);
        setMaxUpStep(1.5f);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 18)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.2, 0, 12, List.of(
                Attack.near(SLAM, 3, 10, Blows.sweep(1, 3.5, 1.2)),
                Attack.near(STOMP, 2.5, 50, Blows.slam(0.7, 5)))));
        goalSelector.addGoal(4, new WaterGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    private static boolean grows(BlockState state) {
        return state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state);
    }

    private void water(BlockPos crops) {
        ServerLevel level = (ServerLevel) level();
        Vec3 over = crops.getCenter();
        level.sendParticles(ParticleTypes.FALLING_WATER, over.x, over.y + 2, over.z, 25, GARDEN * 0.5, 0.2, GARDEN * 0.5, 0);
        playSound(SoundEvents.WEATHER_RAIN, 0.4f, 1.3f);
        BlockPos one = crops.offset(random.nextIntBetweenInclusive(-GARDEN, GARDEN), 0, random.nextIntBetweenInclusive(-GARDEN, GARDEN));
        BlockState state = level.getBlockState(one);
        if (grows(state)) {
            CropBlock crop = (CropBlock) state.getBlock();
            level.setBlockAndUpdate(one, crop.getStateForAge(crop.getAge(state) + 1));
        }
    }

    @Override
    public Stance stance() {
        return Stance.of(mover().isMoving() ? "walk" : "idle");
    }

    @Override
    protected double drawnBeyond() {
        return 2;
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.VILLAGER_HURT, SoundEvents.VILLAGER_DEATH, 0.45f).loud(1.5f);
    }

    @Override
    protected int deathTicks() {
        return 56;
    }

    private final class WaterGoal extends Goal {
        private static final int OFTEN = 120;
        private BlockPos crops;
        private int left;

        WaterGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (getTarget() != null || random.nextInt(reducedTickDelay(OFTEN)) != 0) {
                return false;
            }
            crops = BlockPos.findClosestMatch(blockPosition(), 12, 4, pos -> grows(level().getBlockState(pos))).orElse(null);
            return crops != null;
        }

        @Override
        public void start() {
            left = 200;
            getNavigation().moveTo(crops.getX() + 0.5, crops.getY(), crops.getZ() + 0.5, 0.8);
        }

        @Override
        public boolean canContinueToUse() {
            return left > 0 && getTarget() == null;
        }

        @Override
        public void tick() {
            left--;
            getLookControl().setLookAt(crops.getCenter());
            if (crops.closerToCenterThan(position(), 4)) {
                left = 0;
                BlockPos there = crops;
                mover().begin(WATER, () -> water(there));
            }
        }
    }
}
