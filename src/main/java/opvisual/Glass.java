package opvisual;

import net.minecraft.client.gui.DrawContext;

public class Glass {
    public static final int PRIMARY = 0xFFD0BCFF;
    public static final int ON_SURF = 0xFFE6E0E9;
    public static final int SURFACE = 0x66231F2B;

    public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < h; i++) {
            int dy = Math.min(i, h - 1 - i);
            int inset = 0;
            if (dy < r) {
                double d = r - dy - 0.5;
                inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
            }
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
        }
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        int r = 8;
        roundRect(c, x - 1, y - 1, w + 2, h + 2, r + 1, 0x33FFFFFF);
        roundRect(c, x, y, w, h, r, SURFACE);
        c.fillGradient(x + r, y + 1, x + w - r, y + h / 2, 0x33FFFFFF, 0x00FFFFFF);
        c.fill(x + r, y, x + w - r, y + 1, 0x66FFFFFF);
    }
}
