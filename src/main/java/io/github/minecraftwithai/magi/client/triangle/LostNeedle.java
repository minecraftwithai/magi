package io.github.minecraftwithai.magi.client.triangle;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.world.Storms;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** In the Triangle neither the compass nor who is drawn on the map knows where to look: they only turn. */
public final class LostNeedle {
    private static final ResourceLocation ANGLE = ResourceLocation.withDefaultNamespace("angle");
    /** In ticks. */
    private static final float ROUND = 34;

    private LostNeedle() {
    }

    /** From 0 to 1. It goes faster, slower, and sometimes back. */
    public static float turn(long time) {
        return Mth.positiveModulo((time + 11 * Mth.sin(time / 9f)) / ROUND, 1);
    }

    private static boolean isLost(Entity who) {
        return Storms.isEndless(who.level(), who.blockPosition());
    }

    @Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        static void onSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ItemPropertyFunction before = ItemProperties.getProperty(Items.COMPASS, ANGLE);
                if (before != null) {
                    ItemProperties.register(Items.COMPASS, ANGLE, (stack, level, holder, seed) -> {
                        Entity where = holder != null ? holder : stack.getEntityRepresentation();
                        return where != null && isLost(where) ? turn(where.level().getGameTime()) : before.call(stack, level, holder, seed);
                    });
                }
            });
        }
    }

    @Mod.EventBusSubscriber(modid = Magi.ID, value = Dist.CLIENT)
    static final class Maps {
        private Maps() {
        }

        @SubscribeEvent
        static void onTick(TickEvent.ClientTickEvent event) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (event.phase != TickEvent.Phase.END || player == null || !isLost(player)) {
                return;
            }
            for (InteractionHand hand : InteractionHand.values()) {
                lose(player.getItemInHand(hand), player.level());
            }
        }

        /** The server only tells again what is on the map when it changes, and out of here it soon does. */
        private static void lose(ItemStack stack, Level level) {
            MapItemSavedData map = stack.getItem() instanceof MapItem ? MapItem.getSavedData(stack, level) : null;
            if (map == null) {
                return;
            }
            List<MapDecoration> drawn = new ArrayList<>();
            map.getDecorations().forEach(one -> drawn.add(one.getType() == MapDecoration.Type.PLAYER
                    ? new MapDecoration(one.getType(), one.getX(), one.getY(), (byte) (turn(level.getGameTime()) * 16), one.getName()) : one));
            map.addClientSideDecorations(drawn);
        }
    }
}
