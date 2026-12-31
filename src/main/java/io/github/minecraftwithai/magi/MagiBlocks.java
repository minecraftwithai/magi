package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.altar.WitchAltarBlock;
import io.github.minecraftwithai.magi.plant.EmberMossBlock;
import io.github.minecraftwithai.magi.plant.MoonKelpBlock;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiBlocks {
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Magi.ID);

    public static final RegistryObject<WitchAltarBlock> WITCH_ALTAR = BLOCKS.register("witch_altar", () ->
            new WitchAltarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(5, 1200)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion()));
    public static final RegistryObject<EmberMossBlock> EMBER_MOSS = BLOCKS.register("ember_moss", () ->
            new EmberMossBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollission().instabreak()
                    .lightLevel(state -> 5).sound(SoundType.MOSS).pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<MoonKelpBlock> MOON_KELP = BLOCKS.register("moon_kelp", () ->
            new MoonKelpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak()
                    .lightLevel(state -> 6).sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)));
    public static final Map<RoseColor, RegistryObject<FlowerBlock>> ROSES = new EnumMap<>(RoseColor.class);
    public static final Map<RoseColor, RegistryObject<FlowerPotBlock>> POTTED_ROSES = new EnumMap<>(RoseColor.class);

    static {
        for (RoseColor color : RoseColor.values()) {
            RegistryObject<FlowerBlock> rose = BLOCKS.register(color.blockName(), () -> new FlowerBlock(color.stew(), 8,
                    BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS)
                            .pushReaction(PushReaction.DESTROY)));
            ROSES.put(color, rose);
            POTTED_ROSES.put(color, BLOCKS.register("potted_" + color.blockName(), () -> new FlowerPotBlock(
                    () -> (FlowerPotBlock) Blocks.FLOWER_POT, rose,
                    BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY))));
        }
    }

    private MagiBlocks() {
    }
}
