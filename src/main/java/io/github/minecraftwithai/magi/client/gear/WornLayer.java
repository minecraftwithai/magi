package io.github.minecraftwithai.magi.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minecraftwithai.magi.arms.GolemGauntlet;
import io.github.minecraftwithai.magi.arms.InvisibilityCloak;
import io.github.minecraftwithai.magi.arms.SpiderGloves;
import io.github.minecraftwithai.magi.arms.WolfHood;
import io.github.minecraftwithai.magi.client.body.Piece;
import io.github.minecraftwithai.magi.gear.Kit;
import io.github.minecraftwithai.magi.gear.KitArmor;
import io.github.minecraftwithai.magi.triangle.AbyssalArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** What stands out of the armors, and the pieces that are worn without one. */
final class WornLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    /** The stone of the gauntlet starts to be seen after this. */
    private static final int STONE = 4;

    WornLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T who, float limbSwing, float limbSwingAmount, float partialTick,
                       float age, float headYaw, float headPitch) {
        M model = getParentModel();
        ItemStack head = who.getItemBySlot(EquipmentSlot.HEAD);
        if (head.getItem() instanceof KitArmor armor) {
            put(armor.kit().id(), armor.look(), head, pose, buffers, light, model.head, part(armor.kit(), "head"));
        } else if (head.getItem() instanceof WolfHood) {
            put("wolf_hood", "wolf_hood", head, pose, buffers, light, model.head, "hood");
            put("wolf_hood", "wolf_hood", head, pose, buffers, light, model.body, "collar");
        } else if (AbyssalArmor.hasVisor(head)) {
            put(AbyssalArmor.isVisorUp(head) ? "abyssal_visor_up" : "abyssal_visor", "abyssal_visor", head, pose, buffers, light, model.head, "head");
        }
        ItemStack chest = who.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof KitArmor armor) {
            String kit = armor.kit().id();
            put(kit, armor.look(), chest, pose, buffers, light, model.body, part(armor.kit(), "back"));
            put(kit, armor.look(), chest, pose, buffers, light, model.rightArm, "right_pad");
            put(kit, armor.look(), chest, pose, buffers, light, model.leftArm, "left_pad");
        } else if (chest.getItem() instanceof InvisibilityCloak && !who.isInvisible()) {
            String cloak = "invisibility_cloak";
            // Over another helmet, the hood stays down.
            if (head.isEmpty()) {
                put(cloak, cloak, chest, pose, buffers, light, model.head, "hood");
            }
            put(cloak, cloak, chest, pose, buffers, light, model.body, "mantle");
            put(cloak, cloak, chest, pose, buffers, light, model.rightArm, "right_shoulder");
            put(cloak, cloak, chest, pose, buffers, light, model.leftArm, "left_shoulder");
        }
        for (HumanoidArm arm : HumanoidArm.values()) {
            hand(pose, buffers, light, who, arm, arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm);
        }
    }

    private void hand(PoseStack pose, MultiBufferSource buffers, int light, T who, HumanoidArm arm, ModelPart part) {
        ItemStack held = who.getMainArm() == arm ? who.getMainHandItem() : who.getOffhandItem();
        ItemStack gloves = held.getItem() instanceof SpiderGloves || !held.isEmpty() ? held : who.getMainHandItem();
        pose.pushPose();
        part.translateAndRotate(pose);
        if (held.getItem() instanceof GolemGauntlet) {
            glove(held, arm, pose, buffers, light);
            if (who.isUsingItem() && who.getUseItem() == held && who.getTicksUsingItem() > STONE) {
                // Over the open hand, that is up.
                pose.translate(arm == HumanoidArm.RIGHT ? -0.06f : 0.06f, 1.25f, 0);
                stone(who, pose, buffers, light, 0.7f);
            }
        } else if (gloves.getItem() instanceof SpiderGloves) {
            glove(gloves, arm, pose, buffers, light);
        }
        pose.popPose();
    }

    /** On an arm where the game already is. */
    static void glove(ItemStack stack, HumanoidArm arm, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean right = arm == HumanoidArm.RIGHT;
        if (stack.getItem() instanceof GolemGauntlet) {
            Piece.of("golem_gauntlet").drawOn("glove", !right, pose, buffers, "golem_gauntlet", light, stack.hasFoil());
        } else {
            Piece.of("spider_gloves").drawOn(right ? "right_glove" : "left_glove", false, pose, buffers, "spider_gloves", light, stack.hasFoil());
        }
    }

    static void stone(LivingEntity who, PoseStack pose, MultiBufferSource buffers, int light, float size) {
        BlockState ground = GolemGauntlet.ground(who);
        if (ground.isAir()) {
            return;
        }
        pose.pushPose();
        pose.scale(size, size, size);
        pose.mulPose(Axis.YP.rotationDegrees(20));
        pose.translate(-0.5f, -0.5f, -0.5f);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(ground, pose, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }

    /** The eel has only its crest there. */
    private static String part(Kit kit, String where) {
        return where + (kit == Kit.EEL ? "_ridge" : "_base");
    }

    private static void put(String piece, String image, ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, ModelPart on, String part) {
        if (!on.visible) {
            return;
        }
        pose.pushPose();
        on.translateAndRotate(pose);
        Piece.of(piece).drawOn(part, false, pose, buffers, image, light, stack.hasFoil());
        pose.popPose();
    }
}
