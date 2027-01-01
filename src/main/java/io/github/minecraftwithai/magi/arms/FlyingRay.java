package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.MagiEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Hits everyone on its way, and once more on the way back. */
public final class FlyingRay extends Tethered {
    private static final float DAMAGE = 7;
    private static final double FAR = 16;

    private final Set<LivingEntity> met = new HashSet<>();

    public FlyingRay(EntityType<? extends FlyingRay> type, Level level) {
        super(type, level);
    }

    static void from(Player player) {
        new FlyingRay(MagiEntities.FLYING_RAY.get(), player.level()).leave(player);
    }

    @Override
    double speed() {
        return 1.1;
    }

    @Override
    double reach() {
        return isInWater() ? FAR * 2 : FAR;
    }

    @Override
    void meet(ServerPlayer thrower, LivingEntity one) {
        if (met.add(one) && one.hurt(damageSources().thrown(this, thrower), DAMAGE)) {
            playSound(SoundEvents.AMETHYST_CLUSTER_HIT, 1, 1.2f);
        }
    }

    @Override
    void turnBack() {
        super.turnBack();
        met.clear();
    }

    @Override
    void hitWall() {
        playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1, 1);
    }
}
