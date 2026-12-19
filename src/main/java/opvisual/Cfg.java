package opvisual;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class Cfg {
    public static boolean watermark = true, coords = true, armor = true, cps = true, keys = true, effects = true, info = true;
    public static String wmText = "OpVisual";
    public static int wmStyle = 0, wmColor = 0;
    public static boolean wmFps = true, wmPing = true, wmTime = false, wmName = false, wmServer = false;
    public static int colCoords = 0, colCps = 0, colKeys = 0, colEffects = 0, colInfo = 0;
    public static boolean coordsDir = true, armorPct = true, infoTime = true, infoSpeed = true;
    public static int panelAlpha = 82, radius = 8;

    public static boolean target = true, combo = true, items = true, autoSprint = false;
    public static int colTarget = 0, colCombo = 0;
    public static boolean hitMarker = true;
    public static int colHit = 0;
    public static boolean hitParticles = true;
    public static int hpCount = 14, hpSize = 25, hpLife = 10, hpColor = 0;
    public static boolean espOn = true;
    public static int espStyle = 0, espSize = 100, espSpeed = 4, espColor = 0;
    public static boolean hurtVignette = true, lowHpVignette = true, cooldownBar = true;
    public static int colHurt = 0xFFE53935;

    public static boolean hat = false, hatOthers = false;
    public static int hatColor = 0, hatSize = 100, hatHeight = 30;
    public static boolean viewModel = false;
    public static int vmX = 0, vmY = 0, vmZ = 0, vmScale = 100, vmRX = 0, vmRY = 0, vmRZ = 0;
    public static int aspect = 0, customAspect = 133;
    public static boolean zoom = true;
    public static int zoomX10 = 40;
    public static boolean customCrosshair = true;
    public static int chStyle = 0, chColor = 0, chSize = 5, chGap = 3, chThick = 1;

    public static boolean skyOn = false, skyClouds = true, timeOn = false, noRain = false;
    public static int skyColor = 0xFF42A5F5, timeVal = 6000;

    public static boolean lowPower = false, hideInF3 = true;
    public static int hudRefresh = 100, wallQuality = 2, maxParticles = 200;

    public static boolean menuAnim = true, wallAnim = true, customMenu = true;
    public static int themeHue = 270, themeMode = 0, wallpaper = 2, menuMusic = 0;

    public static final Map<String, int[]> pos = new HashMap<>();
    public static final String[] ASPECT_NAMES = {"Выкл", "4:3", "5:4", "16:10", "3:2", "1:1", "21:9", "Своё"};

    private static final Map<String, Field> FC = new HashMap<>();
    private static final Properties DEF = new Properties();

    static {
        DEF.putAll(dump());
    }

    public static float aspectValue() {
        switch (aspect) {
            case 1: return 4f / 3f;
            case 2: return 5f / 4f;
            case 3: return 1.6f;
            case 4: return 1.5f;
            case 5: return 1f;
            case 6: return 21f / 9f;
            case 7: return customAspect / 100f;
            default: return 0f;
        }
    }

    private static Field f(String n) {
        Field r = FC.get(n);
        if (r == null) {
            try {
                r = Cfg.class.getField(n);
                FC.put(n, r);
            } catch (Exception e) {
                return null;
            }
        }
        return r;
    }

    public static boolean gb(String n) {
        try { return f(n).getBoolean(null); } catch (Exception e) { return false; }
    }

    public static void sb(String n, boolean v) {
        try { f(n).setBoolean(null, v); } catch (Exception ignored) { }
    }

    public static int gi(String n) {
        try { return f(n).getInt(null); } catch (Exception e) { return 0; }
    }

    public static void si(String n, int v) {
        try { f(n).setInt(null, v); } catch (Exception ignored) { }
    }

    public static String gs(String n) {
        try { return (String) f(n).get(null); } catch (Exception e) { return ""; }
    }

    public static void ss(String n, String v) {
        try { f(n).set(null, v); } catch (Exception ignored) { }
    }

    private static File file(int slot) {
        String n = slot == 0 ? "opvisual.properties" : "opvisual_slot" + slot + ".properties";
        return FabricLoader.getInstance().getConfigDir().resolve(n).toFile();
    }

    public static boolean exists(int slot) {
        return file(slot).exists();
    }

    private static Properties dump() {
        Properties p = new Properties();
        for (Field fl : Cfg.class.getFields()) {
            int m = fl.getModifiers();
            if (!Modifier.isStatic(m) || Modifier.isFinal(m)) continue;
            try {
                Class<?> t = fl.getType();
                if (t == boolean.class) p.setProperty(fl.getName(), String.valueOf(fl.getBoolean(null)));
                else if (t == int.class) p.setProperty(fl.getName(), String.valueOf(fl.getInt(null)));
                else if (t == String.class) p.setProperty(fl.getName(), (String) fl.get(null));
            } catch (Exception ignored) {
            }
        }
        return p;
    }

    private static void apply(Properties p) {
        for (Field fl : Cfg.class.getFields()) {
            int m = fl.getModifiers();
            if (!Modifier.isStatic(m) || Modifier.isFinal(m)) continue;
            String v = p.getProperty(fl.getName());
            if (v == null) continue;
            try {
                Class<?> t = fl.getType();
                if (t == boolean.class) fl.setBoolean(null, Boolean.parseBoolean(v));
                else if (t == int.class) fl.setInt(null, Integer.parseInt(v.trim()));
                else if (t == String.class) fl.set(null, v);
            } catch (Exception ignored) {
            }
        }
    }

    public static void save(int slot) {
        Properties p = dump();
        for (Map.Entry<String, int[]> e : pos.entrySet()) {
            p.setProperty("pos." + e.getKey(), e.getValue()[0] + "," + e.getValue()[1]);
        }
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(file(slot)), StandardCharsets.UTF_8)) {
            p.store(w, "OpVisual");
        } catch (Exception ignored) {
        }
    }

    public static void load(int slot) {
        File fl = file(slot);
        if (!fl.exists()) return;
        Properties p = new Properties();
        try (InputStreamReader r = new InputStreamReader(new FileInputStream(fl), StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (Exception e) {
            return;
        }
        apply(p);
        pos.clear();
        for (String k : p.stringPropertyNames()) {
            if (!k.startsWith("pos.")) continue;
            try {
                String[] a = p.getProperty(k).split(",");
                pos.put(k.substring(4), new int[]{Integer.parseInt(a[0].trim()), Integer.parseInt(a[1].trim())});
            } catch (Exception ignored) {
            }
        }
    }

    public static void reset() {
        apply(DEF);
        pos.clear();
    }
}
