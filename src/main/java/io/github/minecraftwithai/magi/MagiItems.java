package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.book.FieldBookItem;
import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.book.PageItem;
import io.github.minecraftwithai.magi.book.RecipeBookItem;
import io.github.minecraftwithai.magi.book.Volume;
import io.github.minecraftwithai.magi.brew.WitchBrewItem;
import io.github.minecraftwithai.magi.wand.PartItem;
import io.github.minecraftwithai.magi.wand.WandItem;
import io.github.minecraftwithai.magi.wand.Wood;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiItems {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Magi.ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Magi.ID);

    /** What mends the cracked altar. */
    public static final TagKey<Item> ALTAR_SHARDS = ItemTags.create(Magi.id("altar_shards"));

    public static final Map<Wood, RegistryObject<WandItem>> WANDS = new EnumMap<>(Wood.class);
    public static final RegistryObject<BlockItem> WITCH_ALTAR = block(MagiBlocks.WITCH_ALTAR);
    public static final Map<RoseColor, RegistryObject<BlockItem>> ROSES = new EnumMap<>(RoseColor.class);

    static {
        for (Wood wood : Wood.values()) {
            WANDS.put(wood, ITEMS.register(wood.wandName(), () -> new WandItem(wood, new Item.Properties().stacksTo(1))));
        }
        MagiBlocks.ROSES.forEach((color, rose) -> ROSES.put(color, block(rose)));
        TABS.register("magi", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.magi"))
                .icon(() -> WANDS.get(Wood.OAK).get().getDefaultInstance())
                .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
    }

    // After the roses, in the order of the tab.
    public static final RegistryObject<BlockItem> EMBER_MOSS = block(MagiBlocks.EMBER_MOSS, new Item.Properties().fireResistant());
    public static final RegistryObject<BlockItem> MOON_KELP = block(MagiBlocks.MOON_KELP);
    public static final RegistryObject<BlockItem> TOWER_PEDESTAL = block(MagiBlocks.TOWER_PEDESTAL);
    public static final RegistryObject<Item> PRECIOUS_STONE = item("precious_stone");
    public static final RegistryObject<Item> GOLEM_TOKEN = item("golem_token", Rarity.RARE);
    public static final RegistryObject<Item> CORE_SHARD = item("core_shard", Rarity.RARE);
    public static final RegistryObject<Item> GOLEM_CORE = part("golem_core", Rarity.EPIC);
    public static final RegistryObject<BlockItem> REINFORCED_STONE = block(MagiBlocks.REINFORCED_STONE, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<BlockItem> MARBLE = block(MagiBlocks.MARBLE);
    public static final RegistryObject<BlockItem> MARBLE_BRICKS = block(MagiBlocks.MARBLE_BRICKS);
    public static final RegistryObject<BlockItem> CRACKED_MARBLE_BRICKS = block(MagiBlocks.CRACKED_MARBLE_BRICKS);
    public static final RegistryObject<BlockItem> MOSSY_MARBLE_BRICKS = block(MagiBlocks.MOSSY_MARBLE_BRICKS);

    static {
        MagiBlocks.MARBLE_SHAPES.forEach(MagiItems::block);
    }

    public static final RegistryObject<Item> WITCH_FINGER = item("witch_finger");
    public static final RegistryObject<Item> MOON_RABBIT_TAIL = item("moon_rabbit_tail");
    public static final RegistryObject<Item> RAVEN_FEATHER = item("raven_feather");
    public static final RegistryObject<Item> WITCH_TOAD_FOOT = item("witch_toad_foot");
    public static final RegistryObject<Item> ELIXIR_JELLY = item("elixir_jelly");
    public static final RegistryObject<Item> GROVE_BRANCH = part("grove_branch", Rarity.COMMON);
    public static final RegistryObject<Item> ALTAR_SHARD = item("altar_shard");
    public static final RegistryObject<Item> WOODEN_SPOON = ITEMS.register("wooden_spoon", () ->
            new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<WitchBrewItem> WITCH_BREW = ITEMS.register("witch_brew", () ->
            new WitchBrewItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<BlockItem> MARBLE_ANVIL = block(MagiBlocks.MARBLE_ANVIL);
    // From creatures that are still to come: they only have to drop them.
    public static final RegistryObject<Item> PALE_BONE = part("pale_bone", Rarity.UNCOMMON);
    public static final RegistryObject<Item> BASILISK_FANG = part("basilisk_fang", Rarity.RARE);
    public static final RegistryObject<Item> DRAGON_HEART = part("dragon_heart", Rarity.EPIC);
    public static final RegistryObject<Item> THICK_WEB = item("thick_web");
    public static final RegistryObject<Item> UNICORN_HAIR = item("unicorn_hair");
    public static final RegistryObject<Item> GOLDEN_THREAD = item("golden_thread");
    public static final RegistryObject<Item> EMPTY_SPOOL = item("empty_spool");
    public static final RegistryObject<Item> MOON_THREAD = part("moon_thread", Rarity.COMMON);
    public static final RegistryObject<Item> WEB_BALL = part("web_ball", Rarity.UNCOMMON);
    public static final RegistryObject<Item> UNICORN_LOCK = part("unicorn_lock", Rarity.RARE);
    public static final RegistryObject<Item> ROYAL_SILK = part("royal_silk", Rarity.EPIC);

    // What the creatures leave or give.
    public static final RegistryObject<Item> FAIRY_DUST = item("fairy_dust", Rarity.UNCOMMON);
    public static final RegistryObject<Item> TAINTED_FAIRY_DUST = item("tainted_fairy_dust", Rarity.UNCOMMON);
    public static final RegistryObject<Item> LIVING_SEED = item("living_seed", Rarity.RARE);
    public static final RegistryObject<Item> UNICORN_TEAR = item("unicorn_tear", Rarity.RARE);
    public static final RegistryObject<Item> UNICORN_HORN = item("unicorn_horn", Rarity.EPIC);
    public static final RegistryObject<Item> GOBLIN_COIN = item("goblin_coin");
    public static final RegistryObject<Item> TORN_MAP = item("torn_map", Rarity.UNCOMMON);
    /** Quick, and not very strong. */
    public static final RegistryObject<Item> STONE_DAGGER = ITEMS.register("stone_dagger", () ->
            new SwordItem(Tiers.STONE, 1, -1.8f, new Item.Properties()));
    public static final RegistryObject<Item> BRONZE_HORSESHOE = item("bronze_horseshoe", Rarity.UNCOMMON);
    public static final RegistryObject<Item> GIANT_BONE = item("giant_bone", Rarity.RARE);
    public static final RegistryObject<Item> GIANT_HIDE = item("giant_hide", Rarity.RARE);
    public static final RegistryObject<Item> SNAKE_FANG = item("snake_fang", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SNAKE_SKIN = item("snake_skin", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SNAKE_SKIN_SAND = item("snake_skin_sand", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SNAKE_SKIN_BLACK = item("snake_skin_black", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SNAKE_SKIN_TEAL = item("snake_skin_teal", Rarity.UNCOMMON);
    public static final RegistryObject<Item> RAT_HIDE = item("rat_hide");
    public static final RegistryObject<Item> RARE_LEATHER = item("rare_leather", Rarity.RARE);
    public static final RegistryObject<Item> BOAR_TUSK = item("boar_tusk", Rarity.UNCOMMON);
    public static final RegistryObject<Item> GRIFFIN_FEATHER = item("griffin_feather", Rarity.RARE);
    public static final RegistryObject<Item> ECTOPLASM = item("ectoplasm", Rarity.UNCOMMON);
    public static final RegistryObject<Item> ANCIENT_ECTOPLASM = item("ancient_ectoplasm", Rarity.RARE);
    public static final RegistryObject<Item> WEREWOLF_FUR = item("werewolf_fur", Rarity.UNCOMMON);
    public static final RegistryObject<Item> WEREWOLF_HEART = item("werewolf_heart", Rarity.RARE);
    public static final RegistryObject<Item> SPIDER_FANG = item("spider_fang", Rarity.RARE);
    public static final RegistryObject<Item> SORCERER_ASH = item("sorcerer_ash", Rarity.UNCOMMON);
    public static final RegistryObject<Item> MERMAID_SCALE = item("mermaid_scale");
    public static final RegistryObject<Item> PINK_FEATHER = item("pink_feather", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SPIRAL_SHELL = item("spiral_shell", Rarity.UNCOMMON);
    public static final RegistryObject<Item> EEL_SKIN = item("eel_skin");
    public static final RegistryObject<Item> EEL_SKIN_VIOLET = item("eel_skin_violet");
    public static final RegistryObject<Item> EEL_SKIN_RED = item("eel_skin_red");
    public static final RegistryObject<Item> EEL_SKIN_ABYSS = item("eel_skin_abyss");
    public static final RegistryObject<Item> EEL_TOOTH = item("eel_tooth");
    public static final RegistryObject<Item> ELECTRIC_FIN = item("electric_fin", Rarity.RARE);
    public static final RegistryObject<Item> ROYAL_SCALE = item("royal_scale", Rarity.EPIC);
    public static final RegistryObject<Item> SALAMANDER_HIDE = item("salamander_hide", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SALAMANDER_HIDE_SOUL = item("salamander_hide_soul", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SALAMANDER_HIDE_CRIMSON = item("salamander_hide_crimson", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SALAMANDER_HIDE_WARPED = item("salamander_hide_warped", Rarity.UNCOMMON);
    public static final RegistryObject<Item> EMBER_DUST = item("ember_dust", Rarity.UNCOMMON);
    public static final RegistryObject<Item> ROYAL_HIDE = item("royal_hide", Rarity.EPIC);
    public static final RegistryObject<Item> SOUL_ASH = item("soul_ash", Rarity.UNCOMMON);
    public static final RegistryObject<Item> FIRE_DRAGON_SCALE = item("fire_dragon_scale", Rarity.EPIC);
    public static final RegistryObject<Item> ICE_DRAGON_SCALE = item("ice_dragon_scale", Rarity.EPIC);
    public static final RegistryObject<Item> LIGHTNING_DRAGON_SCALE = item("lightning_dragon_scale", Rarity.EPIC);
    public static final RegistryObject<Item> WATER_DRAGON_SCALE = item("water_dragon_scale", Rarity.EPIC);
    public static final RegistryObject<Item> FIRE_DRAGON_HEART = part("fire_dragon_heart", Rarity.EPIC);
    public static final RegistryObject<Item> ICE_DRAGON_HEART = part("ice_dragon_heart", Rarity.EPIC);
    public static final RegistryObject<Item> LIGHTNING_DRAGON_HEART = part("lightning_dragon_heart", Rarity.EPIC);
    public static final RegistryObject<Item> WATER_DRAGON_HEART = part("water_dragon_heart", Rarity.EPIC);
    public static final RegistryObject<Item> DRAGON_CREST = item("dragon_crest", Rarity.EPIC);
    public static final RegistryObject<Item> DRAGON_FANG = item("dragon_fang", Rarity.EPIC);
    public static final RegistryObject<Item> DRAGON_PEARL = item("dragon_pearl", Rarity.EPIC);
    public static final RegistryObject<Item> OGRE_TOOTH = item("ogre_tooth", Rarity.UNCOMMON);
    public static final RegistryObject<Item> COARSE_GUNPOWDER = item("coarse_gunpowder", Rarity.RARE);
    public static final RegistryObject<Item> BROKEN_OGRE_CLUB = item("broken_ogre_club", Rarity.UNCOMMON);
    public static final RegistryObject<Item> BASILISK_SKIN = item("basilisk_skin", Rarity.EPIC);
    public static final RegistryObject<Item> BASILISK_EYE = item("basilisk_eye", Rarity.EPIC);
    public static final RegistryObject<Item> LAKE_SCALE = item("lake_scale", Rarity.RARE);
    public static final RegistryObject<Item> MONSTER_TOOTH = item("monster_tooth", Rarity.UNCOMMON);
    public static final RegistryObject<Item> MONSTER_INK = item("monster_ink", Rarity.UNCOMMON);

    public static final Map<Volume, RegistryObject<RecipeBookItem>> RECIPE_BOOKS = new EnumMap<>(Volume.class);
    public static final Map<FieldBook, RegistryObject<FieldBookItem>> FIELD_BOOKS = new EnumMap<>(FieldBook.class);
    public static final Map<Page, RegistryObject<PageItem>> PAGES = new EnumMap<>(Page.class);

    static {
        for (Volume volume : Volume.values()) {
            RECIPE_BOOKS.put(volume, ITEMS.register(volume.itemName(), () -> new RecipeBookItem(volume, new Item.Properties().stacksTo(1))));
        }
        for (FieldBook book : FieldBook.values()) {
            FIELD_BOOKS.put(book, ITEMS.register(book.itemName(), () -> new FieldBookItem(book, new Item.Properties().stacksTo(1))));
        }
        for (Page page : Page.values()) {
            PAGES.put(page, ITEMS.register(page.itemName(), () -> new PageItem(page, new Item.Properties())));
        }
    }

    public static final RegistryObject<ForgeSpawnEggItem> MOON_RABBIT_EGG = ITEMS.register("moon_rabbit_spawn_egg", () ->
            new ForgeSpawnEggItem(MagiEntities.MOON_RABBIT, 0x2a3050, 0xf3dc8c, new Item.Properties()));
    public static final RegistryObject<ForgeSpawnEggItem> RAVEN_EGG = ITEMS.register("raven_spawn_egg", () ->
            new ForgeSpawnEggItem(MagiEntities.RAVEN, 0x292c45, 0xa94dff, new Item.Properties()));
    public static final RegistryObject<ForgeSpawnEggItem> WITCH_TOAD_EGG = ITEMS.register("witch_toad_spawn_egg", () ->
            new ForgeSpawnEggItem(MagiEntities.WITCH_TOAD, 0x446132, 0x6b4090, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> TOWER_GOLEM_EGG = ITEMS.register("tower_golem_spawn_egg", () ->
            new ForgeSpawnEggItem(MagiEntities.TOWER_GOLEM, 0xd4d7d2, 0xffb02a, new Item.Properties()));

    /** In the order of the tab. */
    public static final Map<RegistryObject<? extends EntityType<? extends Mob>>, RegistryObject<ForgeSpawnEggItem>> EGGS = new LinkedHashMap<>();

    static {
        egg(MagiEntities.ELIXIR_SLIME, 0x6fd3a0, 0xc76fe0);
        egg(MagiEntities.STAR_OWL, 0x4a3a5c, 0xf3dc8c);
        egg(MagiEntities.BLUEBELL_DUCK, 0x5a78d8, 0xf0a63c);
        egg(MagiEntities.ORCHID_FAIRY, 0xd88ae0, 0xfff2b0);
        egg(MagiEntities.GROVE_ELF, 0x4f7a3a, 0xe8c79a);
        egg(MagiEntities.PEARL_UNICORN, 0xf4f0fa, 0xc9a0f0);
        egg(MagiEntities.FIELD_GOBLIN, 0x6f8f3a, 0x8a5a34);
        egg(MagiEntities.SUN_COW, 0xf7e3ae, 0xf7a62c);
        egg(MagiEntities.PLAINS_CENTAUR, 0x8a5a34, 0xe0b184);
        egg(MagiEntities.FARMER_GIANT, 0xc99a6a, 0x5a7a3a);
        egg(MagiEntities.MARSH_COBRA, 0x6a8a3a, 0xe0c870);
        egg(MagiEntities.WITCH_RAT, 0x6a6470, 0xe0a0a8);
        egg(MagiEntities.MOSS_BOAR, 0x6a4a34, 0x6f9a3a);
        egg(MagiEntities.STORM_GRIFFIN, 0x8a98b0, 0xf0c050);
        egg(MagiEntities.LOST_GHOST, 0xd8e8f0, 0x6fc0c8);
        egg(MagiEntities.ANCIENT_GHOST, 0x8a90b8, 0x40e0d0);
        egg(MagiEntities.NIGHT_WEREWOLF, 0x3a3440, 0xe0c040);
        egg(MagiEntities.CROWN_SPIDER, 0x3a2a34, 0xf0c040);
        egg(MagiEntities.CROWN_SPIDERLING, 0x4a3640, 0xe0a030);
        egg(MagiEntities.DARK_SORCERER, 0x2e2638, 0xa04fe0);
        egg(MagiEntities.ISLAND_SKELETON, 0xd0d4c0, 0x4a8a90);
        egg(MagiEntities.REEF_MERMAID, 0x2fa8a8, 0xf08aa0);
        egg(MagiEntities.CORAL_FLAMINGO, 0xf08a98, 0x2a2a34);
        egg(MagiEntities.GLOW_SEAHORSE, 0x40d8e0, 0xf0e080);
        egg(MagiEntities.TIDE_CRAB, 0xd05a3a, 0xf0d0a0);
        egg(MagiEntities.STORM_EEL, 0x3a4a8a, 0xf0e050);
        egg(MagiEntities.MOTHER_OF_TIDES, 0x2a5a8a, 0x80e0e0);
        egg(MagiEntities.SALAMANDER, 0xe0602a, 0x3a2024);
        egg(MagiEntities.SALAMANDER_MOTHER, 0xa03020, 0xf0b030);
        egg(MagiEntities.SOUL_WRAITH, 0x3a3034, 0x40d0e0);
        egg(MagiEntities.FIRE_DRAGON, 0xb02a20, 0xf0a030);
        egg(MagiEntities.ICE_DRAGON, 0xa8d8f0, 0x4a78c0);
        egg(MagiEntities.LIGHTNING_DRAGON, 0x4a4a60, 0xf0e040);
        egg(MagiEntities.WATER_DRAGON, 0x1f6a8a, 0x60e0c0);
        egg(MagiEntities.OGRE, 0x7a8a4a, 0x6a4a30);
        egg(MagiEntities.BASILISK, 0x4a6a3a, 0xb040c0);
        egg(MagiEntities.LAKE_MONSTER, 0x2a5a50, 0xa0d0a0);
        egg(MagiEntities.TRENCH_LEVIATHAN, 0x1a2a44, 0x40e0d0);
    }

    private MagiItems() {
    }

    private static void egg(RegistryObject<? extends EntityType<? extends Mob>> creature, int body, int spots) {
        EGGS.put(creature, ITEMS.register(creature.getId().getPath() + "_spawn_egg", () -> new ForgeSpawnEggItem(creature, body, spots, new Item.Properties())));
    }

    private static RegistryObject<BlockItem> block(RegistryObject<? extends Block> block) {
        return block(block, new Item.Properties());
    }

    private static RegistryObject<BlockItem> block(RegistryObject<? extends Block> block, Item.Properties properties) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
    }

    /** Of a wand. */
    private static RegistryObject<Item> part(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new PartItem(new Item.Properties().rarity(rarity)));
    }

    private static RegistryObject<Item> item(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> item(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().rarity(rarity)));
    }
}
