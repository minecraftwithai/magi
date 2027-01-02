package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.haunted.CrackedBellBlock;
import io.github.minecraftwithai.magi.haunted.CrackedBellEntity;
import io.github.minecraftwithai.magi.haunted.GravestoneBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

/** What the haunted forest has in its cemetery and in its castle. Its trees are in {@link MagiWoods}. */
public final class MagiHaunted {
    private static final int RUNE_LIGHT = 5;
    private static final int HEART_LIGHT = 7;

    public static final RegistryObject<GravestoneBlock> GRAVESTONE_ARCH = MagiNature.block("gravestone_arch", () -> new GravestoneBlock(stone(),
            new double[] {1, 0, 5, 15, 2, 11}, new double[] {2, 2, 6, 14, 12, 10}, new double[] {3, 12, 6, 13, 14, 10}, new double[] {4, 14, 6, 12, 16, 10}));
    public static final RegistryObject<GravestoneBlock> GRAVESTONE_CROSS = MagiNature.block("gravestone_cross", () -> new GravestoneBlock(stone(),
            new double[] {3, 0, 5, 13, 2, 11}, new double[] {6, 2, 6, 10, 16, 10}, new double[] {2, 9, 6, 14, 13, 10}));
    public static final RegistryObject<GravestoneBlock> GRAVESTONE_BROKEN = MagiNature.block("gravestone_broken", () -> new GravestoneBlock(stone(),
            new double[] {1, 0, 5, 15, 2, 11}, new double[] {11, 2, 6, 14, 11, 10}, new double[] {9, 2, 6, 11, 10, 10}, new double[] {6, 2, 6, 9, 8, 10},
            new double[] {4, 2, 6, 6, 7, 10}, new double[] {2, 2, 6, 4, 5, 10}));
    /** Taller than a block, as the walls, and its star shines. */
    public static final RegistryObject<GravestoneBlock> GRAVESTONE_WITCH = MagiNature.block("gravestone_witch", () -> new GravestoneBlock(stone()
            .mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE_BRICKS).lightLevel(state -> RUNE_LIGHT),
            new double[] {1, 0, 5, 15, 2, 11}, new double[] {2, 2, 6, 14, 22, 10}, new double[] {4, 22, 6, 12, 24, 10}));

    public static final RegistryObject<CrackedBellBlock> CRACKED_BELL = MagiBlocks.BLOCKS.register("cracked_bell", () -> new CrackedBellBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).forceSolidOn().requiresCorrectToolForDrops().strength(5).sound(SoundType.ANVIL)
                    .noOcclusion()));
    public static final RegistryObject<BlockEntityType<CrackedBellEntity>> CRACKED_BELL_ENTITY = MagiBlocks.ENTITIES.register("cracked_bell", () ->
            BlockEntityType.Builder.of(CrackedBellEntity::new, CRACKED_BELL.get()).build(null));

    /** What the altar of the veil has in its middle. It sleeps: what wakes it up is still to come. */
    public static final RegistryObject<Block> VEIL_HEART = MagiNature.block("veil_heart", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(50, 1200).lightLevel(state -> HEART_LIGHT)));
    /** A rune on each side of it. */
    public static final RegistryObject<GravestoneBlock> RUNE_PILLAR = MagiNature.block("rune_pillar", () -> new GravestoneBlock(stone().lightLevel(state -> RUNE_LIGHT),
            new double[] {3, 0, 3, 13, 2, 13}, new double[] {4, 2, 4, 12, 14, 12}, new double[] {3, 14, 3, 13, 16, 13}));

    /** Its face follows the moon. */
    public static final RegistryObject<Item> LUNAR_CLOCK;
    public static final RegistryObject<Item> SORCERER_BARREL;

    static {
        MagiNature.ITEMS.register("cracked_bell", () -> new BlockItem(CRACKED_BELL.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));
        LUNAR_CLOCK = MagiNature.ITEMS.register("lunar_clock", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
        SORCERER_BARREL = MagiNature.ITEMS.register("sorcerer_barrel", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    }

    private MagiHaunted() {
    }

    static void load() {
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                .strength(1.5f, 6).noOcclusion();
    }
}
