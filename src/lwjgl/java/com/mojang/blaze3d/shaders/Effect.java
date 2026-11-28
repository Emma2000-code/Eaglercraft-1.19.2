package com.mojang.blaze3d.shaders;

public interface Effect extends Shader {
    Uniform getUniform(String name);
    AbstractUniform safeGetUniform(String name);
    void apply();
    void clear();
}
