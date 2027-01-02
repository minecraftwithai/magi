package io.github.minecraftwithai.magi.triangle;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What the abyssal armor does. To see well in the water is of the eyes: it is in the client. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class AbyssalEffects {
    /** With the eyes in the water everything takes this much longer to break, and without the feet on the ground, this much again. */
    private static final float SLOWER = 5;
    /** Under ten seconds the eyes start to blink. */
    private static final int SEES = 300;
    private static final int AGAIN = 40;

    private AbyssalEffects() {
    }

    @SubscribeEvent
    static void onBreak(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!player.isInWater() || !AbyssalArmor.isWhole(player)) {
            return;
        }
        float speed = event.getNewSpeed();
        if (player.isEyeInFluidType(ForgeMod.WATER_TYPE.get()) && !EnchantmentHelper.hasAquaAffinity(player)) {
            speed *= SLOWER;
        }
        if (!player.onGround()) {
            speed *= SLOWER;
        }
        event.setNewSpeed(speed);
    }

    /** Puts the visor down, or up. */
    public static void turnVisor(ServerPlayer player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!AbyssalArmor.hasVisor(helmet)) {
            return;
        }
        boolean up = !AbyssalArmor.isVisorUp(helmet);
        AbyssalArmor.setVisorUp(helmet, up);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.6f, up ? 1.5f : 1.2f);
        look(player);
    }

    @SubscribeEvent
    static void onTick(LivingEvent.LivingTickEvent event) {
        if (!event.getEntity().level().isClientSide && event.getEntity() instanceof Player player) {
            look(player);
        }
    }

    private static void look(LivingEntity who) {
        MobEffectInstance sight = who.getEffect(MobEffects.NIGHT_VISION);
        if (AbyssalArmor.seesThroughVisor(who)) {
            if (sight == null || isOfVisor(sight) && sight.getDuration() < SEES - AGAIN) {
                who.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, SEES, 0, true, false, false));
            }
        } else if (sight != null && isOfVisor(sight)) {
            who.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    /** And not of a potion, which is seen around who drank it. */
    private static boolean isOfVisor(MobEffectInstance sight) {
        return sight.isAmbient() && !sight.isVisible() && !sight.showIcon() && sight.getDuration() <= SEES;
    }
}
