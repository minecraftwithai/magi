package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.SunCow;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of {@code sun_cow.bbmodel}. It moves as the cow of the game; the long coat is a part that comes and goes. */
final class SunCowModel extends CowModel<SunCow> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(Magi.id("sun_cow"), "main");
    private static final float LOOSE = 0.8f;

    private final ModelPart coat;

    SunCowModel(ModelPart root) {
        super(root);
        coat = body.getChild("coat");
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 31)
                .addBox(-4, -4, -6, 8, 8, 6), PartPose.offset(0, 4, -8));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(64, 31).addBox(-6, -3, -4, 2, 2, 2)
                .texOffs(72, 31).addBox(-7, -5, -4, 2, 2, 2).texOffs(80, 31).addBox(-6, -7, -4, 1, 2, 1), PartPose.ZERO);
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().mirror().texOffs(64, 31).addBox(4, -3, -4, 2, 2, 2)
                .texOffs(72, 31).addBox(5, -5, -4, 2, 2, 2).texOffs(80, 31).addBox(5, -7, -4, 1, 2, 1), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(60, 0).addBox(-6, -5, -9, 12, 10, 18)
                .texOffs(44, 31).addBox(-2, 5, 3, 4, 1, 6), PartPose.offset(0, 7, 1));
        body.addOrReplaceChild("coat", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6, -5, -9, 12, 13, 18, new CubeDeformation(LOOSE)), PartPose.ZERO);
        leg(root, "right_hind_leg", false, -4, 7);
        leg(root, "left_hind_leg", true, 4, 7);
        leg(root, "right_front_leg", false, -4, -6);
        leg(root, "left_front_leg", true, 4, -6);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void leg(PartDefinition root, String name, boolean mirror, float x, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create().mirror(mirror).texOffs(0, 31).addBox(-2, 0, -2, 4, 12, 4),
                PartPose.offset(x, 12, z));
    }

    @Override
    public void prepareMobModel(SunCow cow, float limbSwing, float limbSwingAmount, float partialTick) {
        coat.visible = !cow.isSheared();
    }
}
