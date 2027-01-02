package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.crystal.CrystalArmor;
import io.github.minecraftwithai.magi.crystal.CrystalStaff;
import io.github.minecraftwithai.magi.crystal.Vein;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.registries.RegistryObject;

/** The six veins and the jet, and all that is made of them. */
public final class MagiCrystals {
    public static final Map<Vein, RegistryObject<DropExperienceBlock>> ORES = new EnumMap<>(Vein.class);
    /** All but the ember, which is only in the basalt. */
    public static final Map<Vein, RegistryObject<DropExperienceBlock>> DEEP_ORES = new EnumMap<>(Vein.class);
    public static final Map<Vein, RegistryObject<Item>> RAW = new EnumMap<>(Vein.class);
    public static final Map<Vein, RegistryObject<Item>> POLISHED = new EnumMap<>(Vein.class);
    public static final Map<Vein, RegistryObject<Block>> LAMPS = new EnumMap<>(Vein.class);
    public static final Map<Vein, RegistryObject<Item>> DUSTS = new EnumMap<>(Vein.class);
    public static final Map<Vein, RegistryObject<CrystalStaff>> STAFFS = new EnumMap<>(Vein.class);
    public static final Map<Vein, Map<ArmorItem.Type, RegistryObject<CrystalArmor>>> ARMORS = new EnumMap<>(Vein.class);

    static {
        for (Vein vein : Vein.values()) {
            String ore = "crystal_ore_" + vein.id();
            if (vein == Vein.EMBER) {
                ORES.put(vein, MagiNature.block(ore, () -> ore(stone().mapColor(MapColor.COLOR_BLACK).sound(SoundType.BASALT))));
            } else {
                ORES.put(vein, MagiNature.block(ore, () -> ore(stone())));
                DEEP_ORES.put(vein, MagiNature.block("deepslate_" + ore, () -> ore(deepslate())));
            }
        }
    }

    public static final RegistryObject<DropExperienceBlock> JET_ORE = MagiNature.block("jet_ore", () -> ore(stone()));
    public static final RegistryObject<DropExperienceBlock> DEEPSLATE_JET_ORE = MagiNature.block("deepslate_jet_ore", () -> ore(deepslate()));

    static {
        for (Vein vein : Vein.values()) {
            RAW.put(vein, MagiNature.item("crystal_raw_" + vein.id(), Rarity.COMMON));
            POLISHED.put(vein, MagiNature.item("crystal_" + vein.id(), Rarity.UNCOMMON));
            // That of ember is also from the salamander, and is there since before the veins.
            DUSTS.put(vein, vein == Vein.EMBER ? MagiItems.EMBER_DUST : MagiNature.item(vein.id() + "_dust", Rarity.UNCOMMON));
            LAMPS.put(vein, MagiNature.block("crystal_lamp_" + vein.id(), () -> new Block(BlockBehaviour.Properties.of().mapColor(vein.mapColor())
                    .instrument(NoteBlockInstrument.PLING).strength(0.3f).sound(SoundType.GLASS).lightLevel(state -> 15))));
        }
    }

    public static final RegistryObject<Item> JET = MagiNature.item("jet", Rarity.UNCOMMON);
    public static final RegistryObject<Item> REINFORCED_HANDLE = MagiNature.item("reinforced_handle", Rarity.UNCOMMON);
    public static final RegistryObject<Item> PRECIOUS_SHARD = MagiNature.item("precious_shard", Rarity.UNCOMMON);
    public static final RegistryObject<LanternBlock> SAP_LANTERN = MagiNature.block("sap_lantern", () ->
            new LanternBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().strength(2).sound(SoundType.LANTERN)
                    .lightLevel(state -> 15).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> EMBER_BRICKS = MagiNature.block("ember_bricks", () -> new Block(stone().mapColor(MapColor.COLOR_ORANGE)
            .strength(2, 6).lightLevel(state -> 4)));
    /** Unlike the ice: neither a light nor the Nether melts it. */
    public static final RegistryObject<Block> FROST_BRICKS = MagiNature.block("frost_bricks", () -> new Block(stone().mapColor(MapColor.ICE)
            .strength(2, 6).sound(SoundType.GLASS).friction(0.98f)));

    static {
        for (Vein vein : Vein.values()) {
            STAFFS.put(vein, MagiGear.ITEMS.register("crystal_staff_" + vein.id(), () -> new CrystalStaff(vein, POLISHED.get(vein),
                    new Item.Properties().durability(500).rarity(Rarity.RARE))));
        }
        for (Vein vein : Vein.values()) {
            // Between iron and diamond, as those of snake fang.
            Tier tier = new ForgeTier(2, 500, 7, 2.5f, 12, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(POLISHED.get(vein).get()));
            MagiGear.tools(tier, false, "crystal_" + vein.id() + "_", Item.Properties::new);
            Map<ArmorItem.Type, RegistryObject<CrystalArmor>> set = new EnumMap<>(ArmorItem.Type.class);
            for (ArmorItem.Type type : List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS)) {
                set.put(type, MagiGear.ITEMS.register("crystal_" + vein.id() + "_" + type.getName(), () ->
                        new CrystalArmor(vein, POLISHED.get(vein), type, new Item.Properties())));
            }
            ARMORS.put(vein, set);
        }
    }

    private MagiCrystals() {
    }

    static void load() {
    }

    private static DropExperienceBlock ore(BlockBehaviour.Properties properties) {
        return new DropExperienceBlock(properties, UniformInt.of(2, 5));
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(3, 3).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties deepslate() {
        return stone().mapColor(MapColor.DEEPSLATE).strength(4.5f, 3).sound(SoundType.DEEPSLATE);
    }
}
