package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.japi.api.client.Look;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.book.Volume;
import io.github.minecraftwithai.magi.book.Volume.Leaf;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.lwjgl.glfw.GLFW;

/** One of the Recipe Books, a page at a time. */
public final class RecipeBookScreen extends Screen {
    private static final FileScreen FILE = new FileScreen("recipe_book");
    private static final int SLOT = 18;
    /** In a row of items. */
    private static final int COLUMNS = 4;
    private static final int COLUMN = 24;
    private static final int ROW = 22;

    private final Volume volume;
    private int at;
    private Map<String, Rect> places = Map.of();

    RecipeBookScreen(Volume volume) {
        super(Component.translatable("item.magi." + volume.itemName()));
        this.volume = volume;
    }

    public Leaf leaf() {
        return volume.leaves().get(at);
    }

    /** @return false at the ends of the book */
    public boolean turn(int pages) {
        if (at + pages < 0 || at + pages >= volume.leaves().size()) {
            return false;
        }
        at += pages;
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
        }
        return true;
    }

    /** Whether the title is not wider than the page, and the text does not reach what is under it. */
    public boolean fits() {
        Rect text = FileScreen.place(places, "text");
        int end = leaf().recipe().isPresent() ? FileScreen.place(places, "grid").y() : itemsTop();
        return FileScreen.place(places, "title").width() <= text.width() && text.height() > 0 && text.y() + text.height() < end;
    }

    /** The rows of items are at the bottom of their place. */
    private int itemsTop() {
        Rect place = FileScreen.place(places, "items");
        return place.y() + place.height() - (leaf().items().size() + COLUMNS - 1) / COLUMNS * ROW;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        Leaf leaf = leaf();
        Optional<? extends Recipe<?>> recipe = leaf.recipe().flatMap(id -> minecraft == null || minecraft.level == null ? Optional.empty()
                : minecraft.level.getRecipeManager().byKey(id));
        Map<String, Look> looks = new HashMap<>();
        looks.put("book", new Look().state("volume_" + volume.number()));
        looks.put("title", new Look().text(volume.title(leaf)));
        looks.put("text", new Look().text(volume.text(leaf)));
        looks.put("number", new Look().text(Component.literal(String.valueOf(at + 1))));
        looks.put("back", button("back", at > 0, mouseX, mouseY));
        looks.put("next", button("next", at < volume.leaves().size() - 1, mouseX, mouseY));
        looks.put("arrow", recipe.isPresent() ? new Look() : new Look().hide());
        places = FILE.draw(graphics, looks);
        ItemStack pointed = recipe.isPresent() ? drawRecipe(graphics, recipe.get(), mouseX, mouseY)
                : drawItems(graphics, leaf.stacks(), mouseX, mouseY);
        if (!pointed.isEmpty()) {
            graphics.renderTooltip(font, pointed, mouseX, mouseY);
        }
    }

    private Look button(String name, boolean there, int mouseX, int mouseY) {
        return there ? new Look().state(FileScreen.place(places, name).contains(mouseX, mouseY) ? "hover" : "normal") : new Look().hide();
    }

    /** @return what is under the mouse */
    private ItemStack drawRecipe(GuiGraphics graphics, Recipe<?> recipe, int mouseX, int mouseY) {
        Rect grid = FileScreen.place(places, "grid");
        List<Ingredient> ingredients = recipe.getIngredients();
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        ItemStack pointed = ItemStack.EMPTY;
        for (int slot = 0; slot < 9; slot++) {
            int index = slot % 3 < width ? slot / 3 * width + slot % 3 : ingredients.size();
            ItemStack stack = index < ingredients.size() ? now(ingredients.get(index)) : ItemStack.EMPTY;
            pointed = drawSlot(graphics, stack, grid.x() + slot % 3 * SLOT, grid.y() + slot / 3 * SLOT, mouseX, mouseY, pointed);
        }
        Rect result = FileScreen.place(places, "result");
        return minecraft == null || minecraft.level == null ? pointed
                : drawSlot(graphics, recipe.getResultItem(minecraft.level.registryAccess()), result.x(), result.y(), mouseX, mouseY, pointed);
    }

    /** One after the other, for an ingredient that may be many things. */
    private static ItemStack now(Ingredient ingredient) {
        ItemStack[] choices = ingredient.getItems();
        return choices.length == 0 ? ItemStack.EMPTY : choices[(int) (Util.getMillis() / 1000 % choices.length)];
    }

    private ItemStack drawItems(GuiGraphics graphics, List<ItemStack> items, int mouseX, int mouseY) {
        int left = FileScreen.place(places, "items").x();
        int top = itemsTop();
        ItemStack pointed = ItemStack.EMPTY;
        for (int i = 0; i < items.size(); i++) {
            pointed = drawSlot(graphics, items.get(i), left + i % COLUMNS * COLUMN, top + i / COLUMNS * ROW, mouseX, mouseY, pointed);
        }
        return pointed;
    }

    private ItemStack drawSlot(GuiGraphics graphics, ItemStack stack, int x, int y, int mouseX, int mouseY, ItemStack pointed) {
        FileScreen.piece(graphics, "magi_book", "slot", "normal", x, y);
        graphics.renderItem(stack, x + 1, y + 1);
        graphics.renderItemDecorations(font, stack, x + 1, y + 1);
        return new Rect(x, y, SLOT, SLOT).contains(mouseX, mouseY) ? stack : pointed;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) {
            if (FileScreen.place(places, "next").contains(x, y) && turn(1) || FileScreen.place(places, "back").contains(x, y) && turn(-1)) {
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN) {
            return turn(1);
        }
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) {
            return turn(-1);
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
