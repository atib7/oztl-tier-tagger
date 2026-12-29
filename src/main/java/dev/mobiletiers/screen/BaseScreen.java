package dev.mobiletiers.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

abstract class BaseScreen extends Screen {
    protected final Screen parent;

    BaseScreen(Screen parent, String title) {
        super(Text.literal(title));
        this.parent = parent;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    protected ButtonWidget button(Text label, int x, int y, int w, int h, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(label, b -> action.run()).dimensions(x, y, w, h).build());
    }

    protected void center(DrawContext context, Text text, int x, int y) {
        context.drawCenteredTextWithShadow(textRenderer, text, x, y, 0xFFFFFFFF);
    }

    protected void header(DrawContext context) {
        center(context, title.copy().styled(s -> s.withColor(0xFFC53D).withBold(true)), width / 2, 8);
        context.fill(width / 2 - 70, 19, width / 2 + 70, 21, 0xFF9D5CFF);
    }
}
