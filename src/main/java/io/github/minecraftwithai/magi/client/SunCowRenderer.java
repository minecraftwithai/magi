package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.SunCow;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The sun on its forehead and the spots of its coat shine by day. */
final class SunCowRenderer extends MobRenderer<SunCow, SunCowModel> {
    private static final ResourceLocation TEXTURE = Magi.id("textures/entity/sun_cow.png");

    SunCowRenderer(EntityRendererProvider.Context context) {
        super(context, new SunCowModel(context.bakeLayer(SunCowModel.LAYER)), 0.7f);
        addLayer(new Sunlight(this));
    }

    @Override
    public ResourceLocation getTextureLocation(SunCow cow) {
        return TEXTURE;
    }

    /** It is added to the color that is already there, and goes up and down with the sun: by night it is only paint. */
    private static final class Sunlight extends RenderLayer<SunCow, SunCowModel> {
        private static final RenderType LIGHT = RenderType.eyes(Magi.id("textures/entity/sun_cow_emissive.png"));
        private static final float NOON = 0.45f;
        /** How many times faster than the sun it gets there. */
        private static final float DAWN = 3;

        Sunlight(RenderLayerParent<SunCow, SunCowModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, SunCow cow, float limbSwing, float limbSwingAmount,
                           float partialTick, float age, float headYaw, float headPitch) {
            float sun = Mth.cos(cow.level().getTimeOfDay(partialTick) * Mth.TWO_PI);
            float strength = NOON * Mth.clamp(sun * DAWN, 0, 1);
            if (strength > 0 && !cow.isInvisible()) {
                getParentModel().renderToBuffer(pose, buffers.getBuffer(LIGHT), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        strength, strength, strength, 1);
            }
        }
    }
}
