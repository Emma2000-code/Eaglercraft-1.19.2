package com.mojang.math;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.world.phys.Vec3;

public class Vector3f implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final Codec<Vector3f> CODEC = Codec.FLOAT.listOf().comapFlatMap(
            values -> Util.fixedSize(values, 3).map(vector -> new Vector3f(vector.get(0), vector.get(1), vector.get(2))),
            vector -> List.of(vector.x, vector.y, vector.z));
    public static final Vector3f ZERO = new Vector3f(0.0F, 0.0F, 0.0F);
    public static final Vector3f XN = new Vector3f(-1.0F, 0.0F, 0.0F);
    public static final Vector3f XP = new Vector3f(1.0F, 0.0F, 0.0F);
    public static final Vector3f YN = new Vector3f(0.0F, -1.0F, 0.0F);
    public static final Vector3f YP = new Vector3f(0.0F, 1.0F, 0.0F);
    public static final Vector3f ZN = new Vector3f(0.0F, 0.0F, -1.0F);
    public static final Vector3f ZP = new Vector3f(0.0F, 0.0F, 1.0F);

    public float x;
    public float y;
    public float z;

    public Vector3f() {
        this(0.0F, 0.0F, 0.0F);
    }

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f(Vector3f other) {
        this(other.x, other.y, other.z);
    }

    public Vector3f(Vec3 other) {
        this((float)other.x, (float)other.y, (float)other.z);
    }

    public float x() { return x; }
    public float y() { return y; }
    public float z() { return z; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getZ() { return z; }

    public Vector3f set(float x, float y, float z) {
        this.x = x; this.y = y; this.z = z; return this;
    }

    public Vector3f set(Vector3f other) {
        return set(other.x, other.y, other.z);
    }

    public Vector3f copy() {
        return new Vector3f(this);
    }

    public Vector3f add(float x, float y, float z) {
        this.x += x; this.y += y; this.z += z; return this;
    }

    public Vector3f add(Vector3f other) {
        return add(other.x, other.y, other.z);
    }

    public Vector3f sub(Vector3f other) {
        this.x -= other.x; this.y -= other.y; this.z -= other.z; return this;
    }

    public float dot(Vector3f other) {
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public Vector3f normalize() {
        float len = length();
        if (len == 0.0F) return this;
        return set(x / len, y / len, z / len);
    }

    public Vector3f cross(Vector3f other) {
        float nx = y * other.z - z * other.y;
        float ny = z * other.x - x * other.z;
        float nz = x * other.y - y * other.x;
        return set(nx, ny, nz);
    }

    public Quaternion rotationDegrees(float degrees) {
        return rotation((float)Math.toRadians(degrees));
    }

    public Quaternion rotation(float angle) {
        float sin = (float) Math.sin(angle / 2.0F);
        float cos = (float) Math.cos(angle / 2.0F);
        Vector3f axis = new Vector3f(this).normalize();
        return new Quaternion(axis.x * sin, axis.y * sin, axis.z * sin, cos);
    }

    public Vector3f transform(Quaternion quaternion) {
        Quaternion inverse = new Quaternion(quaternion);
        inverse.conjugate();
        Quaternion vector = new Quaternion(this.x, this.y, this.z, 0.0F);
        Quaternion result = new Quaternion(quaternion).mul(vector).mul(inverse);
        return this.set(result.x, result.y, result.z);
    }

    public Vector3f mul(float scale) {
        return this.scale(scale);
    }

    public Vector3f mul(float x, float y, float z) {
        this.x *= x;
        this.y *= y;
        this.z *= z;
        return this;
    }

    public Vector3f scale(float scale) {
        this.x *= scale; this.y *= scale; this.z *= scale; return this;
    }

    public Vector3f lerp(Vector3f target, float amount) {
        this.x += (target.x - this.x) * amount;
        this.y += (target.y - this.y) * amount;
        this.z += (target.z - this.z) * amount;
        return this;
    }

    public Vector3f clamp(float min, float max) {
        this.x = Math.max(min, Math.min(max, this.x));
        this.y = Math.max(min, Math.min(max, this.y));
        this.z = Math.max(min, Math.min(max, this.z));
        return this;
    }

    public Vector3f map(UnaryOperator<Float> operator) {
        this.x = operator.apply(this.x);
        this.y = operator.apply(this.y);
        this.z = operator.apply(this.z);
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vector3f)) return false;
        Vector3f other = (Vector3f) obj;
        return Float.compare(x, other.x) == 0 && Float.compare(y, other.y) == 0 && Float.compare(z, other.z) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public String toString() {
        return "Vector3f[" + x + ", " + y + ", " + z + "]";
    }
}
