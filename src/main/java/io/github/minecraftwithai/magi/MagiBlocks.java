package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.anvil.MarbleAnvilBlock;
import io.github.minecraftwithai.magi.arms.SoulFlameBlock;
import io.github.minecraftwithai.magi.brew.BrewCauldronBlock;
import io.github.minecraftwithai.magi.brew.BrewCauldronEntity;
import io.github.minecraftwithai.magi.plant.EmberMossBlock;
import io.github.minecraftwithai.magi.plant.MoonKelpBlock;
import io.github.minecraftwithai.magi.tower.TowerPedestalBlock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiBlocks {
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Magi.ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Magi.ID);

    public static final RegistryObject<WitchAltarBlock> WITCH_ALTAR = BLOCKS.register("witch_altar", () ->
            new WitchAltarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(5, 1200)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion()));
    public static final RegistryObject<EmberMossBlock> EMBER_MOSS = BLOCKS.register("ember_moss", () ->
            new EmberMossBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollission().instabreak()
                    .lightLevel(state -> 5).sound(SoundType.MOSS).pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<MoonKelpBlock> MOON_KELP = BLOCKS.register("moon_kelp", () ->
            new MoonKelpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak()
                    .lightLevel(state -> 6).sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)));
    public static final Map<RoseColor, RegistryObject<FlowerBlock>> ROSES = new EnumMap<>(RoseColor.class);
    public static final Map<RoseColor, RegistryObject<FlowerPotBlock>> POTTED_ROSES = new EnumMap<>(RoseColor.class);

    static {
        for (RoseColor color : RoseColor.values()) {
            RegistryObject<FlowerBlock> rose = BLOCKS.register(color.blockName(), () -> new FlowerBlock(color.stew(), 8,
                    BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS)
                            .pushReaction(PushReaction.DESTROY)));
            ROSES.put(color, rose);
            POTTED_ROSES.put(color, BLOCKS.register("potted_" + color.blockName(), () -> new FlowerPotBlock(
                    () -> (FlowerPotBlock) Blocks.FLOWER_POT, rose,
                    BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY))));
        }
    }

    public static final RegistryObject<Block> MARBLE = BLOCKS.register("marble", () -> new Block(marble()));
    public static final RegistryObject<Block> MARBLE_BRICKS = BLOCKS.register("marble_bricks", () -> new Block(marble()));
    public static final RegistryObject<Block> CRACKED_MARBLE_BRICKS = BLOCKS.register("cracked_marble_bricks", () -> new Block(marble()));
    public static final RegistryObject<Block> MOSSY_MARBLE_BRICKS = BLOCKS.register("mossy_marble_bricks", () -> new Block(marble()));
    /** Stairs, slab and wall of the bricks and of the mossy ones, in the order of the tab. */
    public static final List<RegistryObject<? extends Block>> MARBLE_SHAPES = List.of(
            stairs("marble_brick_stairs", MARBLE_BRICKS), slab("marble_brick_slab"), wall("marble_brick_wall"),
            stairs("mossy_marble_brick_stairs", MOSSY_MARBLE_BRICKS), slab("mossy_marble_brick_slab"), wall("mossy_marble_brick_wall"));
    public static final RegistryObject<TowerPedestalBlock> TOWER_PEDESTAL = BLOCKS.register("tower_pedestal", () ->
            new TowerPedestalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(3, 1200)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion()));

    public static final RegistryObject<MarbleAnvilBlock> MARBLE_ANVIL = BLOCKS.register("marble_anvil", () ->
            new MarbleAnvilBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(5, 1200)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion()));

    /** The golem is made of it. */
    public static final RegistryObject<Block> REINFORCED_STONE = BLOCKS.register("reinforced_stone", () ->
            new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(10, 1200).requiresCorrectToolForDrops()));

    /** As the block of gold, but of nether fire. */
    public static final RegistryObject<Block> REINFORCED_GOLD_BLOCK = BLOCKS.register("reinforced_gold_block", () ->
            new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BELL).strength(5, 6)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    /** Without an item: it is the cauldron of the game, with something in it. */
    public static final RegistryObject<BrewCauldronBlock> BREW_CAULDRON = BLOCKS.register("brew_cauldron", () ->
            new BrewCauldronBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON)));
    public static final RegistryObject<BlockEntityType<BrewCauldronEntity>> BREW_CAULDRON_ENTITY = ENTITIES.register("brew_cauldron", () ->
            BlockEntityType.Builder.of(BrewCauldronEntity::new, BREW_CAULDRON.get()).build(null));

    /** Without an item, as every fire. */
    public static final RegistryObject<SoulFlameBlock> SOUL_FLAME = BLOCKS.register("soul_flame", () ->
            new SoulFlameBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).replaceable().noCollission().instabreak()
                    .lightLevel(state -> 10).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY).noLootTable()));

    private MagiBlocks() {
    }

    /** As hard as the stone bricks. */
    private static BlockBehaviour.Properties marble() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.5f, 6).requiresCorrectToolForDrops();
    }

    private static RegistryObject<StairBlock> stairs(String name, RegistryObject<Block> of) {
        return BLOCKS.register(name, () -> new StairBlock(() -> of.get().defaultBlockState(), marble()));
    }

    private static RegistryObject<SlabBlock> slab(String name) {
        return BLOCKS.register(name, () -> new SlabBlock(marble()));
    }

    private static RegistryObject<WallBlock> wall(String name) {
        return BLOCKS.register(name, () -> new WallBlock(marble().forceSolidOn()));
    }
}
