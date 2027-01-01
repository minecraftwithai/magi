package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.book.Page;
import io.github.minecraftwithai.magi.book.Volume;
import java.util.Set;
import net.minecraft.client.Minecraft;

/** What the items open. They only call it in a client, so that a server never needs these classes. */
public final class ReadingScreens {
    private ReadingScreens() {
    }

    public static void open(Page page) {
        Minecraft.getInstance().setScreen(new PageScreen(page));
    }

    public static void open(Volume volume) {
        Minecraft.getInstance().setScreen(new RecipeBookScreen(volume));
    }

    /** @param last the page where it opens */
    public static void open(FieldBook book, Set<String> known, String last) {
        Minecraft.getInstance().setScreen(new FieldBookScreen(book, known, last));
    }
}
