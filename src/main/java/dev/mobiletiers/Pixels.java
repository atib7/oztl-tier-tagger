package dev.mobiletiers;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.InflaterInputStream;
import net.minecraft.client.gui.DrawContext;

/** Skins drawn as coloured rectangles: texture drawing differs between Minecraft versions, fill() does not. */
public final class Pixels {
    private record Image(int width, int[][] rects) {}

    private static final Image EMPTY = new Image(0, new int[0][]);
    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL).build();

    public static void head(DrawContext context, String name, int centerX, int y, int size) {
        draw(context, "https://mc-heads.net/avatar/" + name + "/8", centerX, y, size);
    }

    public static void body(DrawContext context, String name, int centerX, int y, int height) {
        draw(context, "https://mc-heads.net/body/" + name + "/60", centerX, y, height);
    }

    private static void draw(DrawContext context, String url, int centerX, int y, int height) {
        String key = height + " " + url;
        Image image = CACHE.get(key);
        if (image == null) {
            CACHE.put(key, EMPTY);
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(url.replace(" ", "%20"))).timeout(Duration.ofSeconds(15)).build();
                HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray()).thenAccept(response -> {
                    try {
                        if (response.statusCode() == 200) CACHE.put(key, decode(response.body(), height));
                    } catch (IOException | RuntimeException ignored) {
                    }
                });
            } catch (RuntimeException ignored) {
            }
            return;
        }
        int left = centerX - image.width() / 2;
        for (int[] r : image.rects()) context.fill(left + r[0], y + r[1], left + r[0] + r[2], y + r[1] + r[3], r[4]);
    }

    private static Image decode(byte[] png, int target) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(png));
        in.readLong();
        int w = 0, h = 0, depth = 8, type = 6;
        byte[] palette = null, alpha = null;
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        while (in.available() > 8) {
            int length = in.readInt(), tag = in.readInt();
            byte[] chunk = new byte[length];
            in.readFully(chunk);
            in.readInt();
            if (tag == 0x49484452) {
                DataInputStream head = new DataInputStream(new ByteArrayInputStream(chunk));
                w = head.readInt();
                h = head.readInt();
                depth = head.read();
                type = head.read();
                head.read();
                head.read();
                if (head.read() != 0 || w > 1024 || h > 1024) throw new IOException("unsupported image");
            } else if (tag == 0x504C5445) palette = chunk;
            else if (tag == 0x74524E53) alpha = chunk;
            else if (tag == 0x49444154) data.write(chunk);
        }
        int channels = type == 6 ? 4 : type == 2 ? 3 : type == 4 ? 2 : 1;
        int stride = (w * channels * depth + 7) / 8, bpp = Math.max(1, channels * depth / 8);
        DataInputStream raw = new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(data.toByteArray())));
        byte[][] rows = new byte[h][stride];
        for (int y = 0; y < h; y++) {
            int filter = raw.read();
            raw.readFully(rows[y]);
            for (int i = 0; i < stride; i++) {
                int a = i >= bpp ? rows[y][i - bpp] & 255 : 0;
                int b = y > 0 ? rows[y - 1][i] & 255 : 0;
                int c = y > 0 && i >= bpp ? rows[y - 1][i - bpp] & 255 : 0;
                int p = a + b - c, pa = Math.abs(p - a), pb = Math.abs(p - b), pc = Math.abs(p - c);
                int add = switch (filter) {
                    case 1 -> a;
                    case 2 -> b;
                    case 3 -> (a + b) / 2;
                    case 4 -> pa <= pb && pa <= pc ? a : pb <= pc ? b : c;
                    default -> 0;
                };
                rows[y][i] += (byte) add;
            }
        }
        int outH = target, outW = Math.max(1, w * target / h);
        int[][] pixels = new int[outH][outW];
        for (int y = 0; y < outH; y++) {
            byte[] row = rows[y * h / outH];
            for (int x = 0; x < outW; x++) {
                int sx = x * w / outW, r, g, b, a = 255;
                if (depth >= 8) {
                    int step = depth / 8, o = sx * channels * step;
                    r = row[o] & 255;
                    g = channels >= 3 ? row[o + step] & 255 : r;
                    b = channels >= 3 ? row[o + 2 * step] & 255 : r;
                    if (type == 6) a = row[o + 3 * step] & 255;
                    if (type == 4) a = row[o + step] & 255;
                } else {
                    int bit = sx * depth;
                    r = g = b = (row[bit / 8] >> (8 - depth - bit % 8)) & ((1 << depth) - 1);
                    if (type == 0) r = g = b = r * 255 / ((1 << depth) - 1);
                }
                if (type == 3 && palette != null) {
                    int index = r;
                    r = palette[index * 3] & 255;
                    g = palette[index * 3 + 1] & 255;
                    b = palette[index * 3 + 2] & 255;
                    a = alpha != null && index < alpha.length ? alpha[index] & 255 : 255;
                }
                // Rounded colours merge into far fewer rectangles.
                pixels[y][x] = a < 128 ? 0 : 0xFF000000 | ((r & 0xF0 | 8) << 16) | ((g & 0xF0 | 8) << 8) | (b & 0xF0 | 8);
            }
        }
        List<int[]> rects = new ArrayList<>();
        for (int y = 0; y < outH; y++) {
            for (int x = 0; x < outW; x++) {
                int color = pixels[y][x];
                if (color == 0) continue;
                int rw = 1, rh = 1;
                while (x + rw < outW && pixels[y][x + rw] == color) rw++;
                grow:
                while (y + rh < outH) {
                    for (int i = x; i < x + rw; i++) if (pixels[y + rh][i] != color) break grow;
                    rh++;
                }
                for (int j = y; j < y + rh; j++) for (int i = x; i < x + rw; i++) pixels[j][i] = 0;
                rects.add(new int[] {x, y, rw, rh, color});
            }
        }
        return new Image(outW, rects.toArray(new int[0][]));
    }
}
