package com.mojang.math;

import java.io.Serializable;

public class Matrix4f implements Serializable {
    private static final long serialVersionUID = 1L;

    public float m00, m01, m02, m03;
    public float m10, m11, m12, m13;
    public float m20, m21, m22, m23;
    public float m30, m31, m32, m33;

    public Matrix4f() {
        setIdentity();
    }

    public Matrix4f(Matrix4f other) {
        m00 = other.m00; m01 = other.m01; m02 = other.m02; m03 = other.m03;
        m10 = other.m10; m11 = other.m11; m12 = other.m12; m13 = other.m13;
        m20 = other.m20; m21 = other.m21; m22 = other.m22; m23 = other.m23;
        m30 = other.m30; m31 = other.m31; m32 = other.m32; m33 = other.m33;
    }

    public Matrix4f(Quaternion quaternion) {
        Matrix4f rotation = quaternion.toMatrix();
        m00 = rotation.m00; m01 = rotation.m01; m02 = rotation.m02; m03 = rotation.m03;
        m10 = rotation.m10; m11 = rotation.m11; m12 = rotation.m12; m13 = rotation.m13;
        m20 = rotation.m20; m21 = rotation.m21; m22 = rotation.m22; m23 = rotation.m23;
        m30 = rotation.m30; m31 = rotation.m31; m32 = rotation.m32; m33 = rotation.m33;
    }

    public Matrix4f copy() {
        return new Matrix4f(this);
    }

    public static Matrix4f createTranslateMatrix(float x, float y, float z) {
        Matrix4f matrix = new Matrix4f();
        matrix.m03 = x;
        matrix.m13 = y;
        matrix.m23 = z;
        return matrix;
    }

    public static Matrix4f createScaleMatrix(float x, float y, float z) {
        Matrix4f matrix = new Matrix4f();
        matrix.m00 = x;
        matrix.m11 = y;
        matrix.m22 = z;
        return matrix;
    }

    public static Matrix4f perspective(double fieldOfViewDegrees, float aspect, float near, float far) {
        float f = (float)(1.0D / Math.tan(Math.toRadians(fieldOfViewDegrees) * 0.5D));
        Matrix4f matrix = new Matrix4f();
        matrix.m00 = f / aspect;
        matrix.m11 = f;
        matrix.m22 = (far + near) / (near - far);
        matrix.m23 = 2.0F * far * near / (near - far);
        matrix.m32 = -1.0F;
        matrix.m33 = 0.0F;
        return matrix;
    }

    public static Matrix4f orthographic(float left, float right, float bottom, float top, float near, float far) {
        Matrix4f matrix = new Matrix4f();
        matrix.m00 = 2.0F / (right - left);
        matrix.m11 = 2.0F / (top - bottom);
        matrix.m22 = -2.0F / (far - near);
        matrix.m03 = -(right + left) / (right - left);
        matrix.m13 = -(top + bottom) / (top - bottom);
        matrix.m23 = -(far + near) / (far - near);
        return matrix;
    }

    public Matrix4f setIdentity() {
        m00 = 1; m01 = 0; m02 = 0; m03 = 0;
        m10 = 0; m11 = 1; m12 = 0; m13 = 0;
        m20 = 0; m21 = 0; m22 = 1; m23 = 0;
        m30 = 0; m31 = 0; m32 = 0; m33 = 1;
        return this;
    }

