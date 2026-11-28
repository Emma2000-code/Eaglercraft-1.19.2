package org.lwjgl.openal;

/**
 * Browser-side replacement for LWJGL's {@code org.lwjgl.openal.AL} entry point.
 */
public class AL {

    private AL() {
    }

    public static void createCapabilities(ALCCapabilities capabilities) {
    }

    public static void createCapabilities(ALCCapabilities capabilities, boolean force) {
    }

    public static boolean isCreated() {
        return true;
    }

    public static void destroy() {
    }

}
