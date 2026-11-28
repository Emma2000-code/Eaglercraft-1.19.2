package com.mojang.math;

import java.io.Serializable;

public class Vector4f implements Serializable {
    private static final long serialVersionUID = 1L;

    public float x;
    public float y;
    public float z;
    public float w;

    public Vector4f() {
        this(0.0F, 0.0F, 0.0F, 0.0F);
    }

    public Vector4f(float x, float y, float z, float w) {
        this.x = x; this.y = y; this.z = z; this.w = w;
    }

    public float x() { return x; }
    public float y() { return y; }
    public float z() { return z; }
    public float w() { return w; }

    public Vector4f copy() {
        return new Vector4f(x, y, z, w);
    }

    public float dot(Vector4f other) {
        return this.x * other.x + this.y * other.y + this.z * other.z + this.w * other.w;
    }

    public Vector4f mul(float scale) {
        return this.mul(scale, scale, scale, scale);
    }

    public Vector4f mul(Vector3f scale) {
        this.x *= scale.x();
        this.y *= scale.y();
        this.z *= scale.z();
        return this;
    }

    public Vector4f mul(float x, float y, float z, float w) {
        this.x *= x;
        this.y *= y;
        this.z *= z;
        this.w *= w;
        return this;
    }

    public Vector4f transform(Matrix4f matrix) {
        float nx = matrix.m00 * x + matrix.m01 * y + matrix.m02 * z + matrix.m03 * w;
        float ny = matrix.m10 * x + matrix.m11 * y + matrix.m12 * z + matrix.m13 * w;
        float nz = matrix.m20 * x + matrix.m21 * y + matrix.m22 * z + matrix.m23 * w;
        float nw = matrix.m30 * x + matrix.m31 * y + matrix.m32 * z + matrix.m33 * w;
        x = nx;
        y = ny;
        z = nz;
        w = nw;
        return this;
    }

    public Vector4f normalize() {
        float length = (float)Math.sqrt(this.dot(this));
        if (length != 0.0F) {
            x /= length;
            y /= length;
            z /= length;
            w /= length;
        }
        return this;
    }

    public Vector4f perspectiveDivide() {
        if (w != 0.0F) {
            x /= w;
            y /= w;
            z /= w;
            w = 1.0F;
        }
        return this;
    }
}
