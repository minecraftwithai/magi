package io.github.minecraftwithai.magi.client.haunted;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.haunted.CrackedBellBlock;
import io.github.minecraftwithai.magi.haunted.CrackedBellEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** The posts and the bar are of the block, and only the bell is drawn here. */
final class CrackedBellRenderer implements BlockEntityRenderer<CrackedBellEntity> {
    static final ResourceLocation BODY = Magi.id("block/cracked_bell_body");
    /** Where it hangs from the bar. */
    private static final float TOP = 13 / 16f;
    /** How wide it swings, and how it calms down. */
    private static final float WIDE = 4;
    private static final float CALMS = 3;

    private final BlockRenderDispatcher blocks;

    CrackedBellRenderer(BlockEntityRendererProvider.Context context) {
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(CrackedBellEntity bell, float part, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = bell.getBlockState();
        pose.pushPose();
        pose.translate(0.5, TOP, 0.5);
        if (bell.isSwinging()) {
            float swung = bell.swung(part);
            float angle = Mth.sin(swung / Mth.PI) / (WIDE + swung / CALMS);
            // First away from who hit it.
            Direction side = bell.side();
            pose.mulPose(Axis.XP.rotation(angle * side.getStepZ()));
            pose.mulPose(Axis.ZP.rotation(-angle * side.getStepX()));
        }
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(CrackedBellBlock.FACING).toYRot()));
        pose.translate(-0.5, -TOP, -0.5);
        BakedModel model = blocks.getBlockModelShaper().getModelManager().getModel(BODY);
        blocks.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.cutout()), state, model, 1, 1, 1, light, overlay,
                ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }
}
