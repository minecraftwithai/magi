package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.brew.RuneCircle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Runes on the ground, three blocks wide, turning slowly. */
final class RuneCircleRenderer extends EntityRenderer<RuneCircle> {
    private static final ResourceLocation TEXTURE = Magi.id("textures/entity/witch_circle.png");
    private static final float HALF = 1.5f;
    private static final float OVER_THE_GROUND = 0.02f;

    RuneCircleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(RuneCircle circle, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, OVER_THE_GROUND, 0);
        pose.mulPose(Axis.YP.rotationDegrees(circle.tickCount + partialTick));
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        float strength = circle.strength(partialTick);
        corner(buffer, pose, strength, 0, 0);
        corner(buffer, pose, strength, 0, 1);
        corner(buffer, pose, strength, 1, 1);
        corner(buffer, pose, strength, 1, 0);
        pose.popPose();
        super.render(circle, yaw, partialTick, pose, buffers, light);
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, float strength, float u, float v) {
        buffer.vertex(pose.last().pose(), (u * 2 - 1) * HALF, 0, (v * 2 - 1) * HALF).color(1, 1, 1, strength).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.last().normal(), 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(RuneCircle circle) {
        return TEXTURE;
    }
}
