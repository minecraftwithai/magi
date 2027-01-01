package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

/** Where a creature goes, and how. */
@SuppressWarnings("deprecation")
public enum Way {
    GROUND,
    /** Comes down when it stops. */
    WINGS,
    /** Never touches the ground. */
    HOVER,
    /** Through walls. */
    DRIFT,
    WATER,
    /** Walks on the land and under the water. */
    SHORE,
    /** Walks on the land and swims in lava. */
    LAVA;

    /** Of what it is in, it loses this much of its speed in each tick. */
    private static final double AIR_KEEPS = 0.91;
    private static final double WATER_KEEPS = 0.9;

    public boolean flies() {
        return this == WINGS || this == HOVER || this == DRIFT;
    }

    PathNavigation navigation(Mob mob, Level level) {
        return switch (this) {
            case GROUND -> new GroundPathNavigation(mob, level);
            case WINGS, HOVER -> {
                FlyingPathNavigation air = new FlyingPathNavigation(mob, level);
                air.setCanFloat(true);
                yield air;
            }
            case DRIFT -> new Straight(mob, level);
            case WATER -> new WaterBoundPathNavigation(mob, level);
            case SHORE -> new AmphibiousPathNavigation(mob, level);
            case LAVA -> new OverLava(mob, level);
        };
    }

    /** Null if it is the one every creature has. */
    MoveControl control(Mob mob) {
        return switch (this) {
            case WINGS -> new FlyingMoveControl(mob, 20, false);
            case HOVER -> new FlyingMoveControl(mob, 20, true);
            case DRIFT -> new Drift(mob);
            case WATER -> new SmoothSwimmingMoveControl(mob, 85, 10, 0.02f, 0.1f, true);
            default -> null;
        };
    }

    void prepare(Mob mob) {
        switch (this) {
            case WATER -> mob.setPathfindingMalus(BlockPathTypes.WATER, 0);
            case SHORE -> {
                mob.setPathfindingMalus(BlockPathTypes.WATER, 0);
                mob.setMaxUpStep(1);
            }
            case LAVA -> {
                mob.setPathfindingMalus(BlockPathTypes.LAVA, 0);
                mob.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0);
                mob.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0);
                mob.setPathfindingMalus(BlockPathTypes.WATER, -1);
            }
            case WINGS, HOVER -> {
                mob.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, -1);
                mob.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1);
            }
            default -> { }
        }
    }

    /** True if it went by its own means, and not as the game does it. */
    boolean travel(Mob mob, Vec3 to) {
        if (!mob.isControlledByLocalInstance()) {
            return false;
        }
        switch (this) {
            case HOVER, DRIFT -> go(mob, mob.getSpeed(), to, AIR_KEEPS);
            case WINGS -> {
                if (mob.onGround() || !mob.isNoGravity() || mob.isVehicle()) {
                    return false;
                }
                go(mob, mob.getSpeed(), to, AIR_KEEPS);
            }
            case WATER -> {
                if (!mob.isInWater()) {
                    return false;
                }
                go(mob, mob.getSpeed(), to, WATER_KEEPS);
            }
            case SHORE -> {
                if (!mob.isInWater()) {
                    return false;
                }
                go(mob, mob.getSpeed() * 0.3f, to, 0.7);
                mob.setDeltaMovement(mob.getDeltaMovement().add(0, -0.03, 0));
            }
            default -> {
                return false;
            }
        }
        mob.calculateEntityAnimation(false);
        return true;
    }

    private static void go(Mob mob, float speed, Vec3 to, double keeps) {
        mob.moveRelative(speed, to);
        mob.move(MoverType.SELF, mob.getDeltaMovement());
        mob.setDeltaMovement(mob.getDeltaMovement().scale(keeps));
    }

    /** Swims in lava as in water: it stays on top of it. */
    static void floats(Mob mob) {
        if (mob.isInLava()) {
            Vec3 now = mob.getDeltaMovement();
            boolean deep = mob.getFluidHeight(FluidTags.LAVA) > mob.getBbHeight() * 0.45;
            mob.setDeltaMovement(now.x, Mth.clamp(now.y + (deep ? 0.08 : 0), -0.1, 0.12), now.z);
        }
    }

    /** No path: it goes straight to where it wants to be. */
    private static final class Straight extends PathNavigation {
        private boolean going;

        Straight(Mob mob, Level level) {
            super(mob, level);
        }

        @Override
        protected PathFinder createPathFinder(int range) {
            nodeEvaluator = new WalkNodeEvaluator();
            return new PathFinder(nodeEvaluator, range);
        }

        @Override
        public boolean moveTo(double x, double y, double z, double speed) {
            mob.getMoveControl().setWantedPosition(x, y, z, speed);
            going = true;
            return true;
        }

        @Override
        public boolean moveTo(Entity who, double speed) {
            return moveTo(who.getX(), who.getY() + who.getBbHeight() * 0.3, who.getZ(), speed);
        }

        @Override
        public boolean isDone() {
            return !going || !mob.getMoveControl().hasWanted();
        }

        @Override
        public void stop() {
            going = false;
            mob.getMoveControl().setWantedPosition(mob.getX(), mob.getY(), mob.getZ(), 0);
        }

        @Override
        public void tick() {
        }

        @Override
        protected Vec3 getTempMobPos() {
            return mob.position();
        }

        @Override
        protected boolean canUpdatePath() {
            return true;
        }

        @Override
        public boolean isStableDestination(BlockPos pos) {
            return true;
        }
    }

    private static final class Drift extends MoveControl {
        Drift(Mob mob) {
            super(mob);
        }

        @Override
        public void tick() {
            if (operation != Operation.MOVE_TO) {
                return;
            }
            Vec3 way = new Vec3(wantedX - mob.getX(), wantedY - mob.getY(), wantedZ - mob.getZ());
            double far = way.length();
            if (far < 0.6) {
                operation = Operation.WAIT;
                mob.setDeltaMovement(mob.getDeltaMovement().scale(0.5));
                return;
            }
            double push = speedModifier * mob.getAttributeValue(Attributes.FLYING_SPEED) * 0.1;
            mob.setDeltaMovement(mob.getDeltaMovement().add(way.scale(push / far)));
            float yaw = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90;
            mob.setYRot(rotlerp(mob.getYRot(), yaw, 12));
            mob.yBodyRot = mob.getYRot();
        }
    }

    private static final class OverLava extends GroundPathNavigation {
        OverLava(Mob mob, Level level) {
            super(mob, level);
        }

        @Override
        protected boolean hasValidPathType(BlockPathTypes type) {
            return type == BlockPathTypes.LAVA || type == BlockPathTypes.DAMAGE_FIRE || type == BlockPathTypes.DANGER_FIRE
                    || super.hasValidPathType(type);
        }

        @Override
        public boolean isStableDestination(BlockPos pos) {
            return level.getFluidState(pos).is(FluidTags.LAVA) || super.isStableDestination(pos);
        }
    }
}
