package com.mojang.blaze3d.vertex;

import java.util.ArrayDeque;
import java.util.Deque;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;

public class PoseStack {
    private final Deque<Pose> poses = new ArrayDeque<>();

    public PoseStack() {
        this.poses.addLast(new Pose(new Matrix4f(), new Matrix3f()));
    }

    public void pushPose() {
        Pose pose = this.last();
        this.poses.addLast(new Pose(new Matrix4f(pose.pose), new Matrix3f(pose.normal)));
    }

    public void popPose() {
        if (this.poses.size() == 1) {
            throw new IllegalStateException("Pose stack underflow");
        }
        this.poses.removeLast();
    }

    public Pose last() {
        return this.poses.getLast();
    }

    public boolean clear() {
        boolean balanced = this.poses.size() == 1;
        this.poses.clear();
        this.poses.addLast(new Pose(new Matrix4f(), new Matrix3f()));
        return balanced;
    }

    public void setIdentity() {
        // Backed by Eaglercraft's GlStateManager, which models the legacy
        // `glLoadIdentity()` operation: it only resets the matrix on top of
        // the current stack and must not truncate the stack. Minecraft calls
        // setIdentity() on the shared model-view stack inside an existing
        // push/pop pair (e.g. GameRenderer.render() while Minecraft.runTick()
        // has already pushed a pose), so discarding the whole stack here made
        // the matching popPose() in runTick() underflow.
        this.last().pose().setIdentity();
        this.last().normal().setIdentity();
    }

    public void translate(double x, double y, double z) {
        this.last().pose.translate((float)x, (float)y, (float)z);
    }

    public void scale(float x, float y, float z) {
        Pose pose = this.last();
        pose.pose.scale(x, y, z);
        if (x == y && y == z) {
            if (x < 0.0F) {
                pose.normal.scale(-1.0F);
            }
        } else {
            pose.normal.scale(1.0F / x, 1.0F / y, 1.0F / z);
            pose.normal.normalize();
        }
    }

    public void mulPose(Quaternion quaternion) {
        Pose pose = this.last();
        pose.pose.multiply(quaternion);
        pose.normal.mul(quaternion);
    }

    public void mulPoseMatrix(Matrix4f matrix) {
        Pose pose = this.last();
        pose.pose.multiply(matrix);
        Matrix3f normalTransform = new Matrix3f(matrix);
        if (!normalTransform.invert()) {
            throw new IllegalArgumentException("Pose matrix has a singular normal transform");
        }
        normalTransform.transpose();
        pose.normal.mul(normalTransform);
    }

    public static final class Pose {
        private final Matrix4f pose;
        private final Matrix3f normal;

        private Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        public Matrix4f pose() {
            return this.pose;
        }

        public Matrix3f normal() {
            return this.normal;
        }
    }
}
