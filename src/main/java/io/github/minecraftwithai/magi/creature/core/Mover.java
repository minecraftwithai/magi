package io.github.minecraftwithai.magi.creature.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

/** What a creature is doing, the same in the server and in the client. */
public final class Mover {
    /** What the client is told: the act and its number, the habit, and the color. */
    public record Keys(EntityDataAccessor<String> act, EntityDataAccessor<String> habit, EntityDataAccessor<String> color) {
    }

    private static final float MOVING = 0.012f;
    private static final int TURN = 14;
    private static final double UNDER = 0.06;

    private final Mob mob;
    private final Keys keys;
    @Nullable
    private Act act;
    private Runnable effect = () -> { };
    @Nullable
    private Entity facing;
    private int serial;
    private int ticks;
    private int dying;
    private float speed;

    Mover(Mob mob, Keys keys) {
        this.mob = mob;
        this.keys = keys;
    }

    static void define(SynchedEntityData data, Keys keys) {
        data.define(keys.act, "0:");
        data.define(keys.habit, "");
        data.define(keys.color, "");
    }

    private SynchedEntityData data() {
        return mob.getEntityData();
    }

    // ------------------------------------------------------------------ an act

    /** It does nothing else until the end of it. */
    public void begin(Act act, Runnable effect) {
        begin(act, null, effect);
    }

    /** The same, looking at someone until the moment that matters. */
    public void begin(Act act, @Nullable Entity facing, Runnable effect) {
        this.act = act;
        this.effect = effect;
        this.facing = facing;
        ticks = 0;
        serial++;
        mob.getNavigation().stop();
        data().set(keys.act, serial + ":" + act.move());
    }

    public void stop() {
        act = null;
        facing = null;
        data().set(keys.act, serial + ":");
    }

    @Nullable
    public Act act() {
        return act;
    }

    public boolean isBusy() {
        return act != null;
    }

    public boolean isDoing(Act other) {
        return act != null && act.move().equals(other.move());
    }

    /** Ticks since the act began. */
    public int ticks() {
        return ticks;
    }

    /** Another number for each act, also when it is the same twice in a row. */
    public int serial() {
        return serial;
    }

    void changed(EntityDataAccessor<?> key) {
        if (keys.act.equals(key) && mob.level().isClientSide) {
            String now = data().get(keys.act);
            int cut = now.indexOf(':');
            serial = Integer.parseInt(now.substring(0, cut));
            String move = now.substring(cut + 1);
            act = move.isEmpty() ? null : Act.of(move, 0, 0);
            ticks = 0;
        }
    }

    void tick() {
        float moved = (float) Math.hypot(mob.getX() - mob.xo, mob.getZ() - mob.zo);
        if (!mob.onGround()) {
            moved = (float) Math.hypot(moved, mob.getY() - mob.yo);
        }
        speed = Mth.lerp(0.35f, speed, moved);
        if (act == null) {
            return;
        }
        ticks++;
        if (mob.level().isClientSide) {
            return;
        }
        Act now = act;
        if (facing != null && facing.isAlive() && ticks <= now.to()) {
            face(facing);
        }
        if (now.matters(ticks)) {
            effect.run();
        }
        if (act == now && ticks >= now.ticks()) {
            stop();
        }
    }

    public void face(Entity who) {
        float wanted = (float) (Mth.atan2(who.getZ() - mob.getZ(), who.getX() - mob.getX()) * Mth.RAD_TO_DEG) - 90;
        turnTo(Mth.approachDegrees(mob.getYRot(), wanted, TURN));
    }

    public void turnTo(float yaw) {
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
    }

    // ------------------------------------------------------------------ how it is

    /** Blocks in the last ticks. */
    public float speed() {
        return speed;
    }

    public boolean isMoving() {
        return speed > MOVING;
    }

    /** The client only hears about the ground from who has moved, so it also looks under it. */
    public boolean isInTheAir() {
        return !mob.onGround() && !mob.isInWater() && mob.level().noCollision(mob, mob.getBoundingBox().move(0, -UNDER, 0));
    }

    /** What it goes on doing, as sleeping; empty if nothing. */
    public String habit() {
        return data().get(keys.habit);
    }

    public boolean has(String habit) {
        return habit().equals(habit);
    }

    public void habit(String habit) {
        data().set(keys.habit, habit);
    }

    /** Empty for the most common one. */
    public String color() {
        return data().get(keys.color);
    }

    public void color(String color) {
        data().set(keys.color, color);
    }

    // ------------------------------------------------------------------ the end

    public boolean isDying() {
        return mob.isDeadOrDying();
    }

    public int dyingTicks() {
        return dying;
    }

    /** In place of the one of the game, which would lay it on its side in one second. */
    void die(int length) {
        if (dying == 0 && !mob.level().isClientSide && isBusy()) {
            stop();
        }
        dying++;
        if (dying >= length && !mob.level().isClientSide && !mob.isRemoved()) {
            mob.level().broadcastEntityEvent(mob, (byte) 60);
            mob.remove(Entity.RemovalReason.KILLED);
        }
    }

    public void save(CompoundTag tag) {
        tag.putString("Color", color());
    }

    public void load(CompoundTag tag) {
        color(tag.getString("Color"));
    }
}
