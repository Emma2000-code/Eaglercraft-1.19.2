package org.lwjgl.opengles;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import net.lax1dude.eaglercraft.v1_8.internal.TeaVMGLBridge;
import net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums;

/**
 * Browser implementation of the subset of {@code GLES20} used by the 1.19.2
 * Blaze3D renderer. Constants are inherited from Eaglercraft's
 * {@link RealOpenGLEnums} table and calls are forwarded to
 * {@link TeaVMGLBridge}, which maps integer GL handles onto the object-handle
 * WebGL API in {@code PlatformOpenGL}.
 */
public class GLES20 extends RealOpenGLEnums {

	// WebGL2 / GLES3 enum values that RealOpenGLEnums does not declare.
	public static final int GL_COLOR_ATTACHMENT0 = 0x8CE0;
	public static final int GL_DEPTH_ATTACHMENT = 0x8D00;
	public static final int GL_DEPTH_COMPONENT16 = 0x81A5;
	public static final int GL_FRAMEBUFFER = 0x8D40;
	public static final int GL_FRAMEBUFFER_COMPLETE = 0x8CD5;
	public static final int GL_FUNC_ADD = 0x8006;
	public static final int GL_FUNC_REVERSE_SUBTRACT = 0x800B;
	public static final int GL_FUNC_SUBTRACT = 0x800A;
	public static final int GL_RENDERBUFFER = 0x8D41;
	public static final int GL_DEPTH_STENCIL_ATTACHMENT = 0x821A;
	public static final int GL_DEPTH24_STENCIL8 = 0x88F0;
	public static final int GL_DRAW_FRAMEBUFFER = 0x8CA9;
	public static final int GL_MAX_COLOR_ATTACHMENTS = 0x8CDF;
	public static final int GL_R8 = 0x8229;
	public static final int GL_READ_FRAMEBUFFER = 0x8CA8;

	public static void glBindFramebuffer(int target, int framebuffer) {
		TeaVMGLBridge.bindFramebuffer(target, framebuffer);
	}

	public static void glBindRenderbuffer(int target, int renderbuffer) {
		TeaVMGLBridge.bindRenderbuffer(target, renderbuffer);
	}

	public static void glBindTexture(int target, int texture) {
		TeaVMGLBridge.bindTexture(target, texture);
	}

	public static void glCompileShader(int shader) {
		TeaVMGLBridge.compileShader(shader);
	}

	public static void glDeleteFramebuffers(int framebuffer) {
		TeaVMGLBridge.deleteFramebuffer(framebuffer);
	}

	public static void glDeleteRenderbuffers(int renderbuffer) {
		TeaVMGLBridge.deleteRenderbuffer(renderbuffer);
	}

	public static void glDeleteShader(int shader) {
		TeaVMGLBridge.deleteShader(shader);
	}

	public static void glDeleteTextures(int texture) {
		TeaVMGLBridge.deleteTexture(texture);
	}

	public static void glDisable(int cap) {
		TeaVMGLBridge.disable(cap);
	}

	public static void glEnable(int cap) {
		TeaVMGLBridge.enable(cap);
	}

	public static void glFramebufferRenderbuffer(int target, int attachment, int renderbufferTarget,
			int renderbuffer) {
		TeaVMGLBridge.framebufferRenderbuffer(target, attachment, renderbufferTarget, renderbuffer);
	}

