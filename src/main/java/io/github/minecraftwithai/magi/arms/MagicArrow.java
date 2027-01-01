package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiGear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The one of griffin does not fall. The one of ghost goes through shields, and through one wall. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class MagicArrow extends AbstractArrow {
    public enum Kind {
        GRIFFIN, GHOST
    }

    private static final EntityDataAccessor<Byte> KIND = SynchedEntityData.defineId(MagicArrow.class, EntityDataSerializers.BYTE);
    /** Something that does not fall has to end somewhere. */
    private static final int FLIGHT = 120;
    /** A wall of one block, also when it is crossed from corner to corner. */
    private static final double WALL = 1.75;
    private static final double STEP = 0.05;

    private boolean crossed;

    public MagicArrow(EntityType<? extends MagicArrow> type, Level level) {
        super(type, level);
    }

    MagicArrow(Kind kind, LivingEntity who) {
        super(MagiEntities.MAGIC_ARROW.get(), who, who.level());
        become(kind);
    }

    MagicArrow(Kind kind, Level level, double x, double y, double z) {
        super(MagiEntities.MAGIC_ARROW.get(), x, y, z, level);
        become(kind);
    }

    private void become(Kind kind) {
        entityData.set(KIND, (byte) kind.ordinal());
        setNoGravity(kind == Kind.GRIFFIN);
    }

    public Kind kind() {
        return Kind.values()[entityData.get(KIND)];
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(KIND, (byte) 0);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(kind() == Kind.GRIFFIN ? MagiGear.GRIFFIN_ARROW.get() : MagiGear.GHOST_ARROW.get());
    }

    @Override
    public void tick() {
        super.tick();
        if (kind() == Kind.GRIFFIN && !inGround) {
            if (tickCount > FLIGHT) {
                // From here on it is as any other.
                setNoGravity(false);
            }
        }
        if (level().isClientSide && !inGround && tickCount % 2 == 0) {
            level().addParticle(kind() == Kind.GRIFFIN ? ParticleTypes.CLOUD : ParticleTypes.SCULK_SOUL, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (kind() == Kind.GHOST && !crossed && cross(hit)) {
            return;
        }
        super.onHitBlock(hit);
    }

    /** Goes on behind the wall, if there is room there. */
    private boolean cross(BlockHitResult hit) {
        Vec3 way = getDeltaMovement().normalize();
        for (double far = STEP; far <= WALL; far += STEP) {
            Vec3 out = hit.getLocation().add(way.scale(far));
            BlockPos pos = BlockPos.containing(out);
            if (level().getBlockState(pos).getCollisionShape(level(), pos).toAabbs().stream().noneMatch(box -> box.move(pos).contains(out))) {
                crossed = true;
                // The flight of this tick is still to be added.
                setPos(out.add(way.scale(STEP)).subtract(getDeltaMovement()));
                return true;
            }
        }
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Kind", entityData.get(KIND));
        tag.putBoolean("Crossed", crossed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(KIND, (byte) Math.min(tag.getByte("Kind"), Kind.values().length - 1));
        crossed = tag.getBoolean("Crossed");
    }

    @SubscribeEvent
    static void onBlock(ShieldBlockEvent event) {
        if (event.getDamageSource().getDirectEntity() instanceof MagicArrow arrow && arrow.kind() == Kind.GHOST) {
            event.setCanceled(true);
        }
    }
}
