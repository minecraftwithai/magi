package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.WitchToad;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** The frog of the game, bigger, with its own skin and mushrooms on the back. */
final class WitchToadRenderer extends MobRenderer<WitchToad, FrogModel<WitchToad>> {
    private static final ResourceLocation TEXTURE = Magi.id("textures/entity/witch_toad.png");
    private static final float SIZE = 1.3f;

    WitchToadRenderer(EntityRendererProvider.Context context) {
        super(context, new FrogModel<>(context.bakeLayer(ModelLayers.FROG)), 0.4f);
        addLayer(new ToadMushrooms(this, context.bakeLayer(ToadMushrooms.LAYER)));
    }

    @Override
    protected void scale(WitchToad toad, PoseStack pose, float partialTick) {
        pose.scale(SIZE, SIZE, SIZE);
    }

    @Override
    public ResourceLocation getTextureLocation(WitchToad toad) {
        return TEXTURE;
    }
}
