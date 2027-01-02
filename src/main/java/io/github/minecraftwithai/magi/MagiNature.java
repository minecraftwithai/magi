package io.github.minecraftwithai.magi;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The tab of the crystals, the trees, the plants and what is made of them. */
public final class MagiNature {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Magi.ID);

    private MagiNature() {
    }

    public static List<Item> all() {
        return ITEMS.getEntries().stream().map(Supplier::get).toList();
    }

    /** In the order of the tab. */
    static void load() {
        MagiCrystals.load();
        MagiCraft.load();
        MagiWoods.load();
        MagiWoodcraft.load();
        MagiPlants.load();
        MagiHaunted.load();
        MagiReef.load();
        MagiTriangle.load();
        MagiItems.TABS.register("nature", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.magi.nature"))
                .icon(() -> MagiCrystals.POLISHED.values().iterator().next().get().getDefaultInstance()).withTabsBefore(Magi.id("gear"))
                .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
    }

    static <T extends Block> RegistryObject<T> block(String name, Supplier<T> make) {
        RegistryObject<T> block = MagiBlocks.BLOCKS.register(name, make);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    static RegistryObject<Item> item(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().rarity(rarity)));
    }
}
