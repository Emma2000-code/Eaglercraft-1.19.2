package com.mojang.blaze3d.platform;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Base64;

import javax.imageio.ImageIO;

import org.lwjgl.opengles.GLES20;
import org.lwjgl.opengles.GLES30;
import org.lwjgl.system.MemoryUtil;

public final class NativeImage implements AutoCloseable {
    public enum Format {
        LUMINANCE(1, 0x1909),
        ALPHA(1, GLES20.GL_ALPHA),
        LUMINANCE_ALPHA(2, 0x190A),
        RGB(3, GLES20.GL_RGB),
        RGBA(4, GLES20.GL_RGBA);

        private final int components;
        private final int glFormat;

        Format(int components, int glFormat) {
            this.components = components;
            this.glFormat = glFormat;
        }

        public int components() {
            return this.components;
        }
    }

    public enum InternalGlFormat {
        RED(GLES30.GL_RED),
        RGB(GLES20.GL_RGB),
        RGBA(GLES20.GL_RGBA);

        private final int glFormat;

        InternalGlFormat(int glFormat) {
            this.glFormat = glFormat;
        }

        int glFormat() {
            return this.glFormat;
        }
    }

    private final int width;
    private final int height;
    private final Format format;
    private int[] pixels;

    public NativeImage(int width, int height, boolean useStb) {
        this(Format.RGBA, width, height, useStb);
    }

    public NativeImage(Format format, int width, int height, boolean useStb) {
        if (width <= 0 || height <= 0 || (long)width * height > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid image dimensions: " + width + "x" + height);
        }
        this.format = format;
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
    }

    public static NativeImage read(InputStream input) throws IOException {
        return read(Format.RGBA, input);
    }

    public static NativeImage read(Format format, InputStream input) throws IOException {
        BufferedImage image = ImageIO.read(input);
        if (image == null) {
            throw new IOException("Unsupported or corrupt image data");
        }
        NativeImage result = new NativeImage(format, image.getWidth(), image.getHeight(), false);
        int[] argb = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        for (int i = 0; i < argb.length; ++i) {
            result.pixels[i] = fromArgb(argb[i]);
        }
        return result;
    }

    public static NativeImage read(byte[] bytes) throws IOException {
        return read(new ByteArrayInputStream(bytes));
    }

    public static NativeImage fromBase64(String data) throws IOException {
        try {
            return read(Base64.getDecoder().decode(data));
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid base64 image data", exception);
        }
    }

    public static int getR(int pixel) {
        return pixel & 255;
    }

    public static int getG(int pixel) {
        return pixel >>> 8 & 255;
    }

    public static int getB(int pixel) {
        return pixel >>> 16 & 255;
    }

    public static int getA(int pixel) {
        return pixel >>> 24 & 255;
    }

