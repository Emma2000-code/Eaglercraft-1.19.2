package com.mojang.blaze3d.platform;

import java.io.IOException;
import java.io.InputStream;

/**
 * Browser replacement for the macOS window helpers. There is no dock to update
 * in the browser, so icon loading is a no-op.
 */
public class MacosUtil {

    public static void loadIcon(InputStream icon) throws IOException {
    }

    /** @return true when the browser reports a macOS host. */
    public static boolean isMacOs() {
        return false;
    }
}
