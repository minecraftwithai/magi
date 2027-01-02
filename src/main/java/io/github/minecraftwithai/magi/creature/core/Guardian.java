package io.github.minecraftwithai.magi.creature.core;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** There is one of them in its place. Its life is shown to who fights with it, and it goes back home afterwards. */
public abstract class Guardian extends Beast {
    private static final int BAR = 48;

    private final ServerBossEvent bar;
    @Nullable
    private BlockPos home;
    /** If its home is a nest of the world, where another one comes. Those from an egg only have where they were born. */
    private boolean nests;

    protected Guardian(EntityType<? extends Guardian> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        bar = new ServerBossEvent(getDisplayName(), color, BossEvent.BossBarOverlay.PROGRESS);
        xpReward = 50;
    }

    /** How far from its home it follows someone. */
    protected double leash() {
        return 40;
    }

    @Nullable
    public BlockPos home() {
        return home;
    }

    /** Its place, made with the world. */
    public void nestsAt(BlockPos nest) {
        home = nest;
        nests = true;
    }

    /** If its home was made for it, and it has no reason to walk around. */
    protected boolean hasNest() {
        return nests;
    }

    /** If another one comes to its nest. */
    protected boolean isFollowed(DamageSource source) {
        return true;
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !dead;
        super.die(source);
        if (first && dead && nests && home != null && level() instanceof ServerLevel level && isFollowed(source)) {
            Homecomings.of(level).expect(getType(), home, level.getGameTime() + Homecomings.AFTER);
        }
    }

    protected boolean isHome(double near) {
        return home == null || home.closerToCenterThan(position(), near);
    }

    @Override
    protected void live(ServerLevel level) {
        if (home == null) {
            home = blockPosition();
        }
        if (tickCount % 20 == 0) {
            if (getTarget() != null && !home.closerToCenterThan(getTarget().position(), leash())) {
                setTarget(null);
            }
            if (getTarget() == null) {
                bar.removeAllPlayers();
                if (getHealth() < getMaxHealth()) {
                    heal(2);
                }
            } else {
                level.getPlayers(player -> player.distanceToSqr(this) < BAR * BAR).forEach(bar::addPlayer);
            }
        }
        bar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bar.removeAllPlayers();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    /** Others are pushed by it, and it stays. */
    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) {
            tag.putLong("Home", home.asLong());
            tag.putBoolean("Nests", nests);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        home = tag.contains("Home") ? BlockPos.of(tag.getLong("Home")) : null;
        nests = tag.getBoolean("Nests");
        if (hasCustomName()) {
            bar.setName(getDisplayName());
        }
    }

    protected class GoHomeGoal extends Goal {
        private final double near;

        public GoHomeGoal(double near) {
            this.near = near;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() == null && !isHome(near);
        }

        @Override
        public boolean canContinueToUse() {
            return getTarget() == null && !isHome(near / 2) && !getNavigation().isDone();
        }

        @Override
        public void start() {
            Vec3 to = home.getCenter();
            getNavigation().moveTo(to.x, home.getY(), to.z, 1);
        }
    }
}
