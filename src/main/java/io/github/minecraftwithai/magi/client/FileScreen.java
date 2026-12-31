package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.japi.api.client.Look;
import io.github.minecraftwithai.japi.client.gui.GuiFiles;
import io.github.minecraftwithai.japi.client.gui.GuiPainter;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.Magi;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** A screen whose drawing is in a file of {@code gui_screens}. */
final class FileScreen {
    private static final Rect NOWHERE = new Rect(0, 0, 0, 0);

    private final ResourceLocation file;

    FileScreen(String name) {
        file = Magi.id(name);
    }

    /** Where each element is, in a window of this size. Empty if the file is not there, which jAPI already said in the log. */
    Map<String, Rect> places(int width, int height, Map<String, Look> looks) {
        return GuiFiles.screen(file).map(screen -> GuiPainter.place(screen, width, height, looks)).orElse(Map.of());
    }

    Map<String, Rect> draw(GuiGraphics graphics, Map<String, Look> looks) {
        Map<String, Rect> places = places(graphics.guiWidth(), graphics.guiHeight(), looks);
        GuiFiles.screen(file).ifPresent(screen -> GuiPainter.draw(graphics, screen, places, looks));
        return places;
    }

    static Rect place(Map<String, Rect> places, String element) {
        return places.getOrDefault(element, NOWHERE);
    }

    static void piece(GuiGraphics graphics, String sheet, String name, String state, int x, int y) {
        GuiFiles.piece(Magi.id(sheet), name).ifPresent(found -> GuiPainter.piece(graphics, found, state,
                new Rect(x, y, found.piece().width(), found.piece().height())));
    }
}
