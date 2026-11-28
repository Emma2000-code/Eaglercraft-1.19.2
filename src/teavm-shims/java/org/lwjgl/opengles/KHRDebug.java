package org.lwjgl.opengles;

/** KHR_debug entry points. Debug output is not enabled in the browser build. */
public class KHRDebug {

	public static final int GL_DEBUG_OUTPUT_KHR = 0x92E0;
	public static final int GL_DEBUG_OUTPUT_SYNCHRONOUS_KHR = 0x8242;
	public static final int GL_DEBUG_SEVERITY_HIGH_KHR = 0x9146;
	public static final int GL_DEBUG_SEVERITY_MEDIUM_KHR = 0x9147;
	public static final int GL_DEBUG_SEVERITY_LOW_KHR = 0x9148;
	public static final int GL_DEBUG_SEVERITY_NOTIFICATION_KHR = 0x826B;

	public static void glDebugMessageCallbackKHR(GLDebugMessageCallbackI callback, long userParam) {
	}

	public static void nglDebugMessageControlKHR(int source, int type, int severity, int count, long ids,
			boolean enabled) {
	}

	public static void glDebugMessageControlKHR(int source, int type, int severity, int count, long ids,
			boolean enabled) {
	}

	public static void glDebugMessageInsertKHR(int source, int type, int id, int severity, CharSequence message) {
	}
}
