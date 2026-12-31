package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.tower.Boulder;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.ModelData;

final class TowerGolemRenderer extends MobRenderer<TowerGolem, TowerGolemModel> {
    private static final ResourceLocation ASLEEP = Magi.id("textures/entity/tower_golem.png");
    private static final ResourceLocation AWAKE = Magi.id("textures/entity/tower_golem_awake.png");
    private static final ResourceLocation SHINE = Magi.id("textures/entity/tower_golem_awake_emissive.png");

    private float partialTick;

    TowerGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new TowerGolemModel(context.bakeLayer(TowerGolemModel.LAYER)), 1.3f);
        addLayer(new Shine<>(this, golem -> TowerGolemModel.isLit(golem, partialTick) ? SHINE : null));
        addLayer(new InTheHand(this, context.getBlockRenderDispatcher(), context.getItemRenderer()));
    }

    @Override
    public void render(TowerGolem golem, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        this.partialTick = partialTick;
        super.render(golem, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TowerGolem golem) {
        return TowerGolemModel.isLit(golem, partialTick) ? AWAKE : ASLEEP;
    }

    /** The boulder before it flies, and the token before it is given. */
    private static final class InTheHand extends RenderLayer<TowerGolem, TowerGolemModel> {
        private final BlockRenderDispatcher blocks;
        private final ItemRenderer items;

        InTheHand(RenderLayerParent<TowerGolem, TowerGolemModel> parent, BlockRenderDispatcher blocks, ItemRenderer items) {
            super(parent);
            this.blocks = blocks;
            this.items = items;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, TowerGolem golem, float limbSwing, float limbSwingAmount,
                           float partialTick, float age, float headYaw, float headPitch) {
            if (golem.isDeadOrDying()) {
                return;
            }
            int ticks = golem.actTicks();
            if (golem.act() == TowerGolem.Act.THROW && ticks >= TowerGolem.BOULDER_IN_HAND && ticks < TowerGolem.BOULDER_FLIES) {
                pose.pushPose();
                getParentModel().toTheHand(pose);
                pose.translate(0, 15 / 16f, 0);
                pose.scale(0.94f, 0.94f, 0.94f);
                pose.translate(-0.5f, -0.5f, -0.5f);
                blocks.renderSingleBlock(Boulder.LOOK.get().defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY, null);
                pose.popPose();
            } else if (golem.act() == TowerGolem.Act.GIVE && ticks >= TowerGolem.TOKEN_IN_HAND && ticks < TowerGolem.TOKEN_GIVEN) {
                pose.pushPose();
                getParentModel().toTheHand(pose);
                pose.translate(0, 13 / 16f, 0);
                pose.mulPose(Axis.XP.rotationDegrees(180));
                items.renderStatic(new ItemStack(MagiItems.GOLEM_TOKEN.get()), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose,
                        buffers, golem.level(), golem.getId());
                pose.popPose();
            }
        }
    }
}
