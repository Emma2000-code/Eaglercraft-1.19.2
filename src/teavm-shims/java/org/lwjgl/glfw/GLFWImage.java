package org.lwjgl.glfw;

import java.nio.ByteBuffer;

/** Browser stand-in for GLFW's window icon structure. */
public class GLFWImage {

	int width;
	int height;
	ByteBuffer pixels;

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public ByteBuffer pixels() {
		return pixels;
	}

	public GLFWImage width(int width) {
		this.width = width;
		return this;
	}

	public GLFWImage height(int height) {
		this.height = height;
		return this;
	}

	public GLFWImage pixels(ByteBuffer pixels) {
		this.pixels = pixels;
		return this;
	}

	public void free() {
	}

	public static Buffer malloc(int capacity) {
		Buffer buffer = new Buffer(capacity);
		for (int i = 0; i < capacity; ++i) {
			buffer.elements[i] = new GLFWImage();
		}
		return buffer;
	}

	/** An array of icon images, matching the layout of LWJGL's struct buffer. */
	public static class Buffer {

		private final GLFWImage[] elements;
		private int position;

		Buffer(int capacity) {
			this.elements = new GLFWImage[capacity];
		}

		public int capacity() {
			return elements.length;
		}

		public int remaining() {
			return elements.length - position;
		}

		public int position() {
			return position;
		}

		public Buffer position(int position) {
			this.position = position;
			return this;
		}

		public Buffer width(int width) {
			elements[position].width = width;
			return this;
		}

		public Buffer height(int height) {
			elements[position].height = height;
			return this;
		}

		public Buffer pixels(ByteBuffer pixels) {
			elements[position].pixels = pixels;
			return this;
		}

		/** LWJGL's struct accessor; the browser shim stores no native memory. */
		public ByteBuffer pixels(int index) {
			return index >= 0 && index < elements.length ? elements[index].pixels : null;
		}

		public GLFWImage get() {
			return elements[position];
		}

		public GLFWImage get(int index) {
			return elements[index];
		}

		public void free() {
		}
	}
}
