package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.Raven;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The shape of {@code art/raven.bbmodel}. It has two pairs of wings: folded, and open for the flight. */
final class RavenModel extends HierarchicalModel<Raven> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(Magi.id("raven"), "main");
    private static final float RADIANS = Mth.DEG_TO_RAD;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart beak;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart rightTail;
    private final ModelPart leftTail;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightSpread;
    private final ModelPart leftSpread;
    private final ModelPart rightTip;
    private final ModelPart leftTip;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    RavenModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = body.getChild("head");
        beak = head.getChild("beak");
        jaw = head.getChild("jaw");
        tail = body.getChild("tail");
        rightTail = body.getChild("right_tail");
        leftTail = body.getChild("left_tail");
        rightWing = body.getChild("right_wing");
        leftWing = body.getChild("left_wing");
        rightSpread = body.getChild("right_spread");
        leftSpread = body.getChild("left_spread");
        rightTip = rightSpread.getChild("tip");
        leftTip = leftSpread.getChild("tip");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, -2.5f, -4.5f, 6, 5, 8)
                .texOffs(18, 33).addBox(-2, -2, 3.5f, 4, 4, 2), at(0, 17.5f, 0.5f, -38, 0, 0));
        body.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-3.5f, -2.4f, -1.9f, 7, 5, 5), at(0, 0, -4, 20.9f, 0, 0));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 13).addBox(-2.5f, -5, -3.6f, 5, 5, 5), at(0, -1, -4, 38, 0, 0));
        head.addOrReplaceChild("beak", CubeListBuilder.create()
                .texOffs(30, 33).addBox(-1, -2.6f, -4, 2, 2, 4)
                .texOffs(32, 47).addBox(-1, -1.6f, -4.6f, 2, 2, 1), PartPose.offset(0, -1.3f, -3.6f));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(36, 41).addBox(-1, -0.7f, -3, 2, 1, 3), PartPose.offset(0, -1.2f, -3.6f));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(42, 23).addBox(-1, -1, 0, 2, 1, 8), at(0, -1.2f, 5.4f, 22, 0, 0));
        for (int side : new int[] {-1, 1}) {
            // The left one is the right one in a mirror.
            boolean left = side > 0;
            String name = left ? "left_" : "right_";
            body.addOrReplaceChild(name + "tail", cubes(left)
                    .texOffs(0, 33).addBox(-1, -1, 0, 2, 1, 7), at(side * 0.9f, -1, 5.2f, 22, side * 14, 0));
            body.addOrReplaceChild(name + "wing", cubes(left)
                    .texOffs(28, 0).addBox(left ? 0 : -1, -1, 0, 1, 5, 7)
                    .texOffs(42, 33).addBox(left ? 0.1f : -1.1f, 0, 7, 1, 3, 3)
                    .texOffs(38, 47).addBox(left ? 0.2f : -1.2f, 1, 10, 1, 1, 2), at(side * 3, -1.6f, -3, 6, 0, 0));
            body.addOrReplaceChild(name + "spread", cubes(left)
                            .texOffs(0, 47).addBox(left ? 0 : -7, -0.5f, 0, 7, 1, 3)
                            .texOffs(0, 41).addBox(left ? 0 : -7, 0, 3, 7, 0, 6), at(side * 2.6f, -2, -3, 0, 0, side * -6))
                    .addOrReplaceChild("tip", cubes(left)
                            .texOffs(44, 47).addBox(left ? 0 : -4, -0.5f, 0, 4, 1, 2)
                            .texOffs(0, 23).addBox(left ? 0 : -11, -0.05f, 0, 11, 0, 10), at(side * 7, 0, 0, 0, 0, side * -8));
            root.addOrReplaceChild(name + "leg", cubes(left)
                            .texOffs(26, 41).addBox(left ? -1.1f : -0.9f, -0.6f, -1.2f, 2, 2, 3)
                            .texOffs(20, 47).addBox(left ? -0.6f : -0.4f, 1, -0.5f, 1, 3, 1), PartPose.offset(side * 1.8f, 20, 1.5f))
                    .addOrReplaceChild("foot", cubes(left)
                            .texOffs(24, 47).addBox(-0.5f, -1, -3, 1, 1, 3)
                            .texOffs(56, 47).addBox(left ? -1.5f : 0.5f, -1, -2, 1, 1, 2)
                            .texOffs(0, 51).addBox(left ? 0.5f : -1.5f, -1, -2, 1, 1, 2)
                            .texOffs(6, 51).addBox(-0.5f, -1, 0.4f, 1, 1, 2), PartPose.offset(side * -0.1f, 4, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder cubes(boolean mirrored) {
        return CubeListBuilder.create().mirror(mirrored);
    }

    private static PartPose at(float x, float y, float z, float xDegrees, float yDegrees, float zDegrees) {
        return PartPose.offsetAndRotation(x, y, z, xDegrees * RADIANS, yDegrees * RADIANS, zDegrees * RADIANS);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Raven raven, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean flying = raven.isFlying() && !raven.isInSittingPose();
        rightWing.visible = leftWing.visible = !flying;
        rightSpread.visible = leftSpread.visible = flying;
        if (flying) {
            fly(age);
        } else {
            stand(raven, limbSwing, limbSwingAmount, age);
        }
        head.xRot += headPitch * RADIANS;
        head.yRot += headYaw * RADIANS;
        // Now and then, as if it said something.
        jaw.xRot += Mth.clamp(Mth.sin(age * 0.09f) * 8 - 7.2f, 0, 1) * 25 * RADIANS;
    }

    private void fly(float age) {
        float beat = Mth.sin(age * 0.75f);
        body.xRot = -6 * RADIANS;
        body.y += beat * 0.8f;
        head.xRot = 2 * RADIANS;
        tail.xRot = rightTail.xRot = leftTail.xRot = -4 * RADIANS;
        // The tip is a little late.
        float wing = (8 + beat * 34) * RADIANS;
        float tip = (4 + Mth.sin(age * 0.75f - 0.9f) * 22) * RADIANS;
        rightSpread.zRot = wing;
        leftSpread.zRot = -wing;
        rightTip.zRot = tip;
        leftTip.zRot = -tip;
        rightLeg.xRot = leftLeg.xRot = 60 * RADIANS;
    }

    private void stand(Raven raven, float limbSwing, float limbSwingAmount, float age) {
        float step = Mth.cos(limbSwing * 1.3f) * 1.2f * limbSwingAmount;
        rightLeg.xRot = step;
        leftLeg.xRot = -step;
        body.xRot += Mth.sin(age * 0.08f) * RADIANS;
        body.y -= Math.abs(step) * 0.6f;
        tail.xRot += Mth.sin(age * 0.08f + 1) * 2 * RADIANS;
        if (raven.isInSittingPose()) {
            body.y += 1.6f;
        }
    }

    /** Moves to the end of the beak. */
    void toTheBeak(PoseStack pose) {
        body.translateAndRotate(pose);
        head.translateAndRotate(pose);
        beak.translateAndRotate(pose);
        pose.translate(0, 0.3f / 16, -5.5f / 16);
    }
}
