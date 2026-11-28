package com.mojang.blaze3d.audio;

import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import org.lwjgl.openal.AL10;
import org.lwjgl.system.MemoryUtil;

/** OpenAL buffer containing decoded PCM audio. */
public final class SoundBuffer {
    private final int bufferId;
    private final AudioFormat format;

    public SoundBuffer(ByteBuffer pcm, AudioFormat format) {
        this.format = format;
        this.bufferId = AL10.alGenBuffers();
        ByteBuffer direct = MemoryUtil.memAlloc(pcm.remaining());
        try {
            direct.put(pcm.duplicate()).flip();
            AL10.alBufferData(this.bufferId, getAlFormat(format), direct, (int)format.getSampleRate());
        } finally {
            MemoryUtil.memFree(direct);
        }
    }

    public int getBufferId() { return this.bufferId; }
    public AudioFormat getFormat() { return this.format; }

    public void discardAlBuffer() {
        if (this.bufferId != 0) AL10.alDeleteBuffers(this.bufferId);
    }

    static int getAlFormat(AudioFormat format) {
        int channels = format.getChannels();
        int bits = format.getSampleSizeInBits();
        if (channels == 1 && bits == 8) return AL10.AL_FORMAT_MONO8;
        if (channels == 1 && bits == 16) return AL10.AL_FORMAT_MONO16;
        if (channels == 2 && bits == 8) return AL10.AL_FORMAT_STEREO8;
        if (channels == 2 && bits == 16) return AL10.AL_FORMAT_STEREO16;
        throw new IllegalArgumentException("Unsupported OpenAL audio format: " + format);
    }
}
