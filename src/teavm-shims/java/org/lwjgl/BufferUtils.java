package org.lwjgl;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/**
 * Browser replacement for LWJGL's {@code BufferUtils}. Direct buffers are
 * emulated by TeaVM's NIO implementation, so plain buffer allocation is enough.
 */
public final class BufferUtils {

	private BufferUtils() {
	}

	public static ByteBuffer createByteBuffer(int size) {
		return ByteBuffer.allocateDirect(size);
	}

	public static IntBuffer createIntBuffer(int size) {
		return createByteBuffer(size << 2).asIntBuffer();
	}

	public static FloatBuffer createFloatBuffer(int size) {
		return createByteBuffer(size << 2).asFloatBuffer();
	}
}
