package io.github.minecraftwithai.magi.testmod;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Items side by side, and what two of them say, for a picture. */
final class ShowcaseScreen extends Screen {
    private static final int COLUMNS = 11;

    private final List<ItemStack> items;
    private final List<ItemStack> said;

    ShowcaseScreen(List<ItemStack> items, List<ItemStack> said) {
        super(Component.literal("Showcase"));
        this.items = items;
        this.said = said;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xff8b8b8b);
        graphics.pose().pushPose();
        graphics.pose().scale(2, 2, 1);
        for (int i = 0; i < items.size(); i++) {
            graphics.renderItem(items.get(i), 4 + i % COLUMNS * 19, 4 + i / COLUMNS * 19);
        }
        graphics.pose().popPose();
        int top = 24 + ((items.size() - 1) / COLUMNS + 1) * 38;
        for (int i = 0; i < said.size(); i++) {
            graphics.renderTooltip(font, said.get(i), i * 210, top);
        }
    }
}
