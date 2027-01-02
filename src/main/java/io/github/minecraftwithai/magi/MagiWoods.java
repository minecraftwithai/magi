package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.plant.HangingPlantBlock;
import io.github.minecraftwithai.magi.tree.BleedingLogBlock;
import io.github.minecraftwithai.magi.tree.BranchBlock;
import io.github.minecraftwithai.magi.tree.HangingCoconutBlock;
import io.github.minecraftwithai.magi.tree.MagiSaplingBlock;
import io.github.minecraftwithai.magi.tree.PalmCrownBlock;
import io.github.minecraftwithai.magi.tree.PalmFrondBlock;
import io.github.minecraftwithai.magi.tree.PalmTrunkBlock;
import io.github.minecraftwithai.magi.tree.SapLogBlock;
import io.github.minecraftwithai.magi.tree.StrippableBlock;
import io.github.minecraftwithai.magi.tree.Timber;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

/** Five trees and a wood without one, with all that the game makes of a wood. */
public final class MagiWoods {
    private static final Method BURNS = ObfuscationReflectionHelper.findMethod(FireBlock.class, "m_53444_", Block.class, int.class, int.class);

    public static final Map<Timber, Set> SETS = new EnumMap<>(Timber.class);
    /** From the blood willow: it has nothing to do with the vein of sap. */
    public static final RegistryObject<Item> BLOODY_SAP;
    public static final RegistryObject<StrippableBlock> MOSSY_ANCIENT_LOG;
    public static final RegistryObject<SapLogBlock> BLOOD_WILLOW_LOG_SAP;
    public static final RegistryObject<HangingPlantBlock> BLOOD_WILLOW_CURTAIN;
    /** The bare ends of the gloom trees, and their roots. */
    public static final RegistryObject<BranchBlock> GLOOM_BRANCH;
    /** What a coconut palm is made of. None of it is an item: the trunk gives logs. */
    public static final RegistryObject<PalmTrunkBlock> COCONUT_TRUNK;
    public static final RegistryObject<PalmCrownBlock> COCONUT_CROWN;
    public static final RegistryObject<PalmFrondBlock> COCONUT_FROND;
    public static final RegistryObject<HangingCoconutBlock> HANGING_COCONUT;
    /** Eaten, or planted in the sand. */
    public static final RegistryObject<Item> COCONUT;
    public static final RegistryObject<Item> OPEN_COCONUT;

    /** Each block of one wood. That of a ship has neither leaves nor a sapling: there they are null. */
    public record Set(RegistryObject<? extends RotatedPillarBlock> log, RegistryObject<? extends RotatedPillarBlock> wood,
                      RegistryObject<? extends RotatedPillarBlock> strippedLog, RegistryObject<? extends RotatedPillarBlock> strippedWood,
                      RegistryObject<Block> planks, RegistryObject<StairBlock> stairs, RegistryObject<SlabBlock> slab, RegistryObject<FenceBlock> fence,
                      RegistryObject<FenceGateBlock> gate, RegistryObject<DoorBlock> door, RegistryObject<TrapDoorBlock> trapdoor,
                      RegistryObject<PressurePlateBlock> plate, RegistryObject<ButtonBlock> button, @Nullable RegistryObject<LeavesBlock> leaves,
                      @Nullable RegistryObject<MagiSaplingBlock> sapling) {
    }

