package com.mojang.blaze3d.platform;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL;
import net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengles.GLES20;

/** LWJGL implementation of the Minecraft 1.19 render-state entry points. */
public final class GlStateManager {
    private static int activeTexture = GLES20.GL_TEXTURE0;

    public enum SourceFactor {
        CONSTANT_ALPHA(RealOpenGLEnums.GL_CONSTANT_ALPHA), CONSTANT_COLOR(RealOpenGLEnums.GL_CONSTANT_COLOR),
        DST_ALPHA(RealOpenGLEnums.GL_DST_ALPHA), DST_COLOR(RealOpenGLEnums.GL_DST_COLOR), ONE(RealOpenGLEnums.GL_ONE),
        ONE_MINUS_CONSTANT_ALPHA(RealOpenGLEnums.GL_ONE_MINUS_CONSTANT_ALPHA),
        ONE_MINUS_CONSTANT_COLOR(RealOpenGLEnums.GL_ONE_MINUS_CONSTANT_COLOR),
        ONE_MINUS_DST_ALPHA(RealOpenGLEnums.GL_ONE_MINUS_DST_ALPHA),
        ONE_MINUS_DST_COLOR(RealOpenGLEnums.GL_ONE_MINUS_DST_COLOR),
        ONE_MINUS_SRC_ALPHA(RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA),
        ONE_MINUS_SRC_COLOR(RealOpenGLEnums.GL_ONE_MINUS_SRC_COLOR), SRC_ALPHA(RealOpenGLEnums.GL_SRC_ALPHA),
        SRC_ALPHA_SATURATE(RealOpenGLEnums.GL_SRC_ALPHA_SATURATE), SRC_COLOR(RealOpenGLEnums.GL_SRC_COLOR),
        ZERO(RealOpenGLEnums.GL_ZERO);
        private final int value;
        SourceFactor(int value) { this.value = value; }
        public int value() { return value; }
    }

    public enum DestFactor {
        CONSTANT_ALPHA(RealOpenGLEnums.GL_CONSTANT_ALPHA), CONSTANT_COLOR(RealOpenGLEnums.GL_CONSTANT_COLOR),
        DST_ALPHA(RealOpenGLEnums.GL_DST_ALPHA), DST_COLOR(RealOpenGLEnums.GL_DST_COLOR), ONE(RealOpenGLEnums.GL_ONE),
        ONE_MINUS_CONSTANT_ALPHA(RealOpenGLEnums.GL_ONE_MINUS_CONSTANT_ALPHA),
        ONE_MINUS_CONSTANT_COLOR(RealOpenGLEnums.GL_ONE_MINUS_CONSTANT_COLOR),
        ONE_MINUS_DST_ALPHA(RealOpenGLEnums.GL_ONE_MINUS_DST_ALPHA),
        ONE_MINUS_DST_COLOR(RealOpenGLEnums.GL_ONE_MINUS_DST_COLOR),
        ONE_MINUS_SRC_ALPHA(RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA),
        ONE_MINUS_SRC_COLOR(RealOpenGLEnums.GL_ONE_MINUS_SRC_COLOR), SRC_ALPHA(RealOpenGLEnums.GL_SRC_ALPHA),
        SRC_COLOR(RealOpenGLEnums.GL_SRC_COLOR), ZERO(RealOpenGLEnums.GL_ZERO);
        private final int value;
        DestFactor(int value) { this.value = value; }
        public int value() { return value; }
    }

    private GlStateManager() { }