    public static int combine(int alpha, int blue, int green, int red) {
        return (alpha & 255) << 24 | (blue & 255) << 16 | (green & 255) << 8 | red & 255;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getPixelRGBA(int x, int y) {
        return this.pixels[this.index(x, y)];
    }

    /** Returns the coverage channel used by 1.19 bitmap font providers. */
    public int getLuminanceOrAlpha(int x, int y) {
        int pixel = this.getPixelRGBA(x, y);
        return this.format == Format.LUMINANCE || this.format == Format.LUMINANCE_ALPHA
                ? getR(pixel) : getA(pixel);
    }

    public Format format() {
        return this.format;
    }

    public void setPixelRGBA(int x, int y, int pixel) {
        this.pixels[this.index(x, y)] = pixel;
    }

    public void fillRect(int x, int y, int width, int height, int pixel) {
        this.checkRect(x, y, width, height);
        for (int row = y; row < y + height; ++row) {
            int offset = row * this.width + x;
            for (int column = 0; column < width; ++column) {
                this.pixels[offset + column] = pixel;
            }
        }
    }

    public void copyFrom(NativeImage source) {
        this.ensureOpen();
        source.ensureOpen();
        if (source.width != this.width || source.height != this.height) {
            throw new IllegalArgumentException("Image dimensions must match");
        }
        System.arraycopy(source.pixels, 0, this.pixels, 0, this.pixels.length);
    }

    public void copyRect(int sourceX, int sourceY, int destX, int destY, int width, int height,
                         boolean reverseX, boolean reverseY) {
        this.checkRect(sourceX, sourceY, width, height);
        int targetX = sourceX + destX;
        int targetY = sourceY + destY;
        this.checkRect(targetX, targetY, width, height);
        int[] copy = new int[Math.multiplyExact(width, height)];
        for (int y = 0; y < height; ++y) {
            int sourceRow = reverseY ? height - 1 - y : y;
            for (int x = 0; x < width; ++x) {
                int sourceColumn = reverseX ? width - 1 - x : x;
                copy[y * width + x] = this.pixels[(sourceY + sourceRow) * this.width + sourceX + sourceColumn];
            }
        }
        for (int y = 0; y < height; ++y) {
            System.arraycopy(copy, y * width, this.pixels, (targetY + y) * this.width + targetX, width);
        }
    }

    public void resizeSubRectTo(int sourceX, int sourceY, int sourceWidth, int sourceHeight, NativeImage target) {
        this.checkRect(sourceX, sourceY, sourceWidth, sourceHeight);
        target.ensureOpen();
        BufferedImage source = new BufferedImage(sourceWidth, sourceHeight, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < sourceHeight; ++y) {
            for (int x = 0; x < sourceWidth; ++x) {
                source.setRGB(x, y, toArgb(this.pixels[(sourceY + y) * this.width + sourceX + x]));
            }
        }
        BufferedImage resized = new BufferedImage(target.width, target.height, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D graphics = resized.createGraphics();
        try {
            graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(source, 0, 0, target.width, target.height, null);
        } finally {
            graphics.dispose();
        }
        int[] argb = resized.getRGB(0, 0, target.width, target.height, null, 0, target.width);
        for (int i = 0; i < argb.length; ++i) {
            target.pixels[i] = fromArgb(argb[i]);
        }
    }

    public int[] makePixelArray() {
        this.ensureOpen();
        return this.pixels.clone();
    }

    public byte[] asByteArray() throws IOException {
        this.ensureOpen();
        BufferedImage image = toBufferedImage();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "PNG", output)) {
            throw new IOException("No PNG image writer is available");
        }
        return output.toByteArray();
    }

    public void writeToFile(File file) throws IOException {
        this.ensureOpen();
        if (!ImageIO.write(toBufferedImage(), "PNG", file)) {
            throw new IOException("No PNG image writer is available");
        }
    }

    public void writeToFile(Path path) throws IOException {
        this.writeToFile(path.toFile());
    }

    public void flipY() {
        this.ensureOpen();
        for (int y = 0; y < this.height / 2; ++y) {
            int opposite = this.height - 1 - y;
            for (int x = 0; x < this.width; ++x) {
                int index = y * this.width + x;
                int otherIndex = opposite * this.width + x;
                int pixel = this.pixels[index];
                this.pixels[index] = this.pixels[otherIndex];
                this.pixels[otherIndex] = pixel;
            }
        }
    }

    public void upload(int level, int x, int y, boolean blur) {
        this.upload(level, x, y, 0, 0, this.width, this.height, false, false, blur, false);
    }

    public void upload(int level, int x, int y, int skipPixels, int skipRows, int width, int height,
                       boolean mipmap, boolean close) {
        this.upload(level, x, y, skipPixels, skipRows, width, height, mipmap, close, false, false);
    }

