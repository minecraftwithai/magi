package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.plant.AbyssLotusBlock;
import io.github.minecraftwithai.magi.plant.ForestFruitBlock;
import io.github.minecraftwithai.magi.plant.HangingPlantBlock;
import io.github.minecraftwithai.magi.plant.MailReedBlock;
import io.github.minecraftwithai.magi.plant.WildPlantBlock;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.RegistryObject;

public final class MagiPlants {
    // Common.
    public static final RegistryObject<WildPlantBlock> BLUEBELL = MagiNature.block("bluebell", () ->
            new WildPlantBlock(BlockTags.DIRT, 10, 12, plant(MapColor.COLOR_BLUE)));
    public static final RegistryObject<WildPlantBlock> ELIXIR_MUSHROOM = MagiNature.block("elixir_mushroom", () ->
            new WildPlantBlock(grounds("elixir_mushroom"), 12, 11, plant(MapColor.COLOR_MAGENTA).lightLevel(state -> 4)));
    public static final RegistryObject<ForestFruitBlock> FOREST_FRUIT = MagiBlocks.BLOCKS.register("forest_fruit", () ->
            new ForestFruitBlock(plant(MapColor.PLANT).randomTicks()));
    public static final RegistryObject<MailReedBlock> MAIL_REED = MagiNature.block("mail_reed", () ->
            new MailReedBlock(plant(MapColor.PLANT).randomTicks()));

    // Uncommon.
    public static final RegistryObject<WildPlantBlock> FROST_FLOWER = rare("frost_flower", Rarity.UNCOMMON, () ->
            new WildPlantBlock(grounds("frost_flower"), 12, 10, plant(MapColor.ICE)));
    public static final RegistryObject<WildPlantBlock> INVERTED_NETTLE = rare("inverted_nettle", Rarity.UNCOMMON, () ->
            new WildPlantBlock(grounds("inverted_nettle"), 12, 13, hurts(1), plant(MapColor.COLOR_PURPLE)));
    public static final RegistryObject<DoublePlantBlock> FOXGLOVE = MagiBlocks.BLOCKS.register("foxglove", () ->
            new DoublePlantBlock(plant(MapColor.PLANT).ignitedByLava()));
    public static final RegistryObject<WildPlantBlock> SALT_CACTUS = rare("salt_cactus", Rarity.UNCOMMON, () ->
            new WildPlantBlock(BlockTags.SAND, 12, 9, hurts(1), plant(MapColor.SNOW).sound(SoundType.WOOL)));
    public static final RegistryObject<HangingPlantBlock> MIST_VINE = rare("mist_vine", Rarity.UNCOMMON, () ->
            new HangingPlantBlock(plant(MapColor.COLOR_LIGHT_GRAY).randomTicks().sound(SoundType.CAVE_VINES)));
    public static final RegistryObject<WildPlantBlock> OGRE_ROOT = rare("ogre_root", Rarity.UNCOMMON, () ->
            new WildPlantBlock(BlockTags.DIRT, 12, 12, plant(MapColor.COLOR_BROWN)));
    public static final RegistryObject<WildPlantBlock> ACID_FUNGUS = rare("acid_fungus", Rarity.UNCOMMON, () ->
            new WildPlantBlock(grounds("acid_fungus"), 12, 11, (state, who) -> gives(who, new MobEffectInstance(MobEffects.POISON, 60)),
                    plant(MapColor.COLOR_LIGHT_GREEN).sound(SoundType.FUNGUS)));

    // Rare, and the lotus.
    public static final RegistryObject<WildPlantBlock> VEIL_LILY = rare("veil_lily", Rarity.RARE, () ->
            new WildPlantBlock(BlockTags.DIRT, 6, 12, plant(MapColor.COLOR_LIGHT_BLUE).lightLevel(state -> 5)));
    public static final RegistryObject<WildPlantBlock> FAIRY_ORCHID = rare("fairy_orchid", Rarity.RARE, () ->
            new WildPlantBlock(BlockTags.DIRT, 10, 15, plant(MapColor.COLOR_PINK).lightLevel(state -> 3)));
    public static final RegistryObject<WildPlantBlock> THUNDER_HERB = rare("thunder_herb", Rarity.RARE, () ->
            new WildPlantBlock(grounds("thunder_herb"), 12, 13, plant(MapColor.COLOR_YELLOW).lightLevel(state -> 3)));
    public static final RegistryObject<WildPlantBlock> CLOVER_PATCH = MagiBlocks.BLOCKS.register("clover_patch", () ->
            new WildPlantBlock(BlockTags.DIRT, 16, 3, plant(MapColor.PLANT)));
    public static final RegistryObject<WildPlantBlock> SOUL_EMBER = rare("soul_ember", Rarity.RARE, () ->
            new WildPlantBlock(grounds("soul_ember"), 12, 12, plant(MapColor.COLOR_LIGHT_BLUE).lightLevel(state -> 10).sound(SoundType.SOUL_SAND)));
    public static final RegistryObject<AbyssLotusBlock> ABYSS_LOTUS = rare("abyss_lotus", Rarity.EPIC, () ->
            new AbyssLotusBlock(plant(MapColor.WATER).randomTicks().sound(SoundType.WET_GRASS).lightLevel(state -> state.getValue(AbyssLotusBlock.OPEN) ? 11 : 0)));

    /** Eaten in the air, and planted under leaves. */
    public static final RegistryObject<BlockItem> FOREST_FRUIT_ITEM = MagiNature.ITEMS.register("forest_fruit", () -> new BlockItem(FOREST_FRUIT.get(),
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationMod(0.4f).build())));
    public static final RegistryObject<BlockItem> FOXGLOVE_ITEM = MagiNature.ITEMS.register("foxglove", () ->
            new DoubleHighBlockItem(FOXGLOVE.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<BlockItem> FOUR_LEAF_CLOVER = MagiNature.ITEMS.register("four_leaf_clover", () ->
            new BlockItem(CLOVER_PATCH.get(), new Item.Properties().rarity(Rarity.RARE)));

    private MagiPlants() {
    }

    static void load() {
    }

    static void onSetup() {
        for (Supplier<? extends Block> one : List.<Supplier<? extends Block>>of(BLUEBELL, ELIXIR_MUSHROOM, MAIL_REED, FROST_FLOWER, INVERTED_NETTLE, SALT_CACTUS,
                MIST_VINE, OGRE_ROOT, ACID_FUNGUS)) {
            ComposterBlock.COMPOSTABLES.put(one.get(), 0.65f);
        }
        ComposterBlock.COMPOSTABLES.put(FOREST_FRUIT_ITEM.get(), 0.3f);
        ComposterBlock.COMPOSTABLES.put(FOXGLOVE_ITEM.get(), 0.65f);
    }

    private static <T extends Block> RegistryObject<T> rare(String name, Rarity rarity, Supplier<T> make) {
        RegistryObject<T> block = MagiBlocks.BLOCKS.register(name, make);
        MagiNature.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().rarity(rarity)));
        return block;
    }

    private static TagKey<Block> grounds(String plant) {
        return BlockTags.create(Magi.id(plant + "_grounds"));
    }

    private static BlockBehaviour.Properties plant(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noCollission().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY);
    }

    private static BiConsumer<BlockState, LivingEntity> hurts(float damage) {
        return (state, who) -> who.hurt(who.damageSources().cactus(), damage);
    }

    /** Not again while it lasts, or it would never do anything. */
    private static void gives(LivingEntity who, MobEffectInstance effect) {
        if (!who.hasEffect(effect.getEffect())) {
            who.addEffect(effect);
        }
    }
}
