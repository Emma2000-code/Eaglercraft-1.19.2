package org.lwjgl.system;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Browser stand-in for LWJGL's {@code MemoryUtil}. There are no native
 * addresses in the browser build, so the "address" variants allocate a Java
 * buffer of the requested size and the free variants are no-ops.
 */
public final class MemoryUtil {

	public static final long NULL = 0L;

	private MemoryUtil() {
	}

	public static ByteBuffer memAlloc(int size) {
		return ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
	}

	public static IntBuffer memAllocInt(int size) {
		return memAlloc(size << 2).asIntBuffer();
	}

	public static FloatBuffer memAllocFloat(int size) {
		return memAlloc(size << 2).asFloatBuffer();
	}

	public static void memFree(Buffer buffer) {
	}

	public static long memAddress(Buffer buffer) {
		return 0L;
	}

	public static ByteBuffer memByteBuffer(long address, int size) {
		return ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
	}

	public static IntBuffer memIntBuffer(long address, int size) {
		return memByteBuffer(address, size << 2).asIntBuffer();
	}

	public static FloatBuffer memFloatBuffer(long address, int size) {
		return memByteBuffer(address, size << 2).asFloatBuffer();
	}

	public static String memUTF8(ByteBuffer buffer) {
		if (buffer == null) {
			return null;
		}
		ByteBuffer duplicate = buffer.duplicate();
		byte[] bytes = new byte[duplicate.remaining()];
		duplicate.get(bytes);
		return new String(bytes, StandardCharsets.UTF_8);
	}

	public static String memUTF8(long address) {
		return "";
	}

	public static ByteBuffer memUTF8(CharSequence value) {
		byte[] bytes = value.toString().getBytes(StandardCharsets.UTF_8);
		ByteBuffer buffer = memAlloc(bytes.length + 1);
		buffer.put(bytes);
		buffer.put((byte) 0);
		buffer.flip();
		return buffer;
	}

	public static void memPutByte(long address, byte value) {
	}

	public static byte memGetByte(long address) {
		return 0;
	}
}
