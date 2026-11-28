package com.mojang.blaze3d.vertex;

import java.util.Arrays;
import java.util.Objects;
import com.mojang.math.Matrix4f;

/** Fans each submitted vertex and its attributes out to all delegates. */
public final class VertexMultiConsumer {
    private VertexMultiConsumer() {
    }

    public static VertexConsumer create() {
        return new Multiple(new VertexConsumer[0]);
    }

    public static VertexConsumer create(VertexConsumer delegate) {
        return Objects.requireNonNull(delegate, "delegate");
    }

    public static VertexConsumer create(VertexConsumer first, VertexConsumer second) {
        return new Double(Objects.requireNonNull(first, "first"), Objects.requireNonNull(second, "second"));
    }

    public static VertexConsumer create(VertexConsumer... delegates) {
        Objects.requireNonNull(delegates, "delegates");
        if (delegates.length == 0) return create();
        if (delegates.length == 1) return create(delegates[0]);
        if (delegates.length == 2) return create(delegates[0], delegates[1]);
        return new Multiple(delegates.clone());
    }

    private static class Multiple implements VertexConsumer {
        protected final VertexConsumer[] delegates;

        private Multiple(VertexConsumer[] delegates) {
            this.delegates = delegates;
            for (VertexConsumer delegate : delegates) Objects.requireNonNull(delegate, "delegate");
        }

        public VertexConsumer vertex(double x, double y, double z) {
            for (VertexConsumer delegate : delegates) delegate.vertex(x, y, z);
            return this;
        }

        public VertexConsumer color(int red, int green, int blue, int alpha) {
            for (VertexConsumer delegate : delegates) delegate.color(red, green, blue, alpha);
            return this;
        }

        public VertexConsumer uv(float u, float v) {
            for (VertexConsumer delegate : delegates) delegate.uv(u, v);
            return this;
        }

        public VertexConsumer overlayCoords(int u, int v) {
            for (VertexConsumer delegate : delegates) delegate.overlayCoords(u, v);
            return this;
        }

        public VertexConsumer uv2(int u, int v) {
            for (VertexConsumer delegate : delegates) delegate.uv2(u, v);
            return this;
        }

        public VertexConsumer normal(float x, float y, float z) {
            for (VertexConsumer delegate : delegates) delegate.normal(x, y, z);
            return this;
        }

        public void endVertex() {
            for (VertexConsumer delegate : delegates) delegate.endVertex();
        }

        public void defaultColor(int red, int green, int blue, int alpha) {
            for (VertexConsumer delegate : delegates) delegate.defaultColor(red, green, blue, alpha);
        }

        public void unsetDefaultColor() {
            for (VertexConsumer delegate : delegates) delegate.unsetDefaultColor();
        }

        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                           float u, float v, int overlay, int light, float nx, float ny, float nz) {
            for (VertexConsumer delegate : delegates) {
                delegate.vertex(x, y, z, red, green, blue, alpha, u, v, overlay, light, nx, ny, nz);
            }
        }

        public VertexConsumer vertex(Matrix4f pose, float x, float y, float z) {
            for (VertexConsumer delegate : delegates) delegate.vertex(pose, x, y, z);
            return this;
        }
    }

    private static final class Double extends Multiple {
        private Double(VertexConsumer first, VertexConsumer second) {
            super(Arrays.asList(first, second).toArray(new VertexConsumer[2]));
        }
    }
}
