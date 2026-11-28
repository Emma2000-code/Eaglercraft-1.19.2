package com.mojang.blaze3d.shaders;

import java.util.Arrays;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector4f;
import com.mojang.math.Vector3f;
import org.lwjgl.opengles.GLES20;
import org.lwjgl.system.MemoryStack;
import java.nio.FloatBuffer;

public class Uniform extends AbstractUniform implements AutoCloseable {
    private final String name;
    private final int type;
    private final float[] floats = new float[16];
    private final int[] ints = new int[4];
    private int location = -1;
    private boolean dirty = true;
    private final Shader owner;

    public Uniform(String name, int type, int count, Shader owner) {
        this.name = name;
        this.type = type;
        this.owner = owner;
    }

    public String getName() { return name; }
    public void setLocation(int location) { this.location = location; this.dirty = true; }
    private void changed() { dirty = true; owner.markDirty(); }
    public void set(float value) { floats[0] = value; changed(); }
    public void set(float x, float y) { floats[0] = x; floats[1] = y; changed(); }
    public void set(float x, float y, float z) { floats[0] = x; floats[1] = y; floats[2] = z; changed(); }
    public void set(float x, float y, float z, float w) { floats[0] = x; floats[1] = y; floats[2] = z; floats[3] = w; changed(); }
    public void set(int value) { ints[0] = value; changed(); }
    public void set(int x, int y) { ints[0] = x; ints[1] = y; changed(); }
    public void set(int x, int y, int z) { ints[0] = x; ints[1] = y; ints[2] = z; changed(); }
    public void set(int x, int y, int z, int w) { ints[0] = x; ints[1] = y; ints[2] = z; ints[3] = w; changed(); }
    public void set(float[] values) { Arrays.fill(floats, 0.0F); System.arraycopy(values, 0, floats, 0, Math.min(values.length, floats.length)); changed(); }
    public void set(Matrix4f m) {
        floats[0]=m.m00; floats[1]=m.m10; floats[2]=m.m20; floats[3]=m.m30;
        floats[4]=m.m01; floats[5]=m.m11; floats[6]=m.m21; floats[7]=m.m31;
        floats[8]=m.m02; floats[9]=m.m12; floats[10]=m.m22; floats[11]=m.m32;
        floats[12]=m.m03; floats[13]=m.m13; floats[14]=m.m23; floats[15]=m.m33; changed();
    }
    public void set(Matrix3f m) {
        floats[0]=m.m00; floats[1]=m.m10; floats[2]=m.m20;
        floats[3]=m.m01; floats[4]=m.m11; floats[5]=m.m21;
        floats[6]=m.m02; floats[7]=m.m12; floats[8]=m.m22; changed();
    }
    public void set(Vector4f v) { set(v.x, v.y, v.z, v.w); }
    public void set(Vector3f v) { set(v.x, v.y, v.z); }
    public void setSafe(int x, int y, int z, int w) { set(x, y, z, w); }
    public void setSafe(float x, float y, float z, float w) { set(x, y, z, w); }

    public void upload() {
        if (!dirty || location < 0) return;
        switch (type) {
            case 0: GLES20.glUniform1i(location, ints[0]); break;
            case 1: GLES20.glUniform2i(location, ints[0], ints[1]); break;
            case 2: GLES20.glUniform3i(location, ints[0], ints[1], ints[2]); break;
            case 3: GLES20.glUniform4i(location, ints[0], ints[1], ints[2], ints[3]); break;
            case 4: GLES20.glUniform1f(location, floats[0]); break;
            case 5: GLES20.glUniform2f(location, floats[0], floats[1]); break;
            case 6: GLES20.glUniform3f(location, floats[0], floats[1], floats[2]); break;
            case 7: GLES20.glUniform4f(location, floats[0], floats[1], floats[2], floats[3]); break;
            case 8: matrixUpload(2); break;
            case 9: matrixUpload(3); break;
            case 10: matrixUpload(4); break;
            default: throw new IllegalStateException("Unknown shader uniform type " + type + " for " + name);
        }
        dirty = false;
    }

    private void matrixUpload(int size) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = stack.mallocFloat(size * size);
            buffer.put(floats, 0, size * size).flip();
            if (size == 2) GLES20.glUniformMatrix2fv(location, false, buffer);
            else if (size == 3) GLES20.glUniformMatrix3fv(location, false, buffer);
            else GLES20.glUniformMatrix4fv(location, false, buffer);
        }
    }

    public static int getTypeFromString(String type) {
        switch (type) {
            case "int": return 0; case "ivec2": return 1; case "ivec3": return 2; case "ivec4": return 3;
            case "float": return 4; case "vec2": return 5; case "vec3": return 6; case "vec4": return 7;
            case "matrix2x2": return 8; case "matrix3x3": return 9; case "matrix4x4": return 10;
            default: throw new IllegalArgumentException("Unknown uniform type: " + type);
        }
    }
    public static int glGetUniformLocation(int program, String name) { return GLES20.glGetUniformLocation(program, name); }
    public static int glGetAttribLocation(int program, String name) { return GLES20.glGetAttribLocation(program, name); }
    public static void glBindAttribLocation(int program, int index, String name) { GLES20.glBindAttribLocation(program, index, name); }
    public static void uploadInteger(int location, int value) { if (location >= 0) GLES20.glUniform1i(location, value); }
    public void close() { }
}
