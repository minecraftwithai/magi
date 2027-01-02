package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.MagiWoodcraft;
import io.github.minecraftwithai.magi.MagiWoods;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** A boat of a wood of the mod. */
public final class TimberBoat extends Boat implements TimberVessel {
    private static final EntityDataAccessor<Integer> TIMBER = SynchedEntityData.defineId(TimberBoat.class, EntityDataSerializers.INT);
    private static final String WOOD = "Wood";

    public TimberBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TIMBER, 0);
    }

    @Override
    public Timber timber() {
        return Timber.values()[entityData.get(TIMBER)];
    }

    @Override
    public void setTimber(Timber timber) {
        entityData.set(TIMBER, timber.ordinal());
    }

    @Override
    public Item getDropItem() {
        return MagiWoodcraft.BOATS.get(timber()).get();
    }

    /** One that falls from high breaks into the planks of its type, and the type is always one of the game. */
    @Override
    public ItemEntity spawnAtLocation(ItemLike item) {
        return super.spawnAtLocation(item == getVariant().getPlanks() ? MagiWoods.SETS.get(timber()).planks().get() : item);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(WOOD, timber().id());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        for (Timber timber : Timber.values()) {
            if (timber.id().equals(tag.getString(WOOD))) {
                setTimber(timber);
            }
        }
    }
}
