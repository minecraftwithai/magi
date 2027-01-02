package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.japi.api.client.Look;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.book.FieldPage;
import io.github.minecraftwithai.magi.book.Page;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** One of the books that write themselves. What the player has not seen yet is only a shadow. */
public final class FieldBookScreen extends Screen {
    private static final FileScreen UNKNOWN = new FileScreen("field_unknown");
    private static final String SHEET = "field_books";
    private static final Component NOBODY_KNOWS = Component.literal("?");
    private static final int DARK_INK = 0x8a7352;
    private static final int ITEM = 16;
    private static final int SLOT = 20;
    private static final int COLUMN = 22;
    private static final int ROW = 21;
    /** In a row of a recipe with many things. */
    private static final int COLUMNS = 4;
    private static final int ARROW = 10;
    private static final int STAR = 9;
    /** From one to the next, where there is not much room. */
    private static final int CLOSE = 8;
    private static final int STARS = 6;
    /** Of the wood of a frame. */
    private static final int EDGE = 4;

    private final FieldBook book;
    private final Set<String> known;
    private final FileScreen file;
    private int at;
    private Map<String, Rect> places = Map.of();
    @Nullable
    private Portrait portrait;
    private ItemStack pointed = ItemStack.EMPTY;
    @Nullable
    private Component said;

    /** @param last the page where it opens; the first one if there is none with this name */
    FieldBookScreen(FieldBook book, Set<String> known, String last) {
        super(Component.translatable("item.magi." + book.itemName()));
        this.book = book;
        this.known = known;
        file = new FileScreen("field_" + book.id());
        at = IntStream.range(0, book.pages().size()).filter(i -> book.pages().get(i).id().equals(last)).findFirst().orElse(0);
    }

    public FieldBook book() {
        return book;
    }

    public FieldPage page() {
        return book.pages().get(at);
    }

    /** Some names are too long for the page, and have a shorter one in some languages. */
    private Component title() {
        String shorter = page().key(book) + ".short";
        return I18n.exists(shorter) ? Component.translatable(shorter) : page().title(book);
    }

    public boolean isKnown() {
        return known.contains(page().id());
    }

