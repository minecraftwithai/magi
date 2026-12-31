package io.github.minecraftwithai.magi.creature;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Flies as the parrot of the game. It loses a feather now and then; who gives it a fruit or something that shines may win
 * its trust, and then it gives one feather a day and brings one thing it found on the ground.
 */
public final class Raven extends Parrot {
    public static final TagKey<Item> TREATS = ItemTags.create(Magi.id("raven_treats"));
    public static final int DAY = 24000;
    /** One treat in so many wins its trust. */
    private static final int TRUST = 3;
    private static final float TREAT_HEALS = 2;

    private int untilFeather;
    private int untilGift;

    public Raven(EntityType<? extends Raven> type, Level level) {
        super(type, level);
        untilFeather = DAY / 2 + random.nextInt(DAY / 2);
        // What it carries is never lost with it.
        setGuaranteedDrop(EquipmentSlot.MAINHAND);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(goal -> goal instanceof LandOnOwnersShoulderGoal);
        goalSelector.addGoal(1, new BringGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive()) {
            if (--untilFeather <= 0) {
                spawnAtLocation(MagiItems.RAVEN_FEATHER.get());
                untilFeather = isTame() ? DAY : DAY / 2 + random.nextInt(DAY / 2);
            }
            if (untilGift > 0) {
                untilGift--;
            }
        }
    }

    boolean mayBring() {
        return untilGift == 0;
    }

    void waitToBring(int ticks) {
        untilGift = ticks;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(TREATS) && (!isTame() || getHealth() < getMaxHealth())) {
            if (!level().isClientSide) {
                take(player, held);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame() && isOwnedBy(player) && !isFlying()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void take(Player player, ItemStack treat) {
        if (!player.getAbilities().instabuild) {
            treat.shrink(1);
        }
        playSound(SoundEvents.PARROT_EAT, 1, getVoicePitch());
        if (isTame()) {
            heal(TREAT_HEALS);
        } else if (random.nextInt(TRUST) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
            tame(player);
            level().broadcastEntityEvent(this, (byte) 7);
        } else {
            level().broadcastEntityEvent(this, (byte) 6);
        }
    }

    /** Deeper than the parrot, whose voice it borrows. */
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.55f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("UntilFeather", untilFeather);
        tag.putInt("UntilGift", untilGift);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("UntilFeather")) {
            untilFeather = tag.getInt("UntilFeather");
        }
        untilGift = tag.getInt("UntilGift");
    }

    public static boolean canSpawn(EntityType<Raven> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.PARROTS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }
}
