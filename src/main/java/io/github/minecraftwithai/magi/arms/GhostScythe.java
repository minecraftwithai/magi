package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.gear.KitEffects;
import io.github.minecraftwithai.magi.spell.Spells;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A whole swing reaches everyone ahead, and a part of the life it takes goes to who holds it. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class GhostScythe extends Weapon {
    private static final double REACH = 3;
    private static final double AHEAD = 0.25;
    private static final float DRAIN = 0.2f;

    public GhostScythe(Make make) {
        super(make);
    }

    /** The game asks this after the blow, and before the next one starts to gather strength. */
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity who, LivingEntity hitter) {
        if (hitter instanceof ServerPlayer player && player.getAttackStrengthScale(0.5f) > 0.9f) {
            ServerLevel level = player.serverLevel();
            Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
            for (LivingEntity one : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(REACH), one -> one != who
                    && Spells.canHit(player, one) && Blows.gap(player, one) <= REACH
                    && one.position().subtract(player.position()).multiply(1, 0, 1).normalize().dot(look) > AHEAD && player.hasLineOfSight(one))) {
                one.hurt(level.damageSources().playerAttack(player), (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE)
                        + EnchantmentHelper.getDamageBonus(stack, one.getMobType()));
            }
            Vec3 at = player.position().add(look.scale(1.5));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, player.getY(0.5), at.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.SCULK_SOUL, at.x, player.getY(0.5), at.z, 8, 0.8, 0.3, 0.8, 0.03);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1, 0.7f);
        }
        return super.hurtEnemy(stack, who, hitter);
    }

    @SubscribeEvent
    static void onDamage(LivingDamageEvent event) {
        KitEffects.hitter(event.getSource()).filter(hitter -> hitter.getMainHandItem().getItem() instanceof GhostScythe)
                .ifPresent(hitter -> hitter.heal(Math.min(event.getAmount(), event.getEntity().getHealth()) * DRAIN));
    }
}
