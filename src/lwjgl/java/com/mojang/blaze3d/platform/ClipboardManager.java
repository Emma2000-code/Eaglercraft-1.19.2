package com.mojang.blaze3d.platform;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;

/**
 * Reads and writes the system clipboard through GLFW. {@code KeyboardHandler}
 * owns one instance and passes the native window handle on each call because the
 * clipboard is per-window on some platforms.
 */
public class ClipboardManager {
    private String clipboard = "";

    /**
     * @param window the native GLFW window handle.
     * @param errorCallback invoked with the GLFW error code and description when
     *                      the clipboard is unavailable.
     * @return the current clipboard contents, or the empty string.
     */
    public String getClipboard(long window, GLFWErrorCallbackI errorCallback) {
        String value = GLFW.glfwGetClipboardString(window);
        if (value != null) {
            this.clipboard = value;
        }
        return this.clipboard;
    }

    /**
     * Replaces the clipboard contents.
     *
     * @param window the native GLFW window handle.
     * @param value  the text to place on the clipboard.
     */
    public void setClipboard(long window, String value) {
        this.clipboard = value;
        GLFW.glfwSetClipboardString(window, value);
    }

    /** @return the last value read from or written to the clipboard. */
    public String getClipboard() {
        return this.clipboard;
    }
}
