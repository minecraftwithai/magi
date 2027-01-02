package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

/** A creature inside a frame, as large as it may be there: the size comes from what is drawn, and not from the box where it is hit. */
final class Portrait {
    /** From its right side and a little from above. */
    private static final float TURN = 35;
    private static final float TILT = -12;
    /** In front of the page. */
    private static final int DEPTH = 150;
    /** For what moves. */
    private static final float ROOM = 1.08f;

    private final LivingEntity who;
    private final Measure size = new Measure();

    Portrait(LivingEntity who) {
        this.who = who;
        who.yBodyRot = who.yBodyRotO = who.yHeadRot = who.yHeadRotO = 180;
        who.setYRot(180);
        render(new PoseStack(), type -> size);
    }

    /** It breathes and blinks there. */
    void tick() {
        who.tickCount++;
    }

    void draw(GuiGraphics graphics, Rect frame) {
        float scale = Math.min(frame.width() / size.width(), frame.height() / size.height()) / ROOM;
        graphics.enableScissor(frame.x(), frame.y(), frame.x() + frame.width(), frame.y() + frame.height());
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(frame.x() + frame.width() / 2f - size.middleX() * scale, frame.y() + frame.height() / 2f - size.middleY() * scale, DEPTH);
        pose.mulPoseMatrix(new Matrix4f().scaling(scale, scale, -scale));
        Lighting.setupForEntityInInventory();
        render(pose, graphics.bufferSource());
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
        graphics.disableScissor();
    }

    @SuppressWarnings("deprecation")
    private void render(PoseStack pose, MultiBufferSource buffers) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(TILT));
        pose.mulPose(Axis.YP.rotationDegrees(TURN));
        dispatcher.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> dispatcher.render(who, 0, 0, 0, 0, 1, pose, buffers, LightTexture.FULL_BRIGHT));
        dispatcher.setRenderShadow(true);
        pose.popPose();
    }

    /** Draws nothing, and remembers how far the corners go. */
    private static final class Measure implements VertexConsumer {
        private double left = Double.MAX_VALUE;
        private double top = Double.MAX_VALUE;
        private double right = -Double.MAX_VALUE;
        private double bottom = -Double.MAX_VALUE;

        float width() {
            return (float) Math.max(0.1, right - left);
        }

        float height() {
            return (float) Math.max(0.1, bottom - top);
        }

        float middleX() {
            return (float) (left + right) / 2;
        }

        float middleY() {
            return (float) (top + bottom) / 2;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            left = Math.min(left, x);
            right = Math.max(right, x);
            top = Math.min(top, y);
            bottom = Math.max(bottom, y);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
