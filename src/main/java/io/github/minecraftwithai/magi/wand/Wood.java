package io.github.minecraftwithai.magi.wand;

import java.util.Locale;

/** The woods a wand is made of. What each one does is in {@link WoodEffects}. */
public enum Wood {
    OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, MANGROVE, CHERRY, BAMBOO, CRIMSON, WARPED, FAIRY, ANCIENT, BLOOD_WILLOW, GLOOM, COCONUT, SHIPWRECK;

    public String wandName() {
        return name().toLowerCase(Locale.ROOT) + "_wand";
    }
}