    public Matrix4f multiply(Matrix4f other) {
        float[] a = new float[] {m00, m01, m02, m03, m10, m11, m12, m13, m20, m21, m22, m23, m30, m31, m32, m33};
        float[] b = new float[] {other.m00, other.m01, other.m02, other.m03, other.m10, other.m11, other.m12, other.m13, other.m20, other.m21, other.m22, other.m23, other.m30, other.m31, other.m32, other.m33};
        float[] out = new float[16];
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                out[row * 4 + col] =
                    a[row * 4 + 0] * b[0 * 4 + col] +
                    a[row * 4 + 1] * b[1 * 4 + col] +
                    a[row * 4 + 2] * b[2 * 4 + col] +
                    a[row * 4 + 3] * b[3 * 4 + col];
            }
        }
        m00 = out[0]; m01 = out[1]; m02 = out[2]; m03 = out[3];
        m10 = out[4]; m11 = out[5]; m12 = out[6]; m13 = out[7];
        m20 = out[8]; m21 = out[9]; m22 = out[10]; m23 = out[11];
        m30 = out[12]; m31 = out[13]; m32 = out[14]; m33 = out[15];
        return this;
    }

    public Matrix4f multiply(Quaternion q) {
        Matrix4f rot = q.toMatrix();
        return multiply(rot);
    }

    public Matrix4f multiply(float scale) {
        m00 *= scale; m01 *= scale; m02 *= scale; m03 *= scale;
        m10 *= scale; m11 *= scale; m12 *= scale; m13 *= scale;
        m20 *= scale; m21 *= scale; m22 *= scale; m23 *= scale;
        m30 *= scale; m31 *= scale; m32 *= scale; m33 *= scale;
        return this;
    }

    public Matrix4f transpose() {
        float value = m01; m01 = m10; m10 = value;
        value = m02; m02 = m20; m20 = value;
        value = m03; m03 = m30; m30 = value;
        value = m12; m12 = m21; m21 = value;
        value = m13; m13 = m31; m31 = value;
        value = m23; m23 = m32; m32 = value;
        return this;
    }

    public boolean invert() {
        double[][] augmented = {
            {m00, m01, m02, m03, 1, 0, 0, 0},
            {m10, m11, m12, m13, 0, 1, 0, 0},
            {m20, m21, m22, m23, 0, 0, 1, 0},
            {m30, m31, m32, m33, 0, 0, 0, 1}
        };
        for (int column = 0; column < 4; ++column) {
            int pivotRow = column;
            for (int row = column + 1; row < 4; ++row) {
                if (Math.abs(augmented[row][column]) > Math.abs(augmented[pivotRow][column])) {
                    pivotRow = row;
                }
            }
            double pivot = augmented[pivotRow][column];
            if (pivot == 0.0D || !Double.isFinite(pivot)) {
                return false;
            }
            double[] swap = augmented[column];
            augmented[column] = augmented[pivotRow];
            augmented[pivotRow] = swap;
            for (int entry = 0; entry < 8; ++entry) {
                augmented[column][entry] /= pivot;
            }
            for (int row = 0; row < 4; ++row) {
                if (row != column) {
                    double factor = augmented[row][column];
                    for (int entry = 0; entry < 8; ++entry) {
                        augmented[row][entry] -= factor * augmented[column][entry];
                    }
                }
            }
        }
        m00 = (float)augmented[0][4]; m01 = (float)augmented[0][5];
        m02 = (float)augmented[0][6]; m03 = (float)augmented[0][7];
        m10 = (float)augmented[1][4]; m11 = (float)augmented[1][5];
        m12 = (float)augmented[1][6]; m13 = (float)augmented[1][7];
        m20 = (float)augmented[2][4]; m21 = (float)augmented[2][5];
        m22 = (float)augmented[2][6]; m23 = (float)augmented[2][7];
        m30 = (float)augmented[3][4]; m31 = (float)augmented[3][5];
        m32 = (float)augmented[3][6]; m33 = (float)augmented[3][7];
        return true;
    }

    public Matrix4f translate(float x, float y, float z) {
        m03 += m00 * x + m01 * y + m02 * z;
        m13 += m10 * x + m11 * y + m12 * z;
        m23 += m20 * x + m21 * y + m22 * z;
        m33 += m30 * x + m31 * y + m32 * z;
        return this;
    }

    public Matrix4f translate(Vector3f vector) {
        return this.translate(vector.x, vector.y, vector.z);
    }

    public Matrix4f scale(float x, float y, float z) {
        m00 *= x; m10 *= x; m20 *= x; m30 *= x;
        m01 *= y; m11 *= y; m21 *= y; m31 *= y;
        m02 *= z; m12 *= z; m22 *= z; m32 *= z;
        return this;
    }
}
