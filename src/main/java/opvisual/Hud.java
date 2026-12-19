package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntBinaryOperator;

public class Hud {
    public interface Drawer {
        void draw(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e);
    }

    public static class El {
        public final String id, name;
        final IntBinaryOperator dx, dy;
        final BooleanSupplier on;
        final Drawer d;
        public int x, y, w = 60, h = 20;
        public boolean shown;

        El(String id, String name, IntBinaryOperator dx, IntBinaryOperator dy, BooleanSupplier on, Drawer d) {
            this.id = id;
            this.name = name;
            this.dx = dx;
            this.dy = dy;
            this.on = on;
            this.d = d;
        }
    }

    public static final List<El> ELEMENTS = new ArrayList<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final Item[] ITEMS = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.END_CRYSTAL, Items.ENDER_PEARL};

    static {
        add("watermark", "Ватермарк", (w, h) -> 6, (w, h) -> 6, () -> Cfg.watermark, Hud::watermark);
        add("coords", "Координаты", (w, h) -> 6, (w, h) -> 30, () -> Cfg.coords, Hud::coords);
        add("info", "Время и скорость", (w, h) -> 6, (w, h) -> 54, () -> Cfg.info, Hud::info);
        add("cps", "CPS", (w, h) -> 6, (w, h) -> 78, () -> Cfg.cps, Hud::cps);
        add("items", "Предметы", (w, h) -> 6, (w, h) -> 102, () -> Cfg.items, Hud::items);
        add("keys", "Клавиши", (w, h) -> 6, (w, h) -> h - 115, () -> Cfg.keys, Hud::keys);
        add("effects", "Эффекты", (w, h) -> w, (w, h) -> 6, () -> Cfg.effects, Hud::effects);
        add("armor", "Броня", (w, h) -> w, (w, h) -> h - 105, () -> Cfg.armor, Hud::armor);
        add("target", "Таргет", (w, h) -> w / 2 + 30, (w, h) -> h / 2 + 24, () -> Cfg.target, Hud::target);
        add("combo", "Комбо", (w, h) -> w / 2 - 30, (w, h) -> h / 2 - 50, () -> Cfg.combo, Hud::combo);
    }

    private static void add(String id, String n, IntBinaryOperator dx, IntBinaryOperator dy, BooleanSupplier on, Drawer d) {
        ELEMENTS.add(new El(id, n, dx, dy, on, d));
    }

    private static int ref() {
        return Cfg.lowPower ? Math.max(Cfg.hudRefresh, 250) : Cfg.hudRefresh;
    }

    public static void render(DrawContext c, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        Theme.ensure();
        Fx.frame(mc);
        if (mc.options.hudHidden || mc.currentScreen instanceof EditorScreen) return;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();

        if (Cfg.hurtVignette && mc.player.hurtTime > 0) {
            vignette(c, sw, sh, Ui.col(Cfg.colHurt) & 0xFFFFFF, mc.player.hurtTime / 10f * 0.55f);
        }
        if (Cfg.lowHpVignette && mc.player.isAlive() && mc.player.getHealth() <= 6f) {
            float pulse = 0.2f + 0.15f * (float) Math.sin(System.currentTimeMillis() / 220.0);
            vignette(c, sw, sh, Ui.col(Cfg.colHurt) & 0xFFFFFF, pulse);
        }

        if (!(Cfg.hideInF3 && mc.getDebugHud().shouldShowDebugHud())) renderAll(c, mc, false);
        if (Cfg.customCrosshair) crosshair(c, sw, sh);
        cooldown(c, mc, sw, sh);
        hitMarker(c, sw, sh);
    }

    public static void renderAll(DrawContext c, MinecraftClient mc, boolean edit) {
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        for (El e : ELEMENTS) {
            e.shown = false;
            if (!e.on.getAsBoolean()) continue;
            int[] p = Cfg.pos.get(e.id);
            int x = p != null ? p[0] : e.dx.applyAsInt(sw, sh);
            int y = p != null ? p[1] : e.dy.applyAsInt(sw, sh);
            e.x = Math.max(2, Math.min(x, sw - e.w - 2));
            e.y = Math.max(2, Math.min(y, sh - e.h - 2));
            e.shown = true;
            e.d.draw(c, mc, e.x, e.y, edit, e);
        }
    }

    private static void box(El e, DrawContext c, int x, int y, int w, int h) {
        e.w = w;
        e.h = h;
        Ui.panel(c, x, y, w, h);
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null || mc.player == null) return 0;
        PlayerListEntry p = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return p == null ? 0 : p.getLatency();
    }

    private static String fmtTime(int s) {
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }

    private static void watermark(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        String info = Ui.cached("wm", ref(), () -> {
            List<String> p = new ArrayList<>();
            if (Cfg.wmFps) p.add(mc.getCurrentFps() + " FPS");
            if (Cfg.wmPing) p.add(ping(mc) + " ms");
            if (Cfg.wmTime) p.add(LocalTime.now().format(FMT));
            if (Cfg.wmName) p.add(mc.getSession().getUsername());
            if (Cfg.wmServer) p.add(mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "singleplayer");
            return String.join("  |  ", p);
        });
        String name = Cfg.wmText;
        int acc = Ui.col(Cfg.wmColor);
        int nw = Ui.tw(name);
        int tx, trail;
        switch (Cfg.wmStyle) {
            case 0 -> { tx = 19; trail = 10; }
            case 1 -> { tx = 13; trail = 8; }
            case 2 -> { tx = 0; trail = 0; }
            default -> { tx = 8; trail = 8; }
        }
        int w = tx + nw + (info.isEmpty() ? 0 : 10 + Ui.tw(info)) + trail;
        e.w = w;
        e.h = 20;
        switch (Cfg.wmStyle) {
            case 0 -> {
                Ui.rr(c, x, y, w, 20, 10, Ui.alpha(Theme.surfaceLow, Cfg.panelAlpha / 100f));
                Ui.circle(c, x + 10, y + 10, 3, acc);
            }
            case 1 -> {
                Ui.panel(c, x, y, w, 20);
                Ui.rr(c, x + 4, y + 4, 3, 12, 1, acc);
            }
            case 3 -> {
                Ui.panel(c, x, y, w, 20);
                Ui.rr(c, x + 6, y + 16, w - 12, 2, 1, acc);
            }
            default -> {
            }
        }
        if (Cfg.wmStyle == 2) {
            Ui.textS(c, name, x + tx, y + 6, acc);
            if (!info.isEmpty()) Ui.textS(c, info, x + tx + nw + 10, y + 6, Theme.onSurface);
        } else {
            Ui.text(c, name, x + tx, y + 6, acc);
            if (!info.isEmpty()) Ui.text(c, info, x + tx + nw + 10, y + 6, Theme.onSurfaceVar);
        }
    }

    private static void coords(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        String s = Ui.cached("coords", ref(), () -> {
            String d = Cfg.coordsDir ? "   " + mc.player.getHorizontalFacing().name().substring(0, 1) : "";
            return String.format(Locale.US, "X %d   Y %d   Z %d%s",
                    (int) Math.floor(mc.player.getX()), (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()), d);
        });
        box(e, c, x, y, Ui.tw(s) + 16, 20);
        Ui.text(c, s, x + 8, y + 6, Ui.col(Cfg.colCoords) == Theme.primary ? Theme.onSurface : Ui.col(Cfg.colCoords));
    }

    private static void info(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        String s = Ui.cached("info", ref(), () -> {
            List<String> p = new ArrayList<>();
            if (Cfg.infoTime) p.add(LocalTime.now().format(FMT));
            if (Cfg.infoSpeed) p.add(String.format(Locale.US, "%.1f b/s", Fx.bps));
            return p.isEmpty() ? "-" : String.join("   |   ", p);
        });
        box(e, c, x, y, Ui.tw(s) + 16, 20);
        Ui.text(c, s, x + 8, y + 6, Ui.col(Cfg.colInfo));
    }

    private static void cps(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        String s = "CPS  " + Fx.cpsL() + "  |  " + Fx.cpsR();
        box(e, c, x, y, Ui.tw(s) + 16, 20);
        Ui.text(c, s, x + 8, y + 6, Ui.col(Cfg.colCps));
    }

    private static void items(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        String cs = Ui.cached("items", ref(), () -> {
            StringBuilder sb = new StringBuilder();
            for (Item i : ITEMS) sb.append(mc.player.getInventory().count(i)).append(',');
            return sb.toString();
        });
        String[] n = cs.split(",");
        int w = 6;
        for (int i = 0; i < ITEMS.length; i++) w += 19 + Ui.tw(n[i]) + 8;
        box(e, c, x, y, w, 24);
        int cx = x + 6;
        for (int i = 0; i < ITEMS.length; i++) {
            c.drawItem(new ItemStack(ITEMS[i]), cx, y + 4);
            Ui.text(c, n[i], cx + 19, y + 8, n[i].equals("0") ? Theme.onSurfaceVar : Theme.onSurface);
            cx += 19 + Ui.tw(n[i]) + 8;
        }
    }

    private static void key(DrawContext c, int x, int y, int w, int h, String l, boolean on) {
        int acc = Ui.col(Cfg.colKeys);
        Ui.rr(c, x, y, w, h, Math.max(3, Cfg.radius / 2), on ? acc : Theme.surfaceHigh);
        if (!l.isEmpty()) Ui.textC(c, l, x + w / 2, y + (h - 8) / 2, on ? Theme.onPrimary : Theme.onSurfaceVar);
    }

    private static void keys(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        box(e, c, x, y, 70, 62);
        key(c, x + 26, y + 6, 18, 18, "W", mc.options.forwardKey.isPressed());
        key(c, x + 6, y + 26, 18, 18, "A", mc.options.leftKey.isPressed());
        key(c, x + 26, y + 26, 18, 18, "S", mc.options.backKey.isPressed());
        key(c, x + 46, y + 26, 18, 18, "D", mc.options.rightKey.isPressed());
        key(c, x + 6, y + 46, 58, 10, "", mc.options.jumpKey.isPressed());
    }

    private static void effects(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        List<String> lines = new ArrayList<>();
        List<Boolean> good = new ArrayList<>();
        for (StatusEffectInstance ef : mc.player.getStatusEffects()) {
            String n = ef.getEffectType().value().getName().getString();
            if (ef.getAmplifier() > 0) n += " " + (ef.getAmplifier() + 1);
            String t = ef.isInfinite() ? "inf" : fmtTime(ef.getDuration() / 20);
            lines.add(n + "   " + t);
            good.add(ef.getEffectType().value().isBeneficial());
        }
        if (lines.isEmpty()) {
            if (!edit) {
                e.shown = false;
                return;
            }
            lines.add("Скорость II   1:30");
            good.add(true);
            lines.add("Слабость   0:20");
            good.add(false);
        }
        int mw = 0;
        for (String s : lines) mw = Math.max(mw, Ui.tw(s));
        box(e, c, x, y, mw + 26, lines.size() * 14 + 8);
        int acc = Ui.col(Cfg.colEffects);
        for (int i = 0; i < lines.size(); i++) {
            int ry = y + 6 + i * 14;
            Ui.circle(c, x + 10, ry + 4, 2, good.get(i) ? acc : Theme.error);
            Ui.text(c, lines.get(i), x + 18, ry, Theme.onSurface);
        }
    }

    private static void armor(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        box(e, c, x, y, Cfg.armorPct ? 64 : 30, 4 * 18 + 8);
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getEquippedStack(slots[i]);
            int ry = y + 4 + i * 18;
            if (st.isEmpty()) {
                Ui.text(c, "-", x + (Cfg.armorPct ? 28 : 12), ry + 5, Theme.onSurfaceVar);
                continue;
            }
            c.drawItem(st, x + 5, ry + 1);
            if (Cfg.armorPct) {
                int pct = st.isDamageable() ? Math.round((st.getMaxDamage() - st.getDamage()) * 100f / st.getMaxDamage()) : 100;
                Ui.text(c, pct + "%", x + 26, ry + 5, Ui.mix(Theme.error, Theme.primary, pct / 100f));
            }
        }
    }

    private static void target(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        String name;
        float hp, max;
        if (Fx.target instanceof LivingEntity le && !le.isRemoved() && System.currentTimeMillis() - Fx.targetTime < 5000) {
            name = le.getName().getString();
            hp = le.getHealth();
            max = Math.max(1f, le.getMaxHealth());
        } else if (edit) {
            name = "Steve";
            hp = 14f;
            max = 20f;
        } else {
            e.shown = false;
            return;
        }
        int acc = Ui.col(Cfg.colTarget);
        box(e, c, x, y, 130, 36);
        Ui.text(c, Ui.tr().trimToWidth(name, 70), x + 8, y + 6, Theme.onSurface);
        String h = String.format(Locale.US, "%.1f/%.0f", hp, max);
        Ui.text(c, h, x + 122 - Ui.tw(h), y + 6, Theme.onSurfaceVar);
        float r = Math.max(0f, Math.min(1f, hp / max));
        Ui.rr(c, x + 8, y + 22, 114, 6, 3, Theme.surfaceHigh);
        Ui.rr(c, x + 8, y + 22, Math.max(6, (int) (114 * r)), 6, 3, Ui.mix(Theme.error, acc, r));
    }

    private static void combo(DrawContext c, MinecraftClient mc, int x, int y, boolean edit, El e) {
        boolean active = Fx.combo >= 2 && System.currentTimeMillis() - Fx.lastHit < 3000;
        if (!active && !edit) {
            e.shown = false;
            return;
        }
        String s = "Комбо x" + (active ? Fx.combo : 5);
        box(e, c, x, y, Ui.tw(s) + 16, 20);
        Ui.text(c, s, x + 8, y + 6, Ui.col(Cfg.colCombo));
    }

    private static void vignette(DrawContext c, int sw, int sh, int rgb, float a) {
        int band = Math.max(30, sh / 6);
        c.fillGradient(0, 0, sw, band, Ui.alpha(rgb, a), Ui.alpha(rgb, 0f));
        c.fillGradient(0, sh - band, sw, sh, Ui.alpha(rgb, 0f), Ui.alpha(rgb, a));
        int n = 12, step = Math.max(1, band / n);
        for (int i = 0; i < n; i++) {
            float k = 1f - (float) i / n;
            int col = Ui.alpha(rgb, a * k * k);
            c.fill(i * step, 0, (i + 1) * step, sh, col);
            c.fill(sw - (i + 1) * step, 0, sw - i * step, sh, col);
        }
    }

    private static void diag(DrawContext c, int cx, int cy, int from, int len, int t, int col) {
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                for (int i = from; i < from + len; i++) {
                    int px = cx + sx * i, py = cy + sy * i;
                    c.fill(px, py, px + t, py + t, col);
                }
            }
        }
    }

    private static void crosshair(DrawContext c, int sw, int sh) {
        int cx = sw / 2, cy = sh / 2;
        int s = Cfg.chSize, g = Cfg.chGap, t = Cfg.chThick, col = Ui.col(Cfg.chColor);
        int a = t / 2;
        switch (Cfg.chStyle) {
            case 0 -> {
                c.fill(cx - g - s, cy - a, cx - g, cy - a + t, col);
                c.fill(cx + g, cy - a, cx + g + s, cy - a + t, col);
                c.fill(cx - a, cy - g - s, cx - a + t, cy - g, col);
                c.fill(cx - a, cy + g, cx - a + t, cy + g + s, col);
            }
            case 1 -> Ui.circle(c, cx, cy, t + 1, col);
            case 2 -> {
                double r = g + s / 2.0 + 2;
                for (int d = 0; d < 360; d += 6) {
                    int px = cx + (int) Math.round(Math.cos(Math.toRadians(d)) * r);
                    int py = cy + (int) Math.round(Math.sin(Math.toRadians(d)) * r);
                    c.fill(px, py, px + t, py + t, col);
                }
            }
            default -> diag(c, cx, cy, g, s, t, col);
        }
    }

    private static void cooldown(DrawContext c, MinecraftClient mc, int sw, int sh) {
        if (!Cfg.cooldownBar) return;
        float p = mc.player.getAttackCooldownProgress(0f);
        if (p >= 1f) return;
        int bw = 26, bx = sw / 2 - bw / 2, by = sh / 2 + Cfg.chGap + Cfg.chSize + 8;
        Ui.rr(c, bx, by, bw, 3, 1, Ui.alpha(Theme.surfaceHigh, 0.85f));
        Ui.rr(c, bx, by, Math.max(2, (int) (bw * p)), 3, 1, Theme.primary);
    }

    private static void hitMarker(DrawContext c, int sw, int sh) {
        if (!Cfg.hitMarker) return;
        long age = System.currentTimeMillis() - Fx.hitMarkerTime;
        if (age > 260) return;
        float a = 1f - age / 260f;
        diag(c, sw / 2, sh / 2, 4 + (int) (age / 40), 4, 1, Ui.alpha(Ui.col(Cfg.colHit), a));
    }
}
