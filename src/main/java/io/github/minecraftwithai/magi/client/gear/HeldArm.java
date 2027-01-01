package io.github.minecraftwithai.magi.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.arms.CrystalRay;
import io.github.minecraftwithai.magi.arms.OgreClub;
import io.github.minecraftwithai.magi.arms.Shield;
import io.github.minecraftwithai.magi.arms.TrenchAnchor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The game hides the arm that holds an item, in first person. The big ones show it, with the hand closed around the handle.
 * {@code art/gear_to_game.py} puts the handle of each one in the same place as the fist here.
 */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT)
final class HeldArm {
    /** Where the fist is, in pixels from the eyes, and where the arm goes from the elbow to it. */
    private record Grip(Vector3f fist, Vector3f way) {
    }

    private static final Grip CLUB = new Grip(new Vector3f(11, -9, -18), new Vector3f(-0.3f, 0.3f, -0.9f));
    private static final Grip RAY = new Grip(new Vector3f(11, -9, -20), new Vector3f(-0.3f, 0.3f, -0.9f));
    private static final Grip ANCHOR = new Grip(new Vector3f(13, -1.5f, -22), new Vector3f(-0.6f, 0.5f, -0.63f));
    private static final Grip SHIELD = new Grip(new Vector3f(13, -9, -18), new Vector3f(-0.25f, 0.3f, -0.9f));
    private static final Grip BLOCKING = new Grip(new Vector3f(6, -6, -17), new Vector3f(-0.45f, 0.2f, -0.87f));
    /** The middle of the closed hand, in the model of the player. */
    private static final float HAND_X = 6;
    private static final float HAND_Y = 10;
    private static final float BEHIND = 6;
    private static final float THINNER = 0.8f;

    /** Where the game puts any item, before the pose of its model. */
    private static final float ITEM_X = 0.56f;
    private static final float ITEM_Y = -0.52f;
    private static final float ITEM_Z = -0.72f;
    private static final float LOWERED = -0.6f;
    // A blow turns the arm and the item together, around the elbow.
    private static final Vector3f ELBOW = new Vector3f(0.85f, -0.75f, -0.4f);
    private static final float DOWN = -38;
    private static final float ACROSS = 22;
    /** The club goes over the shoulder while it takes strength. */
    private static final float RAISED = 16;

    private HeldArm() {
    }

    private static Grip grip(ItemStack stack, LocalPlayer player) {
        Item item = stack.getItem();
        if (item instanceof Shield) {
            return player.isUsingItem() && player.getUseItem() == stack ? BLOCKING : SHIELD;
        }
        return item instanceof OgreClub ? CLUB : item instanceof CrystalRay ? RAY : item instanceof TrenchAnchor ? ANCHOR : null;
    }

    /** In the world, where the eyes see the fist that holds the chain. */
    static Vec3 chain(Player player, int side, float partialTick) {
        // The hands are always seen with the same angle, and the world with the one of the options.
        double wide = Math.tan(Minecraft.getInstance().options.fov().get() * Mth.DEG_TO_RAD / 2) / Math.tan(35 * Mth.DEG_TO_RAD);
        Vec3 look = player.getViewVector(partialTick);
        Vec3 right = Vec3.directionFromRotation(0, player.getViewYRot(partialTick) + 90);
        Vec3 up = right.cross(look);
        Vector3f fist = ANCHOR.fist;
        return player.getEyePosition(partialTick).add(look.scale(-fist.z / 16)).add(right.scale(side * wide * fist.x / 16)).add(up.scale(wide * fist.y / 16));
    }

    @SubscribeEvent
    static void onHand(RenderHandEvent event) {
        Minecraft game = Minecraft.getInstance();
        LocalPlayer player = game.player;
        ItemStack stack = event.getItemStack();
        if (player == null || player.isScoping() || !(game.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        Grip grip = grip(stack, player);
        if (grip == null) {
            return;
        }
        event.setCanceled(true);
        HumanoidArm arm = event.getHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean left = arm == HumanoidArm.LEFT;
        int side = left ? -1 : 1;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0, LOWERED * event.getEquipProgress(), 0);
        float blow = Mth.sin(Mth.sqrt(event.getSwingProgress()) * Mth.PI);
        float raised = 0;
        if (stack.getItem() instanceof OgreClub && player.isUsingItem() && player.getUseItem() == stack) {
            raised = Math.min(1, (player.getTicksUsingItem() + event.getPartialTick()) / 10);
        }
        pose.translate(side * ELBOW.x, ELBOW.y, ELBOW.z);
        pose.mulPose(Axis.YP.rotationDegrees(side * ACROSS * blow));
        pose.mulPose(Axis.XP.rotationDegrees(DOWN * blow + RAISED * raised));
        pose.translate(-side * ELBOW.x, -ELBOW.y, -ELBOW.z);
        if (!player.isInvisible()) {
            pose.pushPose();
            pose.translate(side * grip.fist.x / 16, grip.fist.y / 16, grip.fist.z / 16);
            pose.mulPose(turn(grip.way, side));
            pose.translate(side * HAND_X / 16, -HAND_Y / 16, 0);
            arm(renderer, event, player, left);
            // The same one again, inside and behind: without it, the end of the arm is seen in the wide screens.
            pose.translate(-side * HAND_X / 16, -BEHIND / 16, 0);
            pose.scale(THINNER, 1, THINNER);
            pose.translate(side * HAND_X / 16, 0, 0);
            arm(renderer, event, player, left);
            pose.popPose();
        }
        pose.translate(side * ITEM_X, ITEM_Y, ITEM_Z);
        game.gameRenderer.itemInHandRenderer.renderItem(player, stack,
                left ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, left,
                pose, event.getMultiBufferSource(), event.getPackedLight());
        pose.popPose();
    }

    private static void arm(PlayerRenderer renderer, RenderHandEvent event, LocalPlayer player, boolean left) {
        if (left) {
            renderer.renderLeftHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderRightHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), player);
        }
    }

    /** The arm of the model goes down and looks to -z: here it goes to {@code way}, and that side is up. */
    private static Quaternionf turn(Vector3f way, int side) {
        Vector3f y = new Vector3f(side * way.x, way.y, way.z).normalize();
        Vector3f up = new Vector3f(0, 1, 0);
        Vector3f z = up.sub(new Vector3f(y).mul(up.dot(y))).normalize().negate();
        Vector3f x = new Vector3f(y).cross(z);
        return new Matrix3f(x, y, z).getNormalizedRotation(new Quaternionf());
    }
}
