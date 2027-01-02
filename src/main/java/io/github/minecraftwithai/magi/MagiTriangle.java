package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.craft.DraughtItem;
import io.github.minecraftwithai.magi.creature.dragon.DragonKind;
import io.github.minecraftwithai.magi.triangle.AbyssalArmor;
import io.github.minecraftwithai.magi.triangle.BuddingCrystalBlock;
import io.github.minecraftwithai.magi.triangle.HammockBlock;
import io.github.minecraftwithai.magi.triangle.LabeledItem;
import io.github.minecraftwithai.magi.triangle.NestEggBlock;
import io.github.minecraftwithai.magi.triangle.OfferingStoneBlock;
import io.github.minecraftwithai.magi.triangle.SeaPieceBlock;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.registries.RegistryObject;

/** What the Triangle has in its ship and under it. The wood of the ship is in {@link MagiWoods}. */
public final class MagiTriangle {
    private static final int TEN_MINUTES = 12000;

    // The crystal of the trench, which grows as the amethyst.
    public static final RegistryObject<Block> ABYSSAL_CRYSTAL_BLOCK = MagiNature.block("abyssal_crystal_block", () -> new AmethystBlock(crystal()));
    public static final RegistryObject<AmethystClusterBlock> SMALL_ABYSSAL_BUD = bud("small_abyssal_bud", 3, 4, 4, SoundType.SMALL_AMETHYST_BUD);
    public static final RegistryObject<AmethystClusterBlock> MEDIUM_ABYSSAL_BUD = bud("medium_abyssal_bud", 4, 3, 6, SoundType.MEDIUM_AMETHYST_BUD);
    public static final RegistryObject<AmethystClusterBlock> LARGE_ABYSSAL_BUD = bud("large_abyssal_bud", 5, 3, 8, SoundType.LARGE_AMETHYST_BUD);
    public static final RegistryObject<AmethystClusterBlock> ABYSSAL_CLUSTER = bud("abyssal_cluster", 7, 3, 10, SoundType.AMETHYST_CLUSTER);
    public static final RegistryObject<BuddingCrystalBlock> BUDDING_ABYSSAL_CRYSTAL = MagiNature.block("budding_abyssal_crystal", () -> new BuddingCrystalBlock(
            List.of(SMALL_ABYSSAL_BUD, MEDIUM_ABYSSAL_BUD, LARGE_ABYSSAL_BUD, ABYSSAL_CLUSTER), crystal().randomTicks().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Item> ABYSSAL_SHARD = MagiNature.item("abyssal_shard", Rarity.COMMON);
    public static final RegistryObject<Item> ABYSSAL_GEM = MagiNature.item("abyssal_gem", Rarity.RARE);

    // Of the nests of the dragons, and of the ship.
    public static final RegistryObject<OfferingStoneBlock> OFFERING_STONE = MagiNature.block("offering_stone", () -> new OfferingStoneBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3, 6)
                    .noOcclusion().lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 9 : 0)));
    public static final Map<DragonKind, RegistryObject<NestEggBlock>> EGGS = new EnumMap<>(DragonKind.class);

    static {
        for (DragonKind kind : DragonKind.values()) {
            EGGS.put(kind, MagiNature.block(kind.name().toLowerCase(Locale.ROOT) + "_dragon_egg", () -> new NestEggBlock(kind, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().noOcclusion().lightLevel(state -> 2).pushReaction(PushReaction.BLOCK))));
        }
    }

    public static final RegistryObject<SeaPieceBlock> SHIP_CANNON = MagiNature.block("ship_cannon", () -> new SeaPieceBlock(Shapes.or(
            Block.box(1, 0, 1, 15, 10, 15), Block.box(4.5, 6, 0, 11.5, 13, 15)), BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
            .requiresCorrectToolForDrops().strength(3, 6).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<SeaPieceBlock> SHIP_GLOBE = MagiNature.block("ship_globe", () -> new SeaPieceBlock(Shapes.or(
            Block.box(4, 0, 4, 12, 2, 12), Block.box(2, 2, 4, 12, 15, 12)), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
            .strength(1).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<HammockBlock> HAMMOCK = MagiNature.block("hammock", () -> new HammockBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOL).strength(0.4f).sound(SoundType.WOOL).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Item> USELESS_MAP = MagiNature.ITEMS.register("useless_map", () -> new LabeledItem(new Item.Properties().stacksTo(1)));
    /** The mermaids want it back. */
    public static final RegistryObject<Item> MARKED_MAIL_REED = MagiNature.ITEMS.register("marked_mail_reed", () ->
            new LabeledItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<DraughtItem> LONG_BREATH_FLASK = MagiNature.ITEMS.register("long_breath_flask", () -> new DraughtItem(who ->
            who.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, TEN_MINUTES)), new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> ABYSSAL_VISOR = MagiNature.item("abyssal_visor", Rarity.RARE);
    public static final Map<ArmorItem.Type, RegistryObject<AbyssalArmor>> ARMOR = new EnumMap<>(ArmorItem.Type.class);
    public static final RegistryObject<AbyssalArmor> HELMET_WITH_VISOR;

    static {
        // As hard as diamond, and lasts as netherite.
        Tier tier = new ForgeTier(3, 2031, 8, 3, 15, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(ABYSSAL_GEM.get()));
        MagiGear.tools(tier, true, "abyssal_", () -> new Item.Properties().rarity(Rarity.RARE));
        for (ArmorItem.Type type : List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS)) {
            ARMOR.put(type, armor("abyssal_" + type.getName(), type, false));
        }
        HELMET_WITH_VISOR = armor("abyssal_helmet_visor", ArmorItem.Type.HELMET, true);
    }

    private MagiTriangle() {
    }

    static void load() {
    }

    private static RegistryObject<AbyssalArmor> armor(String name, ArmorItem.Type type, boolean visor) {
        return MagiGear.ITEMS.register(name, () -> new AbyssalArmor(type, visor, ABYSSAL_GEM, new Item.Properties().rarity(Rarity.RARE)));
    }

    private static RegistryObject<AmethystClusterBlock> bud(String name, int tall, int aside, int light, SoundType sound) {
        return MagiNature.block(name, () -> new AmethystClusterBlock(tall, aside, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                .forceSolidOn().noOcclusion().strength(1.5f).sound(sound).lightLevel(state -> light).pushReaction(PushReaction.DESTROY)));
    }

    private static BlockBehaviour.Properties crystal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()
                .lightLevel(state -> 5);
    }
}
