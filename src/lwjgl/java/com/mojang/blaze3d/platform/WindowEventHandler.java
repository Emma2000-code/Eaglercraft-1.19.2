package com.mojang.blaze3d.platform;

/**
 * Receives window lifecycle callbacks from the native platform layer.
 * {@code net.minecraft.client.Minecraft} implements this interface so that GLFW
 * events (resize, framebuffer change, exit) can be forwarded onto the game
 * thread's event loop.
 */
public interface WindowEventHandler {
    /** Called from the window thread when the backbuffer needs resizing. */
    void setWindowActive(boolean active);

    /** Called when the OS reports a framebuffer/window size change. */
    void resizeDisplay();

    /** Called when the "window close" request is received. */
    void cursorEntered();
}
