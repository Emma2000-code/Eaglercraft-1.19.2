package org.lwjgl.glfw;

/** Helper used by {@code MouseHandler} to decode dropped file names. */
public final class GLFWDropCallback {

	private GLFWDropCallback() {
	}

	public static String getName(long names, int index) {
		return "";
	}
}
