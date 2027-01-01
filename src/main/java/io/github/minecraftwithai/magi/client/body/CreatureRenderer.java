package io.github.minecraftwithai.magi.client.body;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.client.Shine;
import io.github.minecraftwithai.magi.creature.core.Moving;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Of every creature that has a file in {@code assets/magi/creatures}. */
public final class CreatureRenderer<T extends Mob & Moving> extends MobRenderer<T, CreatureModel<T>> {
    private final float scale;

    public CreatureRenderer(EntityRendererProvider.Context context, String name, float scale, float shadow) {
        super(context, new CreatureModel<>(name, scale), shadow);
        this.scale = scale;
        addLayer(new Shine<>(this, who -> getModel().shine()));
    }

    @Override
    public void render(T who, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft game = Minecraft.getInstance();
        // On the shoulder of who looks, it would be inside their eyes.
        if (who.getVehicle() != null && who.getVehicle() == game.getCameraEntity() && game.options.getCameraType().isFirstPerson()) {
            return;
        }
        super.render(who, yaw, partialTick, pose, buffers, light);
    }

    @Override
    protected void scale(T who, PoseStack pose, float partialTick) {
        float size = scale * who.bodyScale();
        pose.scale(size, size, size);
    }

    /** They have their own way to fall. */
    @Override
    protected float getFlipDegrees(T who) {
        return 0;
    }

    @Override
    protected RenderType getRenderType(T who, boolean visible, boolean faint, boolean outlined) {
        return visible ? getModel().paint(getTextureLocation(who)) : super.getRenderType(who, false, faint, outlined);
    }

    @Override
    public ResourceLocation getTextureLocation(T who) {
        return getModel().image();
    }
}
