package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengles.GLES20;

public final class BlendMode {
    private final int srcRgb, dstRgb, srcAlpha, dstAlpha, equation;

    public BlendMode() { this(GLES20.GL_ONE, GLES20.GL_ZERO, GLES20.GL_ONE, GLES20.GL_ZERO, GLES20.GL_FUNC_ADD); }
    public BlendMode(int source, int destination, int equation) { this(source, destination, source, destination, equation); }
    public BlendMode(int srcRgb, int dstRgb, int srcAlpha, int dstAlpha, int equation) {
        this.srcRgb=srcRgb; this.dstRgb=dstRgb; this.srcAlpha=srcAlpha; this.dstAlpha=dstAlpha; this.equation=equation;
    }

    public void apply() {
        if (srcRgb == GLES20.GL_ONE && dstRgb == GLES20.GL_ZERO && srcAlpha == GLES20.GL_ONE && dstAlpha == GLES20.GL_ZERO) {
            RenderSystem.disableBlend();
        } else {
            RenderSystem.enableBlend();
            RenderSystem.blendEquation(equation);
            RenderSystem.blendFuncSeparate(sourceFactor(srcRgb), destinationFactor(dstRgb), sourceFactor(srcAlpha), destinationFactor(dstAlpha));
        }
    }

    private static GlStateManager.SourceFactor sourceFactor(int value) {
        for (GlStateManager.SourceFactor factor : GlStateManager.SourceFactor.values()) if (factor.value() == value) return factor;
        throw new IllegalArgumentException("Unsupported source blend factor: " + value);
    }
    private static GlStateManager.DestFactor destinationFactor(int value) {
        for (GlStateManager.DestFactor factor : GlStateManager.DestFactor.values()) if (factor.value() == value) return factor;
        throw new IllegalArgumentException("Unsupported destination blend factor: " + value);
    }
    public static int stringToBlendFunc(String value) {
        switch (value) {
            case "add": return GLES20.GL_FUNC_ADD;
            case "subtract": return GLES20.GL_FUNC_SUBTRACT;
            case "reverse_subtract": return GLES20.GL_FUNC_REVERSE_SUBTRACT;
            case "min": return 32775;
            case "max": return 32776;
            default: throw new IllegalArgumentException("Unknown blend function: " + value);
        }
    }
    public static int stringToBlendFactor(String value) {
        switch (value) {
            case "zero": return GLES20.GL_ZERO; case "one": return GLES20.GL_ONE;
            // Vanilla 1.19.2 shader JSON uses the legacy compact names without
            // underscores (e.g. blit_screen.json's "srcalpha" and "1-srcalpha").
            // Keep the underscored spellings too for newer/third-party packs.
            case "srccolor": case "src_color": return GLES20.GL_SRC_COLOR;
            case "1-srccolor": case "one_minus_src_color": return GLES20.GL_ONE_MINUS_SRC_COLOR;
            case "dstcolor": case "dst_color": return GLES20.GL_DST_COLOR;
            case "1-dstcolor": case "one_minus_dst_color": return GLES20.GL_ONE_MINUS_DST_COLOR;
            case "srcalpha": case "src_alpha": return GLES20.GL_SRC_ALPHA;
            case "1-srcalpha": case "one_minus_src_alpha": return GLES20.GL_ONE_MINUS_SRC_ALPHA;
            case "dstalpha": case "dst_alpha": return GLES20.GL_DST_ALPHA;
            case "1-dstalpha": case "one_minus_dst_alpha": return GLES20.GL_ONE_MINUS_DST_ALPHA;
            case "constantcolor": case "constant_color": return GLES20.GL_CONSTANT_COLOR;
            case "1-constantcolor": case "one_minus_constant_color": return GLES20.GL_ONE_MINUS_CONSTANT_COLOR;
            case "constantalpha": case "constant_alpha": return GLES20.GL_CONSTANT_ALPHA;
            case "1-constantalpha": case "one_minus_constant_alpha": return GLES20.GL_ONE_MINUS_CONSTANT_ALPHA;
            case "srcalphasaturate": case "src_alpha_saturate": return GLES20.GL_SRC_ALPHA_SATURATE;
            default: throw new IllegalArgumentException("Unknown blend factor: " + value);
        }
    }
}
