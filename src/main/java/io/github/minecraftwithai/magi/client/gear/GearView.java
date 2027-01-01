package io.github.minecraftwithai.magi.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.arms.GolemGauntlet;
import io.github.minecraftwithai.magi.arms.SpiderGloves;
import io.github.minecraftwithai.magi.gear.Kit;
import io.github.minecraftwithai.magi.gear.KitArmor;
import io.github.minecraftwithai.magi.gear.KitEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;

/** What the gear changes for the eyes of who has it. */
@Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT)
final class GearView {
    // Where the right arm is with a glove, in blocks from the eyes, and how it is turned. The left one is its reflection.
    private static final float ARM_X = 0.37f;
    private static final float ARM_Y = -1.02f;
    private static final float ARM_Z = -0.74f;
    private static final float TURN_X = 81;
    private static final float TURN_Y = 60;
    private static final float TURN_Z = -138;
    /** The lava holds more than the water by this much. */
    private static final double SWIM = 1.6;
    private static final double SINK = 0.04;
    private static final float SEES = 24;

    private GearView() {
    }

    // ------------------------------------------------------------------ gloves

    @SubscribeEvent
    static void onHand(RenderHandEvent event) {
        ItemStack stack = event.getItemStack();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(stack.getItem() instanceof SpiderGloves) && !(stack.getItem() instanceof GolemGauntlet)
                || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        event.setCanceled(true);
        HumanoidArm arm = event.getHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean right = arm == HumanoidArm.RIGHT;
        int side = right ? 1 : -1;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        float blow = Mth.sin(Mth.sqrt(event.getSwingProgress()) * Mth.PI);
        boolean takes = player.isUsingItem() && player.getUseItem() == stack;
        float lifts = takes ? Math.min(1, (player.getTicksUsingItem() + event.getPartialTick()) / 6) * 0.25f : 0;
        pose.translate(side * (ARM_X - blow * 0.35f), ARM_Y - event.getEquipProgress() * 0.6f + blow * 0.2f + lifts, ARM_Z - blow * 0.35f);
        pose.mulPose(new Quaternionf().rotationXYZ(TURN_X * Mth.DEG_TO_RAD, side * TURN_Y * Mth.DEG_TO_RAD, side * TURN_Z * Mth.DEG_TO_RAD));
        if (right) {
            renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        if (takes && player.getTicksUsingItem() > 4) {
            pose.translate(side * -0.375f, 1.25f, 0);
            WornLayer.stone(player, pose, event.getMultiBufferSource(), event.getPackedLight(), 0.6f);
        }
        pose.popPose();
    }

    /** Just before the arm is drawn in first person, with the glove that is on it. */
    @SubscribeEvent
    static void onArm(RenderArmEvent event) {
        AbstractClientPlayer player = event.getPlayer();
        ItemStack stack = event.getArm() == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem();
        if (!(stack.getItem() instanceof SpiderGloves) && !(stack.getItem() instanceof GolemGauntlet)
                || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        model.attackTime = 0;
        model.crouching = false;
        model.swimAmount = 0;
        model.setupAnim(player, 0, 0, 0, 0, 0);
        ModelPart arm = event.getArm() == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        arm.xRot = 0;
        event.getPoseStack().pushPose();
        arm.translateAndRotate(event.getPoseStack());
        WornLayer.glove(stack, event.getArm(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
        event.getPoseStack().popPose();
    }

    // ------------------------------------------------------------------ fire and lava

    @SubscribeEvent
    static void onFire(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE && KitEffects.isSafeFromFire(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onFog(ViewportEvent.RenderFog event) {
        if (event.getType() == FogType.LAVA && event.getCamera().getEntity() instanceof LocalPlayer player && Kit.SALAMANDER.isWhole(player)) {
            event.setNearPlaneDistance(-4);
            event.setFarPlaneDistance(SEES);
            event.setCanceled(true);
        }
    }

    /** Who plays moves in their own game. */
    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof LocalPlayer player && player.isInLava() && !player.getAbilities().flying
                && Kit.SALAMANDER.isWhole(player)) {
            Vec3 way = player.getDeltaMovement();
            double up = player.input.jumping ? way.y * SWIM : player.input.shiftKeyDown ? way.y - SINK : way.y;
            player.setDeltaMovement(way.x * SWIM, up, way.z * SWIM);
        }
    }

    // ------------------------------------------------------------------ what it does, in a line

    @SubscribeEvent
    static void onTooltip(ItemTooltipEvent event) {
        String line = line(event.getItemStack());
        if (line != null && I18n.exists(line)) {
            int place = Math.min(1, event.getToolTip().size());
            event.getToolTip().add(place, Component.translatable(line).withStyle(ChatFormatting.GRAY));
        }
    }

    /** What it says is of the whole kit, and not of each piece. */
    private static String line(ItemStack stack) {
        Item item = stack.getItem();
        String start = "tooltip.magi.";
        if (item instanceof KitArmor armor) {
            return start + armor.kit().id() + "_armor";
        }
        var kit = Kit.ofTool(stack);
        if (kit.isPresent()) {
            String sword = start + kit.get().id() + "_sword";
            return item instanceof SwordItem && I18n.exists(sword) ? sword : start + kit.get().id() + "_tool";
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        return id != null && id.getNamespace().equals(Magi.ID) ? start + id.getPath() : null;
    }
}
