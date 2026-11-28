package org.lwjgl.glfw;

import java.nio.DoubleBuffer;

import org.lwjgl.PointerBuffer;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformInput;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;

/**
 * Browser replacement for the GLFW bindings used by the 1.19.2 window layer.
 * The browser platform owns the real canvas and input queue, so the functions
 * delegate to {@link PlatformInput} and {@link PlatformRuntime} and keep the
 * handful of callbacks the game registers.
 */
public final class GLFW {

	public static final int GLFW_TRUE = 1;
	public static final int GLFW_FALSE = 0;

	public static final int GLFW_VISIBLE = 0x00020004;
	public static final int GLFW_RESIZABLE = 0x00020003;
	public static final int GLFW_CONTEXT_CREATION_API = 0x0002200B;
	public static final int GLFW_CLIENT_API = 0x00022001;
	public static final int GLFW_CENTER_CURSOR = 0x00020005;
	public static final int GLFW_CONTEXT_VERSION_MAJOR = 0x00022002;
	public static final int GLFW_CONTEXT_VERSION_MINOR = 0x00022003;
	public static final int GLFW_EGL_CONTEXT_API = 0x00036002;
	public static final int GLFW_NATIVE_CONTEXT_API = 0x00036001;
	public static final int GLFW_OPENGL_API = 0x00030001;
	public static final int GLFW_OPENGL_ES_API = 0x00030002;
	public static final int GLFW_CURSOR = 0x00033001;
	public static final int GLFW_CURSOR_DISABLED = 0x00034003;
	public static final int GLFW_RAW_MOUSE_MOTION = 0x00033005;
	public static final int GLFW_DONT_CARE = -1;

	public static final int GLFW_PRESS = 1;
	public static final int GLFW_RELEASE = 0;
	public static final int GLFW_REPEAT = 2;

	public static final int GLFW_KEY_UNKNOWN = -1;
	public static final int GLFW_KEY_0 = 48;
	public static final int GLFW_KEY_9 = 57;

	/** Fake native handle of the browser canvas. */
	public static final long WINDOW_HANDLE = 1L;
	/** Fake native handle of the (single) browser monitor. */
	public static final long MONITOR_HANDLE = 1L;

	private static final long TIMER_FREQUENCY = 1_000_000_000L;

	private static GLFWErrorCallbackI errorCallback;
	private static GLFWWindowCloseCallbackI windowCloseCallback;
	private static GLFWFramebufferSizeCallbackI framebufferSizeCallback;
	private static GLFWWindowSizeCallbackI windowSizeCallback;
	private static GLFWWindowFocusCallbackI windowFocusCallback;
	private static GLFWCursorEnterCallbackI cursorEnterCallback;

	private GLFW() {
	}

	// ------------------------------------------------------------- window hints

	public static void glfwDefaultWindowHints() {
	}

	public static void glfwWindowHint(int hint, int value) {
	}

	public static long glfwCreateWindow(int width, int height, CharSequence title, long monitor, long share) {
		return WINDOW_HANDLE;
	}

	public static void glfwDestroyWindow(long window) {
	}

	public static void glfwSetWindowTitle(long window, CharSequence title) {
	}

	public static void glfwSetWindowPos(long window, int x, int y) {
	}

	public static void glfwSetWindowSize(long window, int width, int height) {
	}

	public static void glfwSetWindowIcon(long window, GLFWImage.Buffer images) {
	}

	public static void glfwSetWindowMonitor(long window, long monitor, int xpos, int ypos, int width, int height,
			int refreshRate) {
		PlatformInput.toggleFullscreen();
	}

	public static void glfwGetWindowSize(long window, int[] width, int[] height) {
		if (width != null && width.length > 0) {
			width[0] = PlatformInput.getWindowWidth();
		}
		if (height != null && height.length > 0) {
			height[0] = PlatformInput.getWindowHeight();
		}
	}

	public static void glfwGetFramebufferSize(long window, int[] width, int[] height) {
		glfwGetWindowSize(window, width, height);
	}

	public static void glfwMakeContextCurrent(long window) {
	}

	public static void glfwSwapInterval(int interval) {
		PlatformInput.setVSync(interval != 0);
	}

	public static boolean glfwRawMouseMotionSupported() {
		return false;
	}

	public static void glfwSetInputMode(long window, int mode, int value) {
		if (mode == GLFW_CURSOR) {
			PlatformInput.mouseSetGrabbed(value == GLFW_CURSOR_DISABLED);
		}
	}

	public static void glfwGetCursorPos(long window, DoubleBuffer xpos, DoubleBuffer ypos) {
		if (xpos != null && xpos.capacity() > 0) {
			xpos.put(0, PlatformInput.mouseGetX());
		}
		if (ypos != null && ypos.capacity() > 0) {
			ypos.put(0, PlatformInput.mouseGetY());
		}
	}

	public static void glfwSetCursorPos(long window, double xpos, double ypos) {
		PlatformInput.mouseSetCursorPosition((int) xpos, (int) ypos);
	}

