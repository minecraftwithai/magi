package io.github.minecraftwithai.magi.wand;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * What is inside a wand, kept in its item. One that says nothing, from the creative mode or from an older version, is
 * the simplest one.
 *
 * @param attunement from 1 to {@link Core#HIGHEST}, always one of its core
 * @param progress   to the next point, in hundredths of a spell
 * @param spells     how many since the last free one, for the royal silk
 */
public record Wand(Core core, WandThread thread, int attunement, int progress, int spells) {
    /** With the royal silk, one in this many is free. */
    static final int FREE_EACH = 8;
    private static final String TAG = "wand";
    private static final int ONE_SPELL = 100;
    private static final int ONE_SPELL_WITH_SILK = 125;

    public Wand {
        attunement = Math.max(core.lowest(), Math.min(core.highest(), attunement));
        progress = Math.max(0, progress);
        spells = Math.floorMod(spells, FREE_EACH);
    }

    /** One that nobody has used. */
    public static Wand of(Core core, WandThread thread) {
        return new Wand(core, thread, core.lowest(), 0, 0);
    }

    public static Wand in(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(TAG);
        if (tag == null) {
            return of(Core.GROVE_BRANCH, WandThread.STRING);
        }
        return new Wand(Core.byId(tag.getString("core")).orElse(Core.GROVE_BRANCH),
                WandThread.byId(tag.getString("thread")).orElse(WandThread.STRING), tag.getInt("attunement"),
                tag.getInt("progress"), tag.getInt("spells"));
    }

    /** @return the same stack, with this inside */
    public ItemStack putIn(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTagElement(TAG);
        tag.putString("core", core.id());
        tag.putString("thread", thread.id());
        tag.putInt("attunement", attunement);
        tag.putInt("progress", progress);
        tag.putInt("spells", spells);
        return stack;
    }

    /** From 0, for a new one of the first core, to 1. */
    double strength() {
        return (attunement - 1) / (double) (Core.HIGHEST - 1);
    }

    boolean nextIsFree() {
        return thread == WandThread.ROYAL_SILK && spells == FREE_EACH - 1;
    }

    /** After a spell, whatever it did. */
    Wand cast() {
        return thread == WandThread.ROYAL_SILK ? new Wand(core, thread, attunement, progress, spells + 1) : this;
    }

    /** After a spell that did something. */
    Wand practiced() {
        if (attunement == core.highest()) {
            return this;
        }
        int more = progress + (thread == WandThread.ROYAL_SILK ? ONE_SPELL_WITH_SILK : ONE_SPELL);
        int point = core.spellsForAPoint() * ONE_SPELL;
        return more < point ? new Wand(core, thread, attunement, more, spells)
                : new Wand(core, thread, attunement + 1, attunement + 1 == core.highest() ? 0 : more - point, spells);
    }
}
