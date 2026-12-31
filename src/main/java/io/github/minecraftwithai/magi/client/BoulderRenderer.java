package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.tower.Boulder;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.model.data.ModelData;

/** A block that rolls in the air. */
final class BoulderRenderer extends EntityRenderer<Boulder> {
    private static final float DEGREES_A_TICK = 14;

    private final BlockRenderDispatcher blocks;

    BoulderRenderer(EntityRendererProvider.Context context) {
        super(context);
        blocks = context.getBlockRenderDispatcher();
        shadowRadius = 0.5f;
    }

    @Override
    public void render(Boulder boulder, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, boulder.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(boulder.getViewYRot(partialTick)));
        pose.mulPose(Axis.XP.rotationDegrees((boulder.tickCount + partialTick) * DEGREES_A_TICK));
        pose.scale(0.94f, 0.94f, 0.94f);
        pose.translate(-0.5f, -0.5f, -0.5f);
        blocks.renderSingleBlock(Boulder.LOOK.get().defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, null);
        pose.popPose();
        super.render(boulder, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Boulder boulder) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
