package dev.mobiletiers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

public final class Data {
    /** Retired tiers are stored with an "R" in front, for example "RHT3". */
    public record Player(String name, String region, Map<String, String> kits, int points, String title, String skin) {}

    public static final List<String> KITS = List.of("sword", "spearmace", "mace", "cart", "crystal", "diasmp",
            "smp", "axe", "diapot", "nethpot", "uhc");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    private static volatile Map<String, Player> players = Map.of();
    private static volatile Map<String, Integer> tierPoints = Map.of("HT1", 60, "LT1", 44, "HT2", 28, "LT2", 16,
            "HT3", 10, "LT3", 6, "HT4", 4, "LT4", 3, "HT5", 2, "LT5", 1);
    public static volatile String status = "Loading...";
    public static volatile String discord = "https://discord.gg/T8CUsBbGfE";

    public static int points(String rank) {
        return tierPoints.getOrDefault(rank.startsWith("R") ? rank.substring(1) : rank, 0);
    }

    public static Player get(String name) {
        Map<String, Player> map = players;
        String key = name.toLowerCase(Locale.ROOT);
        Player p = map.get(key);
        // Bedrock players on Geyser servers get a "." in front and "_" instead of spaces.
        if (p == null && key.startsWith(".")) {
            p = map.get(key.substring(1));
            if (p == null) p = map.get(key.substring(1).replace('_', ' '));
        }
        return p;
    }

    public static List<Player> ranked(String kit) {
        return players.values().stream()
                .filter(p -> kit.equals("best")
                        ? p.kits().values().stream().anyMatch(Data::shown)
                        : p.kits().containsKey(kit) && shown(p.kits().get(kit)))
                .sorted(Comparator.<Player>comparingInt(p -> kit.equals("best") ? p.points() : points(p.kits().get(kit)))
                        .reversed().thenComparing(Player::name))
                .toList();
    }

    public static boolean shown(String rank) {
        return Config.current.retired || !rank.startsWith("R");
    }

    public static List<String> names() {
        return players.values().stream().map(Player::name).toList();
    }

    public static void refresh() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(Config.current.url.replaceAll("/+$", "") + "/api/data"))
                    .timeout(Duration.ofSeconds(15)).build();
            HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
                if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode());
                load(response.body());
            }).exceptionally(error -> {
                status = "Could not load tiers";
                return null;
            });
        } catch (RuntimeException e) {
            status = "Bad website address";
        }
    }

    static void load(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (!root.get("ready").getAsBoolean()) {
            status = "Tierlist website is off";
            return;
        }
        Map<String, Integer> values = new HashMap<>();
        for (var e : root.getAsJsonObject("tier_points").entrySet()) values.put(e.getKey(), e.getValue().getAsInt());
        tierPoints = values;
        String link = root.get("discord_url").getAsString();
        if (!link.isEmpty()) discord = link;

        // Joined by Discord id, because a player can have active and retired tiers at once.
        Map<String, Player> byId = new LinkedHashMap<>();
        add(byId, root.getAsJsonArray("players"), false);
        add(byId, root.getAsJsonArray("retired"), true);
        Map<String, Player> next = new HashMap<>();
        for (Player p : byId.values()) {
            next.merge(p.name().toLowerCase(Locale.ROOT), p, (a, b) -> a.points() >= b.points() ? a : b);
        }
        players = next;
        status = next.size() + " players loaded";
    }

    private static void add(Map<String, Player> byId, JsonArray array, boolean retired) {
        for (JsonElement element : array) {
            JsonObject o = element.getAsJsonObject();
            String id = o.get("id").getAsString();
            Player p = byId.get(id);
            if (p == null) {
                p = new Player(o.get("ign").getAsString(), o.get("region").getAsString(), new LinkedHashMap<>(),
                        retired ? 0 : o.get("points").getAsInt(), retired ? "Retired" : o.get("title").getAsString(),
                        o.get("skin").getAsString());
                byId.put(id, p);
            }
            for (var e : o.getAsJsonObject("tiers").entrySet()) {
                p.kits().putIfAbsent(e.getKey(), (retired ? "R" : "") + e.getValue().getAsString());
            }
        }
    }
}
