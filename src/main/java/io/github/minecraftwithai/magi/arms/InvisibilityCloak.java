package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Worn instead of a chestplate. Who crouches in it is not seen from far; to hit or to be hit ends it for some seconds. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class InvisibilityCloak extends Item implements Equipable {
    /** Nearer than this, it hides nobody. */
    private static final double NEAR = 3;
    private static final int FOUND = 100;
    private static final String HIDDEN = Magi.ID + ":hidden";

    public InvisibilityCloak(Properties properties) {
        super(properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    private static boolean wears(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof InvisibilityCloak;
    }

    public static boolean isHidden(Player player) {
        return wears(player) && player.isCrouching() && !player.getCooldowns().isOnCooldown(player.getItemBySlot(EquipmentSlot.CHEST).getItem());
    }

    private static void found(Player player) {
        if (wears(player)) {
            player.getCooldowns().addCooldown(player.getItemBySlot(EquipmentSlot.CHEST).getItem(), FOUND);
        }
    }

    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player.level() instanceof ServerLevel level)) {
            return;
        }
        Player player = event.player;
        boolean hidden = isHidden(player);
        boolean before = player.getPersistentData().getBoolean(HIDDEN);
        if (hidden != before) {
            player.getPersistentData().putBoolean(HIDDEN, hidden);
            player.setInvisible(hidden || player.hasEffect(MobEffects.INVISIBILITY));
            level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY(0.5), player.getZ(), 20, 0.3, 0.5, 0.3, 0);
        }
        if (hidden && player.tickCount % 10 == 0) {
            // The ones that already ran after them lose them.
            level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(40), mob -> mob.getTarget() == player && mob.distanceTo(player) > NEAR + mob.getBbWidth())
                    .forEach(mob -> mob.setTarget(null));
        }
    }

    @SubscribeEvent
    static void onSeen(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && isHidden(player) && event.getLookingEntity() != null
                && event.getLookingEntity().distanceTo(player) > NEAR + event.getLookingEntity().getBbWidth()) {
            event.modifyVisibility(0);
        }
    }

    @SubscribeEvent
    static void onHit(AttackEntityEvent event) {
        found(event.getEntity());
    }

    @SubscribeEvent
    static void onHurt(LivingDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            found(player);
        }
        if (event.getSource().getEntity() instanceof Player player && event.getEntity() != player) {
            found(player);
        }
    }
}
