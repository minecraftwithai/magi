package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.MagiEntities;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** What the slingshot shoots. */
public final class Pebble extends ThrowableItemProjectile {
    private float damage;

    public Pebble(EntityType<? extends Pebble> type, Level level) {
        super(type, level);
    }

    Pebble(LivingEntity who, float damage) {
        super(MagiEntities.PEBBLE.get(), who, who.level());
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.COBBLESTONE;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        hit.getEntity().hurt(damageSources().thrown(this, getOwner()), damage);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(getDefaultItem())), getX(), getY(), getZ(), 6, 0.05, 0.05, 0.05, 0.05);
            discard();
        }
    }
}
