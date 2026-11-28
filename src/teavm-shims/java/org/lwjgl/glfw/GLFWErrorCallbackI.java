package org.lwjgl.glfw;

/** GLFW error callback entry point. */
@FunctionalInterface
public interface GLFWErrorCallbackI {
	void invoke(int error, long description);
}
