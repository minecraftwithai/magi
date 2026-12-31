package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.Raven;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

final class RavenRenderer extends MobRenderer<Raven, RavenModel> {
    private static final ResourceLocation TEXTURE = Magi.id("textures/entity/raven.png");
    private static final ResourceLocation SHINE = Magi.id("textures/entity/raven_emissive.png");

    RavenRenderer(EntityRendererProvider.Context context) {
        super(context, new RavenModel(context.bakeLayer(RavenModel.LAYER)), 0.3f);
        addLayer(new Shine<>(this, raven -> SHINE));
        addLayer(new InTheBeak(this, context.getItemRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(Raven raven) {
        return TEXTURE;
    }

    /** What it brings to its owner. */
    private static final class InTheBeak extends RenderLayer<Raven, RavenModel> {
        private final ItemRenderer items;

        InTheBeak(RenderLayerParent<Raven, RavenModel> parent, ItemRenderer items) {
            super(parent);
            this.items = items;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Raven raven, float limbSwing, float limbSwingAmount,
                           float partialTick, float age, float headYaw, float headPitch) {
            if (raven.getMainHandItem().isEmpty()) {
                return;
            }
            pose.pushPose();
            getParentModel().toTheBeak(pose);
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(0.7f, 0.7f, 0.7f);
            items.renderStatic(raven.getMainHandItem(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers,
                    raven.level(), raven.getId());
            pose.popPose();
        }
    }
}
