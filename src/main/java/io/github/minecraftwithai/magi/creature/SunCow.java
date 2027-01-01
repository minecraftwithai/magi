package io.github.minecraftwithai.magi.creature;

import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.gear.ReinforcedShears;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Lives as the cow of the game, in a long coat that shines by day. Only one pair of shears cuts it, in the light of the sun, and
 * the sun makes it grow again.
 */
public final class SunCow extends Cow {
    public static final int HIDES = 2;
    /** Of sun, until the coat is back. */
    public static final int DAYS = 4;
    private static final int LOOK_UP = 20;
    private static final EntityDataAccessor<Boolean> SHEARED = SynchedEntityData.defineId(SunCow.class, EntityDataSerializers.BOOLEAN);

    private final Daily sun = new Daily("SunDay");
    private int days;

    public SunCow(EntityType<? extends SunCow> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SHEARED, false);
    }

    public boolean isSheared() {
        return entityData.get(SHEARED);
    }

    private boolean isUnderTheSun() {
        return level().isDay() && level().canSeeSky(blockPosition());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof ShearsItem) || isBaby()) {
            return super.mobInteract(player, hand);
        }
        // The server says whether the arm moves.
        if (level().isClientSide) {
            return InteractionResult.CONSUME;
        }
        String problem = !(held.getItem() instanceof ReinforcedShears) ? "shears" : isSheared() ? "sheared" : !isUnderTheSun() ? "sun" : null;
        if (problem != null) {
            player.displayClientMessage(Component.translatable("magi.sun_cow." + problem), true);
            return InteractionResult.CONSUME;
        }
        entityData.set(SHEARED, true);
        days = 0;
        // What is left of today does not count.
        sun.use(level());
        for (int i = 0; i < HIDES; i++) {
            spawnAtLocation(MagiItems.RARE_LEATHER.get(), 1);
        }
        playSound(SoundEvents.SHEEP_SHEAR, 1, 1);
        gameEvent(GameEvent.SHEAR, player);
        held.hurtAndBreak(1, player, who -> who.broadcastBreakEvent(hand));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel world && isSheared() && tickCount % LOOK_UP == 0 && sun.isReady(world) && !world.isRaining()
                && isUnderTheSun()) {
            sun.use(world);
            days++;
            if (days >= DAYS) {
                entityData.set(SHEARED, false);
                world.sendParticles(ParticleTypes.WAX_ON, getX(), getY(0.6), getZ(), 20, 0.6, 0.4, 0.6, 0);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.2f);
            }
        }
    }

    /** The calf is a common one. */
    @Override
    public Cow getBreedOffspring(ServerLevel level, AgeableMob other) {
        return EntityType.COW.create(level);
    }

    /** So the world does not bring young ones either. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData group, @Nullable CompoundTag tag) {
        return super.finalizeSpawn(level, difficulty, reason, group == null ? new AgeableMobGroupData(false) : group, tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Sheared", isSheared());
        tag.putInt("SunDays", days);
        sun.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(SHEARED, tag.getBoolean("Sheared"));
        days = tag.getInt("SunDays");
        sun.load(tag);
    }
}
