package io.github.minecraftwithai.magi.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.minecraftwithai.magi.client.body.Piece;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.ForgeRegistries;

/** How the items that are more than a picture are drawn. */
public final class GearLooks {
    private GearLooks() {
    }

    /** In 3D in the hand, from the piece with its name. */
    public static IClientItemExtensions solid() {
        return new Solid();
    }

    /** In 3D, and the arm points with it while it is used. */
    public static IClientItemExtensions staff() {
        return new Solid() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity who, InteractionHand hand, ItemStack stack) {
                return who.isUsingItem() && who.getUsedItemHand() == hand ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
            }
        };
    }

    /** The armor of the game is not drawn: only what {@link WornLayer} puts on. */
    public static IClientItemExtensions onlyPiece() {
        return new IClientItemExtensions() {
            private HumanoidModel<?> nothing;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity who, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (nothing == null) {
                    nothing = new HumanoidModel<>(nothing().bakeRoot());
                }
                return nothing;
            }
        };
    }

    private static LayerDefinition nothing() {
        MeshDefinition mesh = new MeshDefinition();
        for (String part : new String[] {"head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"}) {
            mesh.getRoot().addOrReplaceChild(part, CubeListBuilder.create(), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 16, 16);
    }

    private static class Solid implements IClientItemExtensions {
        private BlockEntityWithoutLevelRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new PieceRenderer();
            }
            return renderer;
        }
    }

    private static final class PieceRenderer extends BlockEntityWithoutLevelRenderer {
        PieceRenderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            String name = ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath();
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            Piece.of(name).draw(pose, buffers, name, light, overlay, stack.hasFoil());
            pose.popPose();
        }
    }
}
