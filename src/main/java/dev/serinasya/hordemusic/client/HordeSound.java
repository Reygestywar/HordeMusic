package dev.serinasya.hordemusic.client;

import dev.serinasya.hordemusic.HordeMusic;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class HordeSound extends AbstractTickableSoundInstance {
    public final int index;
    public int age = 0;

    public static ResourceLocation idFor(int index) {
        return ResourceLocation.fromNamespaceAndPath(HordeMusic.MODID, "horde_music_" + index);
    }

    public HordeSound(int index, boolean loop, float initialGain) {
        super(SoundEvent.createVariableRangeEvent(idFor(index)), SoundSource.MUSIC, RandomSource.create());
        this.index = index;
        this.looping = loop;
        this.delay = 0;
        this.volume = initialGain;
        this.pitch = 1.0F;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;
    }

    public void setGain(float g) { this.volume = g; }

    public void finish() { this.stop(); }

    @Override
    public void tick() {}

    @Override
    public boolean canStartSilent() { return true; }
}
