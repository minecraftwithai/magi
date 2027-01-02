package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.world.Lands;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What the peoples of the grove (fairies, elves and unicorns) feel for each other, and who is kind there. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class Grove {
    private static final double NEAR = 24;
    private static final double SEEN = 16;
    /** From one side of the largest of their homes to the other. */
    private static final double HOME = 48;
    private static final TagKey<Block> ANCIENT_LOGS = BlockTags.create(Magi.id("ancient_logs"));
    /** A player just touched it, or threw a potion at it: what it heals now is thanks to them. */
    private static final String HELPER = "magi:helper";
    private static final String HELPED = "magi:helped";
    private static final int THANKS = 3;

    private Grove() {
    }

    /** Who kills one of them is the enemy of all the others near. */
    static void mourn(Beast lost, DamageSource source) {
        if (source.getEntity() instanceof LivingEntity killer && killer != lost) {
            around(lost, NEAR, Beast.class).filter(one -> one.canAttack(killer)).forEach(one -> one.setTarget(killer));
        }
    }

    /** Whoever fells the tree of the elves wakes all of them, and the fairies do not share the flowers of their village. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if (event.getState().is(ANCIENT_LOGS) && Lands.isIn(level, event.getPos(), Lands.ANCIENT_TREE)) {
                wake(level, event.getPos(), GroveElf.class, event.getPlayer());
            } else if (event.getState().is(BlockTags.FLOWERS) && Lands.isIn(level, event.getPos(), Lands.FAIRY_VILLAGE)) {
                wake(level, event.getPos(), OrchidFairy.class, event.getPlayer());
            }
        }
    }

    private static void wake(ServerLevel level, BlockPos pos, Class<? extends Beast> people, Player player) {
        level.getEntitiesOfClass(people, new AABB(pos).inflate(HOME), one -> one.isAlive() && one.canAttack(player)).forEach(one -> one.setTarget(player));
    }

    private static <T extends LivingEntity> Stream<T> around(LivingEntity who, double far, Class<T> type) {
        return who.level().getEntitiesOfClass(type, who.getBoundingBox().inflate(far), one -> one != who && one.isAlive()
                && (one instanceof OrchidFairy || one instanceof GroveElf || one instanceof PearlUnicorn)).stream();
    }

    private static boolean feels(LivingEntity one) {
        return one instanceof Animal || one instanceof OrchidFairy;
    }

    private static void remember(LivingEntity one, Player player) {
        CompoundTag data = one.getPersistentData();
        data.putUUID(HELPER, player.getUUID());
        data.putLong(HELPED, one.level().getGameTime());
    }

    @SubscribeEvent
    static void onTouch(PlayerInteractEvent.EntityInteract event) {
        if (!event.getLevel().isClientSide && event.getTarget() instanceof LivingEntity one && feels(one)) {
            remember(one, event.getEntity());
        }
    }

    @SubscribeEvent
    static void onPotion(ProjectileImpactEvent event) {
        if (!event.getEntity().level().isClientSide && event.getProjectile() instanceof ThrownPotion potion && potion.getOwner() instanceof Player player) {
            potion.level().getEntitiesOfClass(LivingEntity.class, new AABB(potion.blockPosition()).inflate(4, 2, 4), Grove::feels)
                    .forEach(one -> remember(one, player));
        }
    }

    @SubscribeEvent
    static void onHeal(LivingHealEvent event) {
        LivingEntity one = event.getEntity();
        if (one.level().isClientSide || !feels(one) || event.getAmount() < 1 || one.getHealth() >= one.getMaxHealth()
                || !one.getPersistentData().hasUUID(HELPER) || one.level().getGameTime() - one.getPersistentData().getLong(HELPED) > THANKS) {
            return;
        }
        UUID helper = one.getPersistentData().getUUID(HELPER);
        Player player = one.level().getPlayerByUUID(helper);
        if (player != null) {
            around(one, SEEN, PearlUnicorn.class).findFirst().ifPresent(unicorn -> unicorn.saw(player));
        }
    }
}
