package dev.mobiletiers.screen;

import dev.mobiletiers.Data;
import dev.mobiletiers.Pixels;
import dev.mobiletiers.Tags;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ProfileScreen extends BaseScreen {
    private final Data.Player player;

    public ProfileScreen(Screen parent, Data.Player player) {
        super(parent, player.name());
        this.player = player;
    }

    @Override
    protected void init() {
        button(Text.literal("Compare"), width / 2 - 124, height - 24, 120, 20,
                () -> client.setScreen(new TopScreen(this, other -> client.setScreen(new CompareScreen(this, player, other)), player)));
        button(Text.literal("Back"), width / 2 + 4, height - 24, 120, 20, this::close);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        header(context);
        int points = player.points();
        long rank = 1 + Data.ranked("best").stream().filter(p -> p.points() > points).count();
        center(context, Tags.color("#" + rank + "  \u25C6  " + player.title(), 0xFFC53D), width / 2, 28);
        center(context, Text.literal(points + " points  \u25C6  " + player.region()), width / 2, 40);

        // Skin on the left, gamemode tiles beside it.
        int skinWidth = 70;
        int w = Math.min(80, (width - skinWidth - 16) / 4);
        int h = Math.max(24, Math.min(34, (height - 86) / 3 - 3));
        int left = width / 2 - (skinWidth + w * 4) / 2;
        String skin = player.skin().isEmpty() ? player.name() : player.skin();
        Pixels.body(context, skin, left + skinWidth / 2, 54, Math.max(60, Math.min(110, height - 86)));
        for (int i = 0; i < ConfigScreen.KITS.size(); i++) {
            String kit = ConfigScreen.KITS.get(i);
            String tier = player.kits().get(kit);
            if (tier != null && !Data.shown(tier)) tier = null;
            int x = left + skinWidth + (i % 4) * w;
            int y = 54 + (i / 4) * (h + 3);
            context.fill(x + 2, y, x + w - 2, y + h, 0xC014121A);
            context.fill(x + 2, y + h - 2, x + w - 2, y + h, 0xFF000000 | (tier == null ? 0x3A3448 : Tags.tierColor(tier)));
            center(context, Tags.icon(kit).append(Tags.color(" " + Tags.label(kit), 0xC8C2D4)), x + w / 2, y + 4);
            center(context, tier == null ? Tags.color("-", 0x6A6478) : Tags.color(tier, Tags.tierColor(tier)), x + w / 2, y + h - 13);
        }
    }
}
