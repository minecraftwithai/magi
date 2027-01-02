package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.creature.beast.LakeMonster;
import io.github.minecraftwithai.magi.creature.grove.GroveElf;
import io.github.minecraftwithai.magi.creature.grove.OrchidFairy;
import io.github.minecraftwithai.magi.tree.Timber;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** The grove of a common world: how large it is, what grows and who was born there. */
final class LandSteps {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int AROUND = 6;
    /** The map where the largest grove is looked for: so many points to each side, and the blocks from one to the next. */
    private static final int SIDE = 200;
    private static final int CELL = 48;
    private static final int NEAR = 3;

    private LandSteps() {
    }

    static void land() {
        step("a spectator", commands("gamemode spectator @a", "time set 1000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false"),
                after(5, () -> GAME.player.isSpectator()));
        step("only the world", () -> GAME.options.hideGui = true, () -> true);
        grove();
    }

    /** @return the middle of the largest land of this kind it saw */
    static BlockPos share(ServerLevel level, ResourceKey<Biome> land) {
        var source = level.getChunkSource();
        boolean[][] groves = new boolean[SIDE][SIDE];
        int grove = 0;
        for (int x = 0; x < SIDE; x++) {
            for (int z = 0; z < SIDE; z++) {
                BlockPos at = onMap(x, z);
                groves[x][z] = source.getGenerator().getBiomeSource().getNoiseBiome(at.getX() >> 2, at.getY() >> 2, at.getZ() >> 2, source.randomState().sampler())
                        .is(land);
                grove += groves[x][z] ? 1 : 0;
            }
        }
        BlockPos best = BlockPos.ZERO;
        int most = 0;
        for (int x = NEAR; x < SIDE - NEAR; x++) {
            for (int z = NEAR; z < SIDE - NEAR; z++) {
                int near = 0;
                for (int i = -NEAR; i <= NEAR; i++) {
                    for (int j = -NEAR; j <= NEAR; j++) {
                        near += groves[x + i][z + j] ? 1 : 0;
                    }
                }
                if (near > most) {
                    most = near;
                    best = onMap(x, z);
                }
            }
        }
        LOGGER.info("SELF TEST {} is {}% of the world; around {} it is {}%", land.location(), 100f * grove / SIDE / SIDE, best, 100 * most / (2 * NEAR + 1) / (2 * NEAR + 1));
        return best;
    }

    private static BlockPos onMap(int x, int z) {
        return new BlockPos((x - SIDE / 2) * CELL, 80, (z - SIDE / 2) * CELL);
    }

