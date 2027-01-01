package io.github.minecraftwithai.magi.client.body;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.minecraftwithai.magi.creature.core.Moving;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Draws one creature at a time: each one has its own {@link Performance}. */
final class CreatureModel<T extends Mob & Moving> extends EntityModel<T> {
    /** Where the game puts the feet of its models, which are upside down. */
    private static final float FEET = 1.501f;

    private final String name;
    private final float scale;
    private final Map<T, Performance> performances = new WeakHashMap<>();
    private Body body;
    private Performance now;
    private String color = "";

    CreatureModel(String name, float scale) {
        this.name = name;
        this.scale = scale;
    }

    @Override
    public void setupAnim(T who, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        body = Body.of(name);
        color = who.mover().color();
        now = performances.computeIfAbsent(who, one -> new Performance());
        now.update(who, body, age, scale, headYaw, headPitch);
    }

    private Shape shape() {
        return body.shape(now.shape());
    }

    ResourceLocation image() {
        return body.image(color, now.shape());
    }

    ResourceLocation shine() {
        return body.shine(color, now.shape()).orElse(null);
    }

    RenderType paint(ResourceLocation image) {
        return shape().seeThrough ? RenderType.entityTranslucent(image) : RenderType.entityCutoutNoCull(image);
    }

    @Override
    public void renderToBuffer(PoseStack stack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        stack.pushPose();
        upright(stack);
        shape().draw(stack, buffer, now.pose(), light, overlay, red, green, blue, alpha);
        stack.popPose();
    }

    private static void upright(PoseStack stack) {
        stack.translate(0, FEET, 0);
        stack.scale(-1, -1, 1);
    }

    /** Moves to a part of the body, as it is now. Up is up. */
    boolean goTo(PoseStack stack, String part) {
        int place = shape().place(part);
        if (place < 0) {
            return false;
        }
        upright(stack);
        shape().goTo(stack, now.pose(), place);
        return true;
    }
}
