package dev.mobiletiers.screen;

import dev.mobiletiers.Config;
import dev.mobiletiers.Data;
import dev.mobiletiers.Tags;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class ConfigScreen extends BaseScreen {
    static final List<String> KITS = Data.KITS;
    private static final String[] STYLES = {"Diamond", "Brackets", "Minimal"};
    private int step;
    private String notice;

    public ConfigScreen(Screen parent) {
        super(parent, "MobileTiers Tagger");
    }

    private static String next(String first, String current) {
        List<String> all = new ArrayList<>();
        all.add(first);
        all.addAll(KITS);
        return all.get((all.indexOf(current) + 1) % all.size());
    }

    private void option(int column, int row, String label, Runnable change) {
        int x = column == 0 ? width / 2 - 154 : width / 2 + 4;
        button(Text.literal(label), x, 40 + row * step, 150, step - 2, () -> {
            change.run();
            Config.current.save();
            clearAndInit();
        });
    }

    /** Also copied, because some Android launchers cannot open a browser. */
    private void open(String url) {
        client.keyboard.setClipboard(url);
        try {
            Util.getOperatingSystem().open(URI.create(url));
        } catch (RuntimeException ignored) {
        }
        notice = "Link copied to clipboard";
    }

    private static String on(boolean value) {
        return value ? "ON" : "OFF";
    }

    @Override
    protected void init() {
        Config c = Config.current;
        step = Math.max(16, Math.min(22, (height - 68) / 7));
        option(0, 0, "Gamemode: " + Tags.label(c.mode), () -> c.mode = next("best", c.mode));
        option(1, 0, "Second tier: " + Tags.label(c.second), () -> c.second = next("off", c.second));
        option(0, 1, "Style: " + STYLES[c.style % 3], () -> c.style = (c.style + 1) % 3);
        option(1, 1, "Retired tiers: " + on(c.retired), () -> c.retired = !c.retired);
        option(0, 2, "Name tags: " + on(c.nameTags), () -> c.nameTags = !c.nameTags);
        option(1, 2, "Tab list: " + on(c.tab), () -> c.tab = !c.tab);
        option(0, 3, "Chat: " + on(c.chat), () -> c.chat = !c.chat);
        option(1, 3, "No tier in mode: " + (c.fallback ? "Best" : "Hide"), () -> c.fallback = !c.fallback);
        option(0, 4, "Points: " + on(c.points), () -> c.points = !c.points);
        option(1, 4, "Region: " + on(c.region), () -> c.region = !c.region);
        option(0, 5, "Leaderboard", () -> client.setScreen(new TopScreen(this)));
        option(1, 5, "Refresh now", Data::refresh);
        option(0, 6, "Website", () -> open(Config.current.url));
        option(1, 6, "Discord", () -> open(Data.discord));
        button(Text.literal("Done"), width / 2 - 75, height - 24, 150, 20, this::close);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        header(context);
        Data.Player sample = new Data.Player("Steve", "AS", Map.of("sword", "HT1", "uhc", "LT2", "crystal", "HT3"), 86, "Combat Specialist", "");
        center(context, notice != null ? Text.literal(notice) : Tags.decorate(sample, Text.literal("Steve")), width / 2, 27);
    }
}
