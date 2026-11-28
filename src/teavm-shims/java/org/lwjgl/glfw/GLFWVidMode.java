package org.lwjgl.glfw;

/** Browser stand-in for GLFW's video mode description. */
public class GLFWVidMode {

	private final int width;
	private final int height;
	private final int redBits;
	private final int greenBits;
	private final int blueBits;
	private final int refreshRate;

	public GLFWVidMode(int width, int height, int redBits, int greenBits, int blueBits, int refreshRate) {
		this.width = width;
		this.height = height;
		this.redBits = redBits;
		this.greenBits = greenBits;
		this.blueBits = blueBits;
		this.refreshRate = refreshRate;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public int redBits() {
		return redBits;
	}

	public int greenBits() {
		return greenBits;
	}

	public int blueBits() {
		return blueBits;
	}

	public int refreshRate() {
		return refreshRate;
	}

	/** Array of video modes, matching the layout of LWJGL's struct buffer. */
	public static class Buffer {

		private final GLFWVidMode[] modes;
		private int position;

		public Buffer(GLFWVidMode[] modes) {
			this.modes = modes == null ? new GLFWVidMode[0] : modes;
		}

		public int capacity() {
			return modes.length;
		}

		public int limit() {
			return modes.length;
		}

		public int position() {
			return position;
		}

		public Buffer position(int position) {
			this.position = position;
			return this;
		}

		public GLFWVidMode get() {
			return modes[position];
		}

		public GLFWVidMode get(int index) {
			return modes[index];
		}

		public void free() {
		}
	}
}
