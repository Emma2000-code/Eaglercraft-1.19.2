package com.mojang.blaze3d.vertex;

public final class BufferUploader {
    private BufferUploader() {
    }

    public static void drawWithShader(BufferBuilder.RenderedBuffer buffer) {
        buffer.draw();
    }

    public static void draw(BufferBuilder.RenderedBuffer buffer) {
        drawWithShader(buffer);
    }

    public static void reset() {
    }
}
