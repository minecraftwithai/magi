package io.github.minecraftwithai.magi.creature.core;

import io.github.minecraftwithai.magi.world.Nights;
import io.github.minecraftwithai.magi.world.Storms;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;

/** Where and when each one may be born by itself. From an egg or a command, always. */
public final class Births {
    private static final int LIGHT = 8;
    /** So that the day is not theirs, as it is of the animals. */
    private static final int SELDOM = 3;
    private static final int NEAR_LAVA = 3;

    private Births() {
    }

    private static boolean asked(MobSpawnType reason) {
        return reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION;
    }

    private static boolean over(ServerLevelAccessor level, BlockPos pos, TagKey<Block> ground) {
        return level.getBlockState(pos.below()).is(ground);
    }

    private static boolean isLit(ServerLevelAccessor level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) > LIGHT;
    }

    public static boolean overGrass(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return asked(reason) || over(level, pos, BlockTags.ANIMALS_SPAWNABLE_ON) && isLit(level, pos);
    }

    public static boolean overSand(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return asked(reason) || (over(level, pos, BlockTags.SAND) || over(level, pos, BlockTags.DIRT)) && isLit(level, pos);
    }

    public static boolean overLeaves(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return asked(reason) || over(level, pos, BlockTags.PARROTS_SPAWNABLE_ON);
    }

    public static boolean inTheLight(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return asked(reason) || Mob.checkMobSpawnRules(type, level, reason, pos, random) && isLit(level, pos);
    }

    public static boolean inTheDark(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && (asked(reason)
                || (Monster.isDarkEnoughToSpawn(level, pos, random) || inTheLongNight(level, pos)) && Mob.checkMobSpawnRules(type, level, reason, pos, random));
    }

    public static boolean byNight(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return inTheDark(type, level, reason, pos, random) && (asked(reason) || level.getLevel().isNight() && level.canSeeSky(pos)
                || Nights.isEndless(level, pos) && pos.getY() >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()));
    }

    /** There only what is lit by a lamp is not dark. */
    private static boolean inTheLongNight(ServerLevelAccessor level, BlockPos pos) {
        return Nights.isEndless(level, pos) && level.getBrightness(LightLayer.BLOCK, pos) == 0;
    }

    public static boolean evenByDay(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return inTheDark(type, level, reason, pos, random) || level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(SELDOM) == 0
                && level.canSeeSky(pos) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    public static boolean inWater(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return asked(reason) || level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER);
    }

    public static boolean inTheStorm(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && inWater(type, level, reason, pos, random) && (asked(reason) || level.getLevel().isRaining() || Storms.isEndless(level, pos));
    }

    public static boolean nearLava(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return asked(reason) || level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                && BlockPos.findClosestMatch(pos, NEAR_LAVA, NEAR_LAVA, near -> level.getFluidState(near).is(FluidTags.LAVA)).isPresent();
    }
}
