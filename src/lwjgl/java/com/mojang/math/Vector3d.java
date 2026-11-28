package com.mojang.math;

/**
 * Minimal mutable double-precision 3D vector, the double counterpart of
 * {@link Vector3f}. Used by the level renderer to cache the world-space origin of
 * the active frustum so that chunk sections only need re-culling when the camera
 * moves far enough.
 */
public class Vector3d {
    public double x;
    public double y;
    public double z;

    public Vector3d() {
        this(0.0D, 0.0D, 0.0D);
    }

    public Vector3d(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3d(Vector3d other) {
        this(other.x, other.y, other.z);
    }

    public Vector3d set(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vector3d set(Vector3d other) {
        return this.set(other.x, other.y, other.z);
    }

    public Vector3d add(double x, double y, double z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public Vector3d add(Vector3d other) {
        return this.add(other.x, other.y, other.z);
    }

    public Vector3d sub(Vector3d other) {
        return this.add(-other.x, -other.y, -other.z);
    }

    public double dot(Vector3d other) {
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    public double lengthSquared() {
        return this.x * this.x + this.y * this.y + this.z * this.z;
    }

    public double length() {
        return Math.sqrt(this.lengthSquared());
    }

    public Vector3d normalize() {
        double d = this.length();
        if (d < 1.0E-5D) {
            this.x = 0.0D;
            this.y = 0.0D;
            this.z = 0.0D;
        } else {
            this.x /= d;
            this.y /= d;
            this.z /= d;
        }
        return this;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other != null && this.getClass() == other.getClass()) {
            Vector3d v = (Vector3d) other;
            return Double.compare(this.x, v.x) == 0 && Double.compare(this.y, v.y) == 0
                    && Double.compare(this.z, v.z) == 0;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.x);
        int i = (int) (l ^ l >>> 32);
        l = Double.doubleToLongBits(this.y);
        i = 31 * i + (int) (l ^ l >>> 32);
        l = Double.doubleToLongBits(this.z);
        i = 31 * i + (int) (l ^ l >>> 32);
        return i;
    }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.y + ", " + this.z + "]";
    }
}
