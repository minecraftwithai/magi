package io.github.minecraftwithai.magi;

import com.mojang.serialization.Codec;
import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.gear.SmeltModifier;
import io.github.minecraftwithai.magi.loot.AddItemModifier;
import io.github.minecraftwithai.magi.spell.Spells;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

@Mod(Magi.ID)
public final class Magi {
    public static final String ID = "magi";

    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);

    static {
        LOOT_MODIFIERS.register("add_item", () -> AddItemModifier.CODEC);
        LOOT_MODIFIERS.register("smelt", () -> SmeltModifier.CODEC);
    }

    public Magi(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        MagiNature.load();
        MagiBlocks.BLOCKS.register(bus);
        MagiItems.ITEMS.register(bus);
        MagiGear.ITEMS.register(bus);
        MagiNature.ITEMS.register(bus);
        MagiItems.TABS.register(bus);
        MagiEntities.ENTITIES.register(bus);
        MagiBlocks.ENTITIES.register(bus);
        MagiWorld.register(bus);
        MagiMenus.TYPES.register(bus);
        MagiRecipes.TYPES.register(bus);
        MagiRecipes.SERIALIZERS.register(bus);
        LOOT_MODIFIERS.register(bus);
        bus.addListener(Magi::onSetup);
        bus.addListener(MagiEntities::onAttributes);
        bus.addListener(MagiEntities::onSpawnPlacements);
        MinecraftForge.EVENT_BUS.addListener(Magi::onMissing);
        MagiNetwork.register();
        Spells.register();
    }

    private static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
            MagiBlocks.ROSES.forEach((color, rose) -> pot.addPlant(rose.getId(), MagiBlocks.POTTED_ROSES.get(color)));
            MagiGear.onSetup();
            MagiWoods.onSetup();
            MagiWoodcraft.onSetup();
            MagiPlants.onSetup();
        });
    }

    /** The loose page of the older versions was of no spell. */
    private static void onMissing(MissingMappingsEvent event) {
        event.getMappings(ForgeRegistries.Keys.ITEMS, ID).stream().filter(old -> old.getKey().equals(id("loose_page")))
                .forEach(old -> old.remap(MagiItems.PAGES.get(Page.LEVITATE).get()));
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(ID, name);
    }
}
