package opvisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] NAMES = {"Ватермарк", "Координаты", "Броня"};

    public MenuScreen() {
        super(Text.literal("OpVisual"));
    }

    private boolean get(int i) {
        return i == 0 ? Config.watermark : i == 1 ? Config.coords : Config.armor;
    }

    private void toggle(int i) {
        if (i == 0) Config.watermark = !Config.watermark;
        else if (i == 1) Config.coords = !Config.coords;
        else Config.armor = !Config.armor;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
        int w = 160, h = 24 + NAMES.length * 24;
        int x = width / 2 - w / 2, y = height / 2 - h / 2;
        Glass.panel(ctx, x, y, w, h);
        ctx.drawTextWithShadow(textRenderer, "OpVisual", x + 10, y + 8, Glass.PRIMARY);
        for (int i = 0; i < NAMES.length; i++) {
            int ry = y + 24 + i * 24;
            ctx.drawTextWithShadow(textRenderer, NAMES[i], x + 10, ry + 6, Glass.ON_SURF);
            boolean on = get(i);
            Glass.roundRect(ctx, x + w - 42, ry + 2, 32, 16, 8, on ? 0xFFD0BCFF : 0xFF49454F);
            int kx = on ? x + w - 26 : x + w - 40;
            Glass.roundRect(ctx, kx, ry + 4, 12, 12, 6, on ? 0xFF381E72 : 0xFF938F99);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int w = 160, h = 24 + NAMES.length * 24;
        int x = width / 2 - w / 2, y = height / 2 - h / 2;
        for (int i = 0; i < NAMES.length; i++) {
            int ry = y + 24 + i * 24;
            if (mx >= x && mx <= x + w && my >= ry && my <= ry + 22) {
                toggle(i);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
