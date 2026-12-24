package dev.serinasya.hordemusic.client;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue MAX_VOLUME;
    public static final ForgeConfigSpec.BooleanValue VOLUME_BY_DISTANCE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Number>> DISTANCES;
    public static final ForgeConfigSpec.BooleanValue MUTE_VANILLA_MUSIC;
    public static final ForgeConfigSpec.IntValue START_DELAY_TICKS;
    public static final ForgeConfigSpec.IntValue FADE_IN_TICKS;
    public static final ForgeConfigSpec.IntValue FADE_OUT_TICKS;
    public static final ForgeConfigSpec.IntValue GAP_TICKS;
    public static final ForgeConfigSpec.BooleanValue CONTINUE_QUEUE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Horde Music (client). Songs go in config/hordemusic/ : Horde_Music.ogg, or Horde_Music1.ogg, Horde_Music2.ogg, ...", "Only .ogg files are supported.").push("music");
        ENABLED = b.comment("Turn the mod on/off for this player")
                .define("enabled", true);
        MAX_VOLUME = b.comment("Maximum volume 1-100 (the loudest the song ever gets).")
                .defineInRange("maxVolume", 100, 1, 100);
        VOLUME_BY_DISTANCE = b.comment("Does the song get louder when horde mobs are close and quieter when they are far? true = yes (uses the distances below), false = always play at maxVolume.")
                .define("volumeByDistance", true);
        DISTANCES = b.comment(
                        "Only used when volumeByDistance = true.",
                        "Distance steps in blocks, nearest horde mob. Smaller distance = louder (relative to maxVolume).",
                        "Add as many as you like (distance 1, distance 2, distance 3, ...). With N distances the volume steps down in N+1 equal levels:",
                        "default [10,25,45,70] -> within 10 blocks 100%, within 25 = 80%, within 45 = 60%, within 70 = 40%, farther = 20%.")
                .defineListAllowEmpty(List.of("distances"), () -> List.of(10.0, 25.0, 45.0, 70.0),
                        o -> o instanceof Number n && n.doubleValue() > 0);
        MUTE_VANILLA_MUSIC = b.comment("Silence vanilla music while a horde event is active. true or false.")
                .define("muteVanillaMusic", true);
        START_DELAY_TICKS = b.comment("Delay between the start of the horde event and the start of the first song (20 ticks = 1 second, 0 = start right away).",
                        "Handy if you want the sound that The Hordes plays at the start of an event to be heard first. That sound itself is never touched.")
                .defineInRange("startDelayTicks", 0, 0, 2400);
        FADE_IN_TICKS = b.comment("Fade-in at the very start of a horde only (20 ticks = 1 second, 0 = none). It is not used between songs or loops.")
                .defineInRange("fadeInTicks", 0, 0, 1200);
        FADE_OUT_TICKS = b.comment("Fade-out when the horde event ends (20 ticks = 1 second, 0 = stop instantly)")
                .defineInRange("fadeOutTicks", 100, 0, 1200);
        GAP_TICKS = b.comment("Silence between songs and between loops (20 ticks = 1 second, 0 = none). With a single song this is the pause between two loops.")
                .defineInRange("gapBetweenSongsTicks", 0, 0, 2400);
        CONTINUE_QUEUE = b.comment("With several songs: false = every horde starts at song 1; true = continue with the next song after the last one played")
                .define("continueQueueAcrossHordes", false);
        b.pop();
        SPEC = b.build();
    }

    private ClientConfig() {}

    public static List<Double> sortedDistances() {
        List<Double> out = new ArrayList<>();
        for (Number n : DISTANCES.get()) {
            double d = n.doubleValue();
            if (d > 0) out.add(d);
        }
        Collections.sort(out);
        return out;
    }
}
