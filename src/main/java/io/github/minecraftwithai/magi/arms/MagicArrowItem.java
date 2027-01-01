package io.github.minecraftwithai.magi.arms;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** For any bow and crossbow. */
public final class MagicArrowItem extends ArrowItem {
    private final MagicArrow.Kind kind;

    public MagicArrowItem(MagicArrow.Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity who) {
        return new MagicArrow(kind, who);
    }

    public MagicArrow at(Level level, double x, double y, double z) {
        return new MagicArrow(kind, level, x, y, z);
    }

    /** They are not free, whatever the bow has. */
    @Override
    public boolean isInfinite(ItemStack stack, ItemStack bow, Player player) {
        return false;
    }
}
