package io.github.minecraftwithai.magi.testmod;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Moving;
import io.github.minecraftwithai.magi.creature.dragon.ElementDragon;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.registries.RegistryObject;

/** Each creature that fights, alone in its arena with a cow that lives forever. */
@GameTestHolder(TestMod.ID)
public final class FightGameTests {
    private static final int LONG = 1400;
    private static final int HEIGHT = 220;
    private static final int HALF = 12;
    private static final int DEEP = 7;
    private static final int APART = 80;
    private static final float FOREVER = 1000;

    private FightGameTests() {
    }

    private record Fight(RegistryObject<? extends EntityType<? extends Mob>> who, boolean wet, int acts) {
    }

    /** The creature, if it fights in the water, and how many of its ways to fight have to be seen. */
    private static List<Fight> fights() {
        return List.of(land(MagiEntities.ELIXIR_SLIME, 1), land(MagiEntities.ORCHID_FAIRY, 1), land(MagiEntities.GROVE_ELF, 2),
                land(MagiEntities.PEARL_UNICORN, 2), land(MagiEntities.FIELD_GOBLIN, 1), land(MagiEntities.PLAINS_CENTAUR, 2),
                land(MagiEntities.FARMER_GIANT, 2), land(MagiEntities.MARSH_COBRA, 1), land(MagiEntities.WITCH_RAT, 1),
                land(MagiEntities.MOSS_BOAR, 1), land(MagiEntities.STORM_GRIFFIN, 1), land(MagiEntities.LOST_GHOST, 2),
                land(MagiEntities.ANCIENT_GHOST, 3), land(MagiEntities.NIGHT_WEREWOLF, 3), land(MagiEntities.CROWN_SPIDER, 4),
                land(MagiEntities.CROWN_SPIDERLING, 1), land(MagiEntities.DARK_SORCERER, 2), land(MagiEntities.ISLAND_SKELETON, 2),
                wet(MagiEntities.REEF_MERMAID, 1), land(MagiEntities.TIDE_CRAB, 1), wet(MagiEntities.STORM_EEL, 1),
                wet(MagiEntities.MOTHER_OF_TIDES, 4), land(MagiEntities.SALAMANDER, 2), land(MagiEntities.SALAMANDER_MOTHER, 5),
                land(MagiEntities.SOUL_WRAITH, 3), land(MagiEntities.FIRE_DRAGON, 6), land(MagiEntities.ICE_DRAGON, 6),
                land(MagiEntities.LIGHTNING_DRAGON, 6), land(MagiEntities.WATER_DRAGON, 4), land(MagiEntities.OGRE, 4),
                land(MagiEntities.BASILISK, 2), wet(MagiEntities.LAKE_MONSTER, 3), wet(MagiEntities.TRENCH_LEVIATHAN, 4));
    }

    private static Fight land(RegistryObject<? extends EntityType<? extends Mob>> who, int acts) {
        return new Fight(who, false, acts);
    }

    private static Fight wet(RegistryObject<? extends EntityType<? extends Mob>> who, int acts) {
        return new Fight(who, true, acts);
    }

    @GameTestGenerator
    public static Collection<TestFunction> each() {
        List<TestFunction> tests = new ArrayList<>();
        for (Fight fight : fights()) {
            int place = tests.size();
            tests.add(new TestFunction("fights", "fight_" + fight.who.getId().getPath(), TestMod.ID + ":empty", LONG, 0, true,
                    helper -> play(helper, fight, place)));
        }
        return tests;
    }

    private static void play(GameTestHelper helper, Fight fight, int place) {
        ServerLevel level = helper.getLevel();
        BlockPos middle = new BlockPos(2000 + place * APART, HEIGHT, 2000);
        load(level, middle, true);
        arena(level, middle, fight.wet);
        Vec3 floor = Vec3.atBottomCenterOf(middle.above());
        Mob me = fight.who.get().create(level);
        me.moveTo(floor.add(-5, 0, 0));
        me.setPersistenceRequired();
        level.addFreshEntity(me);
        Cow cow = EntityType.COW.create(level);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FOREVER);
        cow.setHealth(FOREVER);
        cow.setNoAi(true);
        cow.setPersistenceRequired();
        cow.moveTo(floor.add(5, fight.wet ? 1 : 0, 0));
        level.addFreshEntity(cow);
        Set<String> seen = new TreeSet<>();
        int[] hits = {0};
        float[] before = {FOREVER};
        String[] last = {"", ""};
        helper.onEachTick(() -> {
            me.setHealth(me.getMaxHealth());
            if (me.getTarget() != cow) {
                me.setTarget(cow);
            }
            cow.clearFire();
            cow.removeAllEffects();
            if (cow.getHealth() < before[0]) {
                hits[0]++;
                cow.setHealth(FOREVER);
            }
            // Sometimes far and sometimes near, so that all that it does is seen.
            if (helper.getTick() % 200 == 199) {
                double side = helper.getTick() % 400 > 200 ? 1 : -1;
                cow.moveTo(floor.add(5 * side, fight.wet ? 1 : 0, 4 * side));
            } else if (helper.getTick() % 200 == 99) {
                cow.moveTo(me.getX() + me.getBbWidth() / 2 + 1, cow.getY(), me.getZ());
            }
            Act act = ((Moving) me).mover().act();
            if (act != null) {
                seen.add(act.move());
                boolean starts = last[1].isEmpty();
                helper.assertTrue(!starts || !act.move().equals("land") || !last[0].equals("land"), fight.who.getId() + " lands again and again");
                last[0] = act.move();
            }
            last[1] = act == null ? "" : act.move();
            if (me instanceof ElementDragon dragon && dragon.isFlying()) {
                seen.add("flying");
            }
        });
        helper.succeedWhen(() -> {
            String how = fight.who.getId() + " at " + me.position().subtract(floor) + " hit " + hits[0] + " times, with " + seen;
            helper.assertTrue(me.isAlive(), "gone: " + how);
            helper.assertTrue(hits[0] >= 2 && seen.size() >= fight.acts, how);
            me.discard();
            cow.discard();
            level.getEntitiesOfClass(Mob.class, me.getBoundingBox().inflate(APART / 2.0)).forEach(Mob::discard);
            load(level, middle, false);
        });
    }

    static void load(ServerLevel level, BlockPos middle, boolean load) {
        ChunkPos.rangeClosed(new ChunkPos(middle), 2).forEach(near -> level.setChunkForced(near.x, near.z, load));
    }

    static void arena(ServerLevel level, BlockPos middle, boolean wet) {
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-HALF, 0, -HALF), middle.offset(HALF, DEEP, HALF))) {
            boolean side = Math.abs(pos.getX() - middle.getX()) == HALF || Math.abs(pos.getZ() - middle.getZ()) == HALF;
            boolean floor = pos.getY() == middle.getY();
            level.setBlock(pos, (floor ? Blocks.STONE : side ? Blocks.GLASS : wet ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2);
        }
    }
}
