package dev.mobiletiers.screen;

import dev.mobiletiers.Data;
import dev.mobiletiers.Pixels;
import dev.mobiletiers.Tags;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class TopScreen extends BaseScreen {
    private final List<ButtonWidget> rows = new ArrayList<>();
    private final List<String> heads = new ArrayList<>();
    private final Consumer<Data.Player> picker;
    private final Data.Player exclude;
    private String query = "";
    private String kit = "best";
    private String region = "";
    private int page;

    public TopScreen(Screen parent) {
        this(parent, null, null);
    }

    /** With a picker, tapping a player hands it over instead of opening the profile. */
    public TopScreen(Screen parent, Consumer<Data.Player> picker, Data.Player exclude) {
        super(parent, picker == null ? "MobileTiers Leaderboard" : "Compare with...");
        this.picker = picker;
        this.exclude = exclude;
    }

    @Override
    protected void init() {
        TextFieldWidget search = new TextFieldWidget(textRenderer, width / 2 - 130, 26, 118, 18, Text.literal("Search"));
        search.setText(query);
        search.setChangedListener(value -> {
            query = value;
            page = 0;
            fillRows();
        });
        rows.clear();
        addDrawableChild(search);
        button(Text.literal(kit.equals("best") ? "Overall" : Tags.label(kit)), width / 2 - 8, 25, 68, 20, () -> {
            int i = ConfigScreen.KITS.indexOf(kit) + 1;
            kit = i == ConfigScreen.KITS.size() ? "best" : ConfigScreen.KITS.get(i);
            page = 0;
            clearAndInit();
        });
        button(Text.literal(region.isEmpty() ? "All regions" : region), width / 2 + 62, 25, 68, 20, () -> {
            List<String> regions = Data.ranked("best").stream().map(Data.Player::region)
                    .filter(r -> !r.isEmpty()).distinct().sorted().toList();
            int i = regions.indexOf(region) + 1;
            region = i < regions.size() ? regions.get(i) : "";
            page = 0;
            clearAndInit();
        });
        button(Text.literal("<"), width / 2 - 130, height - 24, 40, 20, () -> { page--; fillRows(); });
        button(Text.literal("Back"), width / 2 - 60, height - 24, 120, 20, this::close);
        button(Text.literal(">"), width / 2 + 90, height - 24, 40, 20, () -> { page++; fillRows(); });
        fillRows();
    }

    private void fillRows() {
        rows.forEach(this::remove);
        rows.clear();
        heads.clear();
        List<Data.Player> all = Data.ranked(kit);
        List<Data.Player> found = all.stream()
                .filter(p -> exclude == null || !p.name().equals(exclude.name()))
                .filter(p -> region.isEmpty() || p.region().equals(region))
                .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))).toList();
        int size = Math.max(1, (height - 76) / 21);
        page = Math.max(0, Math.min(page, (found.size() - 1) / size));
        for (int i = page * size; i < Math.min(found.size(), (page + 1) * size); i++) {
            Data.Player p = found.get(i);
            var label = Tags.color("#" + (all.indexOf(p) + 1) + "  ", 0xFFC53D).append(Tags.color(p.name() + "  ", 0xFFFFFF));
            if (kit.equals("best")) label.append(Tags.color(p.points() + " pts", 0xB07BFF));
            else label.append(Tags.icon(kit)).append(Tags.color(" " + p.kits().get(kit), Tags.tierColor(p.kits().get(kit))));
            heads.add(p.skin().isEmpty() ? p.name() : p.skin());
            rows.add(button(label, width / 2 - 130, 50 + (i - page * size) * 21, 260, 20, () -> {
                if (picker != null) picker.accept(p);
                else client.setScreen(new ProfileScreen(this, p));
            }));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        header(context);
        for (int i = 0; i < heads.size(); i++) Pixels.head(context, heads.get(i), width / 2 - 141, 52 + i * 21, 16);
        if (rows.isEmpty()) center(context, Text.literal(query.isEmpty() && region.isEmpty() ? Data.status : "No player found."), width / 2, 60);
    }
}
