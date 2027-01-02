package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;
import static io.github.minecraftwithai.magi.testmod.NatureSteps.scene;
import static io.github.minecraftwithai.magi.testmod.NatureSteps.set;

import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.client.triangle.VisorView;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.triangle.AbyssalEffects;
import io.github.minecraftwithai.magi.world.Lands;
import io.github.minecraftwithai.magi.world.trench.TrenchPiece;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** The Triangle of a common world: its floor, the ship, the trench and its caves. */
final class TriangleSteps {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int AROUND = 7;
    private static final TrenchPiece[] TRENCH = {null};

    private TriangleSteps() {
    }

    /** What is of the triangle, piece by piece, in a place in the sky. */
    static void abyss() {
        step("free as a spectator", commands("gamemode spectator @a", "clear @a", "time set 6000", "weather clear"), after(5, () -> true));
        String floor = "fill -12 149 -12 12 150 24 sandstone";
        scene("the crystal", "0.5 153 0.5 0 16", "abyss_crystal", floor, set(-4, 151, 5, "small_abyssal_bud[facing=up]"), set(-3, 151, 5, "medium_abyssal_bud[facing=up]"),
                set(-2, 151, 5, "large_abyssal_bud[facing=up]"), set(-1, 151, 5, "abyssal_cluster[facing=up]"), set(1, 151, 5, "abyssal_crystal_block"),
                set(2, 151, 5, "budding_abyssal_crystal"), set(2, 152, 5, "abyssal_cluster[facing=up]"), set(4, 151, 5, "crystal_ore_tide"));
        scene("the pieces of the ship", "0.5 153 0 0 16", "abyss_pieces", floor, set(-4, 151, 5, "ship_cannon[facing=north]"), set(-2, 151, 5, "ship_cannon[facing=east]"),
                set(0, 151, 5, "ship_globe[facing=north]"), set(2, 151, 5, "offering_stone[facing=north,lit=false]"), set(4, 151, 5, "offering_stone[facing=north,lit=true]"),
                set(-1, 151, 3, "hammock[facing=east]"), set(0, 151, 3, "hammock[facing=west]"));
        scene("the eggs", "0.5 152.4 1.5 0 14", "abyss_eggs", floor, set(-3, 151, 5, "fire_dragon_egg"), set(-1, 151, 5, "ice_dragon_egg"),
                set(1, 151, 5, "lightning_dragon_egg"), set(3, 151, 5, "water_dragon_egg"));
        scene("the wood of the ship", "0.5 153 -1 0 14", "abyss_wood", floor, set(-5, 151, 5, "shipwreck_log"), set(-4, 151, 5, "stripped_shipwreck_log"), set(-3, 151, 5, "shipwreck_wood"),
                set(-2, 151, 5, "shipwreck_planks"), set(-1, 151, 5, "shipwreck_stairs[facing=south]"), set(0, 151, 5, "shipwreck_slab"), set(1, 151, 5, "shipwreck_fence"),
                set(2, 151, 5, "shipwreck_fence_gate"), set(3, 151, 5, "shipwreck_door[half=lower]"), set(3, 152, 5, "shipwreck_door[half=upper]"),
                set(-5, 151, 3, "shipwreck_sign"), set(-2, 151, 3, "shipwreck_trapdoor"), set(5, 152, 3, "shipwreck_wall_sign[facing=north]"),
                set(5, 152, 4, "shipwreck_planks"), "summon magi:boat 1.5 151 1.5 {Wood:\"shipwreck\"}");
        step("only the floor", () -> {
            GAME.options.hideGui = false;
            commands("kill @e[type=!player]", "fill -12 151 -12 12 166 24 air", "gamemode survival @a", "tp @a 0.5 151 0.5 0 10").run();
        }, after(10, () -> true));
        for (String held : List.of("sword", "pickaxe", "axe", "shovel", "hoe")) {
            step("in the hand: " + held, server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("abyssal_" + held))), after(20, () -> true));
            picture("abyss_held_" + held);
        }
        step("the wand in the hand", server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("shipwreck_wand"))), after(20, () -> true));
        picture("abyss_held_wand");
        for (String helmet : List.of("abyssal_helmet", "abyssal_helmet_visor", "visor up")) {
            String name = helmet.replace("abyssal_", "").replace(" ", "_");
            step("wearing " + helmet, server(player -> {
                player.setItemSlot(EquipmentSlot.HEAD, GearSteps.stack(helmet.equals("visor up") ? "abyssal_helmet_visor" : helmet));
                if (helmet.equals("visor up")) {
                    AbyssalEffects.turnVisor(player);
                }
                player.setItemSlot(EquipmentSlot.CHEST, GearSteps.stack("abyssal_chestplate"));
                player.setItemSlot(EquipmentSlot.LEGS, GearSteps.stack("abyssal_leggings"));
                player.setItemSlot(EquipmentSlot.FEET, GearSteps.stack("abyssal_boots"));
                player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("abyssal_sword"));
            }), after(10, () -> true));
            for (CameraType camera : new CameraType[] {CameraType.THIRD_PERSON_FRONT, CameraType.THIRD_PERSON_BACK}) {
                step(name + " " + camera, () -> GAME.options.setCameraType(camera), after(10, () -> true));
                picture("abyss_worn_" + name + (camera == CameraType.THIRD_PERSON_BACK ? "_back" : ""));
            }
        }
        step("what is in the bag", server(player -> {
            player.getInventory().clearContent();
            int at = 9;
            for (String one : List.of("abyssal_shard", "abyssal_gem", "abyssal_visor", "useless_map", "marked_mail_reed", "long_breath_flask", "shipwreck_wand", "shipwreck_boat", "shipwreck_chest_boat",
                    "abyssal_sword", "abyssal_pickaxe", "abyssal_axe", "abyssal_shovel", "abyssal_hoe", "ship_cannon", "ship_globe", "hammock", "offering_stone",
                    "abyssal_helmet", "abyssal_helmet_visor", "abyssal_chestplate", "abyssal_leggings", "abyssal_boots", "shipwreck_sign", "shipwreck_hanging_sign", "shipwreck_door", "abyssal_cluster")) {
                player.getInventory().setItem(at++, GearSteps.stack(one));
            }
            for (String one : List.of("small_abyssal_bud", "medium_abyssal_bud", "large_abyssal_bud", "abyssal_crystal_block", "budding_abyssal_crystal", "fire_dragon_egg", "ice_dragon_egg", "lightning_dragon_egg", "water_dragon_egg")) {
                player.getInventory().setItem(at++ - 36, GearSteps.stack(one));
            }
        }), after(20, () -> true));
        step("open", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            GAME.setScreen(new InventoryScreen(GAME.player));
        }, after(10, () -> true));
        picture("abyss_bag");
        step("as before", () -> {
            GAME.setScreen(null);
            commands("clear @a").run();
        }, after(5, () -> true));
    }

    static void triangle() {
        BlockPos[] middle = {null};
        int[] wrong = {-1};
        step("a spectator at noon", commands("gamemode spectator @a", "time set 6000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false",
                "gamerule doMobSpawning false", "difficulty normal"), after(5, () -> GAME.player.isSpectator()));
        step("only the world", () -> GAME.options.hideGui = true, () -> true);
        step("the triangle", server(player -> middle[0] = LandSteps.share(player.serverLevel(), MagiWorld.BERMUDA_TRIANGLE)), () -> middle[0] != null);
        step("its floor", server(player -> {
            ServerLevel level = player.serverLevel();
            Map<Integer, Integer> deep = new TreeMap<>();
            Map<String, Integer> floors = new TreeMap<>();
            ChunkPos.rangeClosed(new ChunkPos(middle[0]), AROUND).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
            ChunkPos.rangeClosed(new ChunkPos(middle[0]), AROUND).forEach(chunk -> {
                for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), 62, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 62, chunk.getMaxBlockZ())) {
                    if (level.getBiome(pos).is(MagiWorld.BERMUDA_TRIANGLE)) {
                        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());
                        deep.merge((level.getSeaLevel() - floor) / 5 * 5, 1, Integer::sum);
                        floors.merge(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos.atY(floor - 1)).getBlock()).getPath(), 1, Integer::sum);
                    }
                }
            });
            LOGGER.info("SELF TEST the depth of the triangle {} and its floor {}", deep, floors);
        }), () -> true);
        step("the ship", server(player -> {
            ServerLevel level = player.serverLevel();
            var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(Lands.LOST_SHIP);
            long before = System.currentTimeMillis();
            BlockPos pos = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), middle[0], 100, false).getFirst();
            var start = level.structureManager().getStartForStructure(SectionPos.of(new ChunkPos(pos), 0), structure.value(), level.getChunk(pos));
            TrenchPiece trench = (TrenchPiece) start.getPieces().get(0);
            BoundingBox box = start.getBoundingBox();
            ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4)).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
            LOGGER.info("SELF TEST the ship is {} blocks away, at {}, made in {} ms", Math.round(Math.sqrt(pos.distSqr(middle[0]))), box, System.currentTimeMillis() - before);
            wrong[0] = check(level, trench);
            LOGGER.info("SELF TEST in the trench live {}", level.getEntitiesOfClass(Beast.class, AABB.of(box)).stream().map(one -> one.getType().toShortString() + one.blockPosition().subtract(trench.toWorld(BlockPos.ZERO))).toList());
            TRENCH[0] = trench;
        }), () -> wrong[0] == 0);
        int[] loose = {-1};
        step("no plant is in the air", server(player -> loose[0] = LandSteps.loosePlants(player.serverLevel(), TRENCH[0].toWorld(new BlockPos(15, -14, 3)), 78)), () -> loose[0] == 0);
        see("ship", 60, 42, 46, 42, 8, 0, true);
        see("ship_side", 46, 10, 34, 46, 9, 0, false);
        see("ship_bow", 86, 16, 18, 68, 9, 0, false);
        see("ship_stern", 2, 20, -16, 24, 13, 0, false);
        see("deck", 54, 15, 1, 24, 12, 0, false);
        see("cabin", 31, 13, 3, 21, 12, -3, false);
        see("cabin_back", 21.5, 13, 0, 31, 11.5, -2, false);
        see("between", 50, 8, 3, 24, 7, -1, false);
        see("hold", 50, 3, 3, 24, 2, -1, false);
        see("trench_down", -8, 6, 16, 2, -40, -4, true);
        see("trench", 12, -12, 10, -6, -30, -8, false);
        see("trench_up", 2, -62, 10, 0, -20, 0, false);
        see("den", 2, -40, 8, -18, -44, 0, true);
        see("nest", 2, -63, -27, 0, -64, -42, true);
        see("nest_far", 11, -56, -32, -2, -67, -44, false);
        see("nest_above", 0, -56, -41, 0, -69, -42, false);
        int[] bubbles = {-1};
        step("no bubble is left", () -> {
            bubbles[0] = 0;
            for (BlockPos here : BlockPos.betweenClosed(-46, -74, -66, 46, -4, 72)) {
                if (TRENCH[0].isWater(here) && GAME.level.isLoaded(TRENCH[0].toWorld(here)) && GAME.level.getBlockState(TRENCH[0].toWorld(here)).isAir()) {
                    bubbles[0]++;
                    LOGGER.info("SELF TEST in the trench there is a bubble at {}", here);
                }
            }
        }, () -> bubbles[0] == 0);
        see("offering", 4, -64, -24, 0, -66, -31, false);
        see("tides", 0, -65, 27, 0, -66, 55, true);
        see("tides_back", 7, -60, 56, -3, -67, 30, false);
        see("islet", 60, 46, -62, 36, 36, -38, true);
        step("the sea over it", server(player -> player.removeAllEffects()), () -> true);
        for (int i = 0; i < 3; i++) {
            int place = i;
            step("the floor " + i, server(player -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
                BlockPos at = middle[0].offset(place * 40 - 40, 0, place * 23);
                player.level().getChunk(at);
                int floor = player.level().getHeight(Heightmap.Types.OCEAN_FLOOR, at.getX(), at.getZ());
                LandSteps.look(player, at.atY(floor + 6).getCenter(), at.offset(20, 0, 12).atY(floor).getCenter());
            }), after(60, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture("triangle_floor_" + i);
        }
        step("its people are born", commands("gamemode creative @a", "gamerule doMobSpawning true"), after(300, () -> true));
        step("who was born", server(player -> {
            Map<String, Integer> who = new TreeMap<>();
            player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new AABB(player.blockPosition()).inflate(140, 200, 140))
                    .forEach(one -> who.merge(one.getType().toShortString(), 1, Integer::sum));
            LOGGER.info("SELF TEST in the triangle were born {}", who);
        }), () -> true);
        lost();
    }

    /** What only the game of the player knows: the visor, the needle and the current. */
    private static void lost() {
        step("the eyes in the water", server(player -> {
            player.removeAllEffects();
            player.setItemSlot(EquipmentSlot.HEAD, GearSteps.stack("abyssal_helmet_visor"));
            AbyssalEffects.turnVisor(player);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            LandSteps.look(player, at(46, 10, 34), at(46, 9, 0));
        }), after(50, () -> !GAME.player.hasEffect(MobEffects.NIGHT_VISION)));
        picture("triangle_visor_up");
        step("the key of the visor", () -> KeyMapping.click(VisorView.KEY.getKey()), after(30, () -> GAME.player.hasEffect(MobEffects.NIGHT_VISION)));
        picture("triangle_visor_down");

        Boat[] boat = {null};
        double[] far = {0};
        Set<Integer> turns = new HashSet<>();
        step("in a boat", server(player -> {
            player.removeAllEffects();
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COMPASS));
            Vec3 place = at(-30, 0, 30).multiply(1, 0, 1).add(0, player.level().getSeaLevel(), 0);
            player.setItemInHand(InteractionHand.OFF_HAND, MapItem.create(player.level(), (int) place.x, (int) place.z, (byte) 0, true, false));
            LandSteps.look(player, place, at(40, 0, 0).multiply(1, 0, 1).add(0, place.y, 0));
            Boat made = new Boat(player.level(), place.x, place.y, place.z);
            made.setYRot(player.getYRot());
            player.level().addFreshEntity(made);
            player.startRiding(made, true);
        }), after(40, () -> GAME.player.getVehicle() instanceof Boat));
        step("the current begins", () -> {
            boat[0] = (Boat) GAME.player.getVehicle();
            far[0] = toShip(boat[0]);
        }, () -> true);
        step("the sea takes it, and the needle turns", () -> { }, after(200, () -> {
            turns.add((int) (ItemProperties.getProperty(Items.COMPASS, ResourceLocation.withDefaultNamespace("angle")).call(GAME.player.getMainHandItem(), GAME.level, GAME.player, 0) * 16));
            return toShip(boat[0]) < far[0] - 5 && turns.size() > 12;
        }));
        step("so much", () -> LOGGER.info("SELF TEST the boat was {} from the ship and is {}, and the needle had {} places", far[0], toShip(boat[0]), turns.size()), () -> true);
        step("with the hands in the picture", () -> GAME.options.hideGui = false, after(5, () -> true));
        picture("triangle_boat");
    }

    private static double toShip(Boat boat) {
        Vec3 way = boat.position().subtract(at(40, 0, 0));
        return Math.sqrt(way.x * way.x + way.z * way.z);
    }

    /** All is one water, from the surface to who lives at the bottom. */
    private static int check(ServerLevel level, TrenchPiece trench) {
        int dry = 0;
        Map<Integer, Integer> full = new TreeMap<>();
        Map<String, Integer> open = new TreeMap<>();
        Map<String, Integer> odd = new TreeMap<>();
        Map<String, Integer> what = new TreeMap<>();
        for (BlockPos here : BlockPos.betweenClosed(-46, -74, -66, 46, -4, 72)) {
            if (trench.isWater(here)) {
                BlockPos pos = trench.toWorld(here);
                if (level.getBlockState(pos).isAir() || level.getFluidState(pos).is(FluidTags.LAVA)) {
                    dry++;
                }
                for (Direction side : Direction.values()) {
                    BlockState other = level.getBlockState(pos.relative(side));
                    if (other.getFluidState().isEmpty() && !other.isSolidRender(level, pos.relative(side)) && !trench.isWater(here.relative(side))) {
                        open.merge(other.toString(), 1, Integer::sum);
                    }
                }
                if (!level.getFluidState(pos).isEmpty() && !level.getBlockState(pos).equals(Blocks.WATER.defaultBlockState())) {
                    odd.merge(level.getBlockState(pos).toString(), 1, Integer::sum);
                }
                if (level.getFluidState(pos).isEmpty()) {
                    full.merge(here.getY(), 1, Integer::sum);
                    what.merge(level.getBlockState(pos).getBlock().getDescriptionId(), 1, Integer::sum);
                }
            }
        }
        Map<String, BlockPos> places = Map.of("den", new BlockPos(-20, -42, 0), "nest", new BlockPos(0, -60, -42), "tides", new BlockPos(0, -63, 50), "shaft", new BlockPos(24, -10, 0),
                "hold", new BlockPos(30, 2, 0), "between", new BlockPos(30, 8, 2), "cabin", new BlockPos(26, 13, 3), "offering", new BlockPos(0, -66, -30));
        Set<BlockPos> reached = new HashSet<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        next.add(trench.toWorld(new BlockPos(0, 2, 0)));
        BoundingBox box = trench.getBoundingBox().inflatedBy(6);
        while (!next.isEmpty()) {
            BlockPos pos = next.poll();
            if (!box.isInside(pos) || !reached.add(pos)) {
                continue;
            }
            for (Direction side : Direction.values()) {
                BlockPos other = pos.relative(side);
                if (!reached.contains(other) && level.getFluidState(other).is(FluidTags.WATER) && level.getBlockState(other).getCollisionShape(level, other).isEmpty()) {
                    next.add(other);
                }
            }
        }
        var lost = places.entrySet().stream().filter(one -> !reached.contains(trench.toWorld(one.getValue()))).map(one -> one.getKey() + " " + level.getBlockState(trench.toWorld(one.getValue()))).toList();
        LOGGER.info("SELF TEST the trench has in its water {} {} {}", full, what, odd);
        LOGGER.info("SELF TEST the walls of the trench have {}", open);
        LOGGER.info("SELF TEST the trench: {} dry blocks, {} of water, and the water does not reach {}", dry, reached.size(), lost);
        return dry + lost.size();
    }

    /** The numbers are of the trench. */
    private static void see(String what, double x, double y, double z, double toX, double toY, double toZ, boolean dark) {
        step("seeing " + what, server(player -> {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
            LandSteps.look(player, at(x, y, z), at(toX, toY, toZ));
        }), after(50, () -> GAME.levelRenderer.hasRenderedAllChunks()));
        picture("triangle_" + what);
        if (dark) {
            step(what + " in the dark", server(player -> player.removeAllEffects()), after(10, () -> GAME.levelRenderer.hasRenderedAllChunks()));
            picture("triangle_" + what + "_dark");
        }
    }

    private static Vec3 at(double x, double y, double z) {
        return TRENCH[0].toWorld(BlockPos.containing(x, y, z)).getCenter();
    }
}
