package io.github.minecraftwithai.magi.client.body;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.Magi;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Something in 3D that someone wears, holds or throws, from {@code assets/magi/pieces}. The files are made by
 * {@code art/gear_to_game.py}. One shape may have images of more than one color, in {@code textures/piece}.
 */
public final class Piece {
    private static final Map<String, Piece> ALL = new HashMap<>();

    private final Shape shape;
    private final Map<String, Optional<ResourceLocation>> shines = new HashMap<>();

    private Piece(Shape shape) {
        this.shape = shape;
    }

    public static Piece of(String name) {
        Piece piece = ALL.get(name);
        if (piece == null) {
            throw new IllegalStateException("there is no assets/magi/pieces/" + name + ".json");
        }
        return piece;
    }

    public static Set<String> names() {
        return Set.copyOf(ALL.keySet());
    }

    /** With its pixels up, as it was drawn. */
    public void draw(PoseStack pose, MultiBufferSource buffers, String image, int light, int overlay, boolean foil) {
        paint(buffers, image, light, foil, (buffer, glow) -> shape.draw(pose, buffer, shape.rest(), glow, overlay, 1, 1, 1, 1));
    }

    /** One part, with the game already where the part turns, and its pixels down, as in the models of the game. */
    public void drawOn(String part, boolean mirrored, PoseStack pose, MultiBufferSource buffers, String image, int light, boolean foil) {
        int index = shape.place(part);
        if (index < 0) {
            throw new IllegalStateException("there is no part " + part + " for " + image);
        }
        pose.pushPose();
        pose.scale(mirrored ? 1 : -1, -1, 1);
        float[] rest = shape.rest();
        int at = index * Shape.NUMBERS + 3;
        pose.translate(-rest[at], -rest[at + 1], -rest[at + 2]);
        paint(buffers, image, light, foil, (buffer, glow) -> shape.draw(index, pose, buffer, rest, glow, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1));
        pose.popPose();
    }

    private interface Brush {
        void paint(VertexConsumer buffer, int light);
    }

    private void paint(MultiBufferSource buffers, String image, int light, boolean foil, Brush brush) {
        ResourceLocation file = Magi.id("textures/piece/" + image + ".png");
        RenderType type = shape.seeThrough ? RenderType.entityTranslucent(file) : RenderType.entityCutoutNoCull(file);
        brush.paint(ItemRenderer.getFoilBufferDirect(buffers, type, false, foil), light);
        shines.computeIfAbsent(image, Piece::shine).ifPresent(shine ->
                brush.paint(buffers.getBuffer(RenderType.entityTranslucentEmissive(shine)), LightTexture.FULL_BRIGHT));
    }

    private static Optional<ResourceLocation> shine(String image) {
        ResourceLocation file = Magi.id("textures/piece/" + image + "_emissive.png");
        return Minecraft.getInstance().getResourceManager().getResource(file).map(found -> file);
    }

    /** Reads the files again with the other resources. */
    public static final class Loader extends SimpleJsonResourceReloadListener {
        public Loader() {
            super(new Gson(), "pieces");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            ALL.clear();
            files.forEach((id, json) -> {
                if (id.getNamespace().equals(Magi.ID)) {
                    ALL.put(id.getPath(), new Piece(new Shape(json.getAsJsonObject())));
                }
            });
            LogUtils.getLogger().info("Magi has {} pieces", ALL.size());
        }
    }
}
