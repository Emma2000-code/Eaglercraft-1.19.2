package com.mojang.blaze3d.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.glfw.GLFWVidMode.Buffer;

/**
 * Represents a physical monitor known to GLFW, together with all of the video
 * modes it advertises. The fullscreen-resolution option in the video settings
 * screen is built from the modes exposed here.
 */
public final class Monitor {
    private final long monitor;
    private List<VideoMode> videoModes = new ArrayList<>();
    private VideoMode currentMode;
    private int x;
    private int y;

    public Monitor(long monitor) {
        this.monitor = monitor;
        this.refreshVideoModes();
    }

    /**
     * Reloads the mode list from the native monitor. Called on construction and
     * whenever GLFW signals that the configuration changed.
     */
    public void refreshVideoModes() {
        this.videoModes = new ArrayList<>();
        Buffer buffer = GLFW.glfwGetVideoModes(this.monitor);
        if (buffer != null) {
            for (int i = buffer.limit() - 1; i >= 0; --i) {
                buffer.position(i);
                GLFWVidMode glfwvidmode = buffer.get();
                this.videoModes.add(new VideoMode(glfwvidmode.width(), glfwvidmode.height(),
                        glfwvidmode.redBits(), glfwvidmode.greenBits(), glfwvidmode.blueBits(),
                        glfwvidmode.refreshRate()));
            }
        }

        GLFWVidMode glfwvidmode1 = GLFW.glfwGetVideoMode(this.monitor);
        if (glfwvidmode1 != null) {
            this.currentMode = new VideoMode(glfwvidmode1.width(), glfwvidmode1.height(),
                    glfwvidmode1.redBits(), glfwvidmode1.greenBits(), glfwvidmode1.blueBits(),
                    glfwvidmode1.refreshRate());
        }

        int[] xpos = new int[1];
        int[] ypos = new int[1];
        GLFW.glfwGetMonitorPos(this.monitor, xpos, ypos);
        this.x = xpos[0];
        this.y = ypos[0];
    }

    public int getVideoModeIndex(VideoMode mode) {
        return this.videoModes.indexOf(mode);
    }

    public VideoMode getMode(int index) {
        return this.videoModes.get(index);
    }

    public int getModeCount() {
        return this.videoModes.size();
    }

    public VideoMode getCurrentMode() {
        return this.currentMode;
    }

    /** @return the monitor's virtual-screen X origin in pixels. */
    public int getX() {
        return this.x;
    }

    /** @return the monitor's virtual-screen Y origin in pixels. */
    public int getY() {
        return this.y;
    }

    public Optional<VideoMode> getPreferredVideoMode() {
        return this.videoModes.stream()
                .filter((candidate) -> candidate.getRefreshRate() == this.currentMode.getRefreshRate())
                .max((a, b) -> Integer.compare(a.getWidth() * a.getHeight(), b.getWidth() * b.getHeight()));
    }

    /** @return the native GLFW monitor handle. */
    public long getMonitor() {
        return this.monitor;
    }

    @Override
    public String toString() {
        return String.format("Monitor[%s, modes=%d, current=%s]", this.monitor, this.videoModes.size(),
                this.currentMode);
    }
}
