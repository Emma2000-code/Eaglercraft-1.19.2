package com.mojang.math;

import java.io.Serializable;

public class Matrix3f implements Serializable {
    private static final long serialVersionUID = 1L;

    public float m00, m01, m02;
    public float m10, m11, m12;
    public float m20, m21, m22;

    public Matrix3f() {
        setIdentity();
    }

    public Matrix3f setIdentity() {
        m00 = 1; m01 = 0; m02 = 0;
        m10 = 0; m11 = 1; m12 = 0;
        m20 = 0; m21 = 0; m22 = 1;
        return this;
    }

    public Matrix3f(Matrix3f other) {
        m00 = other.m00; m01 = other.m01; m02 = other.m02;
        m10 = other.m10; m11 = other.m11; m12 = other.m12;
        m20 = other.m20; m21 = other.m21; m22 = other.m22;
    }

    public Matrix3f(Matrix4f other) {
        m00 = other.m00; m01 = other.m01; m02 = other.m02;
        m10 = other.m10; m11 = other.m11; m12 = other.m12;
        m20 = other.m20; m21 = other.m21; m22 = other.m22;
    }

    public Matrix3f copy() {
        return new Matrix3f(this);
    }

    public Matrix3f transpose() {
        float value = m01; m01 = m10; m10 = value;
        value = m02; m02 = m20; m20 = value;
        value = m12; m12 = m21; m21 = value;
        return this;
    }

    public float determinant() {
        return m00 * (m11 * m22 - m12 * m21)
                - m01 * (m10 * m22 - m12 * m20)
                + m02 * (m10 * m21 - m11 * m20);
    }

    public boolean invert() {
        float determinant = determinant();
        if (determinant == 0.0F || !Float.isFinite(determinant)) {
            return false;
        }
        float inverseDeterminant = 1.0F / determinant;
        float n00 = (m11 * m22 - m12 * m21) * inverseDeterminant;
        float n01 = (m02 * m21 - m01 * m22) * inverseDeterminant;
        float n02 = (m01 * m12 - m02 * m11) * inverseDeterminant;
        float n10 = (m12 * m20 - m10 * m22) * inverseDeterminant;
        float n11 = (m00 * m22 - m02 * m20) * inverseDeterminant;
        float n12 = (m02 * m10 - m00 * m12) * inverseDeterminant;
        float n20 = (m10 * m21 - m11 * m20) * inverseDeterminant;
        float n21 = (m01 * m20 - m00 * m21) * inverseDeterminant;
        float n22 = (m00 * m11 - m01 * m10) * inverseDeterminant;
        m00 = n00; m01 = n01; m02 = n02;
        m10 = n10; m11 = n11; m12 = n12;
        m20 = n20; m21 = n21; m22 = n22;
        return true;
    }

    public Matrix3f scale(float scale) {
        return this.scale(scale, scale, scale);
    }

    public Matrix3f scale(float x, float y, float z) {
        m00 *= x; m10 *= x; m20 *= x;
        m01 *= y; m11 *= y; m21 *= y;
        m02 *= z; m12 *= z; m22 *= z;
        return this;
    }

    public Matrix3f mul(Quaternion quaternion) {
        Matrix4f rotation = quaternion.toMatrix();
        float n00 = m00 * rotation.m00 + m01 * rotation.m10 + m02 * rotation.m20;
        float n01 = m00 * rotation.m01 + m01 * rotation.m11 + m02 * rotation.m21;
        float n02 = m00 * rotation.m02 + m01 * rotation.m12 + m02 * rotation.m22;
        float n10 = m10 * rotation.m00 + m11 * rotation.m10 + m12 * rotation.m20;
        float n11 = m10 * rotation.m01 + m11 * rotation.m11 + m12 * rotation.m21;
        float n12 = m10 * rotation.m02 + m11 * rotation.m12 + m12 * rotation.m22;
        float n20 = m20 * rotation.m00 + m21 * rotation.m10 + m22 * rotation.m20;
        float n21 = m20 * rotation.m01 + m21 * rotation.m11 + m22 * rotation.m21;
        float n22 = m20 * rotation.m02 + m21 * rotation.m12 + m22 * rotation.m22;
        m00 = n00; m01 = n01; m02 = n02;
        m10 = n10; m11 = n11; m12 = n12;
        m20 = n20; m21 = n21; m22 = n22;
        return this;
    }

    public Matrix3f mul(Matrix3f other) {
        float n00 = m00 * other.m00 + m01 * other.m10 + m02 * other.m20;
        float n01 = m00 * other.m01 + m01 * other.m11 + m02 * other.m21;
        float n02 = m00 * other.m02 + m01 * other.m12 + m02 * other.m22;
        float n10 = m10 * other.m00 + m11 * other.m10 + m12 * other.m20;
        float n11 = m10 * other.m01 + m11 * other.m11 + m12 * other.m21;
        float n12 = m10 * other.m02 + m11 * other.m12 + m12 * other.m22;
        float n20 = m20 * other.m00 + m21 * other.m10 + m22 * other.m20;
        float n21 = m20 * other.m01 + m21 * other.m11 + m22 * other.m21;
        float n22 = m20 * other.m02 + m21 * other.m12 + m22 * other.m22;
        m00 = n00; m01 = n01; m02 = n02;
        m10 = n10; m11 = n11; m12 = n12;
        m20 = n20; m21 = n21; m22 = n22;
        return this;
    }

    public Vector3f transform(Vector3f vector) {
        float x = m00 * vector.x() + m01 * vector.y() + m02 * vector.z();
        float y = m10 * vector.x() + m11 * vector.y() + m12 * vector.z();
        float z = m20 * vector.x() + m21 * vector.y() + m22 * vector.z();
        return vector.set(x, y, z);
    }

    public Matrix3f normalize() {
        float length = (float)Math.sqrt(m00 * m00 + m10 * m10 + m20 * m20);
        if (length != 0.0F) {
            m00 /= length; m10 /= length; m20 /= length;
        }
        length = (float)Math.sqrt(m01 * m01 + m11 * m11 + m21 * m21);
        if (length != 0.0F) {
            m01 /= length; m11 /= length; m21 /= length;
        }
        length = (float)Math.sqrt(m02 * m02 + m12 * m12 + m22 * m22);
        if (length != 0.0F) {
            m02 /= length; m12 /= length; m22 /= length;
        }
        return this;
    }
}
