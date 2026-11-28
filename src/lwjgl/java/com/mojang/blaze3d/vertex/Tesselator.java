package com.mojang.blaze3d.vertex;

public final class Tesselator {
    private static final Tesselator INSTANCE = new Tesselator(2097152);
    private final BufferBuilder builder;

    public Tesselator(int bufferSize) {
        this.builder = new BufferBuilder(bufferSize);
    }

    public static Tesselator getInstance() {
        return INSTANCE;
    }

    public BufferBuilder getBuilder() {
        return this.builder;
    }

    public void end() {
        BufferUploader.drawWithShader(this.builder.end());
    }
}
