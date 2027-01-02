package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.Magi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Where the lightning falls even from a clear sky. It is only seen and heard: it neither hurts nor burns. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class Storms {
    private static final TagKey<Biome> ENDLESS = TagKey.create(Registries.BIOME, Magi.id("endless_storm"));
    /** For each player, looked at once a second: one in this many. */
    private static final int SELDOM = 14;
    private static final int NEAREST = 24;
    private static final int FARTHEST = 90;

    private Storms() {
    }

    public static boolean isEndless(LevelReader level, BlockPos pos) {
        return level.getBiome(pos).is(ENDLESS);
    }

    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player.tickCount % 20 == 0 && event.player instanceof ServerPlayer player && !player.isSpectator()
                && isEndless(player.level(), player.blockPosition()) && player.getRandom().nextInt(SELDOM) == 0) {
            strike(player.serverLevel(), player.blockPosition(), player.getRandom());
        }
    }

    /** @return if there was a place for it, in the same land */
    public static boolean strike(ServerLevel level, BlockPos near, RandomSource random) {
        double turn = random.nextDouble() * Mth.TWO_PI;
        double far = NEAREST + random.nextDouble() * (FARTHEST - NEAREST);
        BlockPos side = near.offset((int) (Math.cos(turn) * far), 0, (int) (Math.sin(turn) * far));
        if (!level.isLoaded(side) || !isEndless(level, side)) {
            return false;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) {
            return false;
        }
        bolt.moveTo(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, side).getCenter().subtract(0, 0.5, 0));
        bolt.setVisualOnly(true);
        return level.addFreshEntity(bolt);
    }
}
