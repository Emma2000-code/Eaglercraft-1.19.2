package com.mojang.blaze3d.shaders;

public interface Shader {
    int getId();
    String getName();
    Program getVertexProgram();
    Program getFragmentProgram();
    void attachToProgram();
    void markDirty();
}
