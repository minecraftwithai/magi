package io.github.minecraftwithai.magi.brew;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** Of what is in the cauldron. */
public enum BrewStage implements StringRepresentable {
    MIX, READY, RUINED;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