	public static boolean glfwWindowShouldClose(long window) {
		return PlatformInput.isCloseRequested();
	}

	public static void glfwPollEvents() {
		PlatformRuntime.pollEvents();
	}

	public static void glfwSwapBuffers(long window) {
		PlatformRuntime.swapBuffers();
	}

	public static long glfwGetTimerValue() {
		return System.nanoTime();
	}

	public static long glfwGetTimerFrequency() {
		return TIMER_FREQUENCY;
	}

	public static int glfwGetKey(long window, int key) {
		return 0;
	}

	public static String glfwGetKeyName(int key, int scancode) {
		return null;
	}

	public static String glfwGetClipboardString(long window) {
		return PlatformRuntime.getClipboardString();
	}

	public static void glfwSetClipboardString(long window, CharSequence value) {
		PlatformRuntime.setClipboardString(value == null ? "" : value.toString());
	}

	// ---------------------------------------------------------- monitor queries

	public static PointerBuffer glfwGetMonitors() {
		PointerBuffer buffer = new PointerBuffer(1);
		buffer.put(0, MONITOR_HANDLE);
		return buffer;
	}

	public static GLFWVidMode glfwGetVideoMode(long monitor) {
		return new GLFWVidMode(Math.max(1, PlatformInput.getWindowWidth()), Math.max(1, PlatformInput.getWindowHeight()),
				8, 8, 8, 60);
	}

	public static GLFWVidMode.Buffer glfwGetVideoModes(long monitor) {
		return new GLFWVidMode.Buffer(new GLFWVidMode[] { glfwGetVideoMode(monitor) });
	}

	public static void glfwGetMonitorPos(long monitor, int[] xpos, int[] ypos) {
		if (xpos != null && xpos.length > 0) {
			xpos[0] = 0;
		}
		if (ypos != null && ypos.length > 0) {
			ypos[0] = 0;
		}
	}

	// --------------------------------------------------------------- callbacks

	public static GLFWErrorCallback glfwSetErrorCallback(GLFWErrorCallbackI callback) {
		errorCallback = callback;
		return new GLFWErrorCallback(callback);
	}

	public static GLFWWindowCloseCallbackI glfwSetWindowCloseCallback(long window, GLFWWindowCloseCallbackI callback) {
		windowCloseCallback = callback;
		return callback;
	}

	public static GLFWFramebufferSizeCallbackI glfwSetFramebufferSizeCallback(long window,
			GLFWFramebufferSizeCallbackI callback) {
		framebufferSizeCallback = callback;
		return callback;
	}

	public static GLFWWindowSizeCallbackI glfwSetWindowSizeCallback(long window, GLFWWindowSizeCallbackI callback) {
		windowSizeCallback = callback;
		return callback;
	}

	public static GLFWWindowFocusCallbackI glfwSetWindowFocusCallback(long window, GLFWWindowFocusCallbackI callback) {
		windowFocusCallback = callback;
		return callback;
	}

	public static GLFWCursorEnterCallbackI glfwSetCursorEnterCallback(long window, GLFWCursorEnterCallbackI callback) {
		cursorEnterCallback = callback;
		return callback;
	}

	public static void glfwSetKeyCallback(long window, GLFWKeyCallbackI callback) {
	}

	public static void glfwSetCharModsCallback(long window, GLFWCharModsCallbackI callback) {
	}

	public static void glfwSetCursorPosCallback(long window, GLFWCursorPosCallbackI callback) {
	}

	public static void glfwSetMouseButtonCallback(long window, GLFWMouseButtonCallbackI callback) {
	}

	public static void glfwSetScrollCallback(long window, GLFWScrollCallbackI callback) {
	}

	public static void glfwSetDropCallback(long window, GLFWDropCallbackI callback) {
	}

	// ------------------------------------------------------- platform dispatch

	public static void fireFramebufferSize(int width, int height) {
		if (framebufferSizeCallback != null) {
			framebufferSizeCallback.invoke(WINDOW_HANDLE, width, height);
		}
	}

	public static void fireWindowSize(int width, int height) {
		if (windowSizeCallback != null) {
			windowSizeCallback.invoke(WINDOW_HANDLE, width, height);
		}
	}

	public static void fireWindowFocus(boolean focused) {
		if (windowFocusCallback != null) {
			windowFocusCallback.invoke(WINDOW_HANDLE, focused);
		}
	}

	public static void fireCursorEnter(boolean entered) {
		if (cursorEnterCallback != null) {
			cursorEnterCallback.invoke(WINDOW_HANDLE, entered);
		}
	}

	public static void fireWindowClose() {
		if (windowCloseCallback != null) {
			windowCloseCallback.invoke(WINDOW_HANDLE);
		}
	}

	public static void fireError(int error, String description) {
		if (errorCallback != null) {
			errorCallback.invoke(error, description == null ? 0L : 1L);
		}
	}
}
