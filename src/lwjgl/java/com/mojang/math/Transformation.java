package com.mojang.math;

/** Matrix-backed affine transform used by 1.19 block and item model baking. */
public class Transformation {
    private static final Transformation IDENTITY = new Transformation(new Matrix4f());
    private final Matrix4f matrix;

    public Transformation(Vector3f translation, Quaternion rotation, Vector3f scale, Quaternion leftRotation) {
        Matrix4f result = new Matrix4f();
        if (translation != null) result.translate(translation.x, translation.y, translation.z);
        if (leftRotation != null) result.multiply(leftRotation.toMatrix());
        if (rotation != null) result.multiply(rotation.toMatrix());
        if (scale != null) result.scale(scale.x, scale.y, scale.z);
        this.matrix = result;
    }

    public Transformation(Matrix4f matrix) {
        this.matrix = new Matrix4f(matrix);
    }

    public static Transformation identity() {
        return IDENTITY;
    }

    public Matrix4f getMatrix() {
        return new Matrix4f(matrix);
    }

    public Transformation compose(Transformation other) {
        Matrix4f result = new Matrix4f(matrix);
        result.multiply(other.matrix);
        return new Transformation(result);
    }

    public Transformation inverse() {
        Matrix4f result = new Matrix4f(matrix);
        return result.invert() ? new Transformation(result) : null;
    }
}
