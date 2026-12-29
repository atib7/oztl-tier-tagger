package dev.mobiletiers.screen;

import dev.mobiletiers.Data;
import dev.mobiletiers.Pixels;
import dev.mobiletiers.Tags;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class CompareScreen extends BaseScreen {
    private final Data.Player a, b;

    public CompareScreen(Screen parent, Data.Player a, Data.Player b) {
        super(parent, "Compare");
        this.a = a;
        this.b = b;
    }

    @Override
    protected void init() {
        button(Text.literal("Back"), width / 2 - 75, height - 24, 150, 20, this::close);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        header(context);
        int mid = width / 2;
        Pixels.head(context, a.skin().isEmpty() ? a.name() : a.skin(), mid - 90, 25, 16);
        Pixels.head(context, b.skin().isEmpty() ? b.name() : b.skin(), mid + 90, 25, 16);
        center(context, Text.literal(a.name()), mid - 90, 44);
        center(context, Text.literal(b.name()), mid + 90, 44);
        int step = Math.max(9, Math.min(16, (height - 82) / (ConfigScreen.KITS.size() + 1)));
        row(context, 0, step, Text.literal("Points"), String.valueOf(a.points()), String.valueOf(b.points()),
                a.points(), b.points(), 0xFFC53D, 0xFFC53D);
        for (int i = 0; i < ConfigScreen.KITS.size(); i++) {
            String kit = ConfigScreen.KITS.get(i);
            String x = a.kits().getOrDefault(kit, "-"), y = b.kits().getOrDefault(kit, "-");
            row(context, i + 1, step, Tags.icon(kit).append(Tags.color(" " + Tags.label(kit), 0xC8C2D4)), x, y,
                    Data.points(x), Data.points(y), x.equals("-") ? 0x6A6478 : Tags.tierColor(x), y.equals("-") ? 0x6A6478 : Tags.tierColor(y));
        }
    }

    private void row(DrawContext context, int index, int step, Text label, String left, String right,
                     int leftScore, int rightScore, int leftColor, int rightColor) {
        int mid = width / 2, y = 56 + index * step;
        context.fill(mid - 130, y - 1, mid + 130, y + step - 2, 0xA014121A);
        // The better side gets a purple highlight.
        if (leftScore > rightScore) context.fill(mid - 130, y - 1, mid - 50, y + step - 2, 0xA09D5CFF);
        if (rightScore > leftScore) context.fill(mid + 50, y - 1, mid + 130, y + step - 2, 0xA09D5CFF);
        center(context, label, mid, y + 1);
        center(context, Tags.color(left, leftColor), mid - 90, y + 1);
        center(context, Tags.color(right, rightColor), mid + 90, y + 1);
    }
}
