package org.lwjgl.system;

import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

import org.lwjgl.PointerBuffer;

/**
 * Very small emulation of LWJGL's stack allocator. Each push records the buffers
 * allocated while the frame is active and discards them on close, which is all
 * the 1.19.2 code relies on.
 */
public class MemoryStack implements AutoCloseable {

	private static final MemoryStack ROOT = new MemoryStack();

	private final Deque<Object> allocations = new ArrayDeque<>();
	private final int[] ints = new int[16];
	private int intTop;

	private MemoryStack() {
	}

	public static MemoryStack stackPush() {
		return new MemoryStack();
	}

	public static MemoryStack stackGet() {
		return ROOT;
	}

	public ByteBuffer malloc(int size) {
		ByteBuffer buffer = MemoryUtil.memAlloc(size);
		allocations.push(buffer);
		return buffer;
	}

	public ByteBuffer calloc(int size) {
		return malloc(size);
	}

	public IntBuffer mallocInt(int size) {
		IntBuffer buffer = MemoryUtil.memAllocInt(size);
		allocations.push(buffer);
		return buffer;
	}

	public FloatBuffer mallocFloat(int size) {
		FloatBuffer buffer = MemoryUtil.memAllocFloat(size);
		allocations.push(buffer);
		return buffer;
	}

	public DoubleBuffer mallocDouble(int size) {
		DoubleBuffer buffer = MemoryUtil.memAlloc(size << 3).asDoubleBuffer();
		allocations.push(buffer);
		return buffer;
	}

	public PointerBuffer mallocPointer(int size) {
		PointerBuffer buffer = PointerBuffer.allocateDirect(size);
		allocations.push(buffer);
		return buffer;
	}

	public long getAddress() {
		return 0L;
	}

	public MemoryStack push() {
		return this;
	}

	public void pop() {
	}

	public int popInt() {
		return intTop > 0 ? ints[--intTop] : 0;
	}

	public int topInt() {
		return intTop > 0 ? ints[intTop - 1] : 0;
	}

	public MemoryStack pushInt(int value) {
		if (intTop == ints.length) {
			throw new IllegalStateException("Integer stack overflow");
		}
		ints[intTop++] = value;
		return this;
	}

	@Override
	public void close() {
		allocations.clear();
	}
}
