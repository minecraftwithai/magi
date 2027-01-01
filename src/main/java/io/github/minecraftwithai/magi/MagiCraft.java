package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.craft.ColorCampfireBlock;
import io.github.minecraftwithai.magi.craft.ColorCampfireEntity;
import io.github.minecraftwithai.magi.craft.DraughtItem;
import io.github.minecraftwithai.magi.craft.FireColor;
import io.github.minecraftwithai.magi.craft.MortarItem;
import io.github.minecraftwithai.magi.craft.OwlPostBlock;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraftforge.registries.RegistryObject;

/** What a wizard makes and uses at home. */
public final class MagiCraft {
    private static final int BREATH = 200;

    public static final RegistryObject<MortarItem> MORTAR = MagiNature.ITEMS.register("mortar", () -> new MortarItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> GOLD_DUST = MagiNature.item("gold_dust", Rarity.COMMON);
    public static final RegistryObject<Item> HORN_DUST = MagiNature.item("horn_dust", Rarity.EPIC);
    public static final RegistryObject<Item> FAIRY_PIGMENT = MagiNature.item("fairy_pigment", Rarity.UNCOMMON);
    /** From the slime, and the beginning of the brews. */
    public static final RegistryObject<Item> ELIXIR_FLASK = MagiNature.ITEMS.register("elixir_flask", () ->
            new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<DraughtItem> TIDE_FLASK = MagiNature.ITEMS.register("tide_flask", () -> new DraughtItem(who ->
            who.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, BREATH)), new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<DraughtItem> HORN_FLASK = MagiNature.ITEMS.register("horn_flask", () -> new DraughtItem(who -> {
        who.removeAllEffects();
        who.setHealth(who.getMaxHealth());
    }, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CAPTURE_JAR = MagiNature.ITEMS.register("capture_jar", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<OwlPostBlock> OWL_POST = MagiNature.block("owl_post", () -> new OwlPostBlock(BlockBehaviour.Properties.of()
            .strength(1.5f).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));

    public static final Map<FireColor, RegistryObject<ColorCampfireBlock>> CAMPFIRES = new EnumMap<>(FireColor.class);

    static {
        for (FireColor color : FireColor.values()) {
            CAMPFIRES.put(color, MagiNature.block(color.blockName(), () -> new ColorCampfireBlock(color, BlockBehaviour.Properties.of()
                    .mapColor(color.mapColor()).instrument(NoteBlockInstrument.BASS).strength(2).sound(SoundType.WOOD)
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0).noOcclusion().ignitedByLava())));
        }
    }

    public static final RegistryObject<BlockEntityType<ColorCampfireEntity>> CAMPFIRE_ENTITY = MagiBlocks.ENTITIES.register("color_campfire", () ->
            BlockEntityType.Builder.of(ColorCampfireEntity::new, CAMPFIRES.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));

    private MagiCraft() {
    }

    static void load() {
    }
}
