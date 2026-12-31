package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.japi.api.client.Look;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.book.Page;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** One loose page, in the color of its spell. */
public final class PageScreen extends Screen {
    private static final FileScreen FILE = new FileScreen("spell_page");

    private final Page page;
    private Map<String, Rect> places = Map.of();

    PageScreen(Page page) {
        super(page.title());
        this.page = page;
    }

    public Page page() {
        return page;
    }

    /** Whether everything written fits in the page. */
    public boolean fits() {
        Rect text = FileScreen.place(places, "text");
        int end = page.catalyst().isPresent() ? FileScreen.place(places, "slot").y() : FileScreen.place(places, "end").y();
        return FileScreen.place(places, "title").width() <= FileScreen.place(places, "end").width() && text.height() > 0
                && text.y() + text.height() < end;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        Optional<ItemStack> catalyst = page.catalyst().map(ItemStack::new);
        Map<String, Look> looks = new HashMap<>();
        looks.put("page", new Look().state(page.color().state()));
        looks.put("title", new Look().text(inked(page.title())));
        looks.put("text", new Look().text(inked(page.text())));
        looks.put("slot", catalyst.isPresent() ? new Look().state(page.color().state()) : new Look().hide());
        places = FILE.draw(graphics, looks);
        catalyst.ifPresent(item -> {
            Rect slot = FileScreen.place(places, "slot");
            graphics.renderItem(item, slot.x() + 1, slot.y() + 1);
            if (slot.contains(mouseX, mouseY)) {
                graphics.renderTooltip(font, item, mouseX, mouseY);
            }
        });
    }

    /** The color of the file is of one page; each one has its own. */
    private Component inked(Component text) {
        return text.copy().withStyle(style -> style.withColor(page.color().ink()));
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (super.keyPressed(key, scan, modifiers)) {
            return true;
        }
        if (minecraft != null && minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
