package org.lwjgl.openal;

/**
 * Browser-side replacement for LWJGL's {@code org.lwjgl.openal.ALC} entry
 * point. The browser client does not use a native OpenAL library; the shim
 * only has to satisfy the 1.19.2 sound engine's device/context bookkeeping so
 * that sound classes can be initialised without a native backend.
 */
public class ALC {

    private ALC() {
    }

    public static ALCCapabilities createCapabilities(long device) {
        return new ALCCapabilities();
    }

    public static boolean isCreated() {
        return true;
    }

    public static void destroy() {
    }

}
