package io.github.minecraftwithai.magi.book;

import static io.github.minecraftwithai.magi.MagiItems.*;
import static io.github.minecraftwithai.magi.book.FieldPage.Mood.*;

import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.MagiCrystals;
import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.MagiPlants;
import io.github.minecraftwithai.magi.MagiReef;
import io.github.minecraftwithai.magi.MagiWoods;
import io.github.minecraftwithai.magi.book.FieldPage.Brew;
import io.github.minecraftwithai.magi.book.FieldPage.Creature;
import io.github.minecraftwithai.magi.book.FieldPage.Mood;
import io.github.minecraftwithai.magi.book.FieldPage.Plant;
import io.github.minecraftwithai.magi.book.FieldPage.Spell;
import io.github.minecraftwithai.magi.crystal.Vein;
import io.github.minecraftwithai.magi.tree.Timber;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.RegistryObject;

/** The four books that write themselves, each with its pages in the order of the book. */
public enum FieldBook {
    PLANTS, CREATURES, POTIONS, SPELLS;

    private List<FieldPage> pages;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String itemName() {
        return "book_of_" + id();
    }

    public List<FieldPage> pages() {
        if (pages == null) {
            pages = switch (this) {
                case PLANTS -> plants();
                case CREATURES -> creatures();
                case POTIONS -> potions();
                case SPELLS -> List.of(new Spell(Page.LEVITATE), new Spell(Page.REPULSE), new Spell(Page.FIRE), new Spell(Page.BREATHING));
            };
        }
        return pages;
    }

    public Optional<FieldPage> page(String id) {
        return pages().stream().filter(page -> page.id().equals(id)).findFirst();
    }

    private static List<FieldPage> plants() {
        List<FieldPage> all = new ArrayList<>();
        Supplier<ItemLike> grove = () -> MagiWoods.SETS.get(Timber.FAIRY).leaves().get();
        Supplier<ItemLike> haunted = () -> MagiWoods.SETS.get(Timber.GLOOM).leaves().get();
        // Of the grove.
        plant(all, "bluebell", MagiPlants.BLUEBELL, grove, 1, () -> Items.BLUE_DYE);
        plant(all, "forest_fruit", MagiPlants.FOREST_FRUIT_ITEM, grove, 1, RAVEN_FEATHER);
        plant(all, "elixir_mushroom", MagiPlants.ELIXIR_MUSHROOM, grove, 1, () -> FIELD_BOOKS.get(POTIONS).get());
        all.add(new Plant("witch_rose", List.copyOf(MagiBlocks.ROSES.values()), grove, 2, List.of(WITCH_BREW)));
        plant(all, "fairy_orchid", MagiPlants.FAIRY_ORCHID, grove, 3, null);
        plant(all, "clover", MagiPlants.FOUR_LEAF_CLOVER, grove, 3, null);
        // Of the sea and its sides.
        plant(all, "mail_reed", MagiPlants.MAIL_REED, () -> Blocks.SAND, 1, MagiCraft.OWL_POST);
        plant(all, "moon_kelp", MagiBlocks.MOON_KELP, () -> Blocks.PRISMARINE, 2, () -> PAGES.get(Page.BREATHING).get());
        plant(all, "salt_cactus", MagiPlants.SALT_CACTUS, () -> Blocks.SAND, 2, null);
        plant(all, "inverted_nettle", MagiPlants.INVERTED_NETTLE, () -> Blocks.GRAVEL, 2, null);
        plant(all, "abyss_lotus", MagiPlants.ABYSS_LOTUS, () -> Blocks.DARK_PRISMARINE, 4, null);
        plant(all, "sanctuary_coral", MagiReef.SANCTUARY_CORAL, () -> Blocks.PRISMARINE, 3, null);
        MagiWoods.Set palm = MagiWoods.SETS.get(Timber.COCONUT);
        all.add(new Plant("coconut_palm", List.of(MagiWoods.COCONUT, palm.leaves(), palm.log()), () -> Blocks.SAND, 1,
                List.of(MagiWoods.OPEN_COCONUT, () -> WANDS.get(Timber.COCONUT.wood()).get())));
        // Of the mountains.
        plant(all, "frost_flower", MagiPlants.FROST_FLOWER, () -> Blocks.SNOW_BLOCK, 2, null);
        plant(all, "ogre_root", MagiPlants.OGRE_ROOT, () -> Blocks.COARSE_DIRT, 2, null);
        plant(all, "thunder_herb", MagiPlants.THUNDER_HERB, () -> Blocks.STONE, 3, null);
        // Of the haunted places.
        plant(all, "foxglove", MagiPlants.FOXGLOVE_ITEM, haunted, 2, () -> Items.MAGENTA_DYE);
        plant(all, "mist_vine", MagiPlants.MIST_VINE, haunted, 2, null);
        plant(all, "veil_lily", MagiPlants.VEIL_LILY, haunted, 3, null);
        MagiWoods.Set willow = MagiWoods.SETS.get(Timber.BLOOD_WILLOW);
        all.add(new Plant("blood_willow", List.of(willow.sapling(), willow.leaves(), willow.log()), () -> Blocks.PODZOL, 3,
                List.of(() -> WANDS.get(Timber.BLOOD_WILLOW.wood()).get())));
        MagiWoods.Set gloom = MagiWoods.SETS.get(Timber.GLOOM);
        all.add(new Plant("gloom_tree", List.of(gloom.sapling(), gloom.leaves(), gloom.log(), MagiWoods.GLOOM_BRANCH), haunted, 2,
                List.of(() -> WANDS.get(Timber.GLOOM.wood()).get())));
        // Of the Nether.
        plant(all, "ember_moss", MagiBlocks.EMBER_MOSS, () -> Blocks.BASALT, 2, () -> PAGES.get(Page.FIRE).get());
        plant(all, "acid_fungus", MagiPlants.ACID_FUNGUS, () -> Blocks.WARPED_NYLIUM, 2, null);
        plant(all, "soul_ember", MagiPlants.SOUL_EMBER, () -> Blocks.SOUL_SAND, 3, null);
        return List.copyOf(all);
    }

