package com.mojang.blaze3d.shaders;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class EffectProgram extends Program {
    EffectProgram(Type type, String name, int id) { super(type, name, id); }

    public static EffectProgram compileShader(Type type, String name, InputStream input, String sourcePack) throws IOException {
        String source = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        // Post-processing shaders reach the compiler through this path rather
        // than Program.compileShader, so they need the same desktop-GLSL to
        // GLSL ES 3.00 normalization.
        source = Program.toGlslEs(source);
        return (EffectProgram)Program.compile(type, name, source, sourcePack, true);
    }
}
