package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.japi.api.event.GatherModifiersEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wizard.Wizard;
import io.github.minecraftwithai.magi.world.Nights;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/**
 * What the wood of the wand gives to the wizard who holds it: a small habit, never strength, which is of the core. All
 * of it is decided in the server.
 */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class WoodEffects {
    static final double OAK_MANA = 10;
    static final float SPRUCE_BITE = 1;
    static final double SPRUCE_RANGE = 16;
    static final double JUNGLE_RANGE = 12;
    static final int JUNGLE_WAIT = 200;
    static final float ACACIA_THORN = 1;
    static final double DARK_OAK_RANGE = 0.1;
    static final float MANGROVE_KNOCKBACK = 0.7f;
    static final double CHERRY_DURATION = 0.1;
    static final double BAMBOO_COOLDOWN = -0.05;
    static final double CRIMSON_PUSH = 1.25;
    static final double WARPED_RANGE = 2;
    static final double ANCIENT_PUSH = 5;
    /** And up, so that the ground does not stop them. */
    static final double ANCIENT_LIFT = 0.25;
    static final float WILLOW_DRINK = 0.25f;
    /** At least half a heart. */
    static final float WILLOW_SIP = 1;
    static final int GLOOM_GLOW = 100;
    /** The water holds who is pushed in it: this is what it takes away. */
    static final double COCONUT_PUSH = 1.5;
    /** As the anchor of the ship: for each block that there is between the two, until this speed, and not when they are already near. */
    static final double SHIPWRECK_PULL = 0.08;
    static final double SHIPWRECK_FASTEST = 1.4;
    static final double SHIPWRECK_NEAR = 2;
    private static final double SHIPWRECK_LIFT = 0.25;

    private static final int DROPS = 10;
    private static final String JUNGLE_NEAR = "magi:jungle_near";
    private static final String JUNGLE_NEXT = "magi:jungle_next";

    private WoodEffects() {
    }

    /** Whether it is a wizard with a wand of this wood in the hand. */
    public static boolean has(Entity who, Wood wood) {
        return who instanceof ServerPlayer player && WandItem.heldWood(player).equals(Optional.of(wood)) && Wizard.is(player);
    }

    /** How much more the spells of this player push. */
    public static double push(ServerPlayer player) {
        return has(player, Wood.CRIMSON) ? CRIMSON_PUSH : crossesWater(player) && player.isInWater() ? COCONUT_PUSH : 1;
    }

    /** Coconut: the water does not put out nor slow down the spells. */
    public static boolean crossesWater(ServerPlayer player) {
        return has(player, Wood.COCONUT);
    }

    /**
     * Shipwreck: the spell brings who it hits near, and does not push them.
     *
     * @return if the wand is of that wood
     */
    public static boolean pull(ServerPlayer player, LivingEntity target) {
        if (!has(player, Wood.SHIPWRECK)) {
            return false;
        }
        Vec3 way = player.position().subtract(target.position());
        double firm = Math.max(0, 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (way.length() > SHIPWRECK_NEAR && firm > 0) {
            Vec3 pulled = way.normalize().scale(Math.min(SHIPWRECK_FASTEST, way.length() * SHIPWRECK_PULL) * firm);
            target.setDeltaMovement(pulled.add(0, target.isInWater() ? 0 : SHIPWRECK_LIFT * firm, 0));
            target.hurtMarked = true;
        }
        return true;
    }

    /** The push of a spell that was shot: that of the ancient wood throws them far. */
    public static void shotPush(ServerPlayer player, LivingEntity target, Vec3 way, double strength) {
        if (pull(player, target)) {
            return;
        }
        boolean far = has(player, Wood.ANCIENT);
        target.knockback(strength * (far ? ANCIENT_PUSH : push(player)), -way.x, -way.z);
        if (far) {
            double firm = 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            target.push(0, ANCIENT_LIFT * Math.max(0, firm), 0);
            target.hurtMarked = true;
        }
    }

    /** Blood willow: part of the life that a spell takes comes to the wizard. */
    public static void drink(ServerPlayer player, LivingEntity target, float taken) {
        if (taken > 0 && has(player, Wood.BLOOD_WILLOW) && player.getHealth() < player.getMaxHealth()) {
            player.heal(Math.max(WILLOW_SIP, taken * WILLOW_DRINK));
            Vec3 from = target.getBoundingBox().getCenter();
            Vec3 way = player.getEyePosition().subtract(0, 0.5, 0).subtract(from);
            DustParticleOptions blood = new DustParticleOptions(new Vector3f(0.66f, 0.06f, 0.12f), 1);
            for (int i = 1; i <= DROPS; i++) {
                Vec3 at = from.add(way.scale((double) i / DROPS));
                player.serverLevel().sendParticles(blood, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
            }
        }
    }

    /** Gloom: who a spell hits shines in the dark and through the walls. */
    public static void mark(ServerPlayer player, LivingEntity target) {
        if (has(player, Wood.GLOOM)) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOOM_GLOW, 0, false, false), player);
        }
    }

    /** Fairy: no fall hurts. */
    @SubscribeEvent
    static void onFall(LivingFallEvent event) {
        if (has(event.getEntity(), Wood.FAIRY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onModifiers(GatherModifiersEvent event) {
        ServerPlayer player = event.getEntity();
        WandItem.heldWood(player).ifPresent(wood -> {
            ResourceLocation origin = Magi.id(wood.wandName());
            switch (wood) {
                case OAK -> event.add(Modifier.flat(origin, Stat.RESERVE_MAX, OAK_MANA).onlyFor(Wizard.MANA));
                case DARK_OAK -> {
                    if (Nights.isNight(player)) {
                        event.add(Modifier.percent(origin, Stat.RANGE, DARK_OAK_RANGE));
                    }
                }
                case CHERRY -> event.add(Modifier.percent(origin, Stat.DURATION, CHERRY_DURATION));
                case BAMBOO -> event.add(Modifier.percent(origin, Stat.COOLDOWN, BAMBOO_COOLDOWN));
                case WARPED -> event.add(Modifier.flat(origin, Stat.RANGE, WARPED_RANGE).onlyFor(Spells.LEVITATE));
                default -> { }
            }
        });
    }

    /** Spruce: the wolves of the wizard bite harder near them. */
    @SubscribeEvent
    static void onHurt(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof Wolf wolf && wolf.isTame() && wolf.getOwner() != null
                && has(wolf.getOwner(), Wood.SPRUCE) && wolf.distanceTo(wolf.getOwner()) <= SPRUCE_RANGE) {
            event.setAmount(event.getAmount() + SPRUCE_BITE);
        }
    }

    /** Acacia: who hits from near takes a thorn. Never for magic, thorns or explosions, or two wizards would go on forever. */
    @SubscribeEvent
    static void onDamage(LivingDamageEvent event) {
        DamageSource source = event.getSource();
        if (event.getAmount() > 0 && event.getEntity() instanceof ServerPlayer player && source.getEntity() instanceof LivingEntity attacker
                && attacker != player && source.getDirectEntity() == attacker && !isMagic(source)
                && has(player, Wood.ACACIA) && WorldRules.canHarm(player, attacker)) {
            attacker.hurt(player.damageSources().thorns(player), ACACIA_THORN);
        }
    }

    private static boolean isMagic(DamageSource source) {
        return source.is(DamageTypeTags.WITCH_RESISTANT_TO) || source.is(DamageTypeTags.IS_EXPLOSION);
    }

    /** Mangrove: roots in the ground. */
    @SubscribeEvent
    static void onKnockBack(LivingKnockBackEvent event) {
        if (has(event.getEntity(), Wood.MANGROVE)) {
            event.setStrength(event.getStrength() * MANGROVE_KNOCKBACK);
        }
    }

    /** Jungle: the parrot calls, from where the monster is, when one comes near. */
    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player.tickCount % 20 == 0 && event.player instanceof ServerPlayer player
                && has(player, Wood.JUNGLE)) {
            watch(player);
        }
    }

    private static void watch(ServerPlayer player) {
        Optional<LivingEntity> monster = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(JUNGLE_RANGE),
                one -> one instanceof Enemy && one.isAlive() && !one.isInvisible()).stream()
                .min(Comparator.comparingDouble(player::distanceToSqr));
        CompoundTag data = player.getPersistentData();
        long now = player.level().getGameTime();
        if (monster.isPresent() && !data.getBoolean(JUNGLE_NEAR) && now >= data.getLong(JUNGLE_NEXT)) {
            LivingEntity one = monster.get();
            player.connection.send(new ClientboundSoundPacket(Holder.direct(SoundEvents.PARROT_AMBIENT),
                    SoundSource.PLAYERS, one.getX(), one.getY(), one.getZ(), 1, 0.8f, player.getRandom().nextLong()));
            data.putLong(JUNGLE_NEXT, now + JUNGLE_WAIT);
        }
        data.putBoolean(JUNGLE_NEAR, monster.isPresent());
    }
}
