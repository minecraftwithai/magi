package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.book.PageItem;
import io.github.minecraftwithai.magi.book.RecipeBookItem;
import io.github.minecraftwithai.magi.book.Volume;
import io.github.minecraftwithai.magi.brew.WitchBrewItem;
import io.github.minecraftwithai.magi.wand.PartItem;
import io.github.minecraftwithai.magi.wand.WandItem;
import io.github.minecraftwithai.magi.wand.Wood;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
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

    public static final Map<Volume, RegistryObject<RecipeBookItem>> RECIPE_BOOKS = new EnumMap<>(Volume.class);
    public static final Map<Page, RegistryObject<PageItem>> PAGES = new EnumMap<>(Page.class);

    static {
        for (Volume volume : Volume.values()) {
            RECIPE_BOOKS.put(volume, ITEMS.register(volume.itemName(), () -> new RecipeBookItem(volume, new Item.Properties().stacksTo(1))));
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

    private MagiItems() {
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