    public static void _enableDepthTest() { enableDepth(); }
    public static void _disableDepthTest() { disableDepth(); }
    public static void _depthMask(boolean enabled) { depthMask(enabled); }
    public static void _depthFunc(int function) { depthFunc(function); }
    public static void _enableBlend() { enableBlend(); }
    public static void _disableBlend() { disableBlend(); }
    public static void _blendFunc(int source, int destination) { blendFunc(source, destination); }
    public static void _blendFuncSeparate(int sc, int dc, int sa, int da) { tryBlendFuncSeparate(sc, dc, sa, da); }
    public static void _enableCull() { enableCull(); }
    public static void _disableCull() { disableCull(); }
    public static void _cullFace(int mode) { cullFace(mode); }
    public static void _enableTexture() { }
    public static void _disableTexture() { }
    public static void _activeTexture(int texture) { activeTexture = texture; setActiveTexture(texture); }
    public static int _getActiveTexture() { return activeTexture; }
    public static void _bindTexture(int texture) { bindTexture(texture); }
    public static void _texParameter(int target, int parameter, int value) { PlatformOpenGL._wglTexParameteri(target, parameter, value); }
    public static void _viewport(int x, int y, int width, int height) { viewport(x, y, width, height); }
    public static void _clearColor(float r, float g, float b, float a) { clearColor(r, g, b, a); }
    public static void _clearDepth(double depth) { clearDepth((float) depth); }
    public static void _clear(int mask, boolean checkError) { clear(mask); }
    public static void _clear(int mask) { clear(mask); }
    public static void _clearColor(float r, float g, float b, float a, boolean checkError) { clearColor(r, g, b, a); }
    public static void _colorMask(boolean r, boolean g, boolean b, boolean a) { colorMask(r, g, b, a); }
    public static void _polygonOffset(float factor, float units) { doPolygonOffset(factor, units); }
    public static void _enablePolygonOffset() { enablePolygonOffset(); }
    public static void _disablePolygonOffset() { disablePolygonOffset(); }
    public static void _color4f(float r, float g, float b, float a) { color(r, g, b, a); }

    public static void enableDepth() { PlatformOpenGL._wglEnable(GLES20.GL_DEPTH_TEST); }
    public static void disableDepth() { PlatformOpenGL._wglDisable(GLES20.GL_DEPTH_TEST); }
    public static void depthMask(boolean enabled) { PlatformOpenGL._wglDepthMask(enabled); }
    public static void depthFunc(int function) { PlatformOpenGL._wglDepthFunc(function); }
    public static void enableBlend() { PlatformOpenGL._wglEnable(GLES20.GL_BLEND); }
    public static void disableBlend() { PlatformOpenGL._wglDisable(GLES20.GL_BLEND); }
    public static void blendFunc(int source, int destination) { PlatformOpenGL._wglBlendFunc(source, destination); }
    public static void tryBlendFuncSeparate(int sc, int dc, int sa, int da) { PlatformOpenGL._wglBlendFuncSeparate(sc, dc, sa, da); }
    public static void enableCull() { PlatformOpenGL._wglEnable(GLES20.GL_CULL_FACE); }
    public static void disableCull() { PlatformOpenGL._wglDisable(GLES20.GL_CULL_FACE); }
    public static void cullFace(int mode) { PlatformOpenGL._wglCullFace(mode); }
    public static void enableTexture2D() { }
    public static void disableTexture2D() { }
    public static void setActiveTexture(int texture) { activeTexture = texture; PlatformOpenGL._wglActiveTexture(texture); }
    public static void bindTexture(int texture) { GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture); }
    public static void viewport(int x, int y, int width, int height) { PlatformOpenGL._wglViewport(x, y, width, height); }
    public static void clearColor(float r, float g, float b, float a) { PlatformOpenGL._wglClearColor(r, g, b, a); }
    public static void clearDepth(float depth) { PlatformOpenGL._wglClearDepth(depth); }
    public static void clear(int mask) { PlatformOpenGL._wglClear(mask); }
    public static void colorMask(boolean r, boolean g, boolean b, boolean a) { PlatformOpenGL._wglColorMask(r, g, b, a); }
    public static void doPolygonOffset(float factor, float units) { PlatformOpenGL._wglPolygonOffset(factor, units); }
    public static void enablePolygonOffset() { PlatformOpenGL._wglEnable(GLES20.GL_POLYGON_OFFSET_FILL); }
    public static void disablePolygonOffset() { PlatformOpenGL._wglDisable(GLES20.GL_POLYGON_OFFSET_FILL); }
    public static void color(float r, float g, float b, float a) {
        RenderSystem.setShaderColor(r, g, b, a);
    }
}
