package io.github.minecraftwithai.magi.client.reef;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.reef.ThrownNet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** In the air it is the item; around a creature, its strings, drawn as a sack of the size of what is in it. */
final class NetRenderer extends ThrownItemRenderer<ThrownNet> {
    private static final ResourceLocation MESH = Magi.id("textures/entity/net_mesh.png");
    private static final float LOOSE = 0.2f;
    /** The sack is narrower where it closes. */
    private static final float CLOSED = 0.7f;

    NetRenderer(EntityRendererProvider.Context context) {
        super(context, 1.4f, false);
    }

    @Override
    public void render(ThrownNet net, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Mob mob = net.caught();
        if (mob == null) {
            super.render(net, yaw, partial, pose, buffers, light);
            return;
        }
        Vec3 gap = mob.getPosition(partial).subtract(net.getPosition(partial));
        float half = mob.getBbWidth() / 2 + LOOSE;
        float tall = mob.getBbHeight() + 2 * LOOSE;
        pose.pushPose();
        pose.translate(gap.x, gap.y - LOOSE, gap.z);
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(MESH));
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Direction right = side.getClockWise();
            float top = half * CLOSED;
            corner(buffer, pose, side, right, half, -half, 0, 0, tall, light);
            corner(buffer, pose, side, right, half, half, 0, 2 * half, tall, light);
            corner(buffer, pose, side, right, top, top, tall, half + top, 0, light);
            corner(buffer, pose, side, right, top, -top, tall, half - top, 0, light);
        }
        flat(buffer, pose, half, 0, light);
        flat(buffer, pose, half * CLOSED, tall, light);
        pose.popPose();
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, Direction side, Direction right, float out, float along, float y, float u, float v, int light) {
        vertex(buffer, pose, side.getStepX() * out + right.getStepX() * along, y, side.getStepZ() * out + right.getStepZ() * along, u, v, light);
    }

    private static void flat(VertexConsumer buffer, PoseStack pose, float half, float y, int light) {
        vertex(buffer, pose, -half, y, -half, 0, 0, light);
        vertex(buffer, pose, -half, y, half, 0, 2 * half, light);
        vertex(buffer, pose, half, y, half, 2 * half, 2 * half, light);
        vertex(buffer, pose, half, y, -half, 2 * half, 0, light);
    }

    /** One image of the mesh for each block. */
    private static void vertex(VertexConsumer buffer, PoseStack pose, float x, float y, float z, float u, float v, int light) {
        buffer.vertex(pose.last().pose(), x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.last().normal(), 0, 1, 0).endVertex();
    }
}
