package com.mojang.blaze3d.vertex;

import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;

/** Projects vertices into the local decal sheet used by glint and breaking overlays. */
public class SheetedDecalTextureGenerator implements VertexConsumer {
    private final VertexConsumer delegate;
    private final Matrix4f cameraInversePose;
    private final Matrix3f normalInversePose;
    private float x, y, z;
    private float red = 1.0F, green = 1.0F, blue = 1.0F, alpha = 1.0F;
    private int overlayU, overlayV, lightU, lightV;
    private float nx, ny, nz;
    private boolean defaultColorSet;
    private int defaultR = 255, defaultG = 255, defaultB = 255, defaultA = 255;

    public SheetedDecalTextureGenerator(VertexConsumer delegate, Matrix4f pose, Matrix3f normal) {
        this.delegate = delegate;
        this.cameraInversePose = new Matrix4f(pose);
        this.normalInversePose = new Matrix3f(normal);
        if (!this.cameraInversePose.invert() || !this.normalInversePose.invert()) {
            throw new IllegalArgumentException("Decal pose matrices must be invertible");
        }
    }

    public VertexConsumer vertex(double x, double y, double z) {
        this.x = (float)x;
        this.y = (float)y;
        this.z = (float)z;
        return this;
    }

    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.red = red / 255.0F;
        this.green = green / 255.0F;
        this.blue = blue / 255.0F;
        this.alpha = alpha / 255.0F;
        return this;
    }

    public VertexConsumer uv(float u, float v) { return this; }

    public VertexConsumer overlayCoords(int u, int v) {
        this.overlayU = u;
        this.overlayV = v;
        return this;
    }

    public VertexConsumer uv2(int u, int v) {
        this.lightU = u;
        this.lightV = v;
        return this;
    }

    public VertexConsumer normal(float x, float y, float z) {
        this.nx = x;
        this.ny = y;
        this.nz = z;
        return this;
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

    public void endVertex() {
        if (this.defaultColorSet) {
            this.red = this.defaultR / 255.0F;
            this.green = this.defaultG / 255.0F;
            this.blue = this.defaultB / 255.0F;
            this.alpha = this.defaultA / 255.0F;
        }
        float px = this.cameraInversePose.m00 * this.x + this.cameraInversePose.m01 * this.y + this.cameraInversePose.m02 * this.z + this.cameraInversePose.m03;
        float py = this.cameraInversePose.m10 * this.x + this.cameraInversePose.m11 * this.y + this.cameraInversePose.m12 * this.z + this.cameraInversePose.m13;
        Vector3f normal = new Vector3f(this.nx, this.ny, this.nz);
        this.normalInversePose.transform(normal).normalize();
        this.delegate.vertex(this.x, this.y, this.z, this.red, this.green, this.blue, this.alpha,
                px / 16.0F + 0.5F, py / 16.0F + 0.5F,
                this.overlayU | this.overlayV << 16, this.lightU | this.lightV << 16,
                normal.x, normal.y, normal.z);
    }

    public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                       float u, float v, int overlay, int light, float nx, float ny, float nz) {
        this.vertex(x, y, z);
        this.color((int)(red * 255.0F), (int)(green * 255.0F), (int)(blue * 255.0F), (int)(alpha * 255.0F));
        this.overlayCoords(overlay & 0xFFFF, overlay >>> 16 & 0xFFFF);
        this.uv2(light & 0xFFFF, light >>> 16 & 0xFFFF);
        this.normal(nx, ny, nz);
        this.endVertex();
    }
}
