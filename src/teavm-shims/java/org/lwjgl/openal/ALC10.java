package org.lwjgl.openal;

/**
 * Browser-side replacement for LWJGL's ALC10 device/context functions. The
 * browser client hands out stable fake handles so the 1.19.2 sound engine can
 * initialise and tear itself down without a native OpenAL library present.
 */
public class ALC10 {

    private ALC10() {
    }

    public static final int ALC_DEFAULT_DEVICE_SPECIFIER = 0x1004;
    public static final int ALC_DEVICE_SPECIFIER = 0x1005;

    private static final long FAKE_DEVICE = 1L;
    private static final long FAKE_CONTEXT = 2L;

    private static long currentContext = 0L;

    public static long alcOpenDevice(String deviceName) {
        return FAKE_DEVICE;
    }

    public static boolean alcCloseDevice(long device) {
        return true;
    }

    public static long alcCreateContext(long device, int[] attributes) {
        return FAKE_CONTEXT;
    }

    public static boolean alcMakeContextCurrent(long context) {
        ALC10.currentContext = context;
        return true;
    }

    public static long alcGetCurrentContext() {
        return ALC10.currentContext;
    }

    public static void alcDestroyContext(long context) {
        if (ALC10.currentContext == context) {
            ALC10.currentContext = 0L;
        }
    }

    public static String alcGetString(long device, int param) {
        if (param == ALC_DEFAULT_DEVICE_SPECIFIER || param == ALC_DEVICE_SPECIFIER) {
            return "Browser Audio";
        }
        return null;
    }

    public static int alcGetError(long device) {
        return 0;
    }

}
