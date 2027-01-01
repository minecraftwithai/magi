package io.github.minecraftwithai.magi.client.body;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.Magi;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * All the shapes and moves of a creature, from {@code assets/magi/creatures}. The files are made by {@code art/to_game.py}
 * from the drawings and the movements.
 */
public final class Body {
    static final String MAIN = "main";
    private static final Map<String, Body> ALL = new HashMap<>();

    private final String name;
    private final Map<String, Shape> shapes = new HashMap<>();
    private final Map<String, Move> moves = new HashMap<>();
    private final Map<String, Optional<ResourceLocation>> images = new HashMap<>();

    private Body(String name, JsonObject json) {
        this.name = name;
        GsonHelper.getAsJsonObject(json, "shapes").entrySet().forEach(shape -> shapes.put(shape.getKey(), new Shape(shape.getValue().getAsJsonObject())));
        GsonHelper.getAsJsonObject(json, "moves").entrySet().forEach(move -> moves.put(move.getKey(), new Move(move.getValue().getAsJsonObject())));
    }

    static Body of(String creature) {
        Body body = ALL.get(creature);
        if (body == null) {
            throw new IllegalStateException("there is no assets/magi/creatures/" + creature + ".json");
        }
        return body;
    }

    public static Set<String> creatures() {
        return Set.copyOf(ALL.keySet());
    }

    /** The names of what it knows how to do. */
    public static Set<String> moves(String creature) {
        return Set.copyOf(of(creature).moves.keySet());
    }

    Shape shape(String shape) {
        return shapes.get(shape);
    }

    /** Some colors have a shape of their own, and so do who wears a saddle and the young ones. */
    String shapeOf(Move move, String color, String form) {
        if (!move.shape.equals(MAIN)) {
            return move.shape;
        }
        return shapes.containsKey(form) ? form : shapes.containsKey(color) ? color : MAIN;
    }

    Move move(String move) {
        Move found = moves.get(move);
        if (found == null) {
            throw new IllegalStateException(name + " has no move " + move);
        }
        return found;
    }

    ResourceLocation image(String color, String shape) {
        return find(color, shape, "").orElseThrow(() -> new IllegalStateException("no image of " + name + " " + color + " " + shape));
    }

    /** What is seen in the dark, if something is. */
    Optional<ResourceLocation> shine(String color, String shape) {
        return find(color, shape, "_emissive");
    }

    private Optional<ResourceLocation> find(String color, String shape, String end) {
        return images.computeIfAbsent(color + "/" + shape + end, key -> {
            String own = color.isEmpty() ? MAIN : color;
            String body = shape.equals(MAIN) || shape.equals(own) ? "" : "_" + shape;
            // The young ones have the same color whatever their parents have.
            return exists(own + body + end).or(() -> exists(own + body).isPresent() ? Optional.empty() : exists(MAIN + body + end));
        });
    }

    private Optional<ResourceLocation> exists(String file) {
        ResourceLocation image = Magi.id("textures/entity/" + name + "/" + file + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(image).map(found -> image);
    }

    /** Reads the files again with the other resources. */
    public static final class Loader extends SimpleJsonResourceReloadListener {
        public Loader() {
            super(new Gson(), "creatures");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            ALL.clear();
            files.forEach((id, json) -> {
                if (id.getNamespace().equals(Magi.ID)) {
                    ALL.put(id.getPath(), new Body(id.getPath(), json.getAsJsonObject()));
                }
            });
            LogUtils.getLogger().info("Magi knows how {} creatures move", ALL.size());
        }
    }
}
