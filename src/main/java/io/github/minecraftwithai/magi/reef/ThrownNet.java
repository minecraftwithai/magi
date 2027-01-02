package io.github.minecraftwithai.magi.reef;

import io.github.minecraftwithai.japi.api.WorldRules;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.creature.sea.StormEel;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Holds the first small creature of the water that it meets, for some seconds. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class ThrownNet extends ThrowableItemProjectile {
    public static final TagKey<EntityType<?>> CATCHES = TagKey.create(Registries.ENTITY_TYPE, Magi.id("net_catches"));
    public static final int HOLDS = 100;
    private static final EntityDataAccessor<Integer> CAUGHT = SynchedEntityData.defineId(ThrownNet.class, EntityDataSerializers.INT);
    private static final int NOBODY = -1;
    private static final int LOST = 200;
    /** The water slows it down much less than a snowball. */
    private static final double GLIDES = 0.97;
    private static final float BURST = 2;

    private int held;
    private Vec3 place = Vec3.ZERO;

    public ThrownNet(EntityType<? extends ThrownNet> type, Level level) {
        super(type, level);
    }

    ThrownNet(LivingEntity thrower) {
        super(MagiReef.NET.get(), thrower, thrower.level());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CAUGHT, NOBODY);
    }

    @Override
    protected Item getDefaultItem() {
        return MagiReef.FISHING_NET.get();
    }

    /** Who is in it. */
    @Nullable
    public Mob caught() {
        int id = entityData.get(CAUGHT);
        return id != NOBODY && level().getEntity(id) instanceof Mob mob ? mob : null;
    }

    public static Optional<ThrownNet> around(Entity who) {
        return who.level().getEntitiesOfClass(ThrownNet.class, who.getBoundingBox().inflate(1), net -> net.caught() == who).stream().findFirst();
    }

    @Override
    public void tick() {
        if (entityData.get(CAUGHT) != NOBODY) {
            baseTick();
            hold();
            return;
        }
        Vec3 way = getDeltaMovement();
        super.tick();
        if (!isRemoved() && isInWater() && entityData.get(CAUGHT) == NOBODY) {
            setDeltaMovement(way.scale(GLIDES).subtract(0, getGravity() / 2, 0));
        }
        if (!level().isClientSide && tickCount > LOST) {
            fall();
        }
    }

    private void hold() {
        Mob mob = caught();
        if (level().isClientSide) {
            if (mob != null) {
                setPos(mob.position());
            }
            return;
        }
        if (mob == null || !mob.isAlive() || ++held > HOLDS) {
            fall();
            return;
        }
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.setDeltaMovement(Vec3.ZERO);
        mob.setPos(place);
        setPos(place);
    }

    /** It comes off, and can be picked up. */
    private void fall() {
        if (!(getOwner() instanceof Player player) || !player.getAbilities().instabuild) {
            spawnAtLocation(new ItemStack(getDefaultItem()));
        }
        discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && target instanceof Mob && target.getType().is(CATCHES) && around(target).isEmpty()
                && (!(getOwner() instanceof ServerPlayer player) || WorldRules.canHarm(player, target));
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level().isClientSide || !(hit.getEntity() instanceof Mob mob)) {
            return;
        }
        place = mob.position();
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
        setPos(place);
        entityData.set(CAUGHT, mob.getId());
        playSound(SoundEvents.WOOL_PLACE, 1, 0.7f);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!level().isClientSide) {
            fall();
        }
    }

    /** A creature in the net goes into an empty bucket, with the water it was in. */
    @SubscribeEvent
    static void onTake(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!held.is(Items.BUCKET) || !(event.getTarget() instanceof Bucketable fish) || !event.getTarget().isAlive()) {
            return;
        }
        around(event.getTarget()).ifPresent(net -> {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            event.getTarget().playSound(fish.getPickupSound(), 1, 1);
            if (!event.getLevel().isClientSide) {
                ItemStack full = fish.getBucketItemStack();
                fish.saveToBucketTag(full);
                player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(held, player, full, false));
                event.getTarget().discard();
                net.fall();
            }
        });
    }

    /** The eel lets all of its lightning go at once. It breaks no block. */
    @SubscribeEvent
    static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof StormEel eel && eel.level() instanceof ServerLevel level) {
            around(eel).ifPresent(net -> {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, eel.getX(), eel.getY(0.5), eel.getZ(), 60, 1, 0.6, 1, 0.4);
                level.explode(eel, eel.getX(), eel.getY(0.5), eel.getZ(), BURST, Level.ExplosionInteraction.NONE);
                net.discard();
            });
        }
    }
}