    private static void plant(List<FieldPage> all, String id, Supplier<? extends ItemLike> plant, Supplier<? extends ItemLike> home, int rarity,
                              Supplier<? extends ItemLike> use) {
        all.add(new Plant(id, List.of(plant), home, rarity, use == null ? List.of() : List.of(use)));
    }

    private static List<FieldPage> creatures() {
        List<FieldPage> all = new ArrayList<>();
        creature(all, MagiEntities.MOON_RABBIT, GENTLE, MOON_RABBIT_TAIL);
        creature(all, MagiEntities.RAVEN, GENTLE, RAVEN_FEATHER);
        creature(all, MagiEntities.WITCH_TOAD, GENTLE, WITCH_TOAD_FOOT);
        creature(all, MagiEntities.STAR_OWL, GENTLE, () -> Items.FEATHER);
        creature(all, MagiEntities.BLUEBELL_DUCK, GENTLE, () -> Items.FEATHER);
        creature(all, MagiEntities.ELIXIR_SLIME, NEUTRAL, MagiCraft.ELIXIR_FLASK, ELIXIR_JELLY);
        creature(all, MagiEntities.ORCHID_FAIRY, NEUTRAL, FAIRY_DUST, TAINTED_FAIRY_DUST);
        creature(all, MagiEntities.GROVE_ELF, NEUTRAL, LIVING_SEED, () -> Items.ARROW, TAINTED_FAIRY_DUST);
        creature(all, MagiEntities.PEARL_UNICORN, NEUTRAL, UNICORN_HAIR, UNICORN_TEAR, UNICORN_HORN, () -> Items.LEATHER);
        creature(all, MagiEntities.LAKE_MONSTER, HOSTILE, LAKE_SCALE, MONSTER_TOOTH, MONSTER_INK);
        creature(all, MagiEntities.TOWER_GOLEM, NEUTRAL, GOLEM_CORE, CORE_SHARD, REINFORCED_STONE);
        creature(all, MagiEntities.SUN_COW, GENTLE, RARE_LEATHER, () -> Items.LEATHER, () -> Items.BEEF);
        creature(all, MagiEntities.PLAINS_CENTAUR, NEUTRAL, BRONZE_HORSESHOE, () -> Items.LEATHER);
        creature(all, MagiEntities.FARMER_GIANT, NEUTRAL, GIANT_HIDE, GIANT_BONE);
        creature(all, MagiEntities.FIELD_GOBLIN, HOSTILE, TORN_MAP, STONE_DAGGER, GOBLIN_COIN);
        creature(all, MagiEntities.MARSH_COBRA, NEUTRAL, SNAKE_FANG, SNAKE_SKIN);
        creature(all, MagiEntities.WITCH_RAT, GENTLE, RAT_HIDE);
        creature(all, MagiEntities.MOSS_BOAR, GENTLE, BOAR_TUSK, () -> Items.PORKCHOP);
        creature(all, MagiEntities.STORM_GRIFFIN, GENTLE, GRIFFIN_FEATHER, () -> Items.FEATHER);
        creature(all, MagiEntities.OGRE, HOSTILE, COARSE_GUNPOWDER, OGRE_TOOTH, BROKEN_OGRE_CLUB);
        creature(all, MagiEntities.BASILISK, HOSTILE, BASILISK_EYE, BASILISK_SKIN, BASILISK_FANG);
        creature(all, MagiEntities.LOST_GHOST, HOSTILE, ECTOPLASM);
        creature(all, MagiEntities.ANCIENT_GHOST, HOSTILE, ANCIENT_ECTOPLASM, ECTOPLASM);
        creature(all, MagiEntities.NIGHT_WEREWOLF, HOSTILE, WEREWOLF_HEART, WEREWOLF_FUR);
        creature(all, MagiEntities.DARK_SORCERER, HOSTILE, WITCH_FINGER, SORCERER_ASH);
        creature(all, MagiEntities.CROWN_SPIDER, HOSTILE, GOLDEN_THREAD, SPIDER_FANG, THICK_WEB);
        creature(all, MagiEntities.CROWN_SPIDERLING, HOSTILE, () -> Items.STRING);
        creature(all, MagiEntities.ISLAND_SKELETON, HOSTILE, PALE_BONE, () -> Items.BONE, () -> Items.ARROW);
        creature(all, MagiEntities.REEF_MERMAID, NEUTRAL, MERMAID_SCALE);
        creature(all, MagiEntities.CORAL_FLAMINGO, GENTLE, PINK_FEATHER);
        creature(all, MagiEntities.GLOW_SEAHORSE, GENTLE, () -> Items.GLOWSTONE_DUST);
        creature(all, MagiEntities.TIDE_CRAB, GENTLE, SPIRAL_SHELL);
        creature(all, MagiEntities.STORM_EEL, HOSTILE, ELECTRIC_FIN, EEL_TOOTH, EEL_SKIN);
        creature(all, MagiEntities.MOTHER_OF_TIDES, NEUTRAL, ROYAL_SCALE);
        creature(all, MagiEntities.TRENCH_LEVIATHAN, HOSTILE, LAKE_SCALE, MONSTER_TOOTH, MONSTER_INK);
        creature(all, MagiEntities.SALAMANDER, NEUTRAL, SALAMANDER_HIDE, EMBER_DUST);
        creature(all, MagiEntities.SALAMANDER_MOTHER, NEUTRAL, ROYAL_HIDE, EMBER_DUST);
        creature(all, MagiEntities.SOUL_WRAITH, HOSTILE, SOUL_ASH);
        creature(all, MagiEntities.FIRE_DRAGON, NEUTRAL, FIRE_DRAGON_HEART, FIRE_DRAGON_SCALE);
        creature(all, MagiEntities.ICE_DRAGON, NEUTRAL, ICE_DRAGON_HEART, ICE_DRAGON_SCALE);
        creature(all, MagiEntities.LIGHTNING_DRAGON, NEUTRAL, LIGHTNING_DRAGON_HEART, LIGHTNING_DRAGON_SCALE, DRAGON_CREST, DRAGON_FANG);
        creature(all, MagiEntities.WATER_DRAGON, NEUTRAL, WATER_DRAGON_HEART, WATER_DRAGON_SCALE, DRAGON_PEARL);
        return List.copyOf(all);
    }

