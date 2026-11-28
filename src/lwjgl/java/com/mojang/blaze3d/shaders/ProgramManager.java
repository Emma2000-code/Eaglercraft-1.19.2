package com.mojang.blaze3d.shaders;

import java.util.HashSet;
import java.util.Set;
import org.lwjgl.opengles.GLES20;

public final class ProgramManager {
    private static final Set<Integer> PROGRAMS = new HashSet<>();
    private ProgramManager() { }
    public static int createProgram() { int id = GLES20.glCreateProgram(); PROGRAMS.add(id); return id; }
    public static void glUseProgram(int id) { GLES20.glUseProgram(id); }
    public static void linkShader(Shader shader) {
        shader.attachToProgram();
        GLES20.glLinkProgram(shader.getId());
        if (GLES20.glGetProgrami(shader.getId(), GLES20.GL_LINK_STATUS) == GLES20.GL_FALSE) {
            throw new IllegalStateException("Could not link shader '" + shader.getName() + "': " + GLES20.glGetProgramInfoLog(shader.getId()));
        }
    }
    public static void releaseProgram(Shader shader) { GLES20.glDeleteProgram(shader.getId()); PROGRAMS.remove(shader.getId()); }
}
