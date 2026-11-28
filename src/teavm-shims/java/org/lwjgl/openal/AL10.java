package org.lwjgl.openal;

/**
 * Browser-side replacement for LWJGL's {@code org.lwjgl.openal.AL10} constants
 * and functions. The shim keeps the same API surface as the subset used by the
 * 1.19.2 sound engine but does not produce audible output, so all calls are
 * cheap no-ops that still return valid, non-zero object handles.
 */
public class AL10 {

    private AL10() {
    }

    // Object state.
    public static final int AL_SOURCE_STATE = 0x1010;
    public static final int AL_PLAYING = 0x1012;
    public static final int AL_PAUSED = 0x1013;
    public static final int AL_STOPPED = 0x1014;
    public static final int AL_INITIAL = 0x1011;

    // Source properties.
    public static final int AL_SOURCE_RELATIVE = 0x0202;
    public static final int AL_PITCH = 0x1003;
    public static final int AL_GAIN = 0x100A;
    public static final int AL_POSITION = 0x1004;
    public static final int AL_DIRECTION = 0x1005;
    public static final int AL_VELOCITY = 0x1006;
    public static final int AL_LOOPING = 0x1007;
    public static final int AL_BUFFER = 0x1009;
    public static final int AL_REFERENCE_DISTANCE = 0x1020;
    public static final int AL_ROLLOFF_FACTOR = 0x1021;
    public static final int AL_MAX_DISTANCE = 0x1023;

    // Listener properties.
    public static final int AL_ORIENTATION = 0x100F;

    // Queued buffers.
    public static final int AL_BUFFERS_QUEUED = 0x1015;
    public static final int AL_BUFFERS_PROCESSED = 0x1016;

    // Buffer formats.
    public static final int AL_FORMAT_MONO8 = 0x1100;
    public static final int AL_FORMAT_MONO16 = 0x1101;
    public static final int AL_FORMAT_STEREO8 = 0x1102;
    public static final int AL_FORMAT_STEREO16 = 0x1103;

    // Boolean values.
    public static final int AL_TRUE = 1;
    public static final int AL_FALSE = 0;

    // Errors.
    public static final int AL_NO_ERROR = 0;

    private static int nextSource = 1;
    private static int nextBuffer = 1;

    public static int alGetError() {
        return AL_NO_ERROR;
    }

    public static int alGenSources() {
        return AL10.nextSource++;
    }

    public static void alDeleteSources(int source) {
    }

    public static void alSourcePlay(int source) {
    }

    public static void alSourcePause(int source) {
    }

    public static void alSourceStop(int source) {
    }

    public static void alSourceRewind(int source) {
    }

    public static void alSourcef(int source, int param, float value) {
    }

    public static void alSource3f(int source, int param, float value1, float value2, float value3) {
    }

    public static void alSourcei(int source, int param, int value) {
    }

    public static int alGetSourcei(int source, int param) {
        if (param == AL_SOURCE_STATE) {
            return AL_STOPPED;
        }
        return 0;
    }

    public static int alGenBuffers() {
        return AL10.nextBuffer++;
    }

    public static void alDeleteBuffers(int buffer) {
    }

    public static void alBufferData(int buffer, int format, java.nio.ByteBuffer data, int frequency) {
    }

    public static int alSourceUnqueueBuffers(int source) {
        return AL10.nextBuffer++;
    }

    public static void alSourceQueueBuffers(int source, int buffer) {
    }

    public static void alListenerf(int param, float value) {
    }

    public static void alListener3f(int param, float value1, float value2, float value3) {
    }

    public static void alListenerfv(int param, float[] values) {
    }

    public static void alListenerfv(int param, java.nio.FloatBuffer values) {
    }

    public static void alDistanceModel(int distanceModel) {
    }

}
