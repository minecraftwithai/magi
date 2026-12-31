package io.github.minecraftwithai.magi;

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

    // After the others, to be the last one of the tab.
    public static final RegistryObject<ForgeSpawnEggItem> MOON_RABBIT_EGG = ITEMS.register("moon_rabbit_spawn_egg", () ->
            new ForgeSpawnEggItem(MagiEntities.MOON_RABBIT, 0x2a3050, 0xf3dc8c, new Item.Properties()));

    private MagiItems() {
    }

    private static RegistryObject<BlockItem> block(RegistryObject<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
