package opvisual;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class WorldFx {
    private static final List<float[]> parts = new ArrayList<>();
    private static final Random rnd = new Random();
    private static long lastNs = System.nanoTime();
    private static BufferBuilder bb;
    private static double camX, camY, camZ;

    public static void spawn(Entity e) {
        if (parts.size() > Cfg.maxParticles) return;
        double cx = e.getX(), cy = e.getY() + e.getHeight() * 0.6, cz = e.getZ();
        int n = Cfg.lowPower ? Math.max(2, Cfg.hpCount / 2) : Cfg.hpCount;
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double up = rnd.nextDouble() * 0.9 + 0.1;
            double sp = 1.5 + rnd.nextDouble() * 2.5;
            parts.add(new float[]{(float) cx, (float) cy, (float) cz,
                    (float) (Math.cos(a) * sp), (float) (up * sp), (float) (Math.sin(a) * sp),
                    0f, (0.5f + rnd.nextFloat() * 0.5f) * Cfg.hpLife / 10f, rnd.nextFloat()});
        }
    }

    public static void tweaks() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        if (Cfg.timeOn) mc.world.setTimeOfDay(Cfg.timeVal);
        if (Cfg.noRain) {
            mc.world.setRainGradient(0f);
            mc.world.setThunderGradient(0f);
        }
    }

    private static BufferBuilder buf() {
        if (bb == null) bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        return bb;
    }

    private static void vtx(Matrix4f m, double x, double y, double z, int argb) {
        buf().vertex(m, (float) (x - camX), (float) (y - camY), (float) (z - camZ))
                .color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, (argb >>> 24) & 255);
    }

    private static void quad(Matrix4f m, int c, double x1, double y1, double z1, double x2, double y2, double z2,
                             double x3, double y3, double z3, double x4, double y4, double z4) {
        vtx(m, x1, y1, z1, c);
        vtx(m, x2, y2, z2, c);
        vtx(m, x3, y3, z3, c);
        vtx(m, x4, y4, z4, c);
    }

    private static int withA(int c, int a) {
        return (Math.max(0, Math.min(255, a)) << 24) | (c & 0xFFFFFF);
    }

    private static int shade(int c, float f) {
        int r = (int) (((c >> 16) & 255) * f), g = (int) (((c >> 8) & 255) * f), b = (int) ((c & 255) * f);
        return (c & 0xFF000000) | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    private static void cube(Matrix4f m, double x, double y, double z, double h, int c) {
        int top = shade(c, 1f), side = shade(c, 0.8f), side2 = shade(c, 0.65f), bot = shade(c, 0.5f);
        quad(m, top, x - h, y + h, z - h, x - h, y + h, z + h, x + h, y + h, z + h, x + h, y + h, z - h);
        quad(m, bot, x - h, y - h, z - h, x + h, y - h, z - h, x + h, y - h, z + h, x - h, y - h, z + h);
        quad(m, side, x - h, y - h, z - h, x - h, y + h, z - h, x + h, y + h, z - h, x + h, y - h, z - h);
        quad(m, side, x - h, y - h, z + h, x + h, y - h, z + h, x + h, y + h, z + h, x - h, y + h, z + h);
        quad(m, side2, x - h, y - h, z - h, x - h, y - h, z + h, x - h, y + h, z + h, x - h, y + h, z - h);
        quad(m, side2, x + h, y - h, z - h, x + h, y + h, z - h, x + h, y + h, z + h, x + h, y - h, z + h);
    }

    private static void seg(Matrix4f m, double cx, double cy, double cz, double r0, double r1,
                            double a0, double a1, int c0, int c1) {
        vtx(m, cx + Math.cos(a0) * r0, cy, cz + Math.sin(a0) * r0, c0);
        vtx(m, cx + Math.cos(a0) * r1, cy, cz + Math.sin(a0) * r1, c0);
        vtx(m, cx + Math.cos(a1) * r1, cy, cz + Math.sin(a1) * r1, c1);
        vtx(m, cx + Math.cos(a1) * r0, cy, cz + Math.sin(a1) * r0, c1);
    }

    private static void hat(Matrix4f m, double cx, double cy, double cz, float size, float hgt, long now) {
        int n = Cfg.lowPower ? 14 : 24;
        double r = 0.45 * size, h = hgt * size;
        for (int i = 0; i < n; i++) {
            double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n;
            int cb = Ui.col(Cfg.hatColor, (float) i / n);
            float f = (i % 2 == 0) ? 1f : 0.82f;
            int base = withA(shade(cb, f), 175);
            int tip = withA(shade(cb, Math.min(1.25f, f + 0.2f)), 235);
            vtx(m, cx, cy + h, cz, tip);
            vtx(m, cx, cy + h, cz, tip);
            vtx(m, cx + Math.cos(a1) * r, cy, cz + Math.sin(a1) * r, base);
            vtx(m, cx + Math.cos(a0) * r, cy, cz + Math.sin(a0) * r, base);
            int rim = withA(cb, 255);
            seg(m, cx, cy, cz, r - 0.03 * size, r + 0.03 * size, a0, a1, rim, rim);
        }
    }

    private static void ring(Matrix4f m, double x, double y, double z, double r, double w, int n, double t, int colSet, float alphaMul) {
        for (int i = 0; i < n; i++) {
            double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n;
            double ph = ((double) i / n - t * 0.35) % 1.0;
            if (ph < 0) ph += 1.0;
            int col = withA(Ui.col(colSet, (float) i / n), (int) (255 * ph * 0.9 * alphaMul));
            seg(m, x, y, z, r - w, r + w, a0, a1, col, col);
        }
    }

    private static void esp(Matrix4f m, LivingEntity e, float td, long now) {
        Vec3d p = e.getLerpedPos(td);
        double t = now / 1000.0 * Cfg.espSpeed / 4.0;
        float size = Cfg.espSize / 100f;
        double rad = (e.getWidth() * 0.5 + 0.35) * size;
        int n = Cfg.lowPower ? 28 : 48;
        switch (Cfg.espStyle) {
            case 0 -> {
                double yf = 0.5 + 0.5 * Math.sin(t * 1.4);
                double y = p.y + yf * e.getHeight();
                for (int k = 0; k < 3; k++) ring(m, p.x, y - k * 0.05, p.z, rad, 0.04, n, t, Cfg.espColor, 1f - k * 0.35f);
            }
            case 1 -> {
                for (int i = 0; i < 6; i++) {
                    double a = t * 1.6 + i * Math.PI / 3;
                    double y = p.y + e.getHeight() * (0.2 + 0.6 * ((i % 3) / 2.0)) + Math.sin(t * 2 + i) * 0.1;
                    int c = withA(Ui.col(Cfg.espColor, i / 6f), 220);
                    cube(m, p.x + Math.cos(a) * rad, y, p.z + Math.sin(a) * rad, 0.06 * size, c);
                }
            }
            default -> {
                double y = p.y + e.getHeight() + 0.25;
                double pulse = 0.85 + 0.15 * Math.sin(t * 3);
                ring(m, p.x, y, p.z, 0.3 * size * pulse, 0.035, n, t, Cfg.espColor, 1f);
                ring(m, p.x, y + 0.03, p.z, 0.3 * size * pulse, 0.02, n, t, Cfg.espColor, 0.6f);
            }
        }
    }

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long ns = System.nanoTime();
        float dt = Math.min(0.1f, (ns - lastNs) / 1e9f);
        lastNs = ns;
        if (mc.world == null || mc.player == null || ctx.matrixStack() == null) return;

        Iterator<float[]> it = parts.iterator();
        while (it.hasNext()) {
            float[] p = it.next();
            p[6] += dt;
            if (p[6] >= p[7]) {
                it.remove();
                continue;
            }
            p[0] += p[3] * dt;
            p[1] += p[4] * dt;
            p[2] += p[5] * dt;
            p[4] -= 7f * dt;
            p[3] *= 0.985f;
            p[5] *= 0.985f;
        }

        long now = System.currentTimeMillis();
        LivingEntity target = null;
        if (Cfg.espOn && Fx.target instanceof LivingEntity le && le.isAlive() && now - Fx.targetTime < 6000) target = le;
        if (!Cfg.hat && target == null && parts.isEmpty()) return;

        Vec3d cam = ctx.camera().getPos();
        camX = cam.x;
        camY = cam.y;
        camZ = cam.z;
        Matrix4f m = ctx.matrixStack().peek().getPositionMatrix();
        float td = mc.getRenderTickCounter().getTickDelta(false);

        if (Cfg.hat) {
            boolean first = !ctx.camera().isThirdPerson();
            for (PlayerEntity p : mc.world.getPlayers()) {
                boolean self = p == mc.player;
                if (self && first) continue;
                if (!self && !Cfg.hatOthers) continue;
                if (p.isInvisible() || p.isSpectator()) continue;
                if (!self && p.squaredDistanceTo(mc.player) > 48 * 48) continue;
                Vec3d pos = p.getLerpedPos(td);
                float size = Cfg.hatSize / 100f;
                hat(m, pos.x, pos.y + p.getHeight() + 0.02, pos.z, size, Cfg.hatHeight / 100f, now);
            }
        }
        if (target != null) esp(m, target, td, now);

        for (float[] p : parts) {
            float k = 1f - p[6] / p[7];
            int c = withA(Ui.col(Cfg.hpColor, p[8]), (int) (255 * k));
            cube(m, p[0], p[1], p[2], Cfg.hpSize / 1000.0 * (0.5 + 0.5 * k), c);
        }

        if (bb != null) {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            BufferRenderer.drawWithGlobalProgram(bb.end());
            bb = null;
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }
}