    public void upload(int level, int x, int y, int skipPixels, int skipRows, int width, int height,
                       boolean mipmap, boolean close, boolean blur, boolean clamp) {
        this.checkRect(skipPixels, skipRows, width, height);
        int components = this.format.components;
        ByteBuffer buffer = MemoryUtil.memAlloc(width * height * components);
        try {
            for (int row = 0; row < height; ++row) {
                for (int column = 0; column < width; ++column) {
                    int pixel = this.pixels[(skipRows + row) * this.width + skipPixels + column];
                    if (this.format == Format.RGBA || this.format == Format.RGB) {
                        buffer.put((byte)getR(pixel));
                        buffer.put((byte)getG(pixel));
                        buffer.put((byte)getB(pixel));
                        if (components == 4) {
                            buffer.put((byte)getA(pixel));
                        }
                    } else if (this.format == Format.ALPHA) {
                        buffer.put((byte)getA(pixel));
                    } else {
                        buffer.put((byte)getR(pixel));
                        if (components == 2) {
                            buffer.put((byte)getA(pixel));
                        }
                    }
                }
            }
            buffer.flip();
            if (level == 0) {
                int filter = blur ? GLES20.GL_LINEAR : GLES20.GL_NEAREST;
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, filter);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER,
                        mipmap ? (blur ? GLES20.GL_LINEAR_MIPMAP_LINEAR : GLES20.GL_NEAREST_MIPMAP_NEAREST) : filter);
                int wrap = clamp ? GLES20.GL_CLAMP_TO_EDGE : GLES20.GL_REPEAT;
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrap);
            }
            GLES20.glTexSubImage2D(GLES20.GL_TEXTURE_2D, level, x, y, width, height,
                    this.format.glFormat, GLES20.GL_UNSIGNED_BYTE, buffer);
            if (close) {
                this.close();
            }
        } finally {
            MemoryUtil.memFree(buffer);
        }
    }

    public void downloadTexture(int level, boolean opaque) {
        this.ensureOpen();
        ByteBuffer buffer = MemoryUtil.memAlloc(this.width * this.height * 4);
        try {
            GLES20.glReadPixels(0, 0, this.width, this.height, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buffer);
            for (int y = 0; y < this.height; ++y) {
                for (int x = 0; x < this.width; ++x) {
                    int red = buffer.get() & 255;
                    int green = buffer.get() & 255;
                    int blue = buffer.get() & 255;
                    int alpha = opaque ? 255 : buffer.get() & 255;
                    if (opaque) {
                        buffer.get();
                    }
                    this.pixels[y * this.width + x] = combine(alpha, blue, green, red);
                }
            }
        } finally {
            MemoryUtil.memFree(buffer);
        }
    }

    public void untrack() {
    }

    @Override
    public void close() {
        this.pixels = null;
    }

    private int index(int x, int y) {
        this.ensureOpen();
        if (x < 0 || y < 0 || x >= this.width || y >= this.height) {
            throw new IllegalArgumentException("Pixel coordinates outside image: " + x + ", " + y);
        }
        return y * this.width + x;
    }

    private void checkRect(int x, int y, int width, int height) {
        this.ensureOpen();
        if (x < 0 || y < 0 || width < 0 || height < 0 || (long)x + width > this.width
                || (long)y + height > this.height) {
            throw new IllegalArgumentException("Rectangle outside image bounds");
        }
    }

    private void ensureOpen() {
        if (this.pixels == null) {
            throw new IllegalStateException("Image is closed");
        }
    }

    private BufferedImage toBufferedImage() {
        this.ensureOpen();
        BufferedImage image = new BufferedImage(this.width, this.height, BufferedImage.TYPE_INT_ARGB);
        int[] argb = new int[this.pixels.length];
        for (int i = 0; i < argb.length; ++i) {
            argb[i] = toArgb(this.pixels[i]);
        }
        image.setRGB(0, 0, this.width, this.height, argb, 0, this.width);
        return image;
    }

    private static int fromArgb(int argb) {
        return (argb & 0xFF00FF00) | (argb & 0x00FF0000) >>> 16 | (argb & 255) << 16;
    }

    private static int toArgb(int pixel) {
        return (pixel & 0xFF00FF00) | (pixel & 0xFF) << 16 | (pixel >>> 16 & 255);
    }
}
