package io.github.minecraftwithai.magi.client.gear;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.arms.MagicArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

final class MagicArrowRenderer extends ArrowRenderer<MagicArrow> {
    private static final ResourceLocation GRIFFIN = Magi.id("textures/entity/arrow/griffin_arrow.png");
    private static final ResourceLocation GHOST = Magi.id("textures/entity/arrow/ghost_arrow.png");

    MagicArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(MagicArrow arrow) {
        return arrow.kind() == MagicArrow.Kind.GRIFFIN ? GRIFFIN : GHOST;
    }
}
