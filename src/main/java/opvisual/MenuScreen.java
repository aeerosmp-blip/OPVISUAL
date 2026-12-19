package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;

public class MenuScreen extends Screen {
    private static int tab = 0;
    private static final int RAIL = 90;
    private static final String[] TABS = {"HUD", "Бой", "Визуал", "Мир", "Оптим.", "Редактор", "Конфиги", "Темы"};
    private static final String[] SUBS = {"Блоки HUD (ПКМ - настройки)", "Бой и эффекты ударов", "Шляпа, рука, зум, прицел",
            "Небо, время, погода", "Производительность", "Расположение блоков", "Слоты настроек", "Цвета, обои, меню"};
    private static final String[] WM_STYLES = {"Пилюля", "Плашка", "Минимал", "Полоса"};

    private final long opened = System.currentTimeMillis();
    private final List<E> list = new ArrayList<>();
    private float scroll, maxScroll;
    private E active, focus;
    private int wx, wy, ww, wh, cx, cy, cw, ch, step;

    public MenuScreen() {
        super(Text.literal("OpVisual"));
        build();
    }

    private static String clock(int v) {
        int h = ((v / 1000) + 6) % 24;
        int m = (v % 1000) * 60 / 1000;
        return String.format(Locale.US, "%02d:%02d", h, m);
    }

