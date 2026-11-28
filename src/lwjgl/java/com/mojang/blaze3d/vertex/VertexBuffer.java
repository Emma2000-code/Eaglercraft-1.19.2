package com.mojang.blaze3d.vertex;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_ARRAY_BUFFER;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_ELEMENT_ARRAY_BUFFER;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_FLOAT;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_STATIC_DRAW;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_TRIANGLES;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_UNSIGNED_INT;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Matrix4f;
import net.lax1dude.eaglercraft.v1_8.internal.IBufferGL;
import net.lax1dude.eaglercraft.v1_8.internal.IVertexArrayGL;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;
import net.minecraft.client.renderer.ShaderInstance;

/**
 * Minecraft 1.19 vertex-buffer API backed by the desktop Eaglercraft OpenGL
 * adapter. Vertex bytes are produced by the existing WorldRenderer, while
 * uploads and indexed quad conversion use the platform's real GPU buffers.
 */
public class VertexBuffer implements AutoCloseable {
    private final IVertexArrayGL vertexArray = PlatformOpenGL._wglGenVertexArrays();
    private final IBufferGL vertexBuffer = PlatformOpenGL._wglGenBuffers();
    private final IBufferGL indexBuffer = PlatformOpenGL._wglGenBuffers();
    private net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat legacyFormat;
    private int drawMode;
    private int vertexCount;
    private int indexCount;
    private boolean indexed;
    private boolean closed;

    public void bind() {
        this.ensureOpen();
        PlatformOpenGL._wglBindVertexArray(this.vertexArray);
        PlatformOpenGL._wglBindBuffer(GL_ARRAY_BUFFER, this.vertexBuffer);
        if (this.indexed) {
            PlatformOpenGL._wglBindBuffer(GL_ELEMENT_ARRAY_BUFFER, this.indexBuffer);
        }
        this.configureAttributes();
    }

    public static void unbind() {
        PlatformOpenGL._wglBindVertexArray(null);
        PlatformOpenGL._wglBindBuffer(GL_ARRAY_BUFFER, null);
        PlatformOpenGL._wglBindBuffer(GL_ELEMENT_ARRAY_BUFFER, null);
    }

    public void upload(BufferBuilder.RenderedBuffer renderedBuffer) {
        if (renderedBuffer == null || renderedBuffer.isEmpty()) {
            this.vertexCount = 0;
            this.indexCount = 0;
            this.indexed = false;
            return;
        }

        WorldRenderer renderer = renderedBuffer.renderer();
        VertexFormat.Mode mode = renderedBuffer.mode();
        this.uploadRaw(renderer, mode.asGLMode(), mode == VertexFormat.Mode.QUADS);
        renderedBuffer.release();
    }

