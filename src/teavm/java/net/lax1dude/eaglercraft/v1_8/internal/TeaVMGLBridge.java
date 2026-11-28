/*
 * Copyright (c) 2022-2025 lax1dude. All Rights Reserved.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 */

package net.lax1dude.eaglercraft.v1_8.internal;

import java.util.HashMap;
import java.util.Map;

import net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.FloatBuffer;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer;

/**
 * Bridges the integer-handle OpenGL API used by the 1.19 Blaze3D layer onto the
 * object-handle WebGL API exposed by {@link PlatformOpenGL}. Handles are stable
 * integer ids allocated by this class; the actual WebGL objects are retained in
 * the maps below and released when the matching delete call is made.
 */
public final class TeaVMGLBridge {

	private static int nextHandle = 1;

	private static final Map<Integer, ITextureGL> textures = new HashMap<>();
	private static final Map<Integer, IFramebufferGL> framebuffers = new HashMap<>();
	private static final Map<Integer, IRenderbufferGL> renderbuffers = new HashMap<>();
	private static final Map<Integer, IShaderGL> shaders = new HashMap<>();
	private static final Map<Integer, IProgramGL> programs = new HashMap<>();
	private static final Map<Integer, IUniformGL> uniforms = new HashMap<>();
	private static final Map<Integer, IBufferGL> buffers = new HashMap<>();
	private static final Map<Integer, IVertexArrayGL> vertexArrays = new HashMap<>();
	private static final Map<Integer, IQueryGL> queries = new HashMap<>();

	private static <T> int store(Map<Integer, T> map, T value) {
		int id = nextHandle++;
		map.put(id, value);
		return id;
	}

	private TeaVMGLBridge() {
	}

	// ---------------------------------------------------------------- textures

	public static int genTexture() {
		return store(textures, PlatformOpenGL._wglGenTextures());
	}

