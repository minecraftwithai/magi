package io.github.minecraftwithai.magi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** The shape of {@code art/tower_golem.bbmodel}. */
final class TowerGolemModel extends HierarchicalModel<TowerGolem> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(Magi.id("tower_golem"), "main");
    private static final float RADIANS = Mth.DEG_TO_RAD;
    /** Sitting down begins in the middle of the animation that gives the token. */
    private static final float SITTING_DOWN = 1.9f;

    /** So that the feet do not slide. */
    private static final float STEPS = 4;

    private final ModelPart root;
    private final ModelPart head;
    private final List<ModelPart> toTheHand;
    private final Vector3f cache = new Vector3f();

    TowerGolemModel(ModelPart root) {
        this.root = root;
        ModelPart pelvis = root.getChild("pelvis");
        ModelPart body = pelvis.getChild("body");
        head = body.getChild("head");
        ModelPart arm = body.getChild("right_arm");
        ModelPart forearm = arm.getChild("right_forearm");
        toTheHand = Stream.of(pelvis, body, arm, forearm, forearm.getChild("right_fist")).toList();
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition pelvis = mesh.getRoot().addOrReplaceChild("pelvis", CubeListBuilder.create()
                .texOffs(32, 72).addBox(-8, -2, -5, 16, 5, 10)
                .texOffs(70, 103).addBox(-6, -5, -4, 12, 3, 8), PartPose.offset(0, 5, 0));
        PartDefinition body = pelvis.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-11, -4, -7, 22, 4, 13)
                .texOffs(0, 0).addBox(-13, -21, -8, 26, 17, 16)
                .texOffs(0, 88).addBox(-11, -23, -6, 22, 2, 13), at(0, -4, 0, 9, 0));
        body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(36, 118).addBox(-3, -3, -1, 6, 6, 1), PartPose.offset(0, -7, -8));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-5, -6, -9, 10, 13, 9)
                .texOffs(86, 118).addBox(-6, -2, -10, 12, 2, 2)
                .texOffs(0, 118).addBox(-2, 0, -10.5f, 4, 6, 2), at(0, -19, -7, -9, 0));
        for (int side : new int[] {-1, 1}) {
            // The left one is the right one in a mirror.
            boolean left = side > 0;
            String name = left ? "left_" : "right_";
            body.addOrReplaceChild(name + "arm", cubes(left)
                            .texOffs(84, 0).addBox(left ? 0 : -10, -5, -6, 10, 11, 12)
                            .texOffs(70, 88).addBox(left ? 1 : -9, 6, -4, 8, 7, 8), at(side * 13, -16, 0, -9, side * -4))
                    .addOrReplaceChild(name + "forearm", cubes(left)
                            .texOffs(12, 118).addBox(-3, 0, -3, 6, 2, 6)
                            .texOffs(38, 33).addBox(-4.5f, 2, -5, 9, 12, 10), at(side * 5, 13, 0, -10, 0))
                    .addOrReplaceChild(name + "fist", cubes(left)
                            .texOffs(70, 55).addBox(-4, 0, -4.5f, 8, 8, 9)
                            .texOffs(110, 103).addBox(left ? -6 : 4, 1, -3.5f, 2, 5, 4), PartPose.offset(0, 14, 0));
            pelvis.addOrReplaceChild(name + "leg", cubes(left)
                            .texOffs(0, 72).addBox(-4, -1, -4, 8, 8, 8), PartPose.offset(side * 5.5f, 2, 0))
                    .addOrReplaceChild(name + "shin", cubes(left)
                            .texOffs(50, 118).addBox(-3, 0, -3, 6, 1, 6)
                            .texOffs(0, 103).addBox(-4, 1, -4, 8, 7, 8)
                            .texOffs(74, 118).addBox(-2, -1, -5.5f, 4, 4, 2)
                            .texOffs(32, 103).addBox(-4.5f, 8, -5.5f, 9, 2, 10), PartPose.offset(0, 7, 0));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static CubeListBuilder cubes(boolean mirrored) {
        return CubeListBuilder.create().mirror(mirrored);
    }

    private static PartPose at(float x, float y, float z, float xDegrees, float zDegrees) {
        return PartPose.offsetAndRotation(x, y, z, xDegrees * RADIANS, 0, zDegrees * RADIANS);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(TowerGolem golem, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partialTick = age - golem.tickCount;
        if (golem.isDeadOrDying()) {
            play(TowerGolemMoves.DEATH, dying(golem, partialTick));
            return;
        }
        float time = acting(golem, partialTick);
        switch (golem.act()) {
            case SLEEP -> play(TowerGolemMoves.SLEEP, age / 20);
            case WAKE -> play(TowerGolemMoves.WAKE, time);
            case SLAM -> play(TowerGolemMoves.SLAM, time);
            case THROW -> play(TowerGolemMoves.THROW, time);
            case GIVE -> play(TowerGolemMoves.REST, time);
            case LIE_DOWN -> play(TowerGolemMoves.REST, time + SITTING_DOWN);
            case AWAKE -> {
                play(TowerGolemMoves.IDLE, age / 20);
                animateWalk(TowerGolemMoves.WALK, limbSwing, limbSwingAmount, STEPS, 4);
                head.yRot += Mth.clamp(headYaw, -50, 50) * RADIANS;
                head.xRot += headPitch * RADIANS;
            }
        }
    }

    /** Seconds since it began what it is doing. */
    static float acting(TowerGolem golem, float partialTick) {
        return (golem.actTicks() + partialTick) / 20;
    }

    static float dying(TowerGolem golem, float partialTick) {
        return (golem.fallingApart() + partialTick) / 20;
    }

    private void play(AnimationDefinition animation, float seconds) {
        KeyframeAnimations.animate(this, animation, (long) (Math.max(0, seconds) * 1000), 1, cache);
    }

    /** Its eyes are open. They flicker before they stay so, and again when they close. */
    static boolean isLit(TowerGolem golem, float partialTick) {
        if (golem.isDeadOrDying()) {
            float time = dying(golem, partialTick);
            return golem.act() != TowerGolem.Act.SLEEP && (time < 1.1f || time >= 1.18f && time < 1.3f);
        }
        float time = acting(golem, partialTick);
        return switch (golem.act()) {
            case SLEEP -> false;
            case WAKE -> time >= 0.7f || time >= 0.5f && time < 0.56f;
            case GIVE -> isLitWhileLyingDown(time);
            case LIE_DOWN -> isLitWhileLyingDown(time + SITTING_DOWN);
            default -> true;
        };
    }

    private static boolean isLitWhileLyingDown(float time) {
        return time < 3.84f || time >= 3.9f && time < 4;
    }

    /** Moves to the right wrist. */
    void toTheHand(PoseStack pose) {
        toTheHand.forEach(part -> part.translateAndRotate(pose));
    }
}
