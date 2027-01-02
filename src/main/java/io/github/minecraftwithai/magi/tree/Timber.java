package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.wand.Wood;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;

/** The woods of the mod. */
public enum Timber {
    FAIRY(Wood.FAIRY, MapColor.COLOR_PURPLE, MapColor.COLOR_PURPLE, SoundType.CHERRY_WOOD, BlockSetType.CHERRY),
    ANCIENT(Wood.ANCIENT, MapColor.TERRACOTTA_RED, MapColor.TERRACOTTA_BROWN, SoundType.WOOD, BlockSetType.OAK),
    BLOOD_WILLOW(Wood.BLOOD_WILLOW, MapColor.CRIMSON_STEM, MapColor.COLOR_BLACK, SoundType.WOOD, BlockSetType.DARK_OAK),
    GLOOM(Wood.GLOOM, MapColor.COLOR_GRAY, MapColor.COLOR_BLACK, SoundType.WOOD, BlockSetType.DARK_OAK),
    COCONUT(Wood.COCONUT, MapColor.SAND, MapColor.WOOD, SoundType.WOOD, BlockSetType.JUNGLE),
    /** From the ship of the Triangle: no tree gives it. */
    SHIPWRECK(Wood.SHIPWRECK, MapColor.COLOR_CYAN, MapColor.COLOR_CYAN, SoundType.WOOD, BlockSetType.SPRUCE);

    private final Wood wood;
    private final MapColor inside;
    private final MapColor bark;
    private final SoundType sound;
    private final BlockSetType set;
    private final WoodType type;

    Timber(Wood wood, MapColor inside, MapColor bark, SoundType sound, BlockSetType set) {
        this.wood = wood;
        this.inside = inside;
        this.bark = bark;
        this.sound = sound;
        this.set = set;
        type = WoodType.register(new WoodType(Magi.ID + ":" + id(), set));
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** With leaves, and a sapling to plant. */
    public boolean isTree() {
        return this != SHIPWRECK;
    }

    /** Of its wand. */
    public Wood wood() {
        return wood;
    }

    public MapColor inside() {
        return inside;
    }

    public MapColor bark() {
        return bark;
    }

    public SoundType sound() {
        return sound;
    }

    /** The sounds of the doors and of what is pressed: those of a wood of the game. */
    public BlockSetType set() {
        return set;
    }

    /** Of its signs, whose images have this name. */
    public WoodType type() {
        return type;
    }

    public WoodType gate() {
        return switch (this) {
            case FAIRY -> WoodType.CHERRY;
            case ANCIENT -> WoodType.OAK;
            case BLOOD_WILLOW, GLOOM -> WoodType.DARK_OAK;
            case COCONUT -> WoodType.JUNGLE;
            case SHIPWRECK -> WoodType.SPRUCE;
        };
    }

    /** The tree itself is a file, as those of the game. */
    public AbstractTreeGrower grower() {
        ResourceKey<ConfiguredFeature<?, ?>> tree = ResourceKey.create(Registries.CONFIGURED_FEATURE, Magi.id(id() + "_tree"));
        return new AbstractTreeGrower() {
            @Override
            protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
                return tree;
            }
        };
    }
}
