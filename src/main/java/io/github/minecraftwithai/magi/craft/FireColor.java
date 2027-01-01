package io.github.minecraftwithai.magi.craft;

import java.util.Locale;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.MapColor;

/** What the light of each campfire does is in {@link ColorFires}. */
public enum FireColor {
    WHITE(DyeColor.WHITE, MapColor.SNOW), BLUE(DyeColor.BLUE, MapColor.COLOR_BLUE), RED(DyeColor.RED, MapColor.COLOR_RED),
    BLACK(DyeColor.BLACK, MapColor.COLOR_BLACK), GREEN(DyeColor.GREEN, MapColor.COLOR_GREEN), YELLOW(DyeColor.YELLOW, MapColor.COLOR_YELLOW);

    private final DyeColor dye;
    private final MapColor mapColor;

    FireColor(DyeColor dye, MapColor mapColor) {
        this.dye = dye;
        this.mapColor = mapColor;
    }

    public DyeColor dye() {
        return dye;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    public String blockName() {
        return name().toLowerCase(Locale.ROOT) + "_campfire";
    }
}
