package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraftforge.event.ForgeEventFactory;

/** Steals the food of the chests, and runs when it has little life. What it stole falls with it. */
public final class FieldGoblin extends Beast implements Enemy {
    private static final Act HIT = Act.of("attack", 16, 9);
    private static final Act STEAL = Act.of("steal", 36, 25);
    private static final int HANDFUL = 4;
    private static final float AFRAID = 0.35f;
    private static final float RUNS = 0.15f;

    private ItemStack stolen = ItemStack.EMPTY;

    public FieldGoblin(EntityType<? extends FieldGoblin> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 3);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5) {
            @Override
            protected boolean shouldPanic() {
                return isAfraid() && (getTarget() != null || super.shouldPanic());
            }
        });
        goalSelector.addGoal(2, new FightGoal<>(this, 1.15, 0, 10, List.of(Attack.near(HIT, 1.2, 8, Blows.bite(1, 1.2)))));
        goalSelector.addGoal(3, new StealGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    private boolean isAfraid() {
        return getHealth() < getMaxHealth() * AFRAID;
    }

    public ItemStack stolen() {
        return stolen;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean byPlayer) {
        super.dropCustomDeathLoot(source, looting, byPlayer);
        spawnAtLocation(stolen);
        stolen = ItemStack.EMPTY;
    }

    /** Who has something to lose does not go away. */
    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || !stolen.isEmpty();
    }

    @Override
    public Stance stance() {
        if (!mover().isMoving()) {
            return Stance.of("idle");
        }
        return Stance.of(mover().speed() > RUNS ? "flee" : isAggressive() ? "sneak" : "walk");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Stolen", stolen.save(new CompoundTag()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        stolen = ItemStack.of(tag.getCompound("Stolen"));
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.VILLAGER_AMBIENT, SoundEvents.VILLAGER_HURT, SoundEvents.VILLAGER_DEATH, 1.6f).loud(0.7f);
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    private final class StealGoal extends MoveToBlockGoal {
        private boolean done;

        StealGoal() {
            super(FieldGoblin.this, 1, 12, 3);
        }

        @Override
        public boolean canUse() {
            return stolen.isEmpty() && getTarget() == null && ForgeEventFactory.getMobGriefingEvent(level(), FieldGoblin.this) && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !done && getTarget() == null && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            done = false;
        }

        @Override
        public double acceptedDistance() {
            return 1.8;
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            // The chests of the structures still keep their surprise.
            return level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest && !chest.saveWithoutMetadata().contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG) &&
                     food(chest) >= 0;
        }

        private int food(Container chest) {
            for (int i = 0; i < chest.getContainerSize(); i++) {
                if (chest.getItem(i).isEdible()) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        public void tick() {
            super.tick();
            getLookControl().setLookAt(blockPos.getCenter());
            if (isReachedTarget() && !mover().isBusy()) {
                done = true;
                BlockPos from = blockPos;
                playSound(SoundEvents.CHEST_OPEN, 0.5f, 1.2f);
                mover().begin(STEAL, () -> {
                    if (level().getBlockEntity(from) instanceof Container chest && food(chest) >= 0) {
                        stolen = chest.removeItem(food(chest), HANDFUL);
                        chest.setChanged();
                        playSound(SoundEvents.CHEST_CLOSE, 0.5f, 1.2f);
                    }
                });
            }
        }
    }
}
