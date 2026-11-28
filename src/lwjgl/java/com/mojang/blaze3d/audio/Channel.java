package com.mojang.blaze3d.audio;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;

/** One positional OpenAL source managed by the sound-engine executor. */
public final class Channel {
    private static final int STREAM_BUFFER_COUNT = 4;
    private final int source;
    private final Queue<Integer> streamBuffers = new ArrayDeque<>();
    private AudioStream stream;
    private boolean streamEnded;

    Channel(int source) {
        this.source = source;
    }

    public void play() { AL10.alSourcePlay(this.source); }
    public void stop() { AL10.alSourceStop(this.source); }
    public void pause() { AL10.alSourcePause(this.source); }
    public void unpause() { AL10.alSourcePlay(this.source); }
    public void setPitch(float pitch) { AL10.alSourcef(this.source, AL10.AL_PITCH, pitch); }
    public void setVolume(float volume) { AL10.alSourcef(this.source, AL10.AL_GAIN, volume); }
    public void setLooping(boolean looping) { AL10.alSourcei(this.source, AL10.AL_LOOPING, looping ? AL10.AL_TRUE : AL10.AL_FALSE); }
    public void setRelative(boolean relative) { AL10.alSourcei(this.source, AL10.AL_SOURCE_RELATIVE, relative ? AL10.AL_TRUE : AL10.AL_FALSE); }

    public void setSelfPosition(Vec3 position) {
        AL10.alSource3f(this.source, AL10.AL_POSITION, (float)position.x, (float)position.y, (float)position.z);
    }

    public void linearAttenuation(float maxDistance) {
        AL10.alSourcef(this.source, AL10.AL_REFERENCE_DISTANCE, 1.0F);
        AL10.alSourcef(this.source, AL10.AL_MAX_DISTANCE, maxDistance);
        AL10.alSourcef(this.source, AL10.AL_ROLLOFF_FACTOR, 1.0F);
        AL10.alDistanceModel(AL11.AL_LINEAR_DISTANCE_CLAMPED);
    }

    public void disableAttenuation() {
        AL10.alSourcef(this.source, AL10.AL_ROLLOFF_FACTOR, 0.0F);
    }

    public void attachStaticBuffer(SoundBuffer buffer) {
        this.clearStream();
        AL10.alSourcei(this.source, AL10.AL_BUFFER, buffer.getBufferId());
    }

    public void attachBufferStream(AudioStream stream) {
        this.clearStream();
        AL10.alSourcei(this.source, AL10.AL_BUFFER, 0);
        this.stream = stream;
        this.streamEnded = false;
        for (int i = 0; i < STREAM_BUFFER_COUNT; ++i) {
            int buffer = AL10.alGenBuffers();
            this.streamBuffers.add(buffer);
            if (!this.fillBuffer(buffer)) {
                this.streamBuffers.remove(buffer);
                AL10.alDeleteBuffers(buffer);
                break;
            }
        }
    }

    public void updateStream() {
        if (this.stream == null) return;
        int processed = AL10.alGetSourcei(this.source, AL10.AL_BUFFERS_PROCESSED);
        while (processed-- > 0) {
            int buffer = AL10.alSourceUnqueueBuffers(this.source);
            if (!this.fillBuffer(buffer)) {
                AL10.alDeleteBuffers(buffer);
                this.streamBuffers.remove(buffer);
            }
        }
        if (this.streamEnded && this.streamBuffers.isEmpty()) {
            this.closeStream();
        } else if (!this.streamBuffers.isEmpty()
                && AL10.alGetSourcei(this.source, AL10.AL_SOURCE_STATE) != AL10.AL_PLAYING) {
            AL10.alSourcePlay(this.source);
        }
    }

    private boolean fillBuffer(int buffer) {
        if (this.stream == null || this.streamEnded) return false;
        try {
            ByteBuffer data = this.stream.read(16384);
            if (data == null || !data.hasRemaining()) {
                this.streamEnded = true;
                return false;
            }
            ByteBuffer direct = ByteBuffer.allocateDirect(data.remaining());
            direct.put(data).flip();
            AL10.alBufferData(buffer, SoundBuffer.getAlFormat(this.stream.getFormat()), direct,
                    (int)this.stream.getFormat().getSampleRate());
            AL10.alSourceQueueBuffers(this.source, buffer);
            return true;
        } catch (IOException exception) {
            this.streamEnded = true;
            this.closeStream();
            return false;
        }
    }

    public boolean stopped() {
        return this.stream == null
                ? AL10.alGetSourcei(this.source, AL10.AL_SOURCE_STATE) == AL10.AL_STOPPED
                : this.streamEnded && this.streamBuffers.isEmpty();
    }

    void destroy() {
        AL10.alSourceStop(this.source);
        this.clearStream();
        AL10.alSourcei(this.source, AL10.AL_BUFFER, 0);
        AL10.alDeleteSources(this.source);
    }

    private void clearStream() {
        if (!this.streamBuffers.isEmpty()) {
            AL10.alSourceStop(this.source);
            int queued = AL10.alGetSourcei(this.source, AL10.AL_BUFFERS_QUEUED);
            while (queued-- > 0) AL10.alSourceUnqueueBuffers(this.source);
            for (int buffer : this.streamBuffers) AL10.alDeleteBuffers(buffer);
            this.streamBuffers.clear();
        }
        this.closeStream();
    }

    private void closeStream() {
        if (this.stream != null) {
            try { this.stream.close(); } catch (IOException ignored) { }
            this.stream = null;
        }
    }
}