    private void uploadRaw(WorldRenderer renderer, int mode, boolean quads) {
        this.ensureOpen();
        this.legacyFormat = renderer.getVertexFormat();
        this.drawMode = quads ? GL_TRIANGLES : mode;
        this.vertexCount = renderer.getVertexCount();
        this.indexed = quads;

        PlatformOpenGL._wglBindVertexArray(this.vertexArray);
        PlatformOpenGL._wglBindBuffer(GL_ARRAY_BUFFER, this.vertexBuffer);
        ByteBuffer data = renderer.getByteBuffer();
        int byteCount = Math.multiplyExact(this.vertexCount, this.legacyFormat.attribStride);
        if (byteCount > data.capacity()) {
            throw new IllegalStateException("Vertex data exceeds its backing buffer");
        }
        data.position(0).limit(byteCount);
        PlatformOpenGL._wglBufferData(GL_ARRAY_BUFFER, data, GL_STATIC_DRAW);

        if (quads) {
            int quadCount = this.vertexCount / 4;
            this.indexCount = Math.multiplyExact(quadCount, 6);
            IntBuffer indices = PlatformRuntime.allocateIntBuffer(this.indexCount);
            try {
                for (int quad = 0; quad < quadCount; ++quad) {
                    int first = quad * 4;
                    indices.put(first).put(first + 1).put(first + 2);
                    indices.put(first).put(first + 2).put(first + 3);
                }
                indices.flip();
                PlatformOpenGL._wglBindBuffer(GL_ELEMENT_ARRAY_BUFFER, this.indexBuffer);
                PlatformOpenGL._wglBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);
            } finally {
                PlatformRuntime.freeIntBuffer(indices);
            }
        } else {
            this.indexCount = 0;
        }
    }

    public void draw() {
        this.ensureOpen();
        if (this.vertexCount == 0 || this.legacyFormat == null) {
            return;
        }
        if (this.indexed) {
            PlatformOpenGL._wglDrawElements(this.drawMode, this.indexCount, GL_UNSIGNED_INT, 0);
        } else {
            PlatformOpenGL._wglDrawArrays(this.drawMode, 0, this.vertexCount);
        }
    }

    public void drawWithShader(Matrix4f modelView, Matrix4f projection, ShaderInstance shader) {
        if (shader.MODEL_VIEW_MATRIX != null) {
            shader.MODEL_VIEW_MATRIX.set(modelView);
        }
        if (shader.PROJECTION_MATRIX != null) {
            shader.PROJECTION_MATRIX.set(projection);
        }
        RenderSystem.setShader(() -> shader);
        shader.apply();
        try {
            this.bind();
            this.draw();
        } finally {
            unbind();
            shader.clear();
        }
    }

    private void configureAttributes() {
        if (this.legacyFormat == null) {
            return;
        }
        ShaderInstance shader = RenderSystem.getShader();
        if (shader == null) {
            throw new IllegalStateException("A shader must be bound before drawing vertices");
        }
        this.attribute(shader, "Position", this.legacyFormat.attribPositionEnabled,
                this.legacyFormat.attribPositionSize, this.legacyFormat.attribPositionFormat,
                this.legacyFormat.attribPositionNormalized, this.legacyFormat.attribPositionStride,
                this.legacyFormat.attribPositionOffset);
        this.attribute(shader, "Color", this.legacyFormat.attribColorEnabled,
                this.legacyFormat.attribColorSize, this.legacyFormat.attribColorFormat,
                this.legacyFormat.attribColorNormalized, this.legacyFormat.attribColorStride,
                this.legacyFormat.attribColorOffset);
        this.attribute(shader, "UV0", this.legacyFormat.attribTextureEnabled,
                this.legacyFormat.attribTextureSize, this.legacyFormat.attribTextureFormat,
                this.legacyFormat.attribTextureNormalized, this.legacyFormat.attribTextureStride,
                this.legacyFormat.attribTextureOffset);
        this.attribute(shader, "UV1", this.legacyFormat.attribOverlayEnabled,
                this.legacyFormat.attribOverlaySize, this.legacyFormat.attribOverlayFormat,
                this.legacyFormat.attribOverlayNormalized, this.legacyFormat.attribOverlayStride,
                this.legacyFormat.attribOverlayOffset);
        this.attribute(shader, "UV2", this.legacyFormat.attribLightmapEnabled,
                this.legacyFormat.attribLightmapSize, this.legacyFormat.attribLightmapFormat,
                this.legacyFormat.attribLightmapNormalized, this.legacyFormat.attribLightmapStride,
                this.legacyFormat.attribLightmapOffset, true);
        this.attribute(shader, "Normal", this.legacyFormat.attribNormalEnabled,
                this.legacyFormat.attribNormalSize, this.legacyFormat.attribNormalFormat,
                this.legacyFormat.attribNormalNormalized, this.legacyFormat.attribNormalStride,
                this.legacyFormat.attribNormalOffset);
    }

    private void attribute(ShaderInstance shader, String name, boolean enabled, int size, int type,
                           boolean normalized, int stride, int offset) {
        this.attribute(shader, name, enabled, size, type, normalized, stride, offset, false);
    }

    private void attribute(ShaderInstance shader, String name, boolean enabled, int size, int type,
                           boolean normalized, int stride, int offset, boolean integer) {
        if (!enabled) {
            return;
        }
        int location = Uniform.glGetAttribLocation(shader.getId(), name);
        if (location >= 0) {
            PlatformOpenGL._wglEnableVertexAttribArray(location);
            if (integer) {
                PlatformOpenGL._wglVertexAttribIPointer(location, size, type, stride, offset);
            } else {
                PlatformOpenGL._wglVertexAttribPointer(location, size, type, normalized, stride, offset);
            }
        }
    }

    public void close() {
        if (!this.closed) {
            this.closed = true;
            PlatformOpenGL._wglDeleteBuffers(this.vertexBuffer);
            PlatformOpenGL._wglDeleteBuffers(this.indexBuffer);
            PlatformOpenGL._wglDeleteVertexArrays(this.vertexArray);
        }
    }

    public boolean isInvalid() {
        return this.closed;
    }

    private void ensureOpen() {
        if (this.closed) {
            throw new IllegalStateException("Vertex buffer is closed");
        }
    }

    public static void drawImmediate(WorldRenderer renderer) {
        VertexBuffer buffer = new VertexBuffer();
        try {
            buffer.uploadRaw(renderer, renderer.getDrawMode(), renderer.getDrawMode() == 7);
            buffer.bind();
            buffer.draw();
        } finally {
            unbind();
            buffer.close();
            renderer.reset();
        }
    }
}
