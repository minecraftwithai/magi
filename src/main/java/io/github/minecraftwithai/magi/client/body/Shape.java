package io.github.minecraftwithai.magi.client.body;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The boxes of a body, in parts that turn. A creature may have more than one: calm and angry, with a saddle and without. */
final class Shape {
    /** What is kept of each part in a pose: how it is turned (radians), where it is (blocks) and how large. */
    static final int NUMBERS = 9;
    /** The two sides of a box without thickness are this far from each other, or they would be painted one over the other. */
    private static final float APART = 0.02f;
    private static final int FACE = 4;

    /** From the front of the creature: which corners of the box each face has, from its top left and around it. */
    private static final int[][][] CORNERS = {
            {{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}},
            {{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}},
            {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
            {{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}},
            {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
            {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}}};
    private static final float[][] NORMALS = {{0, 0, -1}, {1, 0, 0}, {0, 0, 1}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}};

    private record Face(float[] corners, float[] normal) {
    }

    private record Part(String name, int parent, List<Face> faces, List<Integer> children) {
    }

    private final List<Part> parts = new ArrayList<>();
    private final Map<String, Integer> places = new HashMap<>();
    private final float[] rest;
    final boolean seeThrough;

    Shape(JsonObject json) {
        seeThrough = GsonHelper.getAsBoolean(json, "see_through", false);
        JsonArray image = GsonHelper.getAsJsonArray(json, "image");
        JsonArray list = GsonHelper.getAsJsonArray(json, "parts");
        rest = new float[list.size() * NUMBERS];
        float[][] pivots = new float[list.size()][];
        for (int i = 0; i < list.size(); i++) {
            JsonObject part = list.get(i).getAsJsonObject();
            String name = GsonHelper.getAsString(part, "name");
            float[] pivot = numbers(part, "pivot");
            int parent = part.has("parent") ? places.get(GsonHelper.getAsString(part, "parent")) : -1;
            float[] from = parent < 0 ? new float[3] : pivots[parent];
            float[] turn = part.has("turn") ? numbers(part, "turn") : new float[3];
            for (int axis = 0; axis < 3; axis++) {
                rest[i * NUMBERS + axis] = turn[axis] * Mth.DEG_TO_RAD;
                rest[i * NUMBERS + 3 + axis] = (pivot[axis] - from[axis]) / 16;
                rest[i * NUMBERS + 6 + axis] = 1;
            }
            List<Face> faces = new ArrayList<>();
            if (part.has("boxes")) {
                for (var box : GsonHelper.getAsJsonArray(part, "boxes")) {
                    addFaces(faces, numbers(box.getAsJsonArray()), pivot, image.get(0).getAsFloat(), image.get(1).getAsFloat());
                }
            }
            pivots[i] = pivot;
            places.put(name, i);
            parts.add(new Part(name, parent, faces, new ArrayList<>()));
            if (parent >= 0) {
                parts.get(parent).children.add(i);
            }
        }
    }

    private static void addFaces(List<Face> faces, float[] box, float[] pivot, float width, float height) {
        boolean[] flat = new boolean[3];
        boolean anyFlat = false;
        for (int axis = 0; axis < 3; axis++) {
            flat[axis] = box[axis + 3] - box[axis] < APART;
            anyFlat |= flat[axis];
        }
        for (int face = 0; face < CORNERS.length; face++) {
            float[] normal = NORMALS[face];
            int axis = normal[0] != 0 ? 0 : normal[1] != 0 ? 1 : 2;
            // Only the two sides of something flat are seen.
            if (anyFlat && !flat[axis]) {
                continue;
            }
            int paint = 6 + face * 4;
            float left = box[paint] / width;
            float top = box[paint + 1] / height;
            float right = box[paint + 2] / width;
            float bottom = box[paint + 3] / height;
            if (left == right || top == bottom) {
                continue;
            }
            float[] corners = new float[FACE * 5];
            for (int corner = 0; corner < FACE; corner++) {
                for (int i = 0; i < 3; i++) {
                    float at = box[CORNERS[face][corner][i] == 1 ? i + 3 : i];
                    corners[corner * 5 + i] = (at + (anyFlat ? normal[i] * APART / 2 : 0) - pivot[i]) / 16;
                }
                corners[corner * 5 + 3] = corner < 2 ? left : right;
                corners[corner * 5 + 4] = corner == 0 || corner == 3 ? top : bottom;
            }
            faces.add(new Face(corners, normal));
        }
    }

    private static float[] numbers(JsonObject json, String name) {
        return numbers(GsonHelper.getAsJsonArray(json, name));
    }

    static float[] numbers(JsonArray list) {
        float[] out = new float[list.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = list.get(i).getAsFloat();
        }
        return out;
    }

    int size() {
        return parts.size();
    }

    String name(int part) {
        return parts.get(part).name;
    }

    /** Where this part is in a pose, or -1 if this body does not have it. */
    int place(String name) {
        return places.getOrDefault(name, -1);
    }

    float[] rest() {
        return rest;
    }

    /** Moves to a part, as it is in the pose. */
    void goTo(PoseStack stack, float[] pose, int part) {
        int parent = parts.get(part).parent;
        if (parent >= 0) {
            goTo(stack, pose, parent);
        }
        enter(stack, pose, part);
    }

    private static void enter(PoseStack stack, float[] pose, int part) {
        int at = part * NUMBERS;
        stack.translate(pose[at + 3], pose[at + 4], pose[at + 5]);
        if (pose[at] != 0 || pose[at + 1] != 0 || pose[at + 2] != 0) {
            stack.mulPose(new Quaternionf().rotationZYX(pose[at + 2], pose[at + 1], pose[at]));
        }
        if (pose[at + 6] != 1 || pose[at + 7] != 1 || pose[at + 8] != 1) {
            stack.scale(pose[at + 6], pose[at + 7], pose[at + 8]);
        }
    }

    void draw(PoseStack stack, VertexConsumer buffer, float[] pose, int light, int overlay, float red, float green, float blue, float alpha) {
        for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i).parent < 0) {
                draw(i, stack, buffer, pose, light, overlay, red, green, blue, alpha);
            }
        }
    }

    /** A part and all that hangs on it. */
    void draw(int index, PoseStack stack, VertexConsumer buffer, float[] pose, int light, int overlay, float red, float green,
                      float blue, float alpha) {
        Part part = parts.get(index);
        // So small that it is not there.
        if (Math.abs(pose[index * NUMBERS + 6]) < 0.02f && Math.abs(pose[index * NUMBERS + 7]) < 0.02f) {
            return;
        }
        stack.pushPose();
        enter(stack, pose, index);
        PoseStack.Pose last = stack.last();
        Vector3f point = new Vector3f();
        for (Face face : part.faces) {
            last.normal().transform(point.set(face.normal)).normalize();
            float x = point.x;
            float y = point.y;
            float z = point.z;
            for (int corner = 0; corner < FACE * 5; corner += 5) {
                float[] at = face.corners;
                last.pose().transformPosition(point.set(at[corner], at[corner + 1], at[corner + 2]));
                buffer.vertex(point.x, point.y, point.z, red, green, blue, alpha, at[corner + 3], at[corner + 4], overlay, light, x, y, z);
            }
        }
        for (int child : part.children) {
            draw(child, stack, buffer, pose, light, overlay, red, green, blue, alpha);
        }
        stack.popPose();
    }
}
