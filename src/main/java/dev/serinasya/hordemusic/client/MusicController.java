package dev.serinasya.hordemusic.client;

import dev.serinasya.hordemusic.HordeMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;

import java.util.List;

public final class MusicController {
    private static final float EASE_UP = 0.04F;
    private static final float EASE_DOWN = 0.012F;
    private static final int RETURN_FADE_IN = 40;
    private static final int RESUME_TIMEOUT = 100;

    private static boolean active = false;
    private static float distance = Float.MAX_VALUE;
    private static HordeSound sound = null;
    private static float gain = 0F;
    private static int fadeLeft = 0;
    private static int fadeTotal = 1;
    private static float fadeStartGain = 1F;
    private static int songIndex = 0;
    private static int lastPlayedIndex = -1;
    private static int quickFails = 0;
    private static boolean gaveUp = false;
    private static boolean warnedMissing = false;
    private static int fadeInLeft = 0;
    private static int fadeInTotal = 1;
    private static int startDelayLeft = 0;
    private static int gapLeft = 0;
    private static ClientLevel lastLevel = null;
    private static boolean waitForState = false;
    private static int resumeSong = -1;
    private static int resumeLeft = 0;

    private MusicController() {}

    public static void onState(boolean on, float dist) {
        waitForState = false;
        if (!ClientConfig.ENABLED.get()) { resumeSong = -1; hardStop(); return; }
        if (on) {
            boolean fresh = !active;
            boolean wasFading = fadeLeft > 0;
            boolean returned = resumeSong >= 0;
            active = true;
            distance = dist;
            fadeLeft = 0;
            if (fresh) {
                gain = targetGain();
                quickFails = 0;
                gaveUp = false;
                gapLeft = 0;
                startDelayLeft = wasFading || returned ? 0 : ClientConfig.START_DELAY_TICKS.get();
                int fi = ClientConfig.FADE_IN_TICKS.get();
                // no fade-in if the old song is still fading out
                fadeInLeft = (fi > 0 && !wasFading) ? fi : 0;
                fadeInTotal = Math.max(fi, 1);
                int n = ConfigPack.songCount;
                songIndex = (ClientConfig.CONTINUE_QUEUE.get() && n > 0 && lastPlayedIndex >= 0)
                        ? (lastPlayedIndex + 1) % n : 0;
            }
            if (returned) {
                songIndex = resumeSong;
                resumeSong = -1;
                fadeInTotal = Math.max(ClientConfig.FADE_IN_TICKS.get(), RETURN_FADE_IN);
                fadeInLeft = fadeInTotal;
            }
        } else if (active) {
            // this can arrive just before the tick that notices the new dimension
            if (Minecraft.getInstance().level != lastLevel) {
                resumeSong = songIndex;
                hardStop();
                return;
            }
            active = false;
            int ft = ClientConfig.FADE_OUT_TICKS.get();
            if (ft <= 0 || sound == null) { hardStop(); }
            else { fadeLeft = ft; fadeTotal = ft; fadeStartGain = gain * fadeInFactor(); }
        }
    }

    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { lastLevel = null; resumeSong = -1; hardStop(); return; }
        SoundManager sm = mc.getSoundManager();
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            waitForState = true;
            if (active) resumeSong = songIndex;
            resumeLeft = RESUME_TIMEOUT;
            // vanilla stops every sound when the dimension changes
            if (sound != null && !sm.isActive(sound)) sound = null;
        }
        // back in the Overworld but the horde is over
        if (resumeSong >= 0 && mc.level.dimension() == Level.OVERWORLD && --resumeLeft <= 0) resumeSong = -1;
        boolean running = active || fadeLeft > 0;
        if (!running) return;

        if (ClientConfig.MUTE_VANILLA_MUSIC.get()) mc.getMusicManager().stopPlaying();

        if (active) {
            if (waitForState && sound == null) return;
            float t = targetGain();
            float d = t - gain;
            gain += Math.max(-EASE_DOWN, Math.min(EASE_UP, d));
            if (startDelayLeft > 0) {
                startDelayLeft--;
            } else {
                if (fadeInLeft > 0) fadeInLeft--;
                ensurePlaying(sm);
                if (sound != null) { sound.setGain(gain * fadeInFactor()); sound.age++; }
            }
        } else if (fadeLeft > 0) {
            fadeLeft--;
            float g = fadeStartGain * ((float) fadeLeft / (float) fadeTotal);
            if (sound != null) sound.setGain(g);
            if (fadeLeft == 0) hardStop();
        }
    }

    private static void ensurePlaying(SoundManager sm) {
        if (gaveUp) return;
        int n = ConfigPack.songCount;
        if (n <= 0) {
            if (!warnedMissing) {
                warnedMissing = true;
                HordeMusic.LOG.warn("[HordeMusic] No songs found. Put ogg files in config/hordemusic/ (Horde_Music.ogg or Horde_Music1.ogg, Horde_Music2.ogg, ...) then restart the game.");
            }
            return;
        }
        if (sound != null && sm.isActive(sound)) return;

        if (sound == null && gapLeft > 0) {
            gapLeft--;
            return;
        }

        if (sound != null) {
            quickFails = sound.age < 40 ? quickFails + 1 : 0;
            if (quickFails >= 3) {
                gaveUp = true;
                HordeMusic.LOG.warn("[HordeMusic] The song keeps stopping within 2 seconds, giving up. Check the ogg file.");
                return;
            }
            songIndex = (sound.index + 1) % n;
            sound = null;
            int gap = ClientConfig.GAP_TICKS.get();
            if (gap > 0) { gapLeft = gap; return; }
        }
        if (songIndex >= n) songIndex = 0;
        if (sm.getSoundEvent(HordeSound.idFor(songIndex)) == null) {
            if (!warnedMissing) {
                warnedMissing = true;
                HordeMusic.LOG.warn("[HordeMusic] Sound {} is not loaded yet. Restart the game after adding songs.", HordeSound.idFor(songIndex));
            }
            return;
        }
        // a single song loops natively, unless there is a gap
        sound = new HordeSound(songIndex, n == 1 && ClientConfig.GAP_TICKS.get() == 0, gain * fadeInFactor());
        lastPlayedIndex = songIndex;
        sm.play(sound);
    }

    private static float fadeInFactor() {
        return fadeInLeft > 0 ? 1F - (float) fadeInLeft / (float) fadeInTotal : 1F;
    }

    public static void hardStop() {
        active = false;
        fadeLeft = 0;
        fadeInLeft = 0;
        startDelayLeft = 0;
        gapLeft = 0;
        if (sound != null) {
            sound.finish();
            Minecraft.getInstance().getSoundManager().stop(sound);
            sound = null;
        }
    }

    private static float targetGain() {
        if (!ClientConfig.VOLUME_BY_DISTANCE.get()) return ClientConfig.MAX_VOLUME.get() / 100f;
        return computeGain(ClientConfig.sortedDistances(), distance, ClientConfig.MAX_VOLUME.get());
    }

    static float computeGain(List<Double> sortedDistances, float distance, int maxVolume) {
        int level = 0;
        for (double d : sortedDistances) if (distance > d) level++;
        float factor = (float) (sortedDistances.size() + 1 - level) / (float) (sortedDistances.size() + 1);
        return (maxVolume / 100.0F) * factor;
    }

    public static void onPlaySound(PlaySoundEvent e) {
        if (!(active || fadeLeft > 0)) return;
        if (!ClientConfig.MUTE_VANILLA_MUSIC.get()) return;
        var s = e.getSound();
        if (s == null || s == sound) return;
        if (s.getSource() == net.minecraft.sounds.SoundSource.MUSIC && !HordeMusic.MODID.equals(s.getLocation().getNamespace())) {
            e.setSound(null);
        }
    }
}
