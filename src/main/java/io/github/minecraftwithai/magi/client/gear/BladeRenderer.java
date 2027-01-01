package io.github.minecraftwithai.magi.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.arms.WatcherBlade;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The sword itself, with its point ahead. */
final class BladeRenderer extends EntityRenderer<WatcherBlade> {
    private final ItemRenderer items;
    private ItemStack sword;

    BladeRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(WatcherBlade blade, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (sword == null) {
            sword = new ItemStack(MagiGear.WATCHER_SWORD.get());
        }
        pose.pushPose();
        pose.translate(0, blade.getBbHeight() / 2, 0);
        // Along its way, and on its edge. The picture points to the top right corner.
        pose.mulPose(Axis.YP.rotationDegrees(yaw - 90));
        pose.mulPose(Axis.ZP.rotationDegrees(-45));
        items.renderStatic(sword, ItemDisplayContext.NONE, LightTexture.pack(12, LightTexture.sky(light)), OverlayTexture.NO_OVERLAY, pose, buffers,
                blade.level(), blade.getId());
        pose.popPose();
        super.render(blade, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(WatcherBlade blade) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
