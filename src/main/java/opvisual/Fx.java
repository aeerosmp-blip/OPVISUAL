package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

public class Fx {
    public static Entity target;
    public static long targetTime, lastHit, hitMarkerTime;
    public static int combo;
    public static float zoomCur = 1f;
    public static double bps;

    private static final ArrayDeque<Long> lc = new ArrayDeque<>(), rc = new ArrayDeque<>();
    private static boolean ld, rd;
    private static long lastNs = System.nanoTime();
    private static double px, pz;
    private static boolean hasPos;

    public static int cpsL() {
        return lc.size();
    }

    public static int cpsR() {
        return rc.size();
    }

    public static void onAttack(Entity e) {
        long now = System.currentTimeMillis();
        target = e;
        targetTime = now;
        combo = (now - lastHit < 3000) ? combo + 1 : 1;
        lastHit = now;
        hitMarkerTime = now;
        if (Cfg.hitParticles) WorldFx.spawn(e);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            hasPos = false;
            return;
        }
        double x = mc.player.getX(), z = mc.player.getZ();
        if (hasPos) bps = bps * 0.6 + Math.hypot(x - px, z - pz) * 20 * 0.4;
        px = x;
        pz = z;
        hasPos = true;
    }

    public static float frame(MinecraftClient mc) {
        long ns = System.nanoTime();
        float dt = Math.min(0.1f, (ns - lastNs) / 1e9f);
        lastNs = ns;
        long now = System.currentTimeMillis();
        if (mc.currentScreen == null) {
            long w = mc.getWindow().getHandle();
            boolean l = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean r = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
            if (l && !ld) lc.addLast(now);
            if (r && !rd) rc.addLast(now);
            ld = l;
            rd = r;
        }
        while (!lc.isEmpty() && now - lc.peekFirst() > 1000) lc.pollFirst();
        while (!rc.isEmpty() && now - rc.peekFirst() > 1000) rc.pollFirst();

        float tgt = (Cfg.zoom && mc.currentScreen == null && OpVisual.zoomKey.isPressed()) ? Cfg.zoomX10 / 10f : 1f;
        zoomCur += (tgt - zoomCur) * Math.min(1f, dt * 14f);
        if (Math.abs(zoomCur - tgt) < 0.003f) zoomCur = tgt;
        return dt;
    }
}
