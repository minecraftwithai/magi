package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.japi.api.event.GatherModifiersEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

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
        return has(player, Wood.CRIMSON) ? CRIMSON_PUSH : 1;
    }

    @SubscribeEvent
    static void onModifiers(GatherModifiersEvent event) {
        ServerPlayer player = event.getEntity();
        WandItem.heldWood(player).ifPresent(wood -> {
            ResourceLocation origin = Magi.id(wood.wandName());
            switch (wood) {
                case OAK -> event.add(Modifier.flat(origin, Stat.RESERVE_MAX, OAK_MANA).onlyFor(Wizard.MANA));
                case DARK_OAK -> {
                    if (player.level().isNight()) {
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
