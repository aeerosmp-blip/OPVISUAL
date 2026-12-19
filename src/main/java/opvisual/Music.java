package opvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class Music {
    public static final String[] NAMES = {"Ванильная", "Otherside", "Relic", "Pigstep", "Creator", "Precipice", "Cat", "Chirp", "Mellohi", "Wait", "5"};
    private static final String[] IDS = {"", "music_disc.otherside", "music_disc.relic", "music_disc.pigstep",
            "music_disc.creator", "music_disc.precipice", "music_disc.cat", "music_disc.chirp",
            "music_disc.mellohi", "music_disc.wait", "music_disc.5"};

    public static boolean active;
    private static PositionedSoundInstance cur;
    private static int curIdx = -1;
    private static long lastTry;

    public static void tick(MinecraftClient mc) {
        if (mc.world != null) active = false;
        boolean want = active && Cfg.customMenu && Cfg.menuMusic > 0 && Cfg.menuMusic < IDS.length;
        if (!want) {
            stop(mc);
            return;
        }
        mc.getMusicTracker().stop();
        if (cur != null && curIdx != Cfg.menuMusic) stop(mc);
        long now = System.currentTimeMillis();
        if ((cur == null || !mc.getSoundManager().isPlaying(cur)) && now - lastTry > 1500) {
            lastTry = now;
            cur = PositionedSoundInstance.music(SoundEvent.of(Identifier.of("minecraft", IDS[Cfg.menuMusic])));
            curIdx = Cfg.menuMusic;
            mc.getSoundManager().play(cur);
        }
    }

    private static void stop(MinecraftClient mc) {
        if (cur != null) {
            mc.getSoundManager().stop(cur);
            cur = null;
            curIdx = -1;
        }
    }
}
