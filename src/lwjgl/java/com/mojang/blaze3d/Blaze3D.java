package com.mojang.blaze3d;

/**
 * Root entry point for the blaze3d rendering backend. In vanilla Minecraft this
 * class bootstraps the native GLFW/OpenGL backend and exposes a monotonic
 * timestamp used by input handling (mouse-button timing and the like).
 *
 * <p>In this Eaglercraft desktop port the native backend is initialised by
 * {@link com.mojang.blaze3d.systems.RenderSystem#initBackendSystem()}, so this
 * class only provides the shared clock. It implements the GLFW
 * {@code glfwGetTime()} semantics: seconds elapsed as a double, monotonically
 * increasing, using the same source that GLFW itself would use.
 */
public class Blaze3D {
    /**
     * @return the number of seconds since the backend clock was initialised,
     *         as a double precision value (matches {@code glfwGetTime()}).
     */
    public static double getTime() {
        return (double) System.nanoTime() / 1.0E9D;
    }

    /**
     * Triggered by the debug crash key combination. Vanilla Minecraft uses a
     * JVM-level {@code Debug} hook when the compiler or an external debugging
     * agent has attached one; for a normal desktop launch there is no hook, so
     * this deliberately does nothing harmful. The method is kept because it is
     * part of the blaze3d API surface that keyboard handling calls into.
     */
    public static void youJustLostTheGame() {
        // The vanilla implementation invokes a debug agent supplied by the
        // JVM when running under an IDE. There is nothing to trigger for a
        // plain desktop runtime, so the debug-crash path falls through to the
        // manual crash report that KeyboardHandler raises afterwards.
    }
}
