package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.HashMap;
import java.util.function.Supplier;

public class Ui {
    public static final int[] PAL = {0, 1, 0xFFFFFFFF, 0xFFFF5252, 0xFFFFA726, 0xFFFFEE58,
            0xFF66BB6A, 0xFF26C6DA, 0xFF42A5F5, 0xFF7E57C2, 0xFFEC407A};
    private static final int[][] INSETS = new int[40][];
    private static final HashMap<String, Object[]> CACHE = new HashMap<>();

    public static TextRenderer tr() {
        return MinecraftClient.getInstance().textRenderer;
    }

    public static int tw(String s) {
        return tr().getWidth(s);
    }

    public static void text(DrawContext c, String s, int x, int y, int col) {
        c.drawText(tr(), s, x, y, col, false);
    }

    public static void textS(DrawContext c, String s, int x, int y, int col) {
        c.drawText(tr(), s, x, y, col, true);
    }

    public static void textC(DrawContext c, String s, int cx, int y, int col) {
        text(c, s, cx - tw(s) / 2, y, col);
    }

    public static void textBig(DrawContext c, String s, int x, int y, int col, float k) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(k, k, 1f);
        text(c, s, 0, 0, col);
        m.pop();
    }

    public static int alpha(int col, float a) {
        int al = (int) (Math.max(0f, Math.min(1f, a)) * 255f);
        return (al << 24) | (col & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static int col(int s) {
        return col(s, 0f);
    }

    public static int col(int s, float phase) {
        if (s == 0) return Theme.primary;
        if (s == 1) return Theme.hsl((System.currentTimeMillis() / 15 % 360) + phase * 360f, 0.8f, 0.6f);
        return s | 0xFF000000;
    }

    public static String cached(String key, int ms, Supplier<String> s) {
        long now = System.currentTimeMillis();
        Object[] o = CACHE.get(key);
        if (o == null || ms <= 0 || now - (Long) o[0] > ms) {
            o = new Object[]{now, s.get()};
            CACHE.put(key, o);
        }
        return (String) o[1];
    }

    private static int[] insets(int r) {
        int[] a = r < INSETS.length ? INSETS[r] : null;
        if (a == null) {
            a = new int[r];
            for (int i = 0; i < r; i++) {
                double d = r - i - 0.5;
                a[i] = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
            }
            if (r < INSETS.length) INSETS[r] = a;
        }
        return a;
    }

    public static void rr(DrawContext c, int x, int y, int w, int h, int r, int col) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            c.fill(x, y, x + w, y + h, col);
            return;
        }
        int[] ins = insets(r);
        for (int i = 0; i < r; i++) {
            c.fill(x + ins[i], y + i, x + w - ins[i], y + i + 1, col);
            c.fill(x + ins[i], y + h - 1 - i, x + w - ins[i], y + h - i, col);
        }
        c.fill(x, y + r, x + w, y + h - r, col);
    }

    public static void circle(DrawContext c, int cx, int cy, int r, int col) {
        rr(c, cx - r, cy - r, r * 2, r * 2, r, col);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        rr(c, x, y, w, h, Cfg.radius, alpha(Theme.surfaceLow, Cfg.panelAlpha / 100f));
    }
}
