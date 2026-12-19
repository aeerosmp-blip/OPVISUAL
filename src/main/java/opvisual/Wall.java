package opvisual;

import net.minecraft.client.gui.DrawContext;

public class Wall {
    public static void draw(DrawContext c, int w, int h, long now) {
        boolean anim = Cfg.wallAnim && !Cfg.lowPower;
        double t = anim ? now / 1000.0 : 0;
        int q = Cfg.lowPower ? 0 : Cfg.wallQuality;
        switch (Cfg.wallpaper) {
            case 0 -> c.fill(0, 0, w, h, Ui.alpha(Theme.surface, 0.72f));
            case 1 -> c.fillGradient(0, 0, w, h, Ui.alpha(Theme.primaryContainer, 0.9f), Ui.alpha(Theme.surface, 0.96f));
            case 2 -> {
                c.fillGradient(0, 0, w, h, Ui.alpha(Theme.surface, 0.88f), Ui.alpha(Theme.primaryContainer, 0.8f));
                if (q == 0) return;
                int[] cols = {Theme.primary, Theme.tertiary, Theme.primaryContainer};
                int blobs = q == 1 ? 2 : 3, layers = q == 1 ? 2 : 4;
                for (int b = 0; b < blobs; b++) {
                    int bx = (int) (w * (0.25 + 0.25 * b + 0.12 * Math.sin(t * 0.35 + b * 2)));
                    int by = (int) (h * (0.4 + 0.2 * Math.cos(t * 0.28 + b * 1.7)));
                    int base = (int) (Math.min(w, h) * 0.5);
                    for (int k = 0; k < layers; k++) {
                        Ui.circle(c, bx, by, (int) (base * (1 - k * 0.22)), Ui.alpha(cols[b], 0.06f));
                    }
                }
            }
            case 3 -> {
                c.fill(0, 0, w, h, Ui.alpha(Theme.surface, 0.82f));
                if (q == 0) return;
                int n = q == 1 ? 18 : 40;
                for (int i = 0; i < n; i++) {
                    float sx = ((i * 7919) % 1000) / 1000f;
                    int x = (int) (sx * w + Math.sin(t * 0.5 + i) * 8);
                    int y = h - (int) ((t * (6 + (i % 5) * 4) + i * 53) % h);
                    int s = 1 + i % 3;
                    Ui.rr(c, x, y, s, s, s / 2, Ui.alpha(i % 2 == 0 ? Theme.primary : Theme.tertiary, 0.25f + 0.1f * (i % 4)));
                }
            }
            default -> c.fill(0, 0, w, h, Theme.surface);
        }
    }
}
