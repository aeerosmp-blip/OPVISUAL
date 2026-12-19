package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class OvTitleScreen extends Screen {
    private static final String[] BTN = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход"};
    private final long opened = System.currentTimeMillis();
    private int bx, by, cardX, cardY;
    private final int bw = 170, bh = 28, gap = 8, cardW = 150, cardH = 162;
    private boolean card;

    public OvTitleScreen() {
        super(Text.literal("OpVisual"));
    }

    @Override
    protected void init() {
        Music.active = true;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        Theme.ensure();
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        Wall.draw(c, width, height, now);

        float k = Math.min(1f, (now - opened) / 400f);
        float ease = 1f - (1f - k) * (1f - k) * (1f - k);
        int off = (int) ((1f - ease) * -40);
        card = width >= 340;
        bx = Math.max(18, width / 14) + off;
        by = height / 2 - BTN.length * (bh + gap) / 2 + 14;

        Ui.textBig(c, "OpVisual", bx, by - 62, Theme.primary, 3f);
        Ui.text(c, "PvP Visual  |  Minecraft 1.21.1", bx + 2, by - 30, Theme.onSurfaceVar);

        for (int i = 0; i < BTN.length; i++) {
            int y = by + i * (bh + gap);
            boolean hov = Ui.in(mx, my, bx, y, bw, bh);
            int bg = i == 0 ? Theme.primary : Theme.secondaryContainer;
            int fg = i == 0 ? Theme.onPrimary : Theme.onSecondaryContainer;
            if (hov) bg = Ui.mix(bg, Theme.onSurface, 0.12f);
            Ui.rr(c, bx, y, hov ? bw + 6 : bw, bh, bh / 2, bg);
            Ui.text(c, BTN[i], bx + 16, y + (bh - 8) / 2, fg);
        }
        Ui.text(c, "Fabric  |  " + mc.getSession().getUsername(), bx + 2, height - 16, Theme.outline);

        if (!card) return;
        cardX = width - cardW - 16;
        cardY = 16;
        Ui.rr(c, cardX, cardY, cardW, cardH, 16, Ui.alpha(Theme.surface, 0.88f));

        String name = mc.getSession().getUsername();
        Ui.circle(c, cardX + 24, cardY + 24, 12, Theme.primaryContainer);
        Ui.textC(c, name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(), cardX + 24, cardY + 20, Theme.onPrimaryContainer);
        Ui.text(c, Ui.tr().trimToWidth(name, cardW - 50), cardX + 42, cardY + 15, Theme.onSurface);
        Ui.text(c, "Fabric 1.21.1", cardX + 42, cardY + 27, Theme.onSurfaceVar);

        Ui.text(c, "Тема", cardX + 10, cardY + 48, Theme.primary);
        for (int i = 0; i < Theme.PRESET_HUES.length; i++) {
            int hue = Theme.PRESET_HUES[i];
            int px = cardX + 17 + i * 17, py = cardY + 68;
            if (Cfg.themeHue == hue) Ui.circle(c, px, py, 8, Theme.onSurface);
            Ui.circle(c, px, py, 6, Theme.hsl(hue, 0.85f, 0.75f));
        }

        boolean hov = Ui.in(mx, my, cardX + 10, cardY + 84, cardW - 20, 22);
        Ui.rr(c, cardX + 10, cardY + 84, cardW - 20, 22, 11, hov ? Ui.mix(Theme.primaryContainer, Theme.onSurface, 0.12f) : Theme.primaryContainer);
        Ui.textC(c, "Меню OpVisual", cardX + cardW / 2, cardY + 91, Theme.onPrimaryContainer);

        Ui.text(c, "Музыка", cardX + 10, cardY + 116, Theme.primary);
        Ui.textC(c, Music.NAMES[Math.max(0, Math.min(Music.NAMES.length - 1, Cfg.menuMusic))], cardX + cardW / 2, cardY + 138, Theme.onSurface);
        Ui.rr(c, cardX + 10, cardY + 132, 22, 18, 9, Theme.secondaryContainer);
        Ui.textC(c, "<", cardX + 21, cardY + 137, Theme.onSecondaryContainer);
        Ui.rr(c, cardX + cardW - 32, cardY + 132, 22, 18, 9, Theme.secondaryContainer);
        Ui.textC(c, ">", cardX + cardW - 21, cardY + 137, Theme.onSecondaryContainer);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b != 0) return super.mouseClicked(mx, my, b);
        MinecraftClient mc = MinecraftClient.getInstance();
        for (int i = 0; i < BTN.length; i++) {
            if (Ui.in(mx, my, bx, by + i * (bh + gap), bw, bh)) {
                switch (i) {
                    case 0 -> mc.setScreen(new SelectWorldScreen(this));
                    case 1 -> mc.setScreen(new MultiplayerScreen(this));
                    case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
                    default -> mc.scheduleStop();
                }
                return true;
            }
        }
        if (card) {
            for (int i = 0; i < Theme.PRESET_HUES.length; i++) {
                if (Ui.in(mx, my, cardX + 17 + i * 17 - 8, cardY + 60, 16, 16)) {
                    Cfg.themeHue = Theme.PRESET_HUES[i];
                    return true;
                }
            }
            if (Ui.in(mx, my, cardX + 10, cardY + 84, cardW - 20, 22)) {
                mc.setScreen(new MenuScreen());
                return true;
            }
            int n = Music.NAMES.length;
            if (Ui.in(mx, my, cardX + 10, cardY + 132, 22, 18)) {
                Cfg.menuMusic = (Cfg.menuMusic + n - 1) % n;
                return true;
            }
            if (Ui.in(mx, my, cardX + cardW - 32, cardY + 132, 22, 18)) {
                Cfg.menuMusic = (Cfg.menuMusic + 1) % n;
                return true;
            }
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void removed() {
        Cfg.save(0);
    }
}