    private static void grove() {
        BlockPos[] middle = {null};
        boolean[] lives = {false};
        int[] stacked = {0};
        step("the grove", server(player -> {
            ServerLevel level = player.serverLevel();
            BlockPos at = share(level, MagiWorld.CREATURES_GROVE);
            Map<String, Integer> many = new TreeMap<>();
            ChunkPos.rangeClosed(new ChunkPos(at), AROUND).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
            ChunkPos.rangeClosed(new ChunkPos(at), AROUND).forEach(chunk -> {
                for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), 62, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 160, chunk.getMaxBlockZ())) {
                    Block block = level.getBlockState(pos).getBlock();
                    stacked[0] += isOnATree(level, pos) ? 1 : 0;
                    if (block != Blocks.AIR) {
                        ResourceLocation name = ForgeRegistries.BLOCKS.getKey(block);
                        if (name.getNamespace().equals(Magi.ID) || name.getPath().endsWith("_log") || block == Blocks.LILY_PAD || block == Blocks.MOSS_CARPET) {
                            many.merge(name.toString(), 1, Integer::sum);
                        }
                    }
                }
            });
            LOGGER.info("SELF TEST in the grove at {} grow {}", at, many);
            LOGGER.info("SELF TEST {} trees grow over another one", stacked[0]);
            middle[0] = at;
            lives[0] = many.containsKey("magi:fairy_log") && many.containsKey("magi:ancient_log") && many.containsKey("magi:fairy_orchid");
        }), () -> middle[0] != null && stacked[0] == 0);
        step("there", () -> stand(middle[0], 2.5, 1, 1).run(), after(100, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        step("who was born there", server(player -> {
            Map<String, Integer> born = new TreeMap<>();
            player.serverLevel().getEntitiesOfClass(Mob.class, new AABB(middle[0]).inflate(AROUND * 16, 100, AROUND * 16)).forEach(one ->
                    born.merge(ForgeRegistries.ENTITY_TYPES.getKey(one.getType()).toString(), 1, Integer::sum));
            LOGGER.info("SELF TEST in the grove were born {}", born);
        }), after(10, () -> lives[0]));
        for (int i = 0; i < 3; i++) {
            int place = i;
            step("a clear place " + i, server(player -> clearing(player, middle[0], place)), after(40, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture("grove_land_" + i);
        }
        step("from above", () -> stand(middle[0], 34, 1, 1).run(), after(60, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture("grove_land_above");
        night("grove_land", server(player -> clearing(player, middle[0], 0)));
        place("ancient_tree", middle, GroveElf.class, MagiWoods.SETS.get(Timber.ANCIENT).log());
        place("fairy_village", middle, OrchidFairy.class, MagiPlants.FAIRY_ORCHID);
        lake(middle);
    }

    private static void night(String name, Runnable there) {
        step("the night", commands("time set 15000"), after(5, () -> true));
        step("the night at " + name, there, after(200, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture(name + "_night");
        step("the day", commands("time set 1000"), after(5, () -> true));
    }

    /** One of the places of the grove: how it lies on the land, who lives there and what they do when it is touched. */
    private static void place(String name, BlockPos[] middle, Class<? extends Mob> people, Supplier<? extends Block> precious) {
        PoolElementStructurePiece[] piece = {null};
        int[] angry = {0, 0};
        step("the nearest " + name, server(player -> {
            ServerLevel level = player.serverLevel();
            var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, Magi.id(name)));
            BlockPos pos = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), middle[0], 100, false).getFirst();
            var start = level.structureManager().getStartForStructure(SectionPos.of(new ChunkPos(pos), 0), structure.value(), level.getChunk(pos));
            var found = (PoolElementStructurePiece) start.getPieces().get(0);
            BoundingBox box = found.getBoundingBox();
            ChunkPos.rangeClosed(new ChunkPos(box.getCenter()), 4).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
            int hanging = 0;
            int deepest = 0;
            for (BlockPos one : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.minY(), box.maxZ())) {
                int hole = 0;
                while (!level.getBlockState(one).isAir() && hole < 30 && !level.getBlockState(one.below(hole + 1)).blocksMotion()) {
                    hole++;
                }
                hanging += hole > 0 ? 1 : 0;
                if (hole > deepest) {
                    deepest = hole;
                    LOGGER.info("SELF TEST under {} at {}: {} blocks of {}", level.getBlockState(one), one, hole, level.getBlockState(one.below()));
                }
            }
            LOGGER.info("SELF TEST {} at {}, {} blocks from the middle: {} blocks hanging", name, box,
                    Math.round(Math.sqrt(box.getCenter().distSqr(middle[0]))), hanging);
            piece[0] = found;
        }), () -> piece[0] != null);
        int tall = name.equals("ancient_tree") ? 22 : 4;
        Vec3 far = name.equals("ancient_tree") ? new Vec3(30, 30, 42) : new Vec3(17, 24, 27);
        see(name, piece, far, new Vec3(0, tall, 0));
        picture(name);
        see(name + " from the other side", piece, new Vec3(-38, tall + 10, -24), new Vec3(0, tall, 0));
        picture(name + "_behind");
        see(name + " from the ground", piece, new Vec3(name.equals("ancient_tree") ? 3 : 0, 2.6, name.equals("ancient_tree") ? 25 : 28), new Vec3(0, name.equals("ancient_tree") ? 9 : 2, 0));
        picture(name + "_ground");
        if (name.equals("ancient_tree")) {
            see("the first deck", piece, new Vec3(-2.5, 15.6, 8.5), new Vec3(-14, 15, 0));
            picture("ancient_tree_deck");
            see("a house of the elves", piece, new Vec3(-13.5, 15.6, 1.5), new Vec3(-18, 14, -2));
            picture("ancient_tree_house");
            see("the hall", piece, new Vec3(3, 2.6, 2), new Vec3(-4, 1.5, -4));
            picture("ancient_tree_hall");
        } else {
            see("the pond", piece, new Vec3(3, 3, 9.5), new Vec3(-5, 1.5, -8));
            picture("fairy_village_pond");
            see("inside a mushroom", piece, new Vec3(-10, 2.6, -8), new Vec3(-13, 1, -10.5));
            picture("fairy_village_inside");
        }
        night(name, () -> eye(piece[0], far, new Vec3(0, tall, 0)).run());
        step("touching the " + name, server(player -> {
            ServerLevel level = player.serverLevel();
            BoundingBox box = piece[0].getBoundingBox();
            var living = level.getEntitiesOfClass(people, AABB.of(box).inflate(16));
            BlockPos pos = BlockPos.findClosestMatch(box.getCenter(), 24, 30, one -> level.getBlockState(one).is(precious.get())).orElseThrow();
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().invulnerable = false;
            ForgeHooks.onBlockBreakEvent(level, GameType.SURVIVAL, player, pos);
            angry[0] = living.size();
            angry[1] = (int) living.stream().filter(one -> one.getTarget() == player).count();
            living.forEach(one -> one.setTarget(null));
            player.setGameMode(GameType.SPECTATOR);
            LOGGER.info("SELF TEST {} live at {}, and {} got angry", angry[0], name, angry[1]);
        }), after(10, () -> angry[0] >= 5 && angry[1] == angry[0]));
    }

    private static void see(String name, PoolElementStructurePiece[] piece, Vec3 from, Vec3 to) {
        step("seeing " + name, () -> eye(piece[0], from, to).run(), after(50, () -> GAME.levelRenderer.hasRenderedAllChunks()));
    }

    /** From one point to another, both from the middle of its floor and turned as it is. */
    private static Runnable eye(PoolElementStructurePiece piece, Vec3 from, Vec3 to) {
        return server(player -> {
            Vec3 middle = Vec3.atBottomCenterOf(piece.getBoundingBox().getCenter().atY(piece.getBoundingBox().minY()));
            float turn = (float) -Math.toRadians(piece.getRotation().ordinal() * 90);
            look(player, middle.add(from.yRot(turn)), middle.add(to.yRot(turn)));
        });
    }

    private static void lake(BlockPos[] middle) {
        LakeMonster[] monster = {null};
        AABB[] water = {null};
        step("a deep lake that came by itself", server(player -> {
            ServerLevel level = player.serverLevel();
            ChunkPos from = new ChunkPos(middle[0]);
            long end = System.currentTimeMillis() + 60_000;
            int seen = 0;
            int flat = 0;
            for (ChunkPos chunk : ChunkPos.rangeClosed(from, 16).sorted(Comparator.comparingInt(from::getChessboardDistance)).toList()) {
                BlockPos pos = chunk.getMiddleBlockPosition(0);
                level.getChunk(chunk.x, chunk.z);
                seen++;
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
                int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());
                flat += isFlat(level, pos) ? 1 : 0;
                // Not a river, which is as high as the sea. In the middle stands the mast of the boat.
                if (surface - floor >= 5 && surface > level.getSeaLevel() + 1 && level.getBiome(pos.atY(surface)).is(MagiWorld.CREATURES_GROVE)) {
                    water[0] = new AABB(pos.atY(surface)).inflate(16, 12, 16);
                    look(player, water[0].getCenter().add(13, 12, 13), water[0].getCenter());
                    break;
                }
                if (System.currentTimeMillis() > end) {
                    break;
                }
            }
            LOGGER.info("SELF TEST a deep lake after {} chunks, {} of them flat: {}", seen, flat, water[0]);
        }), () -> water[0] != null);
        // Those far from any player are not there yet.
        step("who lives in it", () -> { }, after(20, () -> {
            var found = GAME.getSingleplayerServer().overworld().getEntitiesOfClass(LakeMonster.class, water[0]);
            monster[0] = found.isEmpty() ? null : found.get(0);
            return monster[0] != null;
        }));
        step("seeing the lake", server(player -> look(player, water[0].getCenter().add(4, 22, 15), water[0].getCenter())), after(60, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture("deep_lake");
        BlockPos[] chest = {null};
        step("the sunken boat", server(player -> {
            ServerLevel level = player.serverLevel();
            chest[0] = BlockPos.betweenClosedStream(water[0]).filter(pos -> level.getBlockState(pos).is(Blocks.CHEST)).map(BlockPos::immutable).findFirst().orElse(null);
            if (chest[0] != null) {
                String loot = level.getBlockEntity(chest[0]).saveWithoutMetadata().getString("LootTable");
                LOGGER.info("SELF TEST a sunken boat at {}, in {} and with {}", chest[0], level.getFluidState(chest[0]).getType(), loot);
                level.setBlockAndUpdate(chest[0].above(7), Blocks.SEA_LANTERN.defaultBlockState());
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2000));
                look(player, chest[0].getCenter().add(3.5, 4.5, 4.5), chest[0].getCenter());
                if (!loot.equals("magi:chests/sunken_boat")) {
                    chest[0] = null;
                }
            }
        }), after(40, () -> chest[0] != null && GAME.levelRenderer.hasRenderedAllChunks()));
        picture("sunken_boat");
        step("its monster", server(player -> {
            LOGGER.info("SELF TEST the monster of the lake is {} and {}", monster[0].isInWater() ? "in the water" : "out of it", monster[0].isInWall() ? "stuck" : "free");
            player.setGameMode(GameType.SPECTATOR);
        }), after(5, () -> monster[0].isAlive() && monster[0].isInWater() && !monster[0].isInWall()));
    }

    /** A tree puts dirt under itself, also when that is the top of another one. */
    static boolean isOnATree(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.DIRT) && level.getBlockState(pos.above()).is(BlockTags.LOGS)
                && (level.getBlockState(pos.below()).is(BlockTags.LEAVES) || level.getBlockState(pos.below()).is(BlockTags.LOGS));
    }

    private static boolean isFlat(ServerLevel level, BlockPos pos) {
        var land = level.getChunkSource();
        var heights = IntStream.range(0, 16).mapToObj(i -> Vec3.directionFromRotation(0, i * 22.5f).scale(i % 2 == 0 ? 12 : 6)).mapToInt(side -> land.getGenerator()
                .getBaseHeight(pos.getX() + (int) side.x, pos.getZ() + (int) side.z, Heightmap.Types.OCEAN_FLOOR_WG, level, land.randomState())).summaryStatistics();
        return heights.getMax() - heights.getMin() <= 5;
    }

    /** Looks for where one sees far, with water not far away. */
    static void clearing(ServerPlayer player, BlockPos middle, int which) {
        ServerLevel level = player.serverLevel();
        RandomSource random = RandomSource.create(which);
        double most = 0;
        Vec3 from = null;
        Vec3 to = null;
        for (int i = 0; i < 300; i++) {
            BlockPos at = middle.offset(random.nextInt(120) - 60, 0, random.nextInt(120) - 60);
            Vec3 eye = Vec3.atBottomCenterOf(at.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()))).add(0, 3.5, 0);
            Vec3 ahead = new Vec3(0, -0.12, 1).yRot(random.nextFloat() * 6.28f);
            double far = 0;
            for (int side = -3; side <= 3; side++) {
                Vec3 end = eye.add(ahead.yRot(side * 0.2f).scale(40));
                var hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, player));
                far += Math.min(28, hit.getLocation().distanceTo(eye)) + (level.getFluidState(hit.getBlockPos()).isEmpty() ? 0 : 14);
            }
            // Over the ground, and not over a tree.
            if (far > most && level.getBlockState(BlockPos.containing(eye).below(4)).is(BlockTags.DIRT)) {
                most = far;
                from = eye;
                to = eye.add(ahead.scale(10));
            }
        }
        look(player, from, to);
    }

    /** At {@code high} blocks over the ground, looking {@code x, z} away and a little down. */
    static Runnable stand(BlockPos at, double high, int x, int z) {
        return server(player -> {
            int ground = player.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
            look(player, new Vec3(at.getX() + 0.5, ground + high, at.getZ() + 0.5), new Vec3(at.getX() + x * 20, ground + high * 0.4, at.getZ() + z * 20));
        });
    }

    static void look(ServerPlayer player, Vec3 eye, Vec3 to) {
        player.server.getCommands().performPrefixedCommand(player.server.createCommandSourceStack(), String.format(Locale.ROOT,
                "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", eye.x, eye.y - 1.62, eye.z, to.x, to.y - 1.62, to.z));
    }

    /** What grows in the sea, and has no floor under it. */
    static int loosePlants(ServerLevel level, BlockPos middle, int around) {
        int loose = 0;
        int all = 0;
        for (BlockPos pos : BlockPos.betweenClosed(middle.getX() - around, -60, middle.getZ() - around, middle.getX() + around, level.getSeaLevel() + 1, middle.getZ() + around)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.WATER) || !state.getFluidState().is(FluidTags.WATER) || !(state.getBlock() instanceof BushBlock || state.getBlock() instanceof GrowingPlantBlock
                    || state.getBlock() instanceof BaseCoralPlantTypeBlock)) {
                continue;
            }
            all++;
            if (!state.canSurvive(level, pos)) {
                if (loose++ < 8) {
                    LOGGER.info("SELF TEST in the water is loose {} at {}", state, pos.toShortString());
                }
            }
        }
        LOGGER.info("SELF TEST of {} plants in the sea, {} are loose", all, loose);
        return all == 0 ? -1 : loose;
    }
}
