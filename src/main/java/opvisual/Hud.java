package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Hud {
    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        var tr = mc.textRenderer;

        if (Config.watermark) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (e != null) ping = e.getLatency();
            }
            String title = "OpVisual";
            String info = mc.getCurrentFps() + " FPS  |  " + ping + " ms";
            int w = tr.getWidth(title) + tr.getWidth(info) + 28;
            Glass.panel(ctx, 6, 6, w, 20);
            ctx.drawTextWithShadow(tr, title, 14, 12, Glass.PRIMARY);
            ctx.drawTextWithShadow(tr, info, 14 + tr.getWidth(title) + 10, 12, Glass.ON_SURF);
        }

        if (Config.coords) {
            String xyz = String.format("XYZ  %.1f  %.1f  %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            Glass.panel(ctx, 6, 32, tr.getWidth(xyz) + 16, 18);
            ctx.drawTextWithShadow(tr, xyz, 14, 37, Glass.ON_SURF);
        }

        if (Config.armor) {
            int sx = 6, sy = ctx.getScaledWindowHeight() - 80;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            Glass.panel(ctx, sx, sy, 24, 4 * 16 + 6);
            for (int i = 0; i < 4; i++) {
                ItemStack s = mc.player.getEquippedStack(slots[i]);
                if (!s.isEmpty()) ctx.drawItem(s, sx + 4, sy + 3 + i * 16);
            }
        }
    }
}
