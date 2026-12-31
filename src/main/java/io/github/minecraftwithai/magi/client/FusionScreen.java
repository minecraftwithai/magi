package io.github.minecraftwithai.magi.client;

import io.github.minecraftwithai.japi.api.client.Look;
import io.github.minecraftwithai.japi.data.GuiScreen.Rect;
import io.github.minecraftwithai.magi.anvil.FusionMenu;
import io.github.minecraftwithai.magi.wand.Wand;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** The marble anvil. The file says where everything is, but the slots of the inventory are where the game puts them. */
public final class FusionScreen extends AbstractContainerScreen<FusionMenu> {
    private static final FileScreen FILE = new FileScreen("wand_fusion");
    /** From the window of the file to where the game counts the slots from. */
    private static final int LEFT = 7;
    private static final int TOP = 31;
    private static final int SLOT = 18;
    private static final int RESULT_SCALE = 2;

    private Map<String, Rect> places = Map.of();

    public FusionScreen(FusionMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        Rect root = FileScreen.place(FILE.places(width, height, Map.of()), "root");
        leftPos = root.x() + LEFT;
        topPos = root.y() + TOP;
    }

    private ItemStack inSlot(int slot) {
        return menu.getSlot(slot).getItem();
    }

    private Rect resultPlace() {
        return FileScreen.place(places, "result_slot");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ItemStack stays = inSlot(FusionMenu.STAYS);
        ItemStack goes = inSlot(FusionMenu.GOES);
        ItemStack result = inSlot(FusionMenu.RESULT);
        boolean ready = !result.isEmpty();
        String lit = ready ? "lit" : "normal";
        Map<String, Look> looks = new HashMap<>();
        looks.put("title", new Look().text(Component.translatable("magi.fusion.title")));
        looks.put("inventory_title", new Look().text(playerInventoryTitle));
        looks.put("stays_label", new Look().text(Component.translatable("magi.fusion.stays")));
        looks.put("goes_label", new Look().text(Component.translatable("magi.fusion.goes")));
        looks.put("stays_ghost", stays.isEmpty() ? new Look() : new Look().hide());
        looks.put("goes_ghost", goes.isEmpty() ? new Look() : new Look().hide());
        looks.put("plus", new Look().state(lit));
        looks.put("arrow", new Look().state(lit));
        looks.put("result_slot", new Look().state(ready ? "ready" : "normal"));
        looks.put("hint", ready ? new Look().hide() : new Look().text(Component.translatable("magi.fusion.hint")));
        if (ready) {
            Wand wand = Wand.in(result);
            looks.put("core_text", new Look().text(Component.translatable("magi.fusion.core", wand.core().item().getDescription(), wand.attunement())));
            looks.put("thread_text", new Look().text(colored(wand.thread().item().getDescription(), wand.thread().color())));
        } else {
            looks.put("core_text", new Look().hide());
            looks.put("thread_text", new Look().hide());
        }
        places = FILE.draw(graphics, looks);
        slots(graphics, "inventory");
        slots(graphics, "hotbar");
        if (ready) {
            drawResult(graphics, result);
        }
    }

    private static Component colored(Component text, int color) {
        return text.copy().withStyle(style -> style.withColor(color));
    }

    private void slots(GuiGraphics graphics, String name) {
        Rect all = FileScreen.place(places, name);
        for (int y = all.y(); y < all.y() + all.height(); y += SLOT) {
            for (int x = all.x(); x < all.x() + all.width(); x += SLOT) {
                FileScreen.piece(graphics, "magi_screens", "inventory_slot", "normal", x, y);
            }
        }
    }

    /** Twice as large as the others, in the middle of its place. */
    private void drawResult(GuiGraphics graphics, ItemStack result) {
        Rect place = resultPlace();
        graphics.pose().pushPose();
        graphics.pose().translate(place.centerX() - 8 * RESULT_SCALE, place.centerY() - 8 * RESULT_SCALE, 0);
        graphics.pose().scale(RESULT_SCALE, RESULT_SCALE, 1);
        graphics.renderItem(result, 0, 0);
        graphics.pose().popPose();
    }

    /** All the text is of the file. */
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    /** The game keeps the slot of the result out of the screen, and asks here where the mouse is. */
    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return x == FusionMenu.RESULT_X ? resultPlace().contains(mouseX, mouseY) : super.isHovering(x, y, width, height, mouseX, mouseY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return !FileScreen.place(places, "root").contains(mouseX, mouseY);
    }

    /** Where an element of the file is. */
    public Rect placeOf(String element) {
        return FileScreen.place(places, element);
    }
}
