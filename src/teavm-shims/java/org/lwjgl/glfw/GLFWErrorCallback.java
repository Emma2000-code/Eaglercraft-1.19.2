package org.lwjgl.glfw;

import java.nio.charset.StandardCharsets;

/**
 * Browser stand-in for GLFW's error callback wrapper. The browser cannot expose
 * native error strings, so the description is stored in a Java byte array whose
 * "address" is a lookup id.
 */
public class GLFWErrorCallback {

	private final GLFWErrorCallbackI callback;

	public GLFWErrorCallback(GLFWErrorCallbackI callback) {
		this.callback = callback;
	}

	public static String getDescription(long address) {
		return address == 0L ? "" : "GLFW error " + address;
	}

	public void free() {
	}

	GLFWErrorCallbackI callback() {
		return callback;
	}

	static byte[] utf8(String value) {
		return value.getBytes(StandardCharsets.UTF_8);
	}
}
