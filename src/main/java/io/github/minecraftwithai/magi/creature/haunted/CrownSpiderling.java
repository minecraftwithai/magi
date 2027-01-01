package io.github.minecraftwithai.magi.creature.haunted;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** One of the brood of the den, or one that a scepter called and that serves who has it for a while. */
public final class CrownSpiderling extends Beast implements Enemy, OwnableEntity {
    private static final double GUARDS = 12;
    private static final Act LEAP = Act.during("spiderling_leap", 20, 7, 16, 9);

    private UUID owner;
    private int stays;

    public CrownSpiderling(EntityType<? extends CrownSpiderling> type, Level level) {
        super(type, level);
        xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 2);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.2, 0, 12, List.of(Attack.near(LEAP, 2.5, 10, this::leap))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.hunts(this, one -> owner == null);
        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Mob.class, 5, true, false, this::isAfterOwner));
    }

    /** For so many ticks. It leaves nothing behind. */
    public void serve(Player player, int ticks) {
        owner = player.getUUID();
        stays = ticks;
        xpReward = 0;
        setPersistenceRequired();
    }

    @Override
    public UUID getOwnerUUID() {
        return owner;
    }

    /** Who the owner fights, and who is hostile near. */
    private boolean isAfterOwner(LivingEntity one) {
        LivingEntity master = getOwner();
        return master != null && !isAlliedTo(one) && (one == master.getLastHurtMob() || one == master.getLastHurtByMob()
                || one instanceof Mob mob && mob.getTarget() == master || one instanceof Enemy && !(one instanceof NeutralMob)
                && one.distanceTo(master) < GUARDS);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (owner == null) {
            return;
        }
        LivingEntity master = getOwner();
        if (--stays <= 0) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 10, 0.3, 0.2, 0.3, 0.02);
            discard();
        } else if (getTarget() == null && tickCount % 10 == 0 && master != null && distanceTo(master) > 4) {
            getNavigation().moveTo(master, 1.2);
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return owner == null && super.shouldDropLoot();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putInt("Stays", stays);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            owner = tag.getUUID("Owner");
            stays = tag.getInt("Stays");
            xpReward = 0;
        }
    }

    private void leap(Mob me, LivingEntity target) {
        if (mover().ticks() == LEAP.from()) {
            Vec3 way = target.position().subtract(position()).multiply(1, 0, 1);
            setDeltaMovement(way.normalize().scale(Math.min(0.6, way.length() * 0.25)).add(0, 0.25, 0));
        } else {
            Blows.bite(1, 1).land(me, target);
        }
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        if (owner == null) {
            return super.isAlliedTo(other) || other instanceof CrownSpider;
        }
        LivingEntity master = getOwner();
        return super.isAlliedTo(other) || owner.equals(other.getUUID()) || other instanceof OwnableEntity one && owner.equals(one.getOwnerUUID())
                || master != null && master.isAlliedTo(other);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 slower) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, slower);
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    public boolean showsPain() {
        return false;
    }

    @Override
    public String deathMove() {
        return "spiderling_death";
    }

    @Override
    public Stance stance() {
        return mover().isMoving() ? Stance.still("spiderling_walk") : Stance.before("spiderling_walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.SPIDER_AMBIENT, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH, 1.7f).loud(0.5f);
    }

    @Override
    protected int deathTicks() {
        return 20;
    }
}
