package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.spell.Spells;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Magi.ID)
public final class Magi {
    public static final String ID = "magi";

    public Magi(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        MagiBlocks.BLOCKS.register(bus);
        MagiItems.ITEMS.register(bus);
        MagiItems.TABS.register(bus);
        MagiEntities.ENTITIES.register(bus);
        bus.addListener(Magi::onSetup);
        bus.addListener(MagiEntities::onAttributes);
        bus.addListener(MagiEntities::onSpawnPlacements);
        Spells.register();
    }

    private static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
            MagiBlocks.ROSES.forEach((color, rose) -> pot.addPlant(rose.getId(), MagiBlocks.POTTED_ROSES.get(color)));
        });
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(ID, name);
    }
}
