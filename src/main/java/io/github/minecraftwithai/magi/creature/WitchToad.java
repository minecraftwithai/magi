package io.github.minecraftwithai.magi.creature;

import io.github.minecraftwithai.magi.MagiEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lives as the frog of the game, but has no young ones: it only comes from the lagoon. */
public final class WitchToad extends Frog {
    public WitchToad(EntityType<? extends WitchToad> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return MagiEntities.WITCH_TOAD.get().create(level);
    }
}