    /** @return false at the ends of the book */
    public boolean turn(int pages) {
        int to = Math.max(0, Math.min(book.pages().size() - 1, at + pages));
        if (to == at) {
            return false;
        }
        at = to;
        portrait = null;
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
        }
        return true;
    }

    /** Whether the title is not wider than the page, and the text does not reach what is under it. */
    public boolean fits() {
        Rect text = FileScreen.place(places, "text");
        Rect end = FileScreen.place(places, "end");
        boolean gives = isKnown() && page() instanceof FieldPage.Creature;
        return FileScreen.place(places, "title").width() <= end.width() && text.height() > 0
                && text.y() + text.height() < (gives ? FileScreen.place(places, "items") : end).y();
    }

    @Override
    public void tick() {
        if (portrait != null) {
            portrait.tick();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        pointed = ItemStack.EMPTY;
        said = null;
        FieldPage page = page();
        Map<String, Look> looks = new HashMap<>();
        looks.put("book", new Look().state(book.id()));
        looks.put("title", new Look().text(isKnown() ? title() : Component.literal("? ? ?")));
        looks.put("text", new Look().text(isKnown() ? page.text(book) : Component.translatable("magi.field." + book.id() + ".unknown")));
        looks.put("number", new Look().text(Component.literal(at + 1 + " / " + book.pages().size())));
        looks.put("back", button("back", at > 0, mouseX, mouseY));
        looks.put("next", button("next", at < book.pages().size() - 1, mouseX, mouseY));
        if (isKnown()) {
            drawKnown(graphics, page, looks, mouseX, mouseY);
        } else {
            drawUnknown(graphics, page, looks);
        }
        if (!pointed.isEmpty()) {
            graphics.renderTooltip(font, pointed, mouseX, mouseY);
        } else if (said != null) {
            graphics.renderTooltip(font, said, mouseX, mouseY);
        }
    }

    private Look button(String name, boolean there, int mouseX, int mouseY) {
        return there ? new Look().state(FileScreen.place(places, name).contains(mouseX, mouseY) ? "hover" : "normal") : new Look().hide();
    }

    private void drawKnown(GuiGraphics graphics, FieldPage page, Map<String, Look> looks, int mouseX, int mouseY) {
        if (page instanceof FieldPage.Plant plant) {
            for (String label : List.of("where", "rarity", "use")) {
                looks.put(label + "_label", new Look().text(Component.translatable("magi.field." + label)));
            }
            places = file.draw(graphics, looks);
            draw(graphics, plant, mouseX, mouseY);
        } else if (page instanceof FieldPage.Creature creature) {
            looks.put("seal", new Look().state(creature.mood().name().toLowerCase(Locale.ROOT)));
            places = file.draw(graphics, looks);
            draw(graphics, creature, mouseX, mouseY);
        } else if (page instanceof FieldPage.Brew brew) {
            places = file.draw(graphics, looks);
            draw(graphics, brew, mouseX, mouseY);
        } else if (page instanceof FieldPage.Spell spell) {
            looks.put("level", new Look().text(Component.translatable("magi.field.level", spell.page().level())));
            places = file.draw(graphics, looks);
            draw(graphics, spell.page(), mouseX, mouseY);
        }
    }

    private void draw(GuiGraphics graphics, FieldPage.Plant plant, int mouseX, int mouseY) {
        large(graphics, now(FieldPage.stacks(plant.plants())), place("frame"));
        small(graphics, new ItemStack(plant.home().get()), "where");
        Rect rarity = place("rarity");
        for (int i = 0; i < plant.rarity(); i++) {
            // One in the middle, and then in rows of two.
            int row = i / 2;
            int inRow = Math.min(2, plant.rarity() - row * 2);
            int rows = (plant.rarity() + 1) / 2;
            FileScreen.piece(graphics, SHEET, "star", "normal", rarity.centerX() - (inRow * CLOSE + 1) / 2 + i % 2 * CLOSE, rarity.centerY() - (rows * CLOSE + 1) / 2 + row * CLOSE);
        }
        say("rarity", Component.translatable("magi.field.rarity." + plant.rarity()), mouseX, mouseY);
        if (plant.use().isEmpty()) {
            question(graphics, place("use"), 1);
            say("use", Component.translatable("magi.field.use.unknown"), mouseX, mouseY);
        } else {
            point(small(graphics, now(FieldPage.stacks(plant.use())), "use"), place("use"), mouseX, mouseY);
        }
    }

    private void draw(GuiGraphics graphics, FieldPage.Creature creature, int mouseX, int mouseY) {
        creature(graphics, creature, place("frame"));
        say("seal", Component.translatable("magi.field.mood." + creature.mood().name().toLowerCase(Locale.ROOT)), mouseX, mouseY);
        Rect items = place("items");
        List<ItemStack> gives = FieldPage.stacks(creature.gives());
        for (int i = 0; i < gives.size(); i++) {
            slot(graphics, gives.get(i), items.x() + i * COLUMN, items.y(), mouseX, mouseY);
        }
    }

    private void draw(GuiGraphics graphics, FieldPage.Brew brew, int mouseX, int mouseY) {
        ItemStack made = new ItemStack(brew.made().get());
        large(graphics, made, place("frame"));
        small(graphics, new ItemStack(brew.where().get()), "where");
        Rect items = place("items");
        List<ItemStack> needs = FieldPage.stacks(brew.needs());
        if (needs.size() >= COLUMNS) {
            for (int i = 0; i < needs.size(); i++) {
                int inRow = Math.min(COLUMNS, needs.size() - i / COLUMNS * COLUMNS);
                slot(graphics, needs.get(i), items.centerX() - inRow * COLUMN / 2 + 1 + i % COLUMNS * COLUMN, items.y() + i / COLUMNS * ROW, mouseX, mouseY);
            }
            return;
        }
        int x = items.centerX() - (needs.size() * COLUMN + ARROW + 2 + SLOT) / 2;
        int y = items.centerY() - SLOT / 2;
        for (ItemStack need : needs) {
            slot(graphics, need, x, y, mouseX, mouseY);
            x += COLUMN;
        }
        FileScreen.piece(graphics, SHEET, "arrow", "normal", x, y + 7);
        slot(graphics, made, x + ARROW + 2, y, mouseX, mouseY);
    }

    private void draw(GuiGraphics graphics, Page spell, int mouseX, int mouseY) {
        Rect circle = place("frame");
        graphics.pose().pushPose();
        graphics.pose().translate(circle.centerX() - ITEM, circle.centerY() - ITEM, 0);
        graphics.pose().scale(2, 2, 1);
        FileScreen.piece(graphics, "magic_icons", spell.id(), "normal", 0, 0);
        graphics.pose().popPose();
        spell.catalyst().ifPresent(item -> point(small(graphics, new ItemStack(item), "use"), place("use"), mouseX, mouseY));
        Rect stars = place("stars");
        for (int i = 0; i < STARS; i++) {
            FileScreen.piece(graphics, SHEET, "star", i < spell.level() ? "normal" : "empty", stars.x() + i * (STAR + 2), stars.y());
        }
    }

    private void drawUnknown(GuiGraphics graphics, FieldPage page, Map<String, Look> looks) {
        for (String frame : List.of("frame", "one", "two", "three")) {
            looks.put(frame, new Look().state("unknown"));
        }
        places = UNKNOWN.draw(graphics, looks);
        Rect frame = place("frame");
        graphics.setColor(0.07f, 0.055f, 0.04f, 1);
        if (page instanceof FieldPage.Plant plant) {
            large(graphics, new ItemStack(plant.plants().get(0).get()), frame);
        } else if (page instanceof FieldPage.Creature creature) {
            creature(graphics, creature, frame);
        } else if (page instanceof FieldPage.Brew brew) {
            large(graphics, new ItemStack(brew.made().get()), frame);
        }
        graphics.setColor(1, 1, 1, 1);
        if (page instanceof FieldPage.Spell) {
            // It has no shape.
            question(graphics, frame, 2);
        }
        for (String small : List.of("one", "two", "three")) {
            question(graphics, place(small), 1);
        }
    }

    private void creature(GuiGraphics graphics, FieldPage.Creature creature, Rect frame) {
        if (portrait == null && minecraft != null && minecraft.level != null) {
            portrait = new Portrait(creature.type().get().create(minecraft.level));
        }
        if (portrait != null) {
            portrait.draw(graphics, new Rect(frame.x() + EDGE, frame.y() + EDGE, frame.width() - 2 * EDGE, frame.height() - 2 * EDGE));
        }
    }

    private Rect place(String element) {
        return FileScreen.place(places, element);
    }

    /** One after the other. */
    private static ItemStack now(List<ItemStack> choices) {
        return choices.get((int) (Util.getMillis() / 1500 % choices.size()));
    }

    private static void large(GuiGraphics graphics, ItemStack stack, Rect frame) {
        graphics.pose().pushPose();
        graphics.pose().translate(frame.centerX() - ITEM, frame.centerY() - ITEM, 0);
        graphics.pose().scale(2, 2, 2);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
    }

    private ItemStack small(GuiGraphics graphics, ItemStack stack, String frame) {
        graphics.renderItem(stack, place(frame).centerX() - ITEM / 2, place(frame).centerY() - ITEM / 2);
        return stack;
    }

    private void slot(GuiGraphics graphics, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        FileScreen.piece(graphics, SHEET, "slot", "normal", x, y);
        graphics.renderItem(stack, x + 2, y + 2);
        point(stack, new Rect(x, y, SLOT, SLOT), mouseX, mouseY);
    }

    private void question(GuiGraphics graphics, Rect frame, int scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(frame.centerX() - font.width(NOBODY_KNOWS) * scale / 2f, frame.centerY() - 4 * scale, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(font, NOBODY_KNOWS, 0, 0, DARK_INK, false);
        graphics.pose().popPose();
    }

    private void point(ItemStack stack, Rect place, int mouseX, int mouseY) {
        if (place.contains(mouseX, mouseY)) {
            pointed = stack;
        }
    }

    private void say(String element, Component text, int mouseX, int mouseY) {
        if (place(element).contains(mouseX, mouseY)) {
            said = text;
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && (place("next").contains(x, y) && turn(1) || place("back").contains(x, y) && turn(-1))) {
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double turned) {
        return turned != 0 && turn(turned > 0 ? -1 : 1);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN:
                return turn(1);
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP:
                return turn(-1);
            case GLFW.GLFW_KEY_HOME:
                return turn(-book.pages().size());
            case GLFW.GLFW_KEY_END:
                return turn(book.pages().size());
            default:
                break;
        }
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
