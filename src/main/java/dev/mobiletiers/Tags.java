package dev.mobiletiers;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class Tags {
    public static MutableText color(String s, int rgb) {
        return Text.literal(s).styled(style -> style.withColor(rgb));
    }

    public static String label(String kit) {
        return switch (kit) {
            case "best" -> "Best"; case "off" -> "Off"; case "uhc" -> "UHC"; case "smp" -> "SMP"; case "nethpot" -> "NethPot";
            case "spearmace" -> "Spear Mace"; case "diasmp" -> "Dia SMP";
            default -> Character.toUpperCase(kit.charAt(0)) + kit.substring(1);
        };
    }

    public static MutableText icon(String kit) {
        int index = kit.equals("best") ? 0 : Data.KITS.indexOf(kit) + 1;
        if (index == 0 && !kit.equals("best")) return Text.empty();
        return color(String.valueOf((char) (0xE9A0 + index)), 0xFFFFFF);
    }

    public static int tierColor(String rank) {
        if (rank.startsWith("R")) return 0x8B8598;
        return switch (rank.charAt(rank.length() - 1)) {
            case '1' -> 0xFFC53D; case '2' -> 0xCFD6E4; case '3' -> 0xE08A45; default -> 0xB07BFF;
        };
    }

    private static boolean usable(String rank) {
        return rank != null && Data.shown(rank);
    }

    /** The kit to display for this player, or null. */
    private static String pick(Data.Player p, String mode) {
        if (!mode.equals("best") && usable(p.kits().get(mode))) return mode;
        if (!mode.equals("best") && !Config.current.fallback) return null;
        String best = null;
        for (var e : p.kits().entrySet()) {
            if (usable(e.getValue()) && (best == null || Data.points(e.getValue()) > Data.points(p.kits().get(best)))) best = e.getKey();
        }
        return best;
    }

    private static MutableText badge(String kit, String rank) {
        return Text.empty().append(icon(kit)).append(color(" " + rank, tierColor(rank)));
    }

    public static Text decorate(Data.Player p, Text original) {
        Config c = Config.current;
        String first = pick(p, c.mode);
        if (first == null) return original;
        String sep = c.style == 0 ? " \u25C6 " : " ";
        MutableText out = Text.empty();
        if (c.style == 1) out.append(color("[", 0x9D5CFF)).append(badge(first, p.kits().get(first))).append(color("] ", 0x9D5CFF));
        else out.append(badge(first, p.kits().get(first))).append(color(sep, 0x9D5CFF));
        out.append(original);
        String second = c.second;
        if (!second.equals("off") && !second.equals(first) && usable(p.kits().get(second))) {
            out.append(color(sep, 0x9D5CFF)).append(badge(second, p.kits().get(second)));
        }
        if (c.points) out.append(color(sep + "\u2726" + p.points(), 0xFFC53D));
        if (c.region && !p.region().isEmpty()) out.append(color(sep + p.region(), 0x58C7FF));
        return out;
    }

    public static Text decorate(String name, Text original) {
        Data.Player p = Data.get(name);
        return p == null ? original : decorate(p, original);
    }
}
