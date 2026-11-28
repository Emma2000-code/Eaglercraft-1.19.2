package com.mojang.blaze3d.platform;

import java.nio.ByteBuffer;
import org.lwjgl.opengles.GLES20;
import org.lwjgl.system.MemoryUtil;

/**
 * Thin helpers around the OpenGL driver and the host machine used by the debug
 * overlay, the GPU warning list and the screenshot code. All of the strings are
 * taken straight from the driver via {@code glGetString}.
 */
public class GlUtil {
    /**
     * Allocates an off-heap buffer that can be handed directly to
     * {@code glReadPixels}. Callers must release it with {@link #freeMemory}.
     */
    public static ByteBuffer allocateMemory(int size) {
        return MemoryUtil.memAlloc(size);
    }

    /** Releases a buffer previously returned by {@link #allocateMemory}. */
    public static void freeMemory(ByteBuffer buffer) {
        MemoryUtil.memFree(buffer);
    }

    /** @return the driver vendor, e.g. {@code "NVIDIA Corporation"}. */
    public static String getVendor() {
        return GLES20.glGetString(GLES20.GL_VENDOR);
    }

    /** @return the renderer name, e.g. {@code "GeForce RTX 3060/PCIe/SSE2"}. */
    public static String getRenderer() {
        return GLES20.glGetString(GLES20.GL_RENDERER);
    }

    /** @return the OpenGL version string, e.g. {@code "4.6.0 NVIDIA 512.15"}. */
    public static String getOpenGLVersion() {
        return GLES20.glGetString(GLES20.GL_VERSION);
    }

    /**
     * @return a human readable CPU description assembled from the JVM system
     *         properties, matching the line shown in the F3 overlay.
     */
    public static String getCpuInfo() {
        String processor = System.getProperty("os.arch");
        String count = Integer.toString(Runtime.getRuntime().availableProcessors());
        return count + "x " + (processor == null ? "Unknown" : processor);
    }
}
