package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.Moon;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** One model and two images for each moon: the fur, and what shines in the dark. */
final class MoonRabbitRenderer extends MobRenderer<MoonRabbit, MoonRabbitModel> {
    /** The drawing is bigger than the rabbit, as the one of the game. */
    private static final float SIZE = 0.6f;

    private final Map<Moon, MoonRabbitModel> models = new EnumMap<>(Moon.class);

    MoonRabbitRenderer(EntityRendererProvider.Context context) {
        super(context, new MoonRabbitModel(context.bakeLayer(layer(Moon.FULL))), 0.3f);
        for (Moon moon : Moon.values()) {
            models.put(moon, new MoonRabbitModel(context.bakeLayer(layer(moon))));
        }
        addLayer(new Shine(this));
    }

    static ModelLayerLocation layer(Moon moon) {
        return new ModelLayerLocation(Magi.id("moon_rabbit"), moon.id());
    }

    private static ResourceLocation texture(Moon moon, String suffix) {
        return Magi.id("textures/entity/moon_rabbit_" + moon.id() + suffix + ".png");
    }

    @Override
    public void render(MoonRabbit rabbit, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        model = models.get(rabbit.moon());
        super.render(rabbit, yaw, partialTick, pose, buffers, light);
    }

    @Override
    protected void scale(MoonRabbit rabbit, PoseStack pose, float partialTick) {
        pose.scale(SIZE, SIZE, SIZE);
    }

    @Override
    public ResourceLocation getTextureLocation(MoonRabbit rabbit) {
        return texture(rabbit.moon(), "");
    }

    private static final class Shine extends RenderLayer<MoonRabbit, MoonRabbitModel> {
        Shine(RenderLayerParent<MoonRabbit, MoonRabbitModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, MoonRabbit rabbit, float limbSwing,
                           float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
            if (!rabbit.isInvisible()) {
                getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture(rabbit.moon(), "_emissive"))),
                        LightTexture.FULL_BRIGHT, LivingEntityRenderer.getOverlayCoords(rabbit, 0), 1, 1, 1, 1);
            }
        }
    }
}
