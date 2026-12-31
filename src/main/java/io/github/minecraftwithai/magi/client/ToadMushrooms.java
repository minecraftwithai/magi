package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.WitchToad;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** The part "mushrooms" of {@code art/witch_toad.bbmodel}. It goes with the head of the frog, which is all of its back. */
final class ToadMushrooms extends RenderLayer<WitchToad, FrogModel<WitchToad>> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(Magi.id("witch_toad"), "mushrooms");
    private static final ResourceLocation TEXTURE = Magi.id("textures/entity/witch_toad_mushrooms.png");
    private static final ResourceLocation SHINE = Magi.id("textures/entity/witch_toad_mushrooms_emissive.png");

    private final ModelPart mushrooms;

    ToadMushrooms(RenderLayerParent<WitchToad, FrogModel<WitchToad>> parent, ModelPart mushrooms) {
        super(parent);
        this.mushrooms = mushrooms;
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("mushrooms", CubeListBuilder.create()
                .texOffs(12, 0).addBox(0.3f, -4, -1.3f, 3, 1, 3)
                .texOffs(44, 0).addBox(1.3f, -3, -0.3f, 1, 1, 1)
                .texOffs(32, 0).addBox(-2.9f, -4, -2.7f, 2, 1, 2)
                .texOffs(44, 0).addBox(-2.4f, -3, -2.2f, 1, 1, 1)
                .texOffs(24, 0).addBox(-2.8f, -5, 0.1f, 2, 1, 2)
                .texOffs(44, 8).addBox(-2.3f, -4, 0.6f, 1, 2, 1)
                .texOffs(40, 0).addBox(0.7f, -4, -2.8f, 1, 1, 1)
                .texOffs(44, 0).addBox(0.7f, -3, -2.8f, 1, 1, 1)
                .texOffs(24, 4).addBox(-4.5f, -2, -1, 1, 2, 2)
                .texOffs(30, 4).addBox(3.5f, -2, -3.5f, 1, 2, 2)
                .texOffs(36, 4).addBox(-1, -1.4f, 2, 2, 2, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 48, 16);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, WitchToad toad, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (toad.isInvisible()) {
            return;
        }
        int overlay = LivingEntityRenderer.getOverlayCoords(toad, 0);
        ModelPart root = getParentModel().root();
        ModelPart body = root.getChild("body");
        pose.pushPose();
        root.translateAndRotate(pose);
        body.translateAndRotate(pose);
        body.getChild("head").translateAndRotate(pose);
        mushrooms.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay);
        mushrooms.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(SHINE)), LightTexture.FULL_BRIGHT, overlay);
        pose.popPose();
    }
}
