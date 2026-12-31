package io.github.minecraftwithai.magi.client;

import com.google.common.collect.ImmutableList;
import io.github.minecraftwithai.magi.creature.Moon;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The shape of {@code art/moon_rabbit_*.bbmodel}. The four moons only differ in the tail. */
final class MoonRabbitModel extends AgeableListModel<MoonRabbit> {
    private static final float RADIANS = Mth.DEG_TO_RAD;

    private final ModelPart head;
    private final ModelPart nose;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart rightHaunch;
    private final ModelPart leftHaunch;
    private final ModelPart rightHindFoot;
    private final ModelPart leftHindFoot;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ImmutableList<ModelPart> headParts;
    private final ImmutableList<ModelPart> bodyParts;
    private float hop;

    MoonRabbitModel(ModelPart root) {
        // A young one is half as big, with a head of three quarters over its smaller neck.
        super(true, 12.3f, 1.7f, 2, 2, 24);
        head = root.getChild("head");
        nose = head.getChild("nose");
        rightEar = head.getChild("right_ear");
        leftEar = head.getChild("left_ear");
        rightHaunch = root.getChild("right_haunch");
        leftHaunch = root.getChild("left_haunch");
        rightHindFoot = root.getChild("right_hind_foot");
        leftHindFoot = root.getChild("left_hind_foot");
        rightFrontLeg = root.getChild("right_front_leg");
        leftFrontLeg = root.getChild("left_front_leg");
        headParts = ImmutableList.of(head);
        bodyParts = ImmutableList.of(root.getChild("body"), root.getChild("tail"), rightHaunch, leftHaunch, rightHindFoot,
                leftHindFoot, rightFrontLeg, leftFrontLeg);
    }

