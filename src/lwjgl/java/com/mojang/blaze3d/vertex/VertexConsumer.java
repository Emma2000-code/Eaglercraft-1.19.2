package com.mojang.blaze3d.vertex;

import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import net.minecraft.client.renderer.block.model.BakedQuad;

public interface VertexConsumer {
    VertexConsumer vertex(double x, double y, double z);

    VertexConsumer color(int red, int green, int blue, int alpha);

    default VertexConsumer color(int argb) {
        return this.color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
    }

    VertexConsumer uv(float u, float v);

    VertexConsumer overlayCoords(int u, int v);

    VertexConsumer uv2(int u, int v);

    VertexConsumer normal(float x, float y, float z);

    void endVertex();

    void defaultColor(int red, int green, int blue, int alpha);

    void unsetDefaultColor();

    void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                float u, float v, int overlay, int light, float normalX, float normalY, float normalZ);

    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue,
                             int packedOverlay, int packedLight) {
        int[] data = quad.getVertices();
        if (data.length % 8 != 0) {
            throw new IllegalArgumentException("Baked quad vertex data must contain eight integers per vertex");
        }
        for (int i = 0; i < data.length; i += 8) {
            float x = Float.intBitsToFloat(data[i]);
            float y = Float.intBitsToFloat(data[i + 1]);
            float z = Float.intBitsToFloat(data[i + 2]);
            int bakedColor = data[i + 3];
            float u = Float.intBitsToFloat(data[i + 4]);
            float v = Float.intBitsToFloat(data[i + 5]);
            int light = data[i + 6] == 0 ? packedLight : data[i + 6];
            int bakedNormal = data[i + 7];
            float vertexRed = ((bakedColor >> 16) & 255) / 255.0F * red;
            float vertexGreen = ((bakedColor >> 8) & 255) / 255.0F * green;
            float vertexBlue = (bakedColor & 255) / 255.0F * blue;
            float nx = (byte)(bakedNormal & 255) / 127.0F;
            float ny = (byte)(bakedNormal >> 8 & 255) / 127.0F;
            float nz = (byte)(bakedNormal >> 16 & 255) / 127.0F;
            this.vertex(pose.pose(), x, y, z);
            this.color(vertexRed, vertexGreen, vertexBlue, ((bakedColor >>> 24) & 255) / 255.0F);
            this.uv(u, v);
            this.overlayCoords(packedOverlay & 0xFFFF, packedOverlay >>> 16 & 0xFFFF);
            this.uv2(light & 0xFFFF, light >>> 16 & 0xFFFF);
            this.normal(pose.normal(), nx, ny, nz);
            this.endVertex();
        }
    }

    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness,
                             float red, float green, float blue, int[] lights,
                             int packedOverlay, boolean useQuadColor) {
        if (brightness.length != 4 || lights.length != 4) {
            throw new IllegalArgumentException("Bulk quad brightness and light arrays must each have four entries");
        }
        int[] data = quad.getVertices();
        if (data.length != 32) {
            throw new IllegalArgumentException("Baked quad vertex data must contain four vertices");
        }
        for (int i = 0; i < 4; ++i) {
            int offset = i * 8;
            float x = Float.intBitsToFloat(data[offset]);
            float y = Float.intBitsToFloat(data[offset + 1]);
            float z = Float.intBitsToFloat(data[offset + 2]);
            int bakedColor = data[offset + 3];
            float bakedRed = useQuadColor ? ((bakedColor >> 16) & 255) / 255.0F : 1.0F;
            float bakedGreen = useQuadColor ? ((bakedColor >> 8) & 255) / 255.0F : 1.0F;
            float bakedBlue = useQuadColor ? (bakedColor & 255) / 255.0F : 1.0F;
            float u = Float.intBitsToFloat(data[offset + 4]);
            float v = Float.intBitsToFloat(data[offset + 5]);
            int bakedNormal = data[offset + 7];
            float nx = (byte)(bakedNormal & 255) / 127.0F;
            float ny = (byte)(bakedNormal >> 8 & 255) / 127.0F;
            float nz = (byte)(bakedNormal >> 16 & 255) / 127.0F;
            this.vertex(pose.pose(), x, y, z);
            this.color(bakedRed * red * brightness[i], bakedGreen * green * brightness[i],
                    bakedBlue * blue * brightness[i], ((bakedColor >>> 24) & 255) / 255.0F);
            this.uv(u, v);
            this.overlayCoords(packedOverlay);
            this.uv2(lights[i]);
            this.normal(pose.normal(), nx, ny, nz);
            this.endVertex();
        }
    }

    default VertexConsumer vertex(Matrix4f pose, float x, float y, float z) {
        return this.vertex(
            pose.m00 * x + pose.m01 * y + pose.m02 * z + pose.m03,
            pose.m10 * x + pose.m11 * y + pose.m12 * z + pose.m13,
            pose.m20 * x + pose.m21 * y + pose.m22 * z + pose.m23
        );
    }

    default VertexConsumer color(float red, float green, float blue, float alpha) {
        return this.color((int)(red * 255.0F), (int)(green * 255.0F), (int)(blue * 255.0F), (int)(alpha * 255.0F));
    }

    default VertexConsumer overlayCoords(int packed) {
        return this.overlayCoords(packed & 0xFFFF, packed >>> 16 & 0xFFFF);
    }

    default VertexConsumer uv2(int packed) {
        return this.uv2(packed & 0xFFFF, packed >>> 16 & 0xFFFF);
    }

    default VertexConsumer normal(Matrix3f normal, float x, float y, float z) {
        return this.normal(
            normal.m00 * x + normal.m01 * y + normal.m02 * z,
            normal.m10 * x + normal.m11 * y + normal.m12 * z,
            normal.m20 * x + normal.m21 * y + normal.m22 * z
        );
    }
}