	public static void deleteTexture(int id) {
		ITextureGL obj = textures.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteTextures(obj);
		}
	}

	public static void bindTexture(int target, int id) {
		PlatformOpenGL._wglBindTexture(target, id == 0 ? null : textures.get(id));
	}

	public static void texImage2D(int target, int level, int internalFormat, int width, int height, int border,
			int format, int type, ByteBuffer data) {
		PlatformOpenGL._wglTexImage2D(target, level, internalFormat, width, height, border, format, type, data);
	}

	public static void texImage2D(int target, int level, int internalFormat, int width, int height, int border,
			int format, int type, IntBuffer data) {
		PlatformOpenGL._wglTexImage2D(target, level, internalFormat, width, height, border, format, type, data);
	}

	public static void texImage2D(int target, int level, int internalFormat, int width, int height, int border,
			int format, int type, FloatBuffer data) {
		PlatformOpenGL._wglTexImage2Df32(target, level, internalFormat, width, height, border, format, type, data);
	}

	public static void texSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height,
			int format, int type, ByteBuffer data) {
		PlatformOpenGL._wglTexSubImage2D(target, level, xoffset, yoffset, width, height, format, type, data);
	}

	public static void texSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height,
			int format, int type, IntBuffer data) {
		PlatformOpenGL._wglTexSubImage2D(target, level, xoffset, yoffset, width, height, format, type, data);
	}

	public static void texSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height,
			int format, int type, FloatBuffer data) {
		PlatformOpenGL._wglTexSubImage2Df32(target, level, xoffset, yoffset, width, height, format, type, data);
	}

	public static void texParameteri(int target, int param, int value) {
		PlatformOpenGL._wglTexParameteri(target, param, value);
	}

	public static void texParameterf(int target, int param, float value) {
		PlatformOpenGL._wglTexParameterf(target, param, value);
	}

	public static void generateMipmap(int target) {
		PlatformOpenGL._wglGenerateMipmap(target);
	}

	public static void pixelStorei(int pname, int value) {
		PlatformOpenGL._wglPixelStorei(pname, value);
	}

	public static void copyTexSubImage2D(int target, int level, int xoffset, int yoffset, int x, int y, int width,
			int height) {
		PlatformOpenGL._wglCopyTexSubImage2D(target, level, xoffset, yoffset, x, y, width, height);
	}

	// ------------------------------------------------------------ framebuffers

	public static int genFramebuffer() {
		return store(framebuffers, PlatformOpenGL._wglCreateFramebuffer());
	}

	public static void deleteFramebuffer(int id) {
		IFramebufferGL obj = framebuffers.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteFramebuffer(obj);
		}
	}

	public static void bindFramebuffer(int target, int id) {
		PlatformOpenGL._wglBindFramebuffer(target, id == 0 ? null : framebuffers.get(id));
	}

	public static void framebufferTexture2D(int target, int attachment, int texTarget, int texture, int level) {
		PlatformOpenGL._wglFramebufferTexture2D(target, attachment, texTarget,
				texture == 0 ? null : textures.get(texture), level);
	}

	public static void framebufferRenderbuffer(int target, int attachment, int renderbufferTarget, int renderbuffer) {
		PlatformOpenGL._wglFramebufferRenderbuffer(target, attachment, renderbufferTarget,
				renderbuffer == 0 ? null : renderbuffers.get(renderbuffer));
	}

	public static int checkFramebufferStatus(int target) {
		return PlatformOpenGL._wglCheckFramebufferStatus(target);
	}

	public static int genRenderbuffer() {
		return store(renderbuffers, PlatformOpenGL._wglCreateRenderbuffer());
	}

	public static void deleteRenderbuffer(int id) {
		IRenderbufferGL obj = renderbuffers.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteRenderbuffer(obj);
		}
	}

	public static void bindRenderbuffer(int target, int id) {
		PlatformOpenGL._wglBindRenderbuffer(target, id == 0 ? null : renderbuffers.get(id));
	}

	public static void renderbufferStorage(int target, int internalFormat, int width, int height) {
		PlatformOpenGL._wglRenderbufferStorage(target, internalFormat, width, height);
	}

	public static void blitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1,
			int dstY1, int mask, int filter) {
		PlatformOpenGL._wglBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
	}

	// ---------------------------------------------------------------- shaders

	public static int createShader(int type) {
		return store(shaders, PlatformOpenGL._wglCreateShader(type));
	}

	public static void deleteShader(int id) {
		IShaderGL obj = shaders.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteShader(obj);
		}
	}

	public static void shaderSource(int id, String source) {
		IShaderGL obj = shaders.get(id);
		if (obj != null) {
			PlatformOpenGL._wglShaderSource(obj, source);
		}
	}

	public static void compileShader(int id) {
		IShaderGL obj = shaders.get(id);
		if (obj != null) {
			PlatformOpenGL._wglCompileShader(obj);
		}
	}

	public static int getShaderi(int id, int param) {
		IShaderGL obj = shaders.get(id);
		return obj == null ? 0 : PlatformOpenGL._wglGetShaderi(obj, param);
	}

	public static String getShaderInfoLog(int id) {
		IShaderGL obj = shaders.get(id);
		return obj == null ? "" : PlatformOpenGL._wglGetShaderInfoLog(obj);
	}

	public static int createProgram() {
		return store(programs, PlatformOpenGL._wglCreateProgram());
	}

	public static void deleteProgram(int id) {
		IProgramGL obj = programs.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteProgram(obj);
		}
	}

	public static void attachShader(int program, int shader) {
		IProgramGL p = programs.get(program);
		IShaderGL s = shaders.get(shader);
		if (p != null && s != null) {
			PlatformOpenGL._wglAttachShader(p, s);
		}
	}

	public static void bindAttribLocation(int program, int index, String name) {
		IProgramGL p = programs.get(program);
		if (p != null) {
			PlatformOpenGL._wglBindAttribLocation(p, index, name);
		}
	}

	public static void linkProgram(int id) {
		IProgramGL obj = programs.get(id);
		if (obj != null) {
			PlatformOpenGL._wglLinkProgram(obj);
		}
	}

	public static int getProgrami(int id, int param) {
		IProgramGL obj = programs.get(id);
		return obj == null ? 0 : PlatformOpenGL._wglGetProgrami(obj, param);
	}

	public static String getProgramInfoLog(int id) {
		IProgramGL obj = programs.get(id);
		return obj == null ? "" : PlatformOpenGL._wglGetProgramInfoLog(obj);
	}

	public static void useProgram(int id) {
		PlatformOpenGL._wglUseProgram(id == 0 ? null : programs.get(id));
	}

	public static int getAttribLocation(int program, String name) {
		IProgramGL obj = programs.get(program);
		return obj == null ? -1 : PlatformOpenGL._wglGetAttribLocation(obj, name);
	}

	public static int getUniformLocation(int program, String name) {
		IProgramGL obj = programs.get(program);
		if (obj == null) {
			return -1;
		}
		IUniformGL uniform = PlatformOpenGL._wglGetUniformLocation(obj, name);
		if (uniform == null) {
			return -1;
		}
		return store(uniforms, uniform);
	}

	// --------------------------------------------------------------- uniforms

	private static IUniformGL uniform(int id) {
		return id < 0 ? null : uniforms.get(id);
	}

	public static void uniform1f(int id, float x) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform1f(u, x);
		}
	}

	public static void uniform2f(int id, float x, float y) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform2f(u, x, y);
		}
	}

	public static void uniform3f(int id, float x, float y, float z) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform3f(u, x, y, z);
		}
	}

	public static void uniform4f(int id, float x, float y, float z, float w) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform4f(u, x, y, z, w);
		}
	}

	public static void uniform1i(int id, int x) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform1i(u, x);
		}
	}

	public static void uniform2i(int id, int x, int y) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform2i(u, x, y);
		}
	}

	public static void uniform3i(int id, int x, int y, int z) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform3i(u, x, y, z);
		}
	}

	public static void uniform4i(int id, int x, int y, int z, int w) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniform4i(u, x, y, z, w);
		}
	}

	public static void uniformMatrix2fv(int id, boolean transpose, FloatBuffer value) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniformMatrix2fv(u, transpose, value);
		}
	}

	public static void uniformMatrix3fv(int id, boolean transpose, FloatBuffer value) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniformMatrix3fv(u, transpose, value);
		}
	}

	public static void uniformMatrix4fv(int id, boolean transpose, FloatBuffer value) {
		IUniformGL u = uniform(id);
		if (u != null) {
			PlatformOpenGL._wglUniformMatrix4fv(u, transpose, value);
		}
	}

	// ------------------------------------------------------------------ state

	public static void enable(int glEnum) {
		PlatformOpenGL._wglEnable(glEnum);
	}

	public static void disable(int glEnum) {
		PlatformOpenGL._wglDisable(glEnum);
	}

	public static void scissor(int x, int y, int width, int height) {
		PlatformOpenGL._wglScissor(x, y, width, height);
	}

	public static void readPixels(int x, int y, int width, int height, int format, int type, ByteBuffer data) {
		PlatformOpenGL._wglReadPixels(x, y, width, height, format, type, data);
	}

	public static void readPixels(int x, int y, int width, int height, int format, int type, IntBuffer data) {
		PlatformOpenGL._wglReadPixels(x, y, width, height, format, type, data);
	}

	public static String getString(int param) {
		return PlatformOpenGL._wglGetString(param);
	}

	public static int getInteger(int param) {
		return PlatformOpenGL._wglGetInteger(param);
	}

	public static int getError() {
		return PlatformOpenGL._wglGetError();
	}

	// ----------------------------------------------------------- buffers / VAO

	public static int genBuffer() {
		return store(buffers, PlatformOpenGL._wglGenBuffers());
	}

	public static void deleteBuffer(int id) {
		IBufferGL obj = buffers.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteBuffers(obj);
		}
	}

	public static void bindBuffer(int target, int id) {
		PlatformOpenGL._wglBindBuffer(target, id == 0 ? null : buffers.get(id));
	}

	public static void bufferData(int target, ByteBuffer data, int usage) {
		PlatformOpenGL._wglBufferData(target, data, usage);
	}

	public static void bufferData(int target, IntBuffer data, int usage) {
		PlatformOpenGL._wglBufferData(target, data, usage);
	}

	public static void bufferData(int target, FloatBuffer data, int usage) {
		PlatformOpenGL._wglBufferData(target, data, usage);
	}

	public static void bufferData(int target, int size, int usage) {
		PlatformOpenGL._wglBufferData(target, size, usage);
	}

	public static void bufferSubData(int target, int offset, ByteBuffer data) {
		PlatformOpenGL._wglBufferSubData(target, offset, data);
	}

	public static void bufferSubData(int target, int offset, IntBuffer data) {
		PlatformOpenGL._wglBufferSubData(target, offset, data);
	}

	public static void bufferSubData(int target, int offset, FloatBuffer data) {
		PlatformOpenGL._wglBufferSubData(target, offset, data);
	}

	public static int genVertexArray() {
		return store(vertexArrays, PlatformOpenGL._wglGenVertexArrays());
	}

	public static void deleteVertexArray(int id) {
		IVertexArrayGL obj = vertexArrays.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteVertexArrays(obj);
		}
	}

	public static void bindVertexArray(int id) {
		PlatformOpenGL._wglBindVertexArray(id == 0 ? null : vertexArrays.get(id));
	}

	public static void enableVertexAttribArray(int index) {
		PlatformOpenGL._wglEnableVertexAttribArray(index);
	}

	public static void disableVertexAttribArray(int index) {
		PlatformOpenGL._wglDisableVertexAttribArray(index);
	}

	public static void vertexAttribPointer(int index, int size, int type, boolean normalized, int stride,
			int offset) {
		PlatformOpenGL._wglVertexAttribPointer(index, size, type, normalized, stride, offset);
	}

	public static void vertexAttribIPointer(int index, int size, int type, int stride, int offset) {
		PlatformOpenGL._wglVertexAttribIPointer(index, size, type, stride, offset);
	}

	public static void vertexAttribDivisor(int index, int divisor) {
		PlatformOpenGL._wglVertexAttribDivisor(index, divisor);
	}

	public static void drawArrays(int mode, int first, int count) {
		PlatformOpenGL._wglDrawArrays(mode, first, count);
	}

	public static void drawElements(int mode, int count, int type, int offset) {
		PlatformOpenGL._wglDrawElements(mode, count, type, offset);
	}

	public static void drawArraysInstanced(int mode, int first, int count, int instances) {
		PlatformOpenGL._wglDrawArraysInstanced(mode, first, count, instances);
	}

	public static void drawElementsInstanced(int mode, int count, int type, int offset, int instances) {
		PlatformOpenGL._wglDrawElementsInstanced(mode, count, type, offset, instances);
	}

	// ------------------------------------------------------------------ queries

	public static int genQuery() {
		return store(queries, PlatformOpenGL._wglGenQueries());
	}

	public static void deleteQuery(int id) {
		IQueryGL obj = queries.remove(id);
		if (obj != null) {
			PlatformOpenGL._wglDeleteQueries(obj);
		}
	}

}
