package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.client.gear.GearLooks;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** One of tusks, that hurts who hits it, and one of giant, that no axe takes down. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class Shield extends ShieldItem {
    public enum Kind {
        TUSK, GIANT
    }

    private static final float TUSKS = 3;
    private static final AttributeModifier HEAVY = new AttributeModifier(UUID.fromString("7c1e1f0c-4a5b-4b8a-8a51-9a7c0d2e5f31"),
            "Giant shield", -0.4, AttributeModifier.Operation.MULTIPLY_TOTAL);

    private final Kind kind;
    private final Supplier<? extends ItemLike> mends;

    public Shield(Kind kind, Supplier<? extends ItemLike> mends, Properties properties) {
        super(properties);
        this.kind = kind;
        this.mends = mends;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearLooks.solid());
    }

    /** A banner does not change it. */
    @Override
    public String getDescriptionId(ItemStack stack) {
        return getDescriptionId();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return with.is(mends.get().asItem());
    }

    private static boolean isBehind(LivingEntity who, Kind kind) {
        return who.isBlocking() && who.getUseItem().getItem() instanceof Shield shield && shield.kind == kind;
    }

    /** The game would take the shield down after this blow: instead of it, the blow ends here. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide && isBehind(player, Kind.GIANT)
                && event.getSource().getDirectEntity() instanceof LivingEntity hitter && player.isDamageSourceBlocked(event.getSource())
                && hitter.getMainHandItem().canDisableShield(player.getUseItem(), player, hitter)) {
            event.setCanceled(true);
            player.getUseItem().hurtAndBreak(1 + (int) event.getAmount(), player, one -> one.broadcastBreakEvent(one.getUsedItemHand()));
            hitter.knockback(0.5, player.getX() - hitter.getX(), player.getZ() - hitter.getZ());
            player.level().playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, player.getSoundSource(), 1, 0.8f);
        }
    }

    @SubscribeEvent
    static void onBlock(ShieldBlockEvent event) {
        LivingEntity who = event.getEntity();
        if (isBehind(who, Kind.TUSK) && event.getDamageSource().getDirectEntity() instanceof LivingEntity hitter
                && hitter == event.getDamageSource().getEntity()) {
            hitter.hurt(who.damageSources().thorns(who), TUSKS);
        }
    }

    @SubscribeEvent
    static void onTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Player player) {
            AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed.hasModifier(HEAVY) != isBehind(player, Kind.GIANT)) {
                if (speed.hasModifier(HEAVY)) {
                    speed.removeModifier(HEAVY);
                } else {
                    speed.addTransientModifier(HEAVY);
                }
            }
        }
    }
}
