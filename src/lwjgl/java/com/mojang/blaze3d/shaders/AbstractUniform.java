package com.mojang.blaze3d.shaders;

import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector4f;

public class AbstractUniform {
    public void set(float value) { }
    public void set(float x, float y) { }
    public void set(float x, float y, float z) { }
    public void set(float x, float y, float z, float w) { }
    public void set(int value) { }
    public void set(int x, int y) { }
    public void set(int x, int y, int z) { }
    public void set(int x, int y, int z, int w) { }
    public void set(float[] values) { }
    public void set(Matrix3f matrix) { }
    public void set(Matrix4f matrix) { }
    public void set(Vector4f vector) { }
}
