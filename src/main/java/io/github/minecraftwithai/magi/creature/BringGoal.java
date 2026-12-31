package io.github.minecraftwithai.magi.creature;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ForgeEventFactory;

/** Once a day, a raven that trusts someone takes to them a thing that was left on the ground around. */
final class BringGoal extends Goal {
    private static final double AROUND = 24;
    private static final double UP_AND_DOWN = 10;
    /** What is this near the owner was not left behind. */
    private static final double WITH_THE_OWNER = 6;
    private static final double REACH = 1.6;
    private static final double GIVES_AT = 2.5;
    private static final double SPEED = 1.2;
    private static final int LOOKS_EVERY = 40;
    /** It gives up what it cannot reach, and tries again later. */
    private static final int PATIENCE = 400;
    private static final int LATER = 1200;

    private final Raven raven;
    private ItemEntity found;
    private int left;

    BringGoal(Raven raven) {
        this.raven = raven;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private ItemStack carried() {
        return raven.getMainHandItem();
    }

    private boolean free() {
        LivingEntity owner = raven.getOwner();
        return raven.isTame() && !raven.isOrderedToSit() && !raven.isLeashed() && !raven.isPassenger() && owner != null
                && owner.isAlive() && !owner.isSpectator() && raven.distanceToSqr(owner) < 48 * 48;
    }

    @Override
    public boolean canUse() {
        if (!free()) {
            return false;
        }
        if (!carried().isEmpty()) {
            return true;
        }
        if (!raven.mayBring() || raven.getRandom().nextInt(reducedTickDelay(LOOKS_EVERY)) != 0
                || !ForgeEventFactory.getMobGriefingEvent(raven.level(), raven)) {
            return false;
        }
        Entity owner = raven.getOwner();
        found = raven.level().getEntitiesOfClass(ItemEntity.class, raven.getBoundingBox().inflate(AROUND, UP_AND_DOWN, AROUND),
                        item -> item.onGround() && !item.hasPickUpDelay() && item.distanceToSqr(owner) > WITH_THE_OWNER * WITH_THE_OWNER)
                .stream().min(Comparator.comparingDouble(raven::distanceToSqr)).orElse(null);
        return found != null;
    }

    @Override
    public boolean canContinueToUse() {
        return free() && left > 0 && (!carried().isEmpty() || found != null && found.isAlive());
    }

    @Override
    public void start() {
        left = PATIENCE;
    }

    @Override
    public void stop() {
        if (left <= 0 && found != null && found.isAlive()) {
            raven.waitToBring(LATER);
        }
        found = null;
        raven.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        left--;
        boolean carrying = !carried().isEmpty();
        Entity to = carrying ? raven.getOwner() : found;
        if (left % 10 == 0) {
            raven.getNavigation().moveTo(to, SPEED);
        }
        double near = raven.distanceToSqr(to);
        if (!carrying && near < REACH * REACH) {
            raven.take(found, found.getItem().getCount());
            raven.setItemInHand(InteractionHand.MAIN_HAND, found.getItem().copy());
            found.discard();
            left = PATIENCE;
        } else if (carrying && near < GIVES_AT * GIVES_AT) {
            raven.spawnAtLocation(carried().copy());
            raven.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            raven.waitToBring(Raven.DAY);
            left = 0;
        }
    }
}
