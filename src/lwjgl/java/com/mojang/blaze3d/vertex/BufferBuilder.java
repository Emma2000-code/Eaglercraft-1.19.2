package com.mojang.blaze3d.vertex;

import com.mojang.math.Matrix4f;

import net.lax1dude.eaglercraft.v1_8.opengl.WorldVertexBufferUploader;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;

public class BufferBuilder implements VertexConsumer {
    private final WorldRenderer renderer;
    private VertexFormat format;
    private VertexFormat.Mode mode;
    private net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat legacyFormat;
    private boolean building;
    private boolean defaultColorSet;
    private int defaultR = 255;
    private int defaultG = 255;
    private int defaultB = 255;
    private int defaultA = 255;
    private int vertexCount;

    public BufferBuilder(int initialCapacity) {
        this.renderer = new WorldRenderer(Math.max(256, initialCapacity));
    }

    public void begin(VertexFormat.Mode mode, VertexFormat format) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }
        this.mode = mode;
        this.format = format;
        this.legacyFormat = legacyFormat(format);
        this.vertexCount = 0;
        this.renderer.begin(mode.asGLMode(), this.legacyFormat);
        this.building = true;
    }

    private static net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat legacyFormat(VertexFormat format) {
        if (format == DefaultVertexFormat.BLOCK) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.BLOCK_1_19;
        }
        if (format == DefaultVertexFormat.NEW_ENTITY) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.NEW_ENTITY_1_19;
        }
        if (format == DefaultVertexFormat.PARTICLE) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.PARTICLE_1_19;
        }
        if (format == DefaultVertexFormat.POSITION) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION;
        }
        if (format == DefaultVertexFormat.POSITION_COLOR) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_COLOR;
        }
        if (format == DefaultVertexFormat.POSITION_COLOR_LIGHTMAP) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_COLOR_LIGHTMAP_1_19;
        }
        if (format == DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_LMAP_COLOR;
        }
        if (format == DefaultVertexFormat.POSITION_NORMAL) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_NORMAL;
        }
        if (format == DefaultVertexFormat.POSITION_COLOR_NORMAL) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_COLOR_NORMAL_1_19;
        }
        if (format == DefaultVertexFormat.POSITION_TEX) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX;
        }
        if (format == DefaultVertexFormat.POSITION_TEX_NORMAL) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_NORMAL;
        }
        if (format == DefaultVertexFormat.POSITION_TEX_LIGHTMAP) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_LIGHTMAP_1_19;
        }
        if (format == DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_LIGHTMAP_COLOR_1_19;
        }
        if (format == DefaultVertexFormat.BLIT_SCREEN) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR_1_19;
        }
        if (format == DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR_NORMAL_1_19;
        }
        if (format == DefaultVertexFormat.POSITION_TEX_COLOR) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR_1_19;
        }
        if (format == DefaultVertexFormat.POSITION_COLOR_TEX) {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR;
        }
        throw new IllegalArgumentException("Unsupported vertex format: " + format);
    }

    public boolean building() {
        return this.building;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public boolean isCurrentBatchEmpty() {
        return this.vertexCount == 0;
    }

    public void setQuadSortOrigin(float x, float y, float z) {
        this.checkBuilding();
        if (this.mode != VertexFormat.Mode.QUADS) {
            throw new IllegalStateException("Quad sorting requires QUADS mode");
        }
        this.renderer.func_181674_a(x, y, z);
    }

    public SortState getSortState() {
        this.checkBuilding();
        return new SortState(this.renderer.func_181672_a());
    }

    public void restoreSortState(SortState state) {
        this.checkBuilding();
        if (state == null || state.isReleased()) {
            throw new IllegalArgumentException("Sort state is null or released");
        }
        this.renderer.setVertexState(state.state);
        this.vertexCount = state.state.getVertexCount();
    }

    public VertexFormat getVertexFormat() {
        return this.format;
    }

    public VertexFormat.Mode getDrawMode() {
        return this.mode;
    }

    public BufferBuilder setTranslation(double x, double y, double z) {
        this.renderer.setTranslation(x, y, z);
        return this;
    }

    public void clear() {
        if (this.building) {
            throw new IllegalStateException("Cannot clear while building");
        }
        this.vertexCount = 0;
        this.renderer.reset();
    }

    /** Abandons the current batch and returns this builder to its reusable state. */
    public void discard() {
        if (this.building) {
            this.renderer.finishDrawing();
            this.building = false;
        }
        this.vertexCount = 0;
        this.renderer.reset();
    }

    public RenderedBuffer end() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
        this.building = false;
        this.renderer.finishDrawing();
        return new RenderedBuffer(this.renderer, this.format, this.mode, this.vertexCount);
    }

    public RenderedBuffer endOrDiscardIfEmpty() {
        if (this.vertexCount == 0) {
            if (!this.building) {
                throw new IllegalStateException("Not building!");
            }
            this.building = false;
            this.renderer.finishDrawing();
            this.renderer.reset();
            return null;
        }
        return this.end();
    }

    public VertexConsumer vertex(double x, double y, double z) {
        this.checkBuilding();
        this.renderer.pos(x, y, z);
        if (this.legacyFormat.attribOverlayEnabled) {
            this.renderer.overlay(0, 0);
        }
        if (this.legacyFormat.attribLightmapEnabled) {
            this.renderer.lightmap1_19(0, 0);
        }
        if (this.defaultColorSet && this.legacyFormat.attribColorEnabled) {
            this.renderer.color(this.defaultR, this.defaultG, this.defaultB, this.defaultA);
        }
        return this;
    }

    public VertexConsumer vertex(Matrix4f pose, float x, float y, float z) {
        return VertexConsumer.super.vertex(pose, x, y, z);
    }

    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.checkBuilding();
        if (this.legacyFormat.attribColorEnabled) {
            this.renderer.color(red, green, blue, alpha);
        }
        return this;
    }

    public VertexConsumer uv(float u, float v) {
        this.checkBuilding();
        if (this.legacyFormat.attribTextureEnabled) {
            this.renderer.tex(u, v);
        }
        return this;
    }

    public VertexConsumer overlayCoords(int u, int v) {
        this.checkBuilding();
        if (this.legacyFormat.attribOverlayEnabled) {
            this.renderer.overlay(u, v);
        }
        return this;
    }

    public VertexConsumer uv2(int u, int v) {
        this.checkBuilding();
        if (this.legacyFormat.attribLightmapEnabled) {
            this.renderer.lightmap1_19(u, v);
        }
        return this;
    }

    public VertexConsumer normal(float x, float y, float z) {
        this.checkBuilding();
        if (this.legacyFormat.attribNormalEnabled) {
            this.renderer.normal(x, y, z);
        }
        return this;
    }

    public void endVertex() {
        this.checkBuilding();
        this.renderer.endVertex();
        ++this.vertexCount;
    }

    public void defaultColor(int red, int green, int blue, int alpha) {
        this.defaultR = red;
        this.defaultG = green;
        this.defaultB = blue;
        this.defaultA = alpha;
        this.defaultColorSet = true;
    }

    public void unsetDefaultColor() {
        this.defaultColorSet = false;
    }

    public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                       float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
        this.vertex(x, y, z);
        this.color(red, green, blue, alpha);
        this.uv(u, v);
        this.overlayCoords(overlay & 0xFFFF, overlay >>> 16 & 0xFFFF);
        this.uv2(light & 0xFFFF, light >>> 16 & 0xFFFF);
        this.normal(normalX, normalY, normalZ);
        this.endVertex();
    }

    public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue,
                            int packedOverlay, int packedLight) {
        int[] data = quad.getVertices();
        if (data.length % 8 != 0) {
            throw new IllegalArgumentException("Baked quad vertex data must contain eight integers per vertex");
        }
        for (int i = 0; i < data.length; i += 8) {
            float x = Float.intBitsToFloat(data[i]);
            float y = Float.intBitsToFloat(data[i + 1]);
            float z = Float.intBitsToFloat(data[i + 2]);
            int bakedColor = data[i + 3];
            float u = Float.intBitsToFloat(data[i + 4]);
            float v = Float.intBitsToFloat(data[i + 5]);
            int light = data[i + 6] == 0 ? packedLight : data[i + 6];
            int bakedNormal = data[i + 7];
            float vertexRed = ((bakedColor >> 16) & 255) / 255.0F * red;
            float vertexGreen = ((bakedColor >> 8) & 255) / 255.0F * green;
            float vertexBlue = (bakedColor & 255) / 255.0F * blue;
            float nx = (byte)(bakedNormal & 255) / 127.0F;
            float ny = (byte)(bakedNormal >> 8 & 255) / 127.0F;
            float nz = (byte)(bakedNormal >> 16 & 255) / 127.0F;
            this.vertex(pose.pose(), x, y, z);
            this.color(vertexRed, vertexGreen, vertexBlue, ((bakedColor >>> 24) & 255) / 255.0F);
            this.uv(u, v);
            this.overlayCoords(packedOverlay & 0xFFFF, packedOverlay >>> 16 & 0xFFFF);
            this.uv2(light & 0xFFFF, light >>> 16 & 0xFFFF);
            this.normal(pose.normal(), nx, ny, nz);
            this.endVertex();
        }
    }

    public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float red, float green,
                            float blue, int[] lights, int packedOverlay, boolean useQuadColor) {
        if (brightness.length != 4 || lights.length != 4) {
            throw new IllegalArgumentException("Bulk quad brightness and light arrays must each have four entries");
        }
        int[] data = quad.getVertices();
        if (data.length != 32) {
            throw new IllegalArgumentException("Baked quad vertex data must contain four vertices");
        }
        for (int i = 0; i < 4; ++i) {
            int offset = i * 8;
            float x = Float.intBitsToFloat(data[offset]);
            float y = Float.intBitsToFloat(data[offset + 1]);
            float z = Float.intBitsToFloat(data[offset + 2]);
            int bakedColor = data[offset + 3];
            float colorRed = useQuadColor ? ((bakedColor >> 16) & 255) / 255.0F : 1.0F;
            float colorGreen = useQuadColor ? ((bakedColor >> 8) & 255) / 255.0F : 1.0F;
            float colorBlue = useQuadColor ? (bakedColor & 255) / 255.0F : 1.0F;
            float u = Float.intBitsToFloat(data[offset + 4]);
            float v = Float.intBitsToFloat(data[offset + 5]);
            int bakedNormal = data[offset + 7];
            float nx = (byte)(bakedNormal & 255) / 127.0F;
            float ny = (byte)(bakedNormal >> 8 & 255) / 127.0F;
            float nz = (byte)(bakedNormal >> 16 & 255) / 127.0F;
            float shade = brightness[i];
            this.vertex(pose.pose(), x, y, z);
            this.color(colorRed * red * shade, colorGreen * green * shade, colorBlue * blue * shade,
                    ((bakedColor >>> 24) & 255) / 255.0F);
            this.uv(u, v);
            this.overlayCoords(packedOverlay & 0xFFFF, packedOverlay >>> 16 & 0xFFFF);
            this.uv2(lights[i] & 0xFFFF, lights[i] >>> 16 & 0xFFFF);
            this.normal(pose.normal(), nx, ny, nz);
            this.endVertex();
        }
    }

    private void checkBuilding() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
    }

    public static final class SortState implements AutoCloseable {
        private final WorldRenderer.State state;
        private boolean released;

        private SortState(WorldRenderer.State state) {
            this.state = state;
        }

        private boolean isReleased() {
            return this.released;
        }

        public void close() {
            if (!this.released) {
                this.released = true;
                this.state.release();
            }
        }
    }

    public static final class RenderedBuffer {
        private final WorldRenderer renderer;
        private final VertexFormat format;
        private final VertexFormat.Mode mode;
        private final int vertexCount;
        private boolean released;

        private RenderedBuffer(WorldRenderer renderer, VertexFormat format, VertexFormat.Mode mode, int vertexCount) {
            this.renderer = renderer;
            this.format = format;
            this.mode = mode;
            this.vertexCount = vertexCount;
        }

        public VertexFormat format() {
            return this.format;
        }

        public VertexFormat.Mode mode() {
            return this.mode;
        }

        public int vertexCount() {
            return this.vertexCount;
        }

        public boolean isEmpty() {
            return this.vertexCount == 0;
        }

        WorldRenderer renderer() {
            return this.renderer;
        }

        public void release() {
            if (!this.released) {
                this.released = true;
                this.renderer.reset();
            }
        }

        public void draw() {
            if (!this.released) {
                this.released = true;
                WorldVertexBufferUploader.func_181679_a(this.renderer);
            }
        }
    }
}
