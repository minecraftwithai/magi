package io.github.minecraftwithai.magi.creature.haunted;

import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Throws fire from afar, goes away in the smoke when someone is near, and spoils the food they carry. */
public final class DarkSorcerer extends Beast implements Enemy {
    private static final Act FIRE = Act.of("cast_fire", 26, 11);
    private static final Act SMOKE = Act.of("cast_smoke", 40, 26);
    private static final Act CURSE = Act.of("curse_food", 48, 20);
    private static final int TRIES = 16;
    private static final int AWAY = 9;

    public DarkSorcerer(EntityType<? extends DarkSorcerer> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.1, 9, 16, List.of(
                Attack.far(FIRE, 0, 16, 10, Blows.spit(Spit.Kind.FIRE, 1, 1.1)),
                Attack.near(SMOKE, 4, 160, this::vanish),
                Attack.far(CURSE, 0, 10, 400, this::curse).when(one -> one instanceof Player player && food(player) >= 0))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    public boolean castsFire() {
        return mover().isDoing(FIRE);
    }

    private void vanish(Mob me, LivingEntity target) {
        ServerLevel level = (ServerLevel) level();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5), getZ(), 60, 0.6, 0.9, 0.6, 0.04);
        playSound(SoundEvents.FIRE_EXTINGUISH, 1, 0.7f);
        if (distanceTo(target) < 5) {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50), this);
        }
        for (int i = 0; i < TRIES; i++) {
            double x = getX() + random.nextIntBetweenInclusive(-AWAY, AWAY);
            double z = getZ() + random.nextIntBetweenInclusive(-AWAY, AWAY);
            if (target.distanceToSqr(x, target.getY(), z) > 30 && randomTeleport(x, getY() + random.nextIntBetweenInclusive(-2, 2), z, false)) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5), getZ(), 30, 0.4, 0.8, 0.4, 0.02);
                return;
            }
        }
    }

    private static int food(Player player) {
        for (int i = 0; i < 9; i++) {
            ItemStack one = player.getInventory().getItem(i);
            if (one.isEdible() && !one.is(Items.ROTTEN_FLESH) && !one.hasTag() && one.getRarity() == Rarity.COMMON) {
                return i;
            }
        }
        return -1;
    }

    /** One piece of it, not all. */
    private void curse(Mob me, LivingEntity target) {
        if (target instanceof Player player && food(player) >= 0 && distanceTo(player) < 14) {
            player.getInventory().getItem(food(player)).shrink(1);
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.ROTTEN_FLESH));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160), this);
            player.displayClientMessage(Component.translatable("magi.sorcerer.curse"), true);
            playSound(SoundEvents.EVOKER_CAST_SPELL, 1, 0.7f);
            ((ServerLevel) level()).sendParticles(ParticleTypes.WITCH, player.getX(), player.getY(0.5), player.getZ(), 20, 0.4, 0.5, 0.4, 0);
        }
    }

    @Override
    protected List<String> colors() {
        return List.of("forest", "midnight", "violet");
    }

    @Override
    public Stance stance() {
        return Stance.of(mover().isMoving() ? "walk" : "idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.EVOKER_AMBIENT, SoundEvents.EVOKER_HURT, SoundEvents.EVOKER_DEATH, 0.85f);
    }

    @Override
    protected int deathTicks() {
        return 36;
    }
}
