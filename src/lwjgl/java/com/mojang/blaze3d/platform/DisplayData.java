package com.mojang.blaze3d.platform;

/**
 * Describes the window geometry that the game requests from the platform layer
 * before the native window exists. Populated from the command line by
 * {@code net.minecraft.client.main.Main} and consumed by {@link Window}.
 */
public final class DisplayData {
    /** The preferred 16:9-ish windowed width, or {@code -1} for the default. */
    public final int width;
    /** The preferred windowed height, or {@code -1} for the default. */
    public final int height;
    /** The fullscreen width recorded in the options, or {@code -1} when unknown. */
    public final int fullscreenWidth;
    /** The fullscreen height recorded in the options, or {@code -1} when unknown. */
    public final int fullscreenHeight;
    /** Whether the game should start in fullscreen mode. */
    public final boolean isFullscreen;

    public DisplayData(int width, int height, int fullscreenWidth, int fullscreenHeight, boolean isFullscreen) {
        this.width = width;
        this.height = height;
        this.fullscreenWidth = fullscreenWidth;
        this.fullscreenHeight = fullscreenHeight;
        this.isFullscreen = isFullscreen;
    }
}