    static LayerDefinition create(Moon moon) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.5f, -4, -8, 9, 8, 13), at(0, 16, 3, -14, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 21)
                .addBox(-3.5f, -5, -6, 7, 7, 7), PartPose.offset(0, 11, -5));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(nose(moon)[0], nose(moon)[1])
                .addBox(-0.5f, -1, 0, 1, 1, 1), PartPose.offset(0, -0.5f, -6.5f));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(36, 35)
                .addBox(-1.5f, -8, -0.5f, 3, 8, 1), at(-2, -4.5f, -1, 0, -9));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(36, 35).mirror()
                .addBox(-1.5f, -8, -0.5f, 3, 8, 1), at(2, -4.5f, -1, 0, 9));
        root.addOrReplaceChild("right_haunch", CubeListBuilder.create().texOffs(28, 21)
                .addBox(-2, -2.5f, -4, 3, 6, 8), at(-4, 18, 4, -14, 0));
        root.addOrReplaceChild("left_haunch", CubeListBuilder.create().texOffs(28, 21).mirror()
                .addBox(-1, -2.5f, -4, 3, 6, 8), at(4, 18, 4, -14, 0));
        root.addOrReplaceChild("right_hind_foot", CubeListBuilder.create().texOffs(0, 35)
                .addBox(-2, -1, -7, 3, 2, 9), PartPose.offset(-4.5f, 23, 6));
        root.addOrReplaceChild("left_hind_foot", CubeListBuilder.create().texOffs(0, 35).mirror()
                .addBox(-1, -1, -7, 3, 2, 9), PartPose.offset(4.5f, 23, 6));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(24, 35)
                .addBox(-1.7f, 0, -1.2f, 3, 8, 3), at(-3, 16, -4, 8, 0));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(24, 35).mirror()
                .addBox(-1.3f, 0, -1.2f, 3, 8, 3), at(3, 16, -4, 8, 0));
        CubeListBuilder tail = CubeListBuilder.create();
        for (float[] box : tail(moon)) {
            tail.texOffs((int) box[0], (int) box[1]).addBox(box[2], box[3], box[4], box[5], box[6], box[7]);
        }
        root.addOrReplaceChild("tail", tail, PartPose.offset(0, 15.5f, 8));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static PartPose at(float x, float y, float z, float xDegrees, float zDegrees) {
        return PartPose.offsetAndRotation(x, y, z, xDegrees * RADIANS, 0, zDegrees * RADIANS);
    }

    /** Where the nose is painted. */
    private static int[] nose(Moon moon) {
        return switch (moon) {
            case NEW -> new int[] {10, 54};
            case WAXING -> new int[] {58, 50};
            case FULL -> new int[] {0, 54};
            case WANING -> new int[] {58, 50};
        };
    }

    /** Each box: u, v, x, y, z, width, height, depth. */
    private static float[][] tail(Moon moon) {
        return switch (moon) {
            case NEW -> new float[][] {
                {36, 46, -1.5f, -3.5f, 0.6f, 3, 1, 2}, {46, 46, 0.5f, -2.5f, 0.6f, 2, 1, 2},
                {54, 46, -2.5f, -2.5f, 0.6f, 2, 1, 2}, {0, 51, 1.5f, -1.5f, 0.6f, 2, 1, 2},
                {8, 51, -3.5f, -1.5f, 0.6f, 2, 1, 2}, {16, 51, 2.5f, -0.5f, 0.6f, 1, 1, 2},
                {22, 51, -3.5f, -0.5f, 0.6f, 1, 1, 2}, {28, 51, 1.5f, 0.5f, 0.6f, 2, 1, 2},
                {36, 51, -3.5f, 0.5f, 0.6f, 2, 1, 2}, {44, 51, 0.5f, 1.5f, 0.6f, 2, 1, 2},
                {52, 51, -2.5f, 1.5f, 0.6f, 2, 1, 2}, {0, 54, -1.5f, 2.5f, 0.6f, 3, 1, 2},
                {0, 46, -1.5f, -2.5f, -0.4f, 3, 1, 4}, {44, 35, -2.5f, -1.5f, -0.4f, 5, 3, 4},
                {14, 46, -1.5f, 1.5f, -0.4f, 3, 1, 4}, {28, 46, -1.5f, -1.5f, 3.6f, 3, 3, 1}
            };
            case WAXING -> new float[][] {
                {0, 46, -1.5f, -4, -0.4f, 4, 1, 3}, {14, 46, -2.5f, -3, -0.4f, 3, 1, 3},
                {44, 35, -3.5f, -2, -0.4f, 3, 3, 3}, {26, 46, 2.5f, 0, -0.4f, 1, 1, 3},
                {34, 46, 1.5f, 1, -0.4f, 2, 1, 3}, {44, 46, -3.5f, 1, -0.4f, 4, 1, 3},
                {0, 50, -2.5f, 2, -0.4f, 5, 1, 3}, {16, 50, -1.5f, 3, -0.4f, 3, 1, 3},
                {32, 50, -1.5f, -3, 2.6f, 1, 1, 1}, {28, 50, -2.5f, -2, 2.6f, 1, 2, 1},
                {36, 50, -2.5f, 0, 2.6f, 2, 1, 1}, {42, 50, -2.5f, 1, 2.6f, 3, 1, 1},
                {50, 50, -1.5f, 2, 2.6f, 3, 1, 1}
            };
            case FULL -> new float[][] {
                {32, 50, -1.5f, -2.5f, -0.4f, 3, 1, 1}, {0, 46, -2.5f, -1.5f, -0.4f, 5, 3, 1},
                {40, 50, -1.5f, 1.5f, -0.4f, 3, 1, 1}, {12, 46, -1.5f, -3.5f, 0.6f, 3, 1, 3},
                {24, 46, -2.5f, -2.5f, 0.6f, 5, 1, 3}, {44, 35, -3.5f, -1.5f, 0.6f, 7, 3, 3},
                {40, 46, -2.5f, 1.5f, 0.6f, 5, 1, 3}, {0, 50, -1.5f, 2.5f, 0.6f, 3, 1, 3},
                {48, 50, -1.5f, -2.5f, 3.6f, 3, 1, 1}, {12, 50, -2.5f, -1.5f, 3.6f, 5, 3, 1},
                {56, 50, -1.5f, 1.5f, 3.6f, 3, 1, 1}, {24, 50, -1.5f, -1.5f, 4.6f, 3, 3, 1}
            };
            case WANING -> new float[][] {
                {0, 46, -2.5f, -4, -0.4f, 4, 1, 3}, {14, 46, -0.5f, -3, -0.4f, 3, 1, 3},
                {44, 35, 0.5f, -2, -0.4f, 3, 3, 3}, {26, 46, -3.5f, 0, -0.4f, 1, 1, 3},
                {34, 46, -0.5f, 1, -0.4f, 4, 1, 3}, {48, 46, -3.5f, 1, -0.4f, 2, 1, 3},
                {0, 50, -2.5f, 2, -0.4f, 5, 1, 3}, {16, 50, -1.5f, 3, -0.4f, 3, 1, 3},
                {32, 50, 0.5f, -3, 2.6f, 1, 1, 1}, {28, 50, 1.5f, -2, 2.6f, 1, 2, 1},
                {36, 50, 0.5f, 0, 2.6f, 2, 1, 1}, {42, 50, -0.5f, 1, 2.6f, 3, 1, 1},
                {50, 50, -1.5f, 2, 2.6f, 3, 1, 1}
            };
        };
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return headParts;
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return bodyParts;
    }

    @Override
    public void prepareMobModel(MoonRabbit rabbit, float limbSwing, float limbSwingAmount, float partialTick) {
        hop = Mth.sin(rabbit.getJumpCompletion(partialTick) * Mth.PI);
    }

    @Override
    public void setupAnim(MoonRabbit rabbit, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        head.getAllParts().forEach(ModelPart::resetPose);
        bodyParts.forEach(ModelPart::resetPose);
        head.xRot += headPitch * RADIANS;
        head.yRot += headYaw * RADIANS;
        rightEar.xRot -= hop * 0.5f;
        leftEar.xRot -= hop * 0.5f;
        // One ear, and then the other, moves a little now and then.
        rightEar.zRot += twitch(age, 0);
        leftEar.zRot -= twitch(age, 70);
        nose.y += Mth.sin(age * 0.7f) * 0.15f;
        rightHaunch.xRot += hop * 50 * RADIANS;
        leftHaunch.xRot += hop * 50 * RADIANS;
        rightHindFoot.xRot += hop * 50 * RADIANS;
        leftHindFoot.xRot += hop * 50 * RADIANS;
        rightFrontLeg.xRot -= hop * 45 * RADIANS;
        leftFrontLeg.xRot -= hop * 45 * RADIANS;
    }

    private static float twitch(float age, int late) {
        float time = (age + late) % 140;
        return time < 10 ? Mth.sin(time / 10 * Mth.TWO_PI) * 0.12f : 0;
    }
}