    @SafeVarargs
    @SuppressWarnings("varargs")
    private static <T extends LivingEntity> void creature(List<FieldPage> all, RegistryObject<EntityType<T>> type, Mood mood,
                                                          Supplier<? extends ItemLike>... gives) {
        all.add(new Creature(type.getId().getPath(), type, mood, List.of(gives)));
    }

    private static List<FieldPage> potions() {
        return List.of(
                new Brew("witch_brew", WITCH_BREW, List.of(WITCH_FINGER, MOON_RABBIT_TAIL, RAVEN_FEATHER, WITCH_TOAD_FOOT, () -> Items.BONE,
                        () -> Items.SUGAR, () -> Items.POPPY), () -> Items.CAULDRON),
                new Brew("elixir_flask", MagiCraft.ELIXIR_FLASK, List.of(() -> Items.GLASS_BOTTLE, () -> Items.IRON_HOE), ELIXIR_JELLY),
                new Brew("tide_flask", MagiCraft.TIDE_FLASK, List.of(() -> MagiCrystals.POLISHED.get(Vein.TIDE).get(), () -> Items.GLASS_BOTTLE),
                        () -> Items.CRAFTING_TABLE),
                new Brew("horn_flask", MagiCraft.HORN_FLASK, List.of(MagiCraft.HORN_DUST, MagiCraft.ELIXIR_FLASK), () -> Items.CRAFTING_TABLE));
    }
}
