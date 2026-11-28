package com.mojang.blaze3d.platform;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

import org.lwjgl.opengles.GLES20;
import org.lwjgl.opengles.GLES30;
import org.lwjgl.system.MemoryUtil;

public final class TextureUtil {
    private TextureUtil() {
    }

    public static int generateTextureId() {
        return GLES20.glGenTextures();
    }

    public static void releaseTextureId(int textureId) {
        GLES20.glDeleteTextures(textureId);
    }

    public static void prepareImage(int textureId, int width, int height) {
        prepareImage(textureId, 0, width, height);
    }

    public static void prepareImage(int textureId, int mipLevels, int width, int height) {
        prepareImage(NativeImage.InternalGlFormat.RGBA, textureId, mipLevels, width, height);
    }

    public static void prepareImage(NativeImage.InternalGlFormat format, int textureId, int width, int height) {
        prepareImage(format, textureId, 0, width, height);
    }

    public static void prepareImage(NativeImage.InternalGlFormat format, int textureId, int mipLevels, int width,
            int height) {
        if (width <= 0 || height <= 0 || mipLevels < 0) {
            throw new IllegalArgumentException("Invalid texture dimensions or mip level count");
        }

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
        int internalFormat = switch (format) {
            case RED -> GLES30.GL_R8;
            case RGB -> GLES30.GL_RGB8;
            case RGBA -> GLES30.GL_RGBA8;
        };

        for (int level = 0; level <= mipLevels; ++level) {
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, level, internalFormat,
                    Math.max(1, width >> level), Math.max(1, height >> level), 0,
                    format.glFormat(), GLES20.GL_UNSIGNED_BYTE, (ByteBuffer)null);
        }
    }

    public static ByteBuffer readResource(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int count;
        while ((count = input.read(chunk)) != -1) {
            output.write(chunk, 0, count);
        }

        byte[] data = output.toByteArray();
        ByteBuffer buffer = MemoryUtil.memAlloc(data.length);
        buffer.put(data);
        return buffer;
    }
}