    private void build() {
        list.clear();
        scroll = 0;
        active = null;
        focus = null;
        switch (tab) {
            case 0 -> {
                list.add(new Label("ЛКМ - вкл/выкл, ПКМ - настройки блока"));
                list.add(new Module("Ватермарк", "watermark",
                        new TextBox("Текст", "wmText", 20),
                        new Choice("Стиль", "wmStyle", WM_STYLES),
                        new Toggle("FPS", "wmFps"), new Toggle("Пинг", "wmPing"), new Toggle("Время", "wmTime"),
                        new Toggle("Ник", "wmName"), new Toggle("Сервер", "wmServer"), new ColorPick("wmColor")));
                list.add(new Module("Координаты", "coords", new Toggle("Сторона света", "coordsDir"), new ColorPick("colCoords")));
                list.add(new Module("Броня", "armor", new Toggle("Проценты прочности", "armorPct")));
                list.add(new Module("CPS", "cps", new ColorPick("colCps")));
                list.add(new Module("Клавиши WASD", "keys", new ColorPick("colKeys")));
                list.add(new Module("Эффекты", "effects", new ColorPick("colEffects")));
                list.add(new Module("Время и скорость", "info", new Toggle("Время", "infoTime"),
                        new Toggle("Скорость", "infoSpeed"), new ColorPick("colInfo")));
                list.add(new Label("Стиль панелей"));
                list.add(new Slider("Непрозрачность", "panelAlpha", 10, 100, v -> v + "%"));
                list.add(new Slider("Скругление", "radius", 0, 14, v -> v + " px"));
            }
            case 1 -> {
                list.add(new Module("Таргет-HUD", "target", new ColorPick("colTarget")));
                list.add(new Module("Комбо-счётчик", "combo", new ColorPick("colCombo")));
                list.add(new Module("Счётчик предметов", "items"));
                list.add(new Module("Хит-маркер", "hitMarker", new ColorPick("colHit")));
                list.add(new Module("Хит-частицы 3D", "hitParticles", new Slider("Количество", "hpCount", 4, 60),
                        new Slider("Размер", "hpSize", 10, 60), new Slider("Время жизни", "hpLife", 4, 20),
                        new ColorPick("hpColor")));
                list.add(new Module("Target ESP", "espOn", new Choice("Стиль", "espStyle", new String[]{"Кольцо", "Кристаллы", "Нимб"}),
                        new Slider("Размер", "espSize", 50, 200, v -> v + "%"), new Slider("Скорость", "espSpeed", 1, 10),
                        new ColorPick("espColor")));
                list.add(new Module("Мерцание при уроне", "hurtVignette", new ColorPick("colHurt")));
                list.add(new Module("Пульс при низком HP", "lowHpVignette"));
                list.add(new Module("Полоска кулдауна", "cooldownBar"));
                list.add(new Module("Авто-спринт", "autoSprint"));
            }
            case 2 -> {
                list.add(new Module("China hat", "hat", new Slider("Размер", "hatSize", 50, 200, v -> v + "%"),
                        new Slider("Высота", "hatHeight", 10, 80, v -> v + "%"), new Toggle("На других игроках", "hatOthers"),
                        new ColorPick("hatColor")));
                list.add(new Module("View model", "viewModel",
                        new Slider("Сдвиг X", "vmX", -100, 100), new Slider("Сдвиг Y", "vmY", -100, 100),
                        new Slider("Сдвиг Z", "vmZ", -100, 100), new Slider("Размер", "vmScale", 30, 150, v -> v + "%"),
                        new Slider("Наклон X", "vmRX", -90, 90, v -> v + "°"), new Slider("Наклон Y", "vmRY", -90, 90, v -> v + "°"),
                        new Slider("Наклон Z", "vmRZ", -90, 90, v -> v + "°")));
                list.add(new Module("Растяжка экрана", null, new Choice("Соотношение", "aspect", Cfg.ASPECT_NAMES),
                        new Slider("Своё", "customAspect", 50, 300, v -> String.format(Locale.US, "%.2f", v / 100f))));
                list.add(new Module("Зум (клавиша C)", "zoom",
                        new Slider("Сила", "zoomX10", 15, 100, v -> String.format(Locale.US, "%.1fx", v / 10f))));
                list.add(new Module("Свой прицел", "customCrosshair",
                        new Choice("Стиль", "chStyle", new String[]{"Плюс", "Точка", "Кольцо", "Крест"}),
                        new ColorPick("chColor"), new Slider("Размер", "chSize", 2, 14), new Slider("Зазор", "chGap", 0, 10),
                        new Slider("Толщина", "chThick", 1, 3)));
            }
            case 3 -> {
                list.add(new Module("Custom sky", "skyOn", new ColorPick("skyColor"), new Toggle("И облака", "skyClouds")));
                list.add(new Module("Своё время суток", "timeOn", new Slider("Время", "timeVal", 0, 24000, MenuScreen::clock)));
                list.add(new Module("Без дождя и грозы", "noRain"));
            }
            case 4 -> {
                list.add(new Module("Режим экономии", "lowPower"));
                list.add(new Slider("Обновление HUD, мс", "hudRefresh", 0, 500));
                list.add(new Choice("Качество обоев", "wallQuality", new String[]{"Низкое", "Среднее", "Высокое"}));
                list.add(new Slider("Макс. частиц", "maxParticles", 20, 400));
                list.add(new Module("Скрывать HUD при F3", "hideInF3"));
            }
            case 5 -> {
                list.add(new Label("Перетаскивайте блоки мышью, ESC - назад"));
                list.add(new Btn("Открыть редактор HUD", true, () -> MinecraftClient.getInstance().setScreen(new EditorScreen(this))));
                list.add(new Btn("Сбросить позиции блоков", false, Cfg.pos::clear));
            }
            case 6 -> {
                list.add(new Label("Слоты (текущие настройки сохраняются сами)"));
                for (int i = 1; i <= 5; i++) list.add(new Slot(i));
                list.add(new Btn("Сбросить всё по умолчанию", false, Cfg::reset));
            }
            default -> {
                list.add(new Label("Цвет темы"));
                list.add(new Swatches());
                list.add(new Slider("Оттенок", "themeHue", 0, 360, v -> v + "°"));
                list.add(new Choice("Режим", "themeMode", Theme.MODES));
                list.add(new Label("Обои меню"));
                list.add(new Choice("Обои", "wallpaper", Theme.WALLPAPERS));
                list.add(new Toggle("Анимация обоев", "wallAnim"));
                list.add(new Toggle("Анимация открытия", "menuAnim"));
                list.add(new Label("Главное меню"));
                list.add(new Toggle("Своё главное меню", "customMenu"));
                list.add(new Choice("Музыка в меню", "menuMusic", Music.NAMES));
            }
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        Theme.ensure();
        long now = System.currentTimeMillis();
        Wall.draw(c, width, height, now);

        ww = Math.min(width - 12, 420);
        wh = Math.min(height - 12, 260);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        cx = wx + RAIL + 14;
        cy = wy + 46;
        cw = ww - RAIL - 24;
        ch = wh - 46 - 10;
        step = Math.min(27, (wh - 54) / TABS.length);

        boolean anim = Cfg.menuAnim && !Cfg.lowPower && now - opened < 180;
        MatrixStack m = c.getMatrices();
        if (anim) {
            float k = (now - opened) / 180f;
            float s = 0.92f + 0.08f * (1 - (1 - k) * (1 - k));
            m.push();
            m.translate(width / 2f, height / 2f, 0);
            m.scale(s, s, 1f);
            m.translate(-width / 2f, -height / 2f, 0);
        }

        Ui.rr(c, wx, wy, ww, wh, 18, Theme.surface);
        Ui.rr(c, wx + 6, wy + 6, RAIL, wh - 12, 14, Theme.surfaceLow);
        Ui.circle(c, wx + 20, wy + 21, 4, Theme.primary);
        Ui.text(c, "OpVisual", wx + 29, wy + 17, Theme.onSurface);
        for (int i = 0; i < TABS.length; i++) {
            int ty = wy + 36 + i * step;
            boolean sel = i == tab;
            boolean hov = Ui.in(mx, my, wx + 10, ty, RAIL - 8, step - 3);
            if (sel) Ui.rr(c, wx + 10, ty, RAIL - 8, step - 3, 12, Theme.primaryContainer);
            else if (hov) Ui.rr(c, wx + 10, ty, RAIL - 8, step - 3, 12, Theme.surfaceHigh);
            Ui.text(c, TABS[i], wx + 22, ty + (step - 3 - 8) / 2, sel ? Theme.onPrimaryContainer : Theme.onSurfaceVar);
        }

        Ui.textBig(c, TABS[tab], cx, wy + 12, Theme.onSurface, 1.5f);
        Ui.text(c, SUBS[tab], cx, wy + 31, Theme.onSurfaceVar);

        int total = 0;
        for (E e : list) total += e.height() + 4;
        maxScroll = Math.max(0, total - ch);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        c.enableScissor(cx, cy, cx + cw, cy + ch);
        int y = cy - (int) scroll;
        for (E e : list) {
            e.vis = false;
            if (y + e.height() > cy && y < cy + ch) {
                e.draw(c, cx, y, cw - 8, mx, my);
                e.vis = true;
            }
            y += e.height() + 4;
        }
        c.disableScissor();

        if (maxScroll > 0) {
            int th = Math.max(16, (int) (ch * (float) ch / total));
            int ty = cy + (int) ((ch - th) * (scroll / maxScroll));
            Ui.rr(c, cx + cw - 4, ty, 3, th, 1, Ui.alpha(Theme.outline, 0.6f));
        }
        if (anim) m.pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        focus = null;
        for (int i = 0; i < TABS.length; i++) {
            if (Ui.in(mx, my, wx + 10, wy + 36 + i * step, RAIL - 8, step - 3)) {
                if (tab != i) {
                    tab = i;
                    build();
                }
                return true;
            }
        }
        if (Ui.in(mx, my, cx, cy, cw, ch)) {
            for (E e : list) {
                if (e.vis && e.hit(mx, my) && e.click(mx, my, b)) return true;
            }
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (active != null) {
            active.drag(mx);
            return true;
        }
        return super.mouseDragged(mx, my, b, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int b) {
        active = null;
        return super.mouseReleased(mx, my, b);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (float) v * 18f));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int mods) {
        if (focus instanceof TextBox tb) {
            tb.type(chr);
            return true;
        }
        return super.charTyped(chr, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (focus instanceof TextBox tb) {
            if (key == 259) tb.back();
            else if (key == 257 || key == 256 || key == 335) focus = null;
            return true;
        }
        if (OpVisual.menuKey.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Cfg.save(0);
    }

    private abstract class E {
        int h = 26, rx, ry, rw;
        boolean vis, alt;

        int height() {
            return h;
        }

        abstract void draw(DrawContext c, int x, int y, int w, int mx, int my);

        boolean click(double mx, double my, int b) {
            return false;
        }

        void drag(double mx) {
        }

        void store(int x, int y, int w) {
            rx = x;
            ry = y;
            rw = w;
        }

        boolean hit(double mx, double my) {
            return Ui.in(mx, my, rx, ry, rw, height());
        }

        int base() {
            return alt ? Theme.surfaceHigh : Theme.surfaceLow;
        }

        void row(DrawContext c, int x, int y, int w, int mx, int my) {
            int bg = base();
            Ui.rr(c, x, y, w, h, 10, Ui.in(mx, my, x, y, w, h) ? Ui.mix(bg, Theme.onSurface, 0.06f) : bg);
        }
    }

    private class Label extends E {
        final String t;

        Label(String t) {
            this.t = t;
            this.h = 16;
        }

        void draw(DrawContext c, int x, int y, int w, int mx, int my) {
            store(x, y, w);
            Ui.text(c, t, x + 4, y + 5, Theme.primary);
        }
    }

    private void drawSwitch(DrawContext c, int tx, int ty, boolean on, boolean alt) {
        if (on) {
            Ui.rr(c, tx, ty, 30, 16, 8, Theme.primary);
            Ui.circle(c, tx + 22, ty + 8, 6, Theme.onPrimary);
        } else {
            Ui.rr(c, tx, ty, 30, 16, 8, Theme.outline);
            Ui.rr(c, tx + 2, ty + 2, 26, 12, 6, alt ? Theme.surfaceLow : Theme.surfaceHigh);
            Ui.circle(c, tx + 8, ty + 8, 4, Theme.outline);
        }
    }

    private class Toggle extends E {
        final String l, f;

        Toggle(String l, String f) {
            this.l = l;
            this.f = f;
        }

        void draw(DrawContext c, int x, int y, int w, int mx, int my) {
            store(x, y, w);
            row(c, x, y, w, mx, my);
            Ui.text(c, l, x + 10, y + 9, Theme.onSurface);
            drawSwitch(c, x + w - 40, y + 5, Cfg.gb(f), alt);
        }

        boolean click(double mx, double my, int b) {
            if (b != 0) return false;
            Cfg.sb(f, !Cfg.gb(f));
            return true;
        }
    }

    private class Module extends E {
        final String l, f;
        final List<E> kids = new ArrayList<>();
        boolean open;

        Module(String l, String f, E... k) {
            this.l = l;
            this.f = f;
            for (E e : k) {
                e.alt = true;
                kids.add(e);
            }
        }

        int height() {
            if (!open) return h;
            int t = h + 3;
            for (E k : kids) t += k.height() + 3;
            return t;
        }

        void draw(DrawContext c, int x, int y, int w, int mx, int my) {
            store(x, y, w);
            int bg = base();
            boolean hov = Ui.in(mx, my, x, y, w, h);
            Ui.rr(c, x, y, w, h, 10, hov ? Ui.mix(bg, Theme.onSurface, 0.06f) : bg);
            Ui.text(c, l, x + 10, y + 9, Theme.onSurface);
            int edge = x + w - 10;
            if (f != null) {
                drawSwitch(c, x + w - 40, y + 5, Cfg.gb(f), alt);
                edge = x + w - 50;
            }
            if (!kids.isEmpty()) Ui.text(c, open ? "v" : ">", edge - 6, y + 9, Theme.onSurfaceVar);
            if (open) {
                int ky = y + h + 3;
                for (E k : kids) {
                    k.draw(c, x + 8, ky, w - 8, mx, my);
                    k.vis = true;
                    ky += k.height() + 3;
                }
            }
        }

        boolean click(double mx, double my, int b) {
            if (Ui.in(mx, my, rx, ry, rw, h)) {
                if (b == 1 && !kids.isEmpty()) {
                    open = !open;
                    return true;
                }
                if (b == 0) {
                    if (f != null) Cfg.sb(f, !Cfg.gb(f));
                    else if (!kids.isEmpty()) open = !open;
                    return true;
                }
                return false;
            }
            if (open) {
                for (E k : kids) {
                    if (k.hit(mx, my) && k.click(mx, my, b)) return true;
                }
            }
            return false;
        }
    }

    private class Slider extends E {
        final String l, f;
        final int min, max;
        final IntFunction<String> fmt;

        Slider(String l, String f, int min, int max) {
            this(l, f, min, max, v -> String.valueOf(v));
        }

        Slider(String l, String f, int min, int max, IntFunction<String> fmt) {
            this.l = l;
            this.f = f;
            this.min = min;
            this.max = max;
            this.fmt = fmt;
            this.h = 34;
        }

        void draw(DrawContext c, int x, int y, int w, int mx, int my) {
            store(x, y, w);
            row(c, x, y, w, mx, my);
            int val = Cfg.gi(f);
            Ui.text(c, l, x + 10, y + 6, Theme.onSurface);
            String v = fmt.apply(val);
            Ui.text(c, v, x + w - 10 - Ui.tw(v), y + 6, Theme.primary);
            int tx = x + 10, tw = w - 20, ty = y + h - 11;
            float r = (val - min) / (float) (max - min);
            Ui.rr(c, tx, ty, tw, 4, 2, Ui.alpha(Theme.outline, 0.4f));
            Ui.rr(c, tx, ty, Math.max(4, (int) (tw * r)), 4, 2, Theme.primary);
            Ui.circle(c, tx + (int) (tw * r), ty + 2, 5, Theme.primary);
        }

        boolean click(double mx, double my, int b) {
            if (b != 0) return false;
            active = this;
            drag(mx);
            return true;
        }

        void drag(double mx) {
            double t = (mx - (rx + 10)) / (double) (rw - 20);
            Cfg.si(f, min + (int) Math.round(Math.max(0, Math.min(1, t)) * (max - min)));
        }
    }

    private class Choice extends E {
        final String l, f;
        final String[] names;

        Choice(String l, String f, String[] names) {
            this.l = l;
            this.f = f;
            this.names = names;
        }

        void draw(DrawContext c, int x, int y, int w, int mx, int my) {
            store(x, y, w);
            row(c, x, y, w, mx, my);
            Ui.text(c, l, x + 10, y + 9, Theme.onSurface);
            String n = names[Math.max(0, Math.min(names.length - 1, Cfg.gi(f)))];
            int cw2 = Ui.tw(n) + 18;
            Ui.rr(c, x + w - cw2 - 8, y + 4, cw2, 18, 9, Theme.secondaryContainer);
            Ui.textC(c, n, x + w - cw2 / 2 - 8, y + 9, Theme.onSecondaryContainer);
        }

        boolean click(double mx, double my, int b) {
            int n = names.length;
            if (b == 0) Cfg.si(f, (Cfg.gi(f) + 1) % n);
            else if (b == 1) Cfg.si(f, (Cfg.gi(f) + n - 1) % n);
            else return false;
            return true;
        }
    }

    private class ColorPick extends E {
        final String f;

        ColorPick(String f) {
            this.f = f;
            this.h = 32;
        }

        int gap() {
            return Math.max(8, (rw - 16) / Ui.PAL.length);
        }

        void draw(DrawContext 