	public static void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level) {
		TeaVMGLBridge.framebufferTexture2D(target, attachment, textarget, texture, level);
	}

	public static String glGetString(int name) {
		return TeaVMGLBridge.getString(name);
	}

	public static int glGetInteger(int pname) {
		return TeaVMGLBridge.getInteger(pname);
	}

	public static void glLinkProgram(int program) {
		TeaVMGLBridge.linkProgram(program);
	}

	public static void glReadPixels(int x, int y, int width, int height, int format, int type, ByteBuffer pixels) {
		TeaVMGLBridge.readPixels(x, y, width, height, format, type, toEagler(pixels));
	}

	public static void glReadPixels(int x, int y, int width, int height, int format, int type, IntBuffer pixels) {
		TeaVMGLBridge.readPixels(x, y, width, height, format, type, toEagler(pixels));
	}

	public static void glRenderbufferStorage(int target, int internalformat, int width, int height) {
		TeaVMGLBridge.renderbufferStorage(target, internalformat, width, height);
	}

	public static void glScissor(int x, int y, int width, int height) {
		TeaVMGLBridge.scissor(x, y, width, height);
	}

	public static void glShaderSource(int shader, CharSequence source) {
		TeaVMGLBridge.shaderSource(shader, source == null ? "" : source.toString());
	}

	public static void glTexImage2D(int target, int level, int internalformat, int width, int height, int border,
			int format, int type, ByteBuffer pixels) {
		TeaVMGLBridge.texImage2D(target, level, internalformat, width, height, border, format, type,
				toEagler(pixels));
	}

	public static void glTexImage2D(int target, int level, int internalformat, int width, int height, int border,
			int format, int type, IntBuffer pixels) {
		TeaVMGLBridge.texImage2D(target, level, internalformat, width, height, border, format, type,
				toEagler(pixels));
	}

	public static void glTexImage2D(int target, int level, int internalformat, int width, int height, int border,
			int format, int type, FloatBuffer pixels) {
		TeaVMGLBridge.texImage2D(target, level, internalformat, width, height, border, format, type,
				toEagler(pixels));
	}

	public static void glTexSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height,
			int format, int type, ByteBuffer pixels) {
		TeaVMGLBridge.texSubImage2D(target, level, xoffset, yoffset, width, height, format, type, toEagler(pixels));
	}

	public static void glTexSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height,
			int format, int type, IntBuffer pixels) {
		TeaVMGLBridge.texSubImage2D(target, level, xoffset, yoffset, width, height, format, type, toEagler(pixels));
	}

	public static void glTexSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height,
			int format, int type, FloatBuffer pixels) {
		TeaVMGLBridge.texSubImage2D(target, level, xoffset, yoffset, width, height, format, type, toEagler(pixels));
	}

	public static void glTexParameteri(int target, int pname, int param) {
		TeaVMGLBridge.texParameteri(target, pname, param);
	}

	public static void glTexParameterf(int target, int pname, float param) {
		TeaVMGLBridge.texParameterf(target, pname, param);
	}

	public static void glUseProgram(int program) {
		TeaVMGLBridge.useProgram(program);
	}

	public static int glGetProgrami(int program, int pname) {
		return TeaVMGLBridge.getProgrami(program, pname);
	}

	public static int glGetShaderi(int shader, int pname) {
		return TeaVMGLBridge.getShaderi(shader, pname);
	}

	public static int glCreateShader(int type) {
		return TeaVMGLBridge.createShader(type);
	}

	public static int glCheckFramebufferStatus(int target) {
		return TeaVMGLBridge.checkFramebufferStatus(target);
	}

	public static int glCreateProgram() {
		return TeaVMGLBridge.createProgram();
	}

	public static int glGetAttribLocation(int program, CharSequence name) {
		return TeaVMGLBridge.getAttribLocation(program, name.toString());
	}

	public static int glGetUniformLocation(int program, CharSequence name) {
		return TeaVMGLBridge.getUniformLocation(program, name.toString());
	}

	public static void glBindAttribLocation(int program, int index, CharSequence name) {
		TeaVMGLBridge.bindAttribLocation(program, index, name.toString());
	}

	public static void glDeleteProgram(int program) {
		TeaVMGLBridge.deleteProgram(program);
	}

	public static void glAttachShader(int program, int shader) {
		TeaVMGLBridge.attachShader(program, shader);
	}

	public static int glGenTextures() {
		return TeaVMGLBridge.genTexture();
	}

	public static int glGenFramebuffers() {
		return TeaVMGLBridge.genFramebuffer();
	}

	public static int glGenRenderbuffers() {
		return TeaVMGLBridge.genRenderbuffer();
	}

	public static String glGetShaderInfoLog(int shader) {
		return TeaVMGLBridge.getShaderInfoLog(shader);
	}

	public static String glGetProgramInfoLog(int program) {
		return TeaVMGLBridge.getProgramInfoLog(program);
	}

	public static void glUniform1i(int location, int x) {
		TeaVMGLBridge.uniform1i(location, x);
	}

	public static void glUniform2i(int location, int x, int y) {
		TeaVMGLBridge.uniform2i(location, x, y);
	}

	public static void glUniform3i(int location, int x, int y, int z) {
		TeaVMGLBridge.uniform3i(location, x, y, z);
	}

	public static void glUniform4i(int location, int x, int y, int z, int w) {
		TeaVMGLBridge.uniform4i(location, x, y, z, w);
	}

	public static void glUniform1f(int location, float x) {
		TeaVMGLBridge.uniform1f(location, x);
	}

	public static void glUniform2f(int location, float x, float y) {
		TeaVMGLBridge.uniform2f(location, x, y);
	}

	public static void glUniform3f(int location, float x, float y, float z) {
		TeaVMGLBridge.uniform3f(location, x, y, z);
	}

	public static void glUniform4f(int location, float x, float y, float z, float w) {
		TeaVMGLBridge.uniform4f(location, x, y, z, w);
	}

	public static void glUniformMatrix2fv(int location, boolean transpose, FloatBuffer value) {
		TeaVMGLBridge.uniformMatrix2fv(location, transpose, toEagler(value));
	}

	public static void glUniformMatrix3fv(int location, boolean transpose, FloatBuffer value) {
		TeaVMGLBridge.uniformMatrix3fv(location, transpose, toEagler(value));
	}

	public static void glUniformMatrix4fv(int location, boolean transpose, FloatBuffer value) {
		TeaVMGLBridge.uniformMatrix4fv(location, transpose, toEagler(value));
	}

	public static void glUniformMatrix2fv(int location, boolean transpose, float[] value) {
		TeaVMGLBridge.uniformMatrix2fv(location, transpose, wrap(value));
	}

	public static void glUniformMatrix3fv(int location, boolean transpose, float[] value) {
		TeaVMGLBridge.uniformMatrix3fv(location, transpose, wrap(value));
	}

	public static void glUniformMatrix4fv(int location, boolean transpose, float[] value) {
		TeaVMGLBridge.uniformMatrix4fv(location, transpose, wrap(value));
	}

	// ------------------------------------------------------------------ helpers

	public static net.lax1dude.eaglercraft.v1_8.internal.buffer.FloatBuffer wrap(float[] values) {
		return net.lax1dude.eaglercraft.v1_8.internal.buffer.EaglerArrayBufferAllocator
				.allocateFloatBuffer(values.length).put(values, 0, values.length).flip();
	}

	private static net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer toEagler(ByteBuffer buffer) {
		if (buffer == null) {
			return null;
		}
		ByteBuffer duplicate = buffer.duplicate();
		int remaining = duplicate.remaining();
		byte[] bytes = new byte[remaining];
		duplicate.get(bytes);
		return net.lax1dude.eaglercraft.v1_8.internal.buffer.EaglerArrayBufferAllocator
				.allocateByteBuffer(remaining).put(bytes, 0, remaining).flip();
	}

	private static net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer toEagler(IntBuffer buffer) {
		if (buffer == null) {
			return null;
		}
		IntBuffer duplicate = buffer.duplicate();
		int remaining = duplicate.remaining();
		int[] values = new int[remaining];
		duplicate.get(values);
		return net.lax1dude.eaglercraft.v1_8.internal.buffer.EaglerArrayBufferAllocator
				.allocateIntBuffer(remaining).put(values, 0, remaining).flip();
	}

	private static net.lax1dude.eaglercraft.v1_8.internal.buffer.FloatBuffer toEagler(FloatBuffer buffer) {
		if (buffer == null) {
			return null;
		}
		FloatBuffer duplicate = buffer.duplicate();
		int remaining = duplicate.remaining();
		float[] values = new float[remaining];
		duplicate.get(values);
		return net.lax1dude.eaglercraft.v1_8.internal.buffer.EaglerArrayBufferAllocator
				.allocateFloatBuffer(remaining).put(values, 0, remaining).flip();
	}
}