    static {
        for (Timber timber : Timber.values()) {
            SETS.put(timber, set(timber));
        }
        MOSSY_ANCIENT_LOG = MagiNature.block("mossy_ancient_log", () ->
                new StrippableBlock(SETS.get(Timber.ANCIENT).strippedLog(), log(Timber.ANCIENT, true)));
        BLOOD_WILLOW_LOG_SAP = MagiNature.block("blood_willow_log_sap", MagiWoods::sapLog);
        BLOOD_WILLOW_CURTAIN = MagiNature.block("blood_willow_curtain", () -> new HangingPlantBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.CRIMSON_HYPHAE).noCollission().instabreak().randomTicks().ignitedByLava().sound(SoundType.CAVE_VINES)
                .pushReaction(PushReaction.DESTROY)));
        GLOOM_BRANCH = MagiNature.block("gloom_branch", () -> new BranchBlock(BlockTags.create(Magi.id("gloom_logs")), BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(0.4f).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
        BLOODY_SAP = MagiNature.item("bloody_sap", Rarity.RARE);
        COCONUT_TRUNK = MagiBlocks.BLOCKS.register("coconut_trunk", () -> new PalmTrunkBlock(SETS.get(Timber.COCONUT).log(), BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
        COCONUT_CROWN = MagiBlocks.BLOCKS.register("coconut_crown", () -> new PalmCrownBlock(leaves(Timber.COCONUT).strength(0.6f)));
        COCONUT_FROND = MagiBlocks.BLOCKS.register("coconut_frond", () -> new PalmFrondBlock(leaves(Timber.COCONUT).noCollission()));
        HANGING_COCONUT = MagiBlocks.BLOCKS.register("hanging_coconut", () -> new HangingCoconutBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                .randomTicks().strength(0.3f, 3).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.DESTROY)));
        COCONUT = MagiNature.ITEMS.register("coconut", () -> new BlockItem(SETS.get(Timber.COCONUT).sapling().get(), new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(3).saturationMod(0.3f).build())) {
            /** Its own, and not that of the sprout. */
            @Override
            public String getDescriptionId() {
                return getOrCreateDescriptionId();
            }
        });
        OPEN_COCONUT = MagiNature.ITEMS.register("open_coconut", () -> new Item(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(5).saturationMod(0.6f).build())));
    }

    private MagiWoods() {
    }

    static void load() {
    }

    private static SapLogBlock sapLog() {
        Set willow = SETS.get(Timber.BLOOD_WILLOW);
        return new SapLogBlock(willow.strippedLog(), () -> (BleedingLogBlock) willow.log().get(), log(Timber.BLOOD_WILLOW, true));
    }

    private static Set set(Timber timber) {
        String id = timber.id();
        RegistryObject<RotatedPillarBlock> strippedLog = MagiBlocks.BLOCKS.register("stripped_" + id + "_log", () -> new RotatedPillarBlock(log(timber, false)));
        RegistryObject<RotatedPillarBlock> strippedWood = MagiBlocks.BLOCKS.register("stripped_" + id + "_wood", () -> new RotatedPillarBlock(log(timber, false)));
        RegistryObject<? extends RotatedPillarBlock> log = MagiNature.block(id + "_log", () -> timber == Timber.BLOOD_WILLOW
                ? new BleedingLogBlock(strippedLog, () -> BLOOD_WILLOW_LOG_SAP.get(), log(timber, true).randomTicks())
                : new StrippableBlock(strippedLog, log(timber, true)));
        RegistryObject<? extends RotatedPillarBlock> wood = MagiNature.block(id + "_wood", () ->
                new StrippableBlock(strippedWood, planks(timber).strength(2).mapColor(timber.bark())));
        for (RegistryObject<RotatedPillarBlock> one : List.of(strippedLog, strippedWood)) {
            MagiNature.ITEMS.register(one.getId().getPath(), () -> new BlockItem(one.get(), new Item.Properties()));
        }
        RegistryObject<Block> planks = MagiNature.block(id + "_planks", () -> new Block(planks(timber)));
        RegistryObject<StairBlock> stairs = MagiNature.block(id + "_stairs", () -> new StairBlock(() -> planks.get().defaultBlockState(), planks(timber)));
        RegistryObject<SlabBlock> slab = MagiNature.block(id + "_slab", () -> new SlabBlock(planks(timber)));
        RegistryObject<FenceBlock> fence = MagiNature.block(id + "_fence", () -> new FenceBlock(planks(timber).forceSolidOn()));
        RegistryObject<FenceGateBlock> gate = MagiNature.block(id + "_fence_gate", () -> new FenceGateBlock(planks(timber).forceSolidOn(), timber.gate()));
        RegistryObject<DoorBlock> door = MagiBlocks.BLOCKS.register(id + "_door", () ->
                new DoorBlock(planks(timber).strength(3).noOcclusion().pushReaction(PushReaction.DESTROY), timber.set()));
        MagiNature.ITEMS.register(id + "_door", () -> new DoubleHighBlockItem(door.get(), new Item.Properties()));
        RegistryObject<TrapDoorBlock> trapdoor = MagiNature.block(id + "_trapdoor", () -> new TrapDoorBlock(planks(timber).strength(3).noOcclusion()
                .isValidSpawn((state, level, pos, type) -> false), timber.set()));
        RegistryObject<PressurePlateBlock> plate = MagiNature.block(id + "_pressure_plate", () -> new PressurePlateBlock(
                PressurePlateBlock.Sensitivity.EVERYTHING, planks(timber).forceSolidOn().noCollission().strength(0.5f).pushReaction(PushReaction.DESTROY),
                timber.set()));
        RegistryObject<ButtonBlock> button = MagiNature.block(id + "_button", () -> new ButtonBlock(BlockBehaviour.Properties.of().noCollission()
                .strength(0.5f).pushReaction(PushReaction.DESTROY), timber.set(), 30, true));
        if (!timber.isTree()) {
            return new Set(log, wood, strippedLog, strippedWood, planks, stairs, slab, fence, gate, door, trapdoor, plate, button, null, null);
        }
        RegistryObject<LeavesBlock> leaves = MagiNature.block(id + "_leaves", () -> new LeavesBlock(leaves(timber)));
        Supplier<MagiSaplingBlock> young = () -> new MagiSaplingBlock(timber, BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
        // What is planted to have a palm is the coconut.
        RegistryObject<MagiSaplingBlock> sapling = timber == Timber.COCONUT ? MagiBlocks.BLOCKS.register(id + "_sapling", young)
                : MagiNature.block(id + "_sapling", young);
        return new Set(log, wood, strippedLog, strippedWood, planks, stairs, slab, fence, gate, door, trapdoor, plate, button, leaves, sapling);
    }

    private static BlockBehaviour.Properties planks(Timber timber) {
        return BlockBehaviour.Properties.of().mapColor(timber.inside()).instrument(NoteBlockInstrument.BASS).strength(2, 3).sound(timber.sound()).ignitedByLava();
    }

    /** On a map, its top has the color of the wood and its side that of the bark. */
    private static BlockBehaviour.Properties log(Timber timber, boolean bark) {
        return BlockBehaviour.Properties.of().mapColor(state -> bark && state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y ? timber.bark() : timber.inside())
                .instrument(NoteBlockInstrument.BASS).strength(2).sound(timber.sound()).ignitedByLava();
    }

    private static BlockBehaviour.Properties leaves(Timber timber) {
        return BlockBehaviour.Properties.of().mapColor(leafColor(timber)).strength(0.2f).randomTicks()
                .sound(timber == Timber.FAIRY ? SoundType.CHERRY_LEAVES : SoundType.GRASS).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)
                .isValidSpawn((state, level, pos, type) -> type == EntityType.OCELOT || type == EntityType.PARROT)
                .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false).isRedstoneConductor((state, level, pos) -> false);
    }

    private static MapColor leafColor(Timber timber) {
        return switch (timber) {
            case BLOOD_WILLOW -> MapColor.CRIMSON_HYPHAE;
            case GLOOM -> MapColor.TERRACOTTA_CYAN;
            default -> MapColor.PLANT;
        };
    }

    /** What burns and what the composter takes, with the numbers of the woods of the game. */
    static void onSetup() {
        SETS.values().forEach(set -> {
            Stream.<Supplier<? extends Block>>of(set.log(), set.wood(), set.strippedLog(), set.strippedWood()).forEach(one -> burns(one.get(), 5, 5));
            Stream.<Supplier<? extends Block>>of(set.planks(), set.stairs(), set.slab(), set.fence(), set.gate()).forEach(one -> burns(one.get(), 5, 20));
            if (set.leaves() != null) {
                burns(set.leaves().get(), 30, 60);
                ComposterBlock.COMPOSTABLES.put(set.leaves().get(), 0.3f);
                ComposterBlock.COMPOSTABLES.put(set.sapling().get(), 0.3f);
            }
        });
        burns(MOSSY_ANCIENT_LOG.get(), 5, 5);
        burns(BLOOD_WILLOW_LOG_SAP.get(), 5, 5);
        burns(BLOOD_WILLOW_CURTAIN.get(), 15, 100);
        burns(GLOOM_BRANCH.get(), 5, 20);
        burns(COCONUT_TRUNK.get(), 5, 5);
        burns(COCONUT_CROWN.get(), 30, 60);
        burns(COCONUT_FROND.get(), 30, 60);
        ComposterBlock.COMPOSTABLES.put(BLOOD_WILLOW_CURTAIN.get(), 0.5f);
    }

    /** The method of the fire for this is its own. */
    private static void burns(Block block, int catches, int spreads) {
        try {
            BURNS.invoke(Blocks.FIRE, block, catches, spreads);
        } catch (ReflectiveOperationException failed) {
            throw new IllegalStateException("The fire does not know " + block, failed);
        }
    }
}
