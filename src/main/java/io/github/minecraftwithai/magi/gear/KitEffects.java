package io.github.minecraftwithai.magi.gear;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.triangle.AbyssalArmor;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What the armors do for who wears them, and what the tools do to who is hit. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class KitEffects {
    /** Of each piece of salamander. */
    static final float LESS_FIRE = 0.2f;
    static final int BASILISK_POISON = 100;
    static final int SECONDS_ON_FIRE = 4;
    static final int SLOW = 40;
    static final int HITS_TO_SPARK = 5;
    static final float SPARK = 4;
    static final float MORE_WHEN_WET = 2;
    /** To who hits someone with the armor of lightning. */
    static final float SHOCK = 2;
    /** Under water everything takes this much longer to break. */
    private static final float UNDER_WATER = 5;
    private static final String HITS = "Hits";
    private static final AttributeModifier DEEP_STEP = new AttributeModifier(UUID.fromString("0a2f9d0e-9b0b-4e9c-8a8d-6d0f3b0b7c11"),
            "Water dragon", 1, AttributeModifier.Operation.MULTIPLY_BASE);

    /** The poison that was already made shorter. */
    private static boolean shortening;

    private KitEffects() {
    }

    /** Neither the fire nor the lava touch who wears all of it. */
    public static boolean isSafeFromFire(LivingEntity who) {
        return Kit.SALAMANDER.isWhole(who) || Kit.FIRE_DRAGON.isWhole(who);
    }

    // ------------------------------------------------------------------ who wears it

    @SubscribeEvent
    static void onAttack(LivingAttackEvent event) {
        LivingEntity who = event.getEntity();
        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.IS_FIRE) && isSafeFromFire(who) || source.is(DamageTypeTags.IS_FREEZING) && Kit.ICE_DRAGON.isWhole(who)
                || source.is(DamageTypeTags.IS_LIGHTNING) && Kit.LIGHTNING_DRAGON.isWhole(who)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onLightning(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof LivingEntity who && Kit.LIGHTNING_DRAGON.isWhole(who)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onEffect(MobEffectEvent.Applicable event) {
        MobEffectInstance effect = event.getEffectInstance();
        LivingEntity who = event.getEntity();
        if (shortening || effect.getEffect() != MobEffects.POISON) {
            return;
        }
        if (Kit.BASILISK.isWhole(who)) {
            event.setResult(Event.Result.DENY);
        } else if (Kit.SNAKE.isWhole(who) && !who.level().isClientSide) {
            event.setResult(Event.Result.DENY);
            shortening = true;
            try {
                who.addEffect(new MobEffectInstance(effect.getEffect(), effect.getDuration() / 2, effect.getAmplifier(), effect.isAmbient(),
                        effect.isVisible(), effect.showIcon()));
            } finally {
                shortening = false;
            }
        }
    }

    @SubscribeEvent
    static void onBreathe(LivingBreatheEvent event) {
        LivingEntity who = event.getEntity();
        if (event.canBreathe() || !who.isEyeInFluidType(ForgeMod.WATER_TYPE.get())) {
            return;
        }
        if (Kit.WATER_DRAGON.isWhole(who)) {
            event.setCanBreathe(true);
            event.setCanRefillAir(true);
            return;
        }
        // Each piece is 30 seconds more, and the game gives 15.
        int times = 1 + 2 * Kit.EEL.pieces(who);
        if (who.tickCount % times != 0) {
            event.setConsumeAirAmount(0);
        }
    }

    @SubscribeEvent
    static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity who = event.getEntity();
        if (who.getTicksFrozen() > 0 && Kit.ICE_DRAGON.isWhole(who)) {
            who.setTicksFrozen(0);
        }
        if (who.level().isClientSide) {
            return;
        }
        if (who.isOnFire() && isSafeFromFire(who)) {
            who.clearFire();
        }
        AttributeInstance swim = who.getAttribute(ForgeMod.SWIM_SPEED.get());
        if (swim != null && Kit.WATER_DRAGON.isWhole(who) != swim.hasModifier(DEEP_STEP)) {
            if (swim.hasModifier(DEEP_STEP)) {
                swim.removeModifier(DEEP_STEP);
            } else {
                swim.addTransientModifier(DEEP_STEP);
            }
        }
    }

    // ------------------------------------------------------------------ the blows

    /** With the hand, and not with an arrow, a spell or thorns. */
    public static Optional<LivingEntity> hitter(DamageSource source) {
        return source.getDirectEntity() instanceof LivingEntity one && one == source.getEntity() && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)
                ? Optional.of(one) : Optional.empty();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void onHurt(LivingHurtEvent event) {
        LivingEntity who = event.getEntity();
        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            event.setAmount(event.getAmount() * (1 - LESS_FIRE * Kit.SALAMANDER.pieces(who)));
        }
        hitter(event.getSource()).ifPresent(hitter -> {
            ItemStack tool = hitter.getMainHandItem();
            Kit.ofTool(tool).ifPresent(kit -> event.setAmount(event.getAmount() + touch(kit, tool, hitter, who)));
            answer(who, hitter);
        });
    }

    /** @return how much more it hurts */
    private static float touch(Kit kit, ItemStack tool, LivingEntity hitter, LivingEntity who) {
        boolean sword = tool.getItem() instanceof SwordItem;
        if (kit == Kit.BASILISK) {
            who.addEffect(new MobEffectInstance(MobEffects.POISON, BASILISK_POISON), hitter);
        }
        if (!sword) {
            return 0;
        }
        switch (kit) {
            case SALAMANDER, FIRE_DRAGON -> who.setSecondsOnFire(SECONDS_ON_FIRE);
            case ICE_DRAGON -> who.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW, 1), hitter);
            case LIGHTNING_DRAGON -> {
                CompoundTag tag = tool.getOrCreateTag();
                int hits = tag.getInt(HITS) + 1;
                tag.putInt(HITS, hits % HITS_TO_SPARK);
                if (hits >= HITS_TO_SPARK) {
                    spark(who);
                    return SPARK;
                }
            }
            case WATER_DRAGON -> {
                return hitter.isInWaterOrRain() ? MORE_WHEN_WET : 0;
            }
            default -> { }
        }
        return 0;
    }

    private static void answer(LivingEntity who, LivingEntity hitter) {
        if (Kit.ICE_DRAGON.isWhole(who)) {
            hitter.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW, 1), who);
        } else if (Kit.LIGHTNING_DRAGON.isWhole(who) && hitter.hurt(who.damageSources().thorns(who), SHOCK)) {
            spark(hitter);
        }
    }

    private static void spark(LivingEntity who) {
        if (who.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, who.getX(), who.getY(0.6), who.getZ(), 16, 0.3, 0.4, 0.3, 0.2);
            level.playSound(null, who.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 0.8f, 1.6f);
        }
    }

    // ------------------------------------------------------------------ the tools

    @SubscribeEvent
    static void onBreak(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (Kit.ofTool(player.getMainHandItem()).filter(Kit.EEL::equals).isPresent() && player.isEyeInFluidType(ForgeMod.WATER_TYPE.get())
                && !EnchantmentHelper.hasAquaAffinity(player) && !AbyssalArmor.isWhole(player)) {
            event.setNewSpeed(event.getNewSpeed() * UNDER_WATER);
        }
    }
}
