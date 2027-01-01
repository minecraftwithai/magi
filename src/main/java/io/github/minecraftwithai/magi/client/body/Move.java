package io.github.minecraftwithai.magi.client.body;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;

/** How the parts of a shape move: straight lines between the moments of each part. */
final class Move {
    private static final String[] KINDS = {"rotation", "position", "scale"};

    /** One kind of movement of one part. The moments go in order; the values, three by three. */
    private record Track(String part, int kind, float[] moments, float[] values) {
    }

    final String shape;
    final float length;
    final boolean loop;
    /** Blocks a second at which its feet do not slide, or 0. */
    final float pace;
    private final List<Track> tracks = new ArrayList<>();

    Move(JsonObject json) {
        shape = GsonHelper.getAsString(json, "shape", Body.MAIN);
        length = GsonHelper.getAsFloat(json, "length");
        loop = GsonHelper.getAsBoolean(json, "loop", false);
        pace = GsonHelper.getAsFloat(json, "pace", 0);
        GsonHelper.getAsJsonObject(json, "parts").entrySet().forEach(part -> {
            for (int kind = 0; kind < KINDS.length; kind++) {
                JsonObject moves = part.getValue().getAsJsonObject();
                if (moves.has(KINDS[kind])) {
                    float[] numbers = Shape.numbers(moves.getAsJsonArray(KINDS[kind]));
                    float[] moments = new float[numbers.length / 4];
                    float[] values = new float[moments.length * 3];
                    for (int i = 0; i < moments.length; i++) {
                        moments[i] = numbers[i * 4];
                        for (int axis = 0; axis < 3; axis++) {
                            values[i * 3 + axis] = numbers[i * 4 + 1 + axis] * (kind == 0 ? Mth.DEG_TO_RAD : kind == 1 ? 1 / 16f : 1);
                        }
                    }
                    tracks.add(new Track(part.getKey(), kind, moments, values));
                }
            }
        });
    }

    /** Writes in {@code pose}, which is of the shape {@code body}, how it is so many seconds after the beginning. */
    void pose(Shape body, float[] pose, float seconds) {
        System.arraycopy(body.rest(), 0, pose, 0, body.rest().length);
        float time = loop ? Mth.positiveModulo(seconds, length) : Mth.clamp(seconds, 0, length);
        for (Track track : tracks) {
            int part = body.place(track.part);
            if (part < 0) {
                continue;
            }
            float[] moments = track.moments;
            int next = 0;
            while (next < moments.length && moments[next] <= time) {
                next++;
            }
            int from = Math.max(0, next - 1);
            int to = Math.min(next, moments.length - 1);
            float between = from == to ? 0 : (time - moments[from]) / (moments[to] - moments[from]);
            int at = part * Shape.NUMBERS + track.kind * 3;
            for (int axis = 0; axis < 3; axis++) {
                float value = Mth.lerp(between, track.values[from * 3 + axis], track.values[to * 3 + axis]);
                pose[at + axis] = track.kind == 2 ? value : pose[at + axis] + value;
            }
        }
    }
}
