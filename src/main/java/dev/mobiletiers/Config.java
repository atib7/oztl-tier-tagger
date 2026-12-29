package dev.mobiletiers;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public String url = "https://mobiletiers.apps.bot-hosting.cloud";
    public String mode = "best";
    public String second = "off";
    public int style = 0;
    public boolean nameTags = true, tab = true, chat = true, retired = false, fallback = true, points = false, region = false;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mobiletiers.json");
    public static Config current = load();

    private static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (IOException | RuntimeException ignored) {
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (IOException ignored) {
        }
    }
}
