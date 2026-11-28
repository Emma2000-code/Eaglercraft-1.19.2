package com.mojang.math;

import java.io.Serializable;

public class Quaternion implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final Quaternion ONE = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);

    public float x;
    public float y;
    public float z;
    public float w;

    public Quaternion() {
        this(0.0F, 0.0F, 0.0F, 1.0F);
    }

    public Quaternion(float x, float y, float z, float w) {
        this.x = x; this.y = y; this.z = z; this.w = w;
    }

    public Quaternion(float x, float y, float z, boolean degrees) {
        float scale = degrees ? (float)Math.PI / 180.0F : 1.0F;
        float halfX = x * scale * 0.5F;
        float halfY = y * scale * 0.5F;
        float halfZ = z * scale * 0.5F;
        float sinX = (float)Math.sin(halfX), cosX = (float)Math.cos(halfX);
        float sinY = (float)Math.sin(halfY), cosY = (float)Math.cos(halfY);
        float sinZ = (float)Math.sin(halfZ), cosZ = (float)Math.cos(halfZ);
        this.x = sinX * cosY * cosZ + cosX * sinY * sinZ;
        this.y = cosX * sinY * cosZ - sinX * cosY * sinZ;
        this.z = cosX * cosY * sinZ + sinX * sinY * cosZ;
        this.w = cosX * cosY * cosZ - sinX * sinY * sinZ;
    }

    public Quaternion(Vector3f axis, float angle, boolean degrees) {
        Vector3f normalizedAxis = new Vector3f(axis).normalize();
        float halfAngle = (degrees ? (float)Math.toRadians(angle) : angle) * 0.5F;
        float sin = (float)Math.sin(halfAngle);
        this.x = normalizedAxis.x * sin;
        this.y = normalizedAxis.y * sin;
        this.z = normalizedAxis.z * sin;
        this.w = (float)Math.cos(halfAngle);
    }

    public Quaternion(Quaternion other) {
        this(other.x, other.y, other.z, other.w);
    }

    public Quaternion copy() {
        return new Quaternion(this);
    }

    public Quaternion set(float x, float y, float z, float w) {
        this.x = x; this.y = y; this.z = z; this.w = w; return this;
    }

    public Quaternion mul(Quaternion other) {
        float nx = w * other.x + x * other.w + y * other.z - z * other.y;
        float ny = w * other.y - x * other.z + y * other.w + z * other.x;
        float nz = w * other.z + x * other.y - y * other.x + z * other.w;
        float nw = w * other.w - x * other.x - y * other.y - z * other.z;
        return set(nx, ny, nz, nw);
    }

    public Quaternion normalize() {
        float len = (float) Math.sqrt(x * x + y * y + z * z + w * w);
        if (len == 0.0F) return this;
        return set(x / len, y / len, z / len, w / len);
    }

    public Quaternion conjugate() {
        return set(-x, -y, -z, w);
    }

    public Quaternion conj() {
        return conjugate();
    }

    public Quaternion inverse() {
        float normSquared = x * x + y * y + z * z + w * w;
        if (normSquared == 0.0F) {
            return new Quaternion();
        }
        return new Quaternion(-x / normSquared, -y / normSquared, -z / normSquared, w / normSquared);
    }

    public Matrix4f toMatrix() {
        Matrix4f m = new Matrix4f();
        float xx = x * x, yy = y * y, zz = z * z;
        float xy = x * y, xz = x * z, yz = y * z;
        float wx = w * x, wy = w * y, wz = w * z;
        m.m00 = 1.0F - 2.0F * (yy + zz);
        m.m01 = 2.0F * (xy - wz);
        m.m02 = 2.0F * (xz + wy);
        m.m10 = 2.0F * (xy + wz);
        m.m11 = 1.0F - 2.0F * (xx + zz);
        m.m12 = 2.0F * (yz - wx);
        m.m20 = 2.0F * (xz - wy);
        m.m21 = 2.0F * (yz + wx);
        m.m22 = 1.0F - 2.0F * (xx + yy);
        return m;
    }

    public static Quaternion identity() {
        return new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
    }
}
