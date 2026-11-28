package com.mojang.blaze3d.platform;

import java.io.IOException;
import java.io.InputStream;

/**
 * macOS specific window helpers. The only operation Minecraft performs here is
 * replacing the application dock icon from a bundled {@code .icns} file, which
 * requires reaching through to the Cocoa application object.
 */
public class MacosUtil {
    /**
     * Loads an application icon from the supplied stream and applies it to the
     * running process. On a non-macOS host, or when the AWT toolkit is not
     * available, this is a no-op: there is no dock to update.
     */
    public static void loadIcon(InputStream icon) throws IOException {
        if (!isMacOs()) {
            return;
        }

        try {
            java.awt.Taskbar taskbar = java.awt.Taskbar.getTaskbar();
            if (taskbar.isSupported(java.awt.Taskbar.Feature.ICON_IMAGE)) {
                java.awt.Image image = javax.imageio.ImageIO.read(icon);
                if (image != null) {
                    taskbar.setIconImage(image);
                }
            }
        } catch (Throwable throwable) {
            // Headless JVMs and restricted environments cannot reach the dock.
            throw new IOException("Failed to set the macOS application icon", throwable);
        }
    }

    /** @return true when running on a macOS host. */
    public static boolean isMacOs() {
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        return os.contains("mac") || os.contains("darwin");
    }
}
