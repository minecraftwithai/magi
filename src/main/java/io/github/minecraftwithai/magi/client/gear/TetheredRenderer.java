package io.github.minecraftwithai.magi.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.arms.FlyingAnchor;
import io.github.minecraftwithai.magi.arms.Tethered;
import io.github.minecraftwithai.magi.arms.TrenchAnchor;
import io.github.minecraftwithai.magi.client.body.Piece;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The anchor at the end of its chain, and the ray that spins. */
final class TetheredRenderer<T extends Tethered> extends EntityRenderer<T> {
    private static final float ANCHOR = 0.7f;
    private static final float RAY = 0.75f;
    private static final float SPIN = 40;
    /** From one link to the next, in blocks. */
    private static final double LINK = 0.2;
    /** From the middle of the anchor to its ring. */
    private static final float RING = 11 / 16f * ANCHOR;

    private final boolean anchor;

    TetheredRenderer(EntityRendererProvider.Context context, boolean anchor) {
        super(context);
        this.anchor = anchor;
    }

    /** The chain may be seen when the anchor is not. */
    @Override
    public boolean shouldRender(T one, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(T one, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, one.getBbHeight() / 2, 0);
        if (anchor) {
            drawAnchor(one, partialTick, pose, buffers, light);
        } else {
            pose.mulPose(Axis.ZP.rotationDegrees(8));
            pose.mulPose(Axis.YP.rotationDegrees((one.tickCount + partialTick) * SPIN));
            pose.scale(RAY, RAY, RAY);
            Piece.of("crystal_ray").draw(pose, buffers, "crystal_ray", light, OverlayTexture.NO_OVERLAY, false);
        }
        pose.popPose();
        super.render(one, yaw, partialTick, pose, buffers, light);
    }

    private void drawAnchor(T one, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!(one.getOwner() instanceof Player thrower)) {
            return;
        }
        Vec3 middle = one.getPosition(partialTick).add(0, one.getBbHeight() / 2, 0);
        Vec3 chain = hand(thrower, one, partialTick).subtract(middle);
        double length = chain.length();
        if (length < 0.1) {
            return;
        }
        Vec3 way = chain.scale(1 / length);
        // Up is where the chain goes: the arms of the anchor are on the other side.
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), way.toVector3f()));
        pose.pushPose();
        pose.scale(ANCHOR, ANCHOR, ANCHOR);
        pose.translate(0, -14 / 16f, 0);
        Piece.of("trench_anchor").draw(pose, buffers, "trench_anchor", light, OverlayTexture.NO_OVERLAY, false);
        pose.popPose();
        for (int i = 0; RING + i * LINK < length; i++) {
            pose.pushPose();
            pose.translate(0, RING + i * LINK, 0);
            pose.mulPose(Axis.YP.rotationDegrees(i % 2 * 90));
            // The link was drawn lying.
            pose.mulPose(Axis.ZP.rotationDegrees(90));
            Piece.of("chain_link").draw(pose, buffers, "chain_link", light, OverlayTexture.NO_OVERLAY, false);
            pose.popPose();
        }
    }

    /** Of the arm with the anchor. */
    private static Vec3 hand(Player thrower, Tethered one, float partialTick) {
        boolean main = thrower.getMainHandItem().getItem() instanceof TrenchAnchor;
        int side = (thrower.getMainArm() == HumanoidArm.RIGHT) == main ? 1 : -1;
        Minecraft game = Minecraft.getInstance();
        if (thrower == game.player && game.options.getCameraType().isFirstPerson()) {
            return HeldArm.chain(thrower, side, partialTick);
        }
        float turn = Mth.lerp(partialTick, thrower.yBodyRotO, thrower.yBodyRot);
        Vec3 right = Vec3.directionFromRotation(0, turn + 90);
        return thrower.getPosition(partialTick).add(right.scale(side * 0.38)).add(Vec3.directionFromRotation(0, turn).scale(0.45))
                .add(0, thrower.isCrouching() ? 0.75 : 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(T one) {
        return Magi.id("textures/piece/" + (one instanceof FlyingAnchor ? "trench_anchor" : "crystal_ray") + ".png");
    }
}
