package org.lwjgl;

/**
 * Minimal browser stand-in for LWJGL's {@code PointerBuffer}. Only the accessors
 * used by the 1.19.2 window/monitor code are provided; the backing store is a
 * plain {@code long[]} because there are no native pointers in the browser.
 */
public class PointerBuffer {

	private final long[] values;
	private int position;

	public PointerBuffer(int capacity) {
		this.values = new long[capacity];
	}

	private PointerBuffer(long[] values) {
		this.values = values;
	}

	public static PointerBuffer allocateDirect(int capacity) {
		return new PointerBuffer(capacity);
	}

	public int capacity() {
		return values.length;
	}

	public int limit() {
		return values.length;
	}

	public int remaining() {
		return values.length - position;
	}

	public int position() {
		return position;
	}

	public PointerBuffer position(int newPosition) {
		this.position = newPosition;
		return this;
	}

	public long get() {
		return values[position++];
	}

	public long get(int index) {
		return values[index];
	}

	public PointerBuffer put(long value) {
		values[position++] = value;
		return this;
	}

	public PointerBuffer put(int index, long value) {
		values[index] = value;
		return this;
	}

	public PointerBuffer clear() {
		position = 0;
		return this;
	}

	public void free() {
	}
}
