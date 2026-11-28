package com.mojang.blaze3d.shaders;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengles.GLES20;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;

public class Program implements AutoCloseable {
    public enum Type {
        VERTEX(".vsh", GLES20.GL_VERTEX_SHADER), FRAGMENT(".fsh", GLES20.GL_FRAGMENT_SHADER);
        private final String extension;
        private final int glType;
        private final Map<String, Program> programs = new HashMap<>();
        Type(String extension, int glType) { this.extension = extension; this.glType = glType; }
        public String getExtension() { return extension; }
        public Map<String, Program> getPrograms() { return programs; }
    }

    private final Type type;
    private final String name;
    private final int id;

    protected Program(Type type, String name, int id) { this.type = type; this.name = name; this.id = id; }
    public int getId() { return id; }
    public String getName() { return name; }
    public Type getType() { return type; }

    public static Program compileShader(Type type, String name, InputStream input, String sourcePack, GlslPreprocessor preprocessor) throws IOException {
        String source = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        source = preprocessor.process(source);
        source = toGlslEs(source);
        return compile(type, name, source, sourcePack, false);
    }

    /**
     * Minecraft's shader sources target desktop GLSL 1.50. The desktop runtime
     * creates an OpenGL ES 3.0 context, so convert the assembled source to GLSL
     * ES 3.00. Imported .glsl files also start with "#version 150"; after the
     * preprocessor inlines them those extra version directives have to be
     * removed, otherwise the compiler rejects every directive after the first.
     */
    public static String toGlslEs(String source) {
        if (source.startsWith("\uFEFF")) {
            source = source.substring(1);
        }
        String normalized = source.replace("\r\n", "\n").replace('\r', '\n');
        // GLSL ES 3.00 does not implicitly convert an integer vector to a
        // floating point vector for arithmetic. The vanilla light.glsl include
        // (used by nearly every core shader) divides an ivec2 lightmap
        // coordinate by a float, which desktop GLSL accepts but ES 3.00
        // rejects. Convert it to an explicit vec2 before compiling.
        normalized = normalized.replace("uv / 256.0", "vec2(uv) / 256.0");
        // Several vanilla vertex shaders copy the integer lightmap coordinate
        // (UV2, an ivec2) straight into the floating point texCoord2 varying.
        // Desktop GLSL converts that implicitly, GLSL ES 3.00 does not.
        normalized = normalized.replaceAll("\\btexCoord2\\s*=\\s*UV2\\s*;", "texCoord2 = vec2(UV2);");
        StringBuilder out = new StringBuilder(normalized.length() + 128);
        boolean versionWritten = false;
        for (String line : normalized.split("\n", -1)) {
            if (line.trim().startsWith("#version")) {
                if (!versionWritten) {
                    out.append("#version 300 es\n");
                    out.append("precision highp float;\n");
                    out.append("precision highp int;\n");
                    out.append("precision highp sampler2D;\n");
                    versionWritten = true;
                }
                continue;
            }
            out.append(line).append('\n');
        }
        if (!versionWritten) {
            StringBuilder prefixed = new StringBuilder();
            prefixed.append("#version 300 es\n");
            prefixed.append("precision highp float;\n");
            prefixed.append("precision highp int;\n");
            prefixed.append("precision highp sampler2D;\n");
            prefixed.append(out);
            return prefixed.toString();
        }
        return out.toString();
    }

    protected static Program compile(Type type, String name, String source, String sourcePack, boolean effect) throws IOException {
        int shader = GLES20.glCreateShader(type.glType);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        if (GLES20.glGetShaderi(shader, GLES20.GL_COMPILE_STATUS) == GLES20.GL_FALSE) {
            String message = GLES20.glGetShaderInfoLog(shader);
            GLES20.glDeleteShader(shader);
            throw new IOException("Could not compile " + type + " shader '" + name + "' from " + sourcePack + ": " + message);
        }
        Program program = effect ? new EffectProgram(type, name, shader) : new Program(type, name, shader);
        type.programs.put(name, program);
        return program;
    }

    public void attachToShader(Shader shader) { GLES20.glAttachShader(shader.getId(), id); }
    public void attachToEffect(Shader shader) { GLES20.glAttachShader(shader.getId(), id); }
    public void close() { GLES20.glDeleteShader(id); type.programs.remove(name, this); }
}
