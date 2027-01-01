package io.github.minecraftwithai.magi.client.body;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Moving;
import io.github.minecraftwithai.magi.creature.core.Stance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** What one creature is doing now. One move gives way to the next one little by little. */
final class Performance {
    private static final float SECONDS_TO_CHANGE = 0.18f;
    private static final float SLOWEST = 0.5f;
    private static final float FASTEST = 1.9f;
    private static final float HURT_TICKS = 10;
    private static final String HURT = "hurt";

    private static final class Playing {
        final Move move;
        final String shape;
        final int serial;
        float seconds;
        float weight;

        Playing(Move move, String shape, int serial) {
            this.move = move;
            this.shape = shape;
            this.serial = serial;
        }
    }

    private final List<Playing> playing = new ArrayList<>();
    private float last = Float.NaN;
    private float looking = 1;
    private String shape = Body.MAIN;
    private float[] pose = new float[0];

    String shape() {
        return shape;
    }

    float[] pose() {
        return pose;
    }

    <T extends Mob & Moving> void update(T who, Body body, float age, float scale, float headYaw, float headPitch) {
        float partialTick = age - who.tickCount;
        // While the game waits, no time goes by.
        float seconds = Float.isNaN(last) || age < last ? 0 : Math.min((age - last) / 20, 0.25f);
        last = age;

        String name;
        int serial = 0;
        float at = -1;
        boolean looks = false;
        float rate = 1;
        Act act = who.mover().act();
        Stance stance = who.stance();
        if (who.mover().isDying()) {
            name = who.deathMove();
            at = (who.mover().dyingTicks() + partialTick) / 20;
        } else if (act != null) {
            name = act.move();
            serial = who.mover().serial();
            at = (who.mover().ticks() + partialTick) / 20;
        } else if (who.hurtTime > 0 && who.showsPain()) {
            name = HURT;
            at = (HURT_TICKS - who.hurtTime + partialTick) / 20;
        } else {
            name = stance.move();
            looks = stance.looks();
        }
        Move move = body.move(name);
        String wanted = body.shapeOf(move, who.mover().color(), who.form());
        if (at < 0 && move.pace > 0 && stance.rate() > 0) {
            rate = Mth.clamp(who.mover().speed() * 20 / (move.pace * scale), SLOWEST, FASTEST);
        } else if (at < 0) {
            rate = stance.rate();
        }
        Playing now = playing.isEmpty() ? null : playing.get(playing.size() - 1);
        if (now == null || now.move != move || now.serial != serial || !now.shape.equals(wanted)) {
            now = new Playing(move, wanted, serial);
            now.weight = playing.isEmpty() ? 1 : 0;
            playing.add(now);
        }
        for (Playing one : playing) {
            one.seconds += seconds * (one == now ? rate : 1);
        }
        if (at >= 0) {
            now.seconds = at;
        }
        now.weight = Math.min(1, now.weight + seconds / SECONDS_TO_CHANGE);
        for (int i = playing.size() - 1; i >= 0; i--) {
            if (playing.get(i).weight >= 1) {
                playing.subList(0, i).clear();
                break;
            }
        }
        shape = now.shape;
        mix(body);
        looking = Mth.approach(looking, looks ? 1 : 0, seconds / SECONDS_TO_CHANGE);
        if (looking > 0) {
            look(body.shape(shape), headYaw * looking, headPitch * looking);
        }
    }

    private void mix(Body body) {
        Shape own = body.shape(shape);
        pose = new float[own.size() * Shape.NUMBERS];
        boolean first = true;
        for (Playing one : playing) {
            Shape its = body.shape(one.shape);
            float[] posed = new float[its.size() * Shape.NUMBERS];
            one.move.pose(its, posed, one.seconds);
            for (int part = 0; part < own.size(); part++) {
                int there = its == own ? part : its.place(own.name(part));
                for (int i = 0; i < Shape.NUMBERS; i++) {
                    int to = part * Shape.NUMBERS + i;
                    float value = there < 0 ? own.rest()[to] : posed[there * Shape.NUMBERS + i];
                    pose[to] = first ? value : Mth.lerp(one.weight, pose[to], value);
                }
            }
            first = false;
        }
    }

    /** The head turns to what it sees, and the neck helps it. */
    private void look(Shape body, float yaw, float pitch) {
        int necks = 0;
        for (int part = 0; part < body.size(); part++) {
            necks += isNeck(body.name(part)) ? 1 : 0;
        }
        float share = necks == 0 ? 0 : 0.5f / necks;
        for (int part = 0; part < body.size(); part++) {
            float mine = body.name(part).equals("head") ? necks == 0 ? 1 : 0.5f : isNeck(body.name(part)) ? share : 0;
            if (mine > 0) {
                pose[part * Shape.NUMBERS] -= Mth.clamp(pitch, -60, 60) * Mth.DEG_TO_RAD * mine;
                pose[part * Shape.NUMBERS + 1] -= Mth.clamp(yaw, -60, 60) * Mth.DEG_TO_RAD * mine;
            }
        }
    }

    private static boolean isNeck(String part) {
        return part.startsWith("neck") && part.chars().skip(4).allMatch(c -> c == '_' || Character.isDigit(c));
    }
}
