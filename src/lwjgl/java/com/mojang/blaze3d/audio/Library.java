package com.mojang.blaze3d.audio;

import java.util.Collections;
import java.util.List;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCCapabilities;

/** Owns the desktop OpenAL device/context and allocates sound sources. */
public final class Library {
    public enum Pool { STATIC, STREAMING }

    private final Listener listener = new Listener();
    private long device;
    private long context;
    private String deviceName;
    private int activeChannels;

    public Listener getListener() { return this.listener; }

    public void init(String requestedDevice, boolean directionalAudio) {
        this.device = ALC10.alcOpenDevice(requestedDevice);
        if (this.device == 0L) throw new IllegalStateException("Could not open OpenAL device: " + requestedDevice);
        ALCCapabilities deviceCapabilities = ALC.createCapabilities(this.device);
        // alcCreateContext expects either a null attribute list or a list that
        // is terminated by a 0 entry; an empty array trips LWJGL's NUL-safety
        // check and fails with "Number of remaining elements is 0". Passing
        // null requests a context with the default attributes.
        this.context = ALC10.alcCreateContext(this.device, (int[])null);
        if (this.context == 0L || !ALC10.alcMakeContextCurrent(this.context)) {
            this.cleanup();
            throw new IllegalStateException("Could not create or activate OpenAL context");
        }
        AL.createCapabilities(deviceCapabilities);
        this.deviceName = ALC10.alcGetString(this.device, ALC10.ALC_DEVICE_SPECIFIER);
        this.activeChannels = 0;
    }

    public void cleanup() {
        ALC10.alcMakeContextCurrent(0L);
        if (this.context != 0L) ALC10.alcDestroyContext(this.context);
        if (this.device != 0L) ALC10.alcCloseDevice(this.device);
        this.context = 0L;
        this.device = 0L;
        this.activeChannels = 0;
    }

    public Channel acquireChannel(Pool pool) {
        if (this.context == 0L || this.activeChannels >= 255) return null;
        int source = org.lwjgl.openal.AL10.alGenSources();
        if (source == 0) return null;
        ++this.activeChannels;
        return new Channel(source);
    }

    public void releaseChannel(Channel channel) {
        if (channel != null) {
            channel.destroy();
            if (this.activeChannels > 0) --this.activeChannels;
        }
    }

    public boolean isCurrentDeviceDisconnected() { return false; }
    public boolean hasDefaultDeviceChanged() { return false; }
    public String getCurrentDeviceName() { return this.deviceName == null ? "" : this.deviceName; }
    public List<String> getAvailableSoundDevices() {
        String defaultDevice = ALC10.alcGetString(0L, ALC10.ALC_DEFAULT_DEVICE_SPECIFIER);
        return defaultDevice == null ? Collections.emptyList() : Collections.singletonList(defaultDevice);
    }
    public String getDebugString() { return "OpenAL: " + (this.deviceName == null ? "unavailable" : this.deviceName); }
}
