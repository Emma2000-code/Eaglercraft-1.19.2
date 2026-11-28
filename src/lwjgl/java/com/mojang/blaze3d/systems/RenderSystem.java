package com.mojang.blaze3d.systems;

import java.nio.ByteBuffer;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.opengles.GLES20;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

public final class RenderSystem {
    private static final ConcurrentLinkedQueue<RenderCall> RENDER_CALLS = new ConcurrentLinkedQueue<>();
    private static boolean replayingRenderCalls;
    private static final int[] shaderTextures = new int[12];
    private static final PoseStack modelViewStack = new PoseStack();
    private static volatile Thread renderThread;
    private static volatile Thread gameThread;
    private static volatile ShaderInstance shader;
    private static Matrix4f projectionMatrix = new Matrix4f();
    private static float shaderRed = 1.0F;
    private static float shaderGreen = 1.0F;
    private static float shaderBlue = 1.0F;
    private static float shaderAlpha = 1.0F;
    private static Matrix4f textureMatrix = new Matrix4f();
    private static final Matrix3f inverseViewRotationMatrix = new Matrix3f();
    private static float shaderFogStart;
    private static float shaderFogEnd = 1.0F;
    private static final float[] shaderFogColor = new float[] { 0.0F, 0.0F, 0.0F, 0.0F };
    private static FogShape shaderFogShape = FogShape.SPHERE;
    private static float shaderGameTime;
    private static Matrix4f backupProjectionMatrix;
    private static final Vector3f diffuseLight0 = new Vector3f(0.2F, 1.0F, -0.7F);
    private static final Vector3f diffuseLight1 = new Vector3f(-0.2F, 1.0F, 0.7F);

    private RenderSystem() {
    }

    @FunctionalInterface
    public interface RenderCall extends Runnable {
    }

    public static void initRenderThread() {
        renderThread = Thread.currentThread();
    }

    public static net.minecraft.util.TimeSource.NanoTimeSource initBackendSystem() {
        return System::nanoTime;
    }

    public static void initRenderer(int debugVerbosity, boolean synchronous) {
        initRenderThread();
        GLES20.glGetString(GLES20.GL_VERSION);
    }

    public static void setErrorCallback(GLFWErrorCallbackI callback) {
        GLFW.glfwSetErrorCallback(callback);
    }

    public static String getBackendDescription() {
        return net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime.getGLRenderer();
    }

    public static String getApiDescription() {
        return net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime.getGLVersion();
    }

    public static String getCapsString() {
        return String.join(", ", net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.dumpActiveExtensions());
    }

    public static void beginInitialization() {
        assertOnRenderThread();
        maxSupportedTextureSize();
    }

    public static void finishInitialization() {
        assertOnRenderThread();
        replayQueue();
    }

    public static void initGameThread(boolean gameThreadIsRenderThread) {
        gameThread = Thread.currentThread();
        if (gameThreadIsRenderThread) {
            renderThread = gameThread;
        }
    }

    public static boolean isOnRenderThread() {
        return renderThread == null || renderThread == Thread.currentThread();
    }

    public static boolean isOnRenderThreadOrInit() {
        return isOnRenderThread();
    }

    public static boolean isOnGameThread() {
        return gameThread == null || gameThread == Thread.currentThread();
    }

    public static boolean isOnGameThreadOrInit() {
        return isOnGameThread();
    }

    public static void assertOnRenderThread() {
        if (!isOnRenderThread()) {
            throw new IllegalStateException("Render operation called from a non-render thread");
        }
        if (renderThread == null) {
            renderThread = Thread.currentThread();
        }
        replayQueue();
    }

    public static void assertOnRenderThreadOrInit() {
        assertOnRenderThread();
    }

    public static void assertOnGameThread() {
        if (!isOnGameThread()) {
            throw new IllegalStateException("Game operation called from a non-game thread");
        }
        if (gameThread == null) {
            gameThread = Thread.currentThread();
        }
    }

    public static void assertOnGameThreadOrInit() {
        assertOnGameThread();
    }

    public static void recordRenderCall(RenderCall call) {
        if (isOnRenderThread()) {
            call.run();
        } else {
            RENDER_CALLS.add(call);
        }
    }

    public static void replayQueue() {
        if (!isOnRenderThread()) {
            throw new IllegalStateException("Render queue may only be replayed on the render thread");
        }
        // A GL call made by a queued render call can assert the render thread
        // again. Re-entering the queue here would run unrelated queued work in
        // the middle of an operation (for example while TextureManager is
        // iterating its texture map). Let the outermost drain handle the queue.
        if (replayingRenderCalls) {
            return;
        }
        replayingRenderCalls = true;
        try {
            RenderCall call;
            while ((call = RENDER_CALLS.poll()) != null) {
                call.run();
            }
        } finally {
            replayingRenderCalls = false;
        }
    }

    public static void enableBlend() {
        assertOnRenderThread();
        GlStateManager.enableBlend();
    }

    public static void disableBlend() {
        assertOnRenderThread();
        GlStateManager.disableBlend();
    }

    public static void blendEquation(int equation) {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglBlendEquation(equation);
    }

    public static void runAsFancy(Runnable action) {
        action.run();
    }

    public static void setupOverlayColor(IntSupplier textureSupplier, int overlayTextureUnit) {
        assertOnRenderThread();
        int previous = GlStateManager._getActiveTexture();
        GlStateManager._activeTexture(GLES20.GL_TEXTURE0 + 1);
        GlStateManager._bindTexture(textureSupplier.getAsInt());
        GlStateManager._activeTexture(previous);
        if (shader != null) {
            shader.setSampler("Sampler2", textureSupplier.getAsInt());
            shader.apply();
        }
    }

    public static void teardownOverlayColor() {
        assertOnRenderThread();
        if (shader != null) {
            shader.setSampler("Sampler2", null);
            shader.apply();
        }
    }

    public static void defaultBlendFunc() {
        blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }

    public static void blendFunc(GlStateManager.SourceFactor source, GlStateManager.DestFactor destination) {
        assertOnRenderThread();
        GlStateManager.blendFunc(source.value(), destination.value());
    }

    public static void blendFunc(int source, int destination) {
        assertOnRenderThread();
        GlStateManager.blendFunc(source, destination);
    }

    public static void blendFuncSeparate(GlStateManager.SourceFactor sourceColor,
                                         GlStateManager.DestFactor destinationColor,
                                         GlStateManager.SourceFactor sourceAlpha,
                                         GlStateManager.DestFactor destinationAlpha) {
        assertOnRenderThread();
        GlStateManager.tryBlendFuncSeparate(sourceColor.value(), destinationColor.value(),
                sourceAlpha.value(), destinationAlpha.value());
    }

    public static void enableDepthTest() {
        assertOnRenderThread();
        GlStateManager.enableDepth();
    }

    public static void disableDepthTest() {
        assertOnRenderThread();
        GlStateManager.disableDepth();
    }

    public static void depthMask(boolean enabled) {
        assertOnRenderThread();
        GlStateManager.depthMask(enabled);
    }

    public static void depthFunc(int function) {
        assertOnRenderThread();
        GlStateManager.depthFunc(function);
    }

    public static void enableCull() {
        assertOnRenderThread();
        GlStateManager.enableCull();
    }

    public static void disableCull() {
        assertOnRenderThread();
        GlStateManager.disableCull();
    }

    public static void cullFace(int mode) {
        assertOnRenderThread();
        GlStateManager.cullFace(mode);
    }

    public static void enableTexture() {
        assertOnRenderThread();
        GlStateManager.enableTexture2D();
    }

    public static void disableTexture() {
        assertOnRenderThread();
        GlStateManager.disableTexture2D();
    }

    public static void enableScissor(int x, int y, int width, int height) {
        assertOnRenderThread();
        GLES20.glEnable(GLES20.GL_SCISSOR_TEST);
        GLES20.glScissor(x, y, width, height);
    }

    public static void disableScissor() {
        assertOnRenderThread();
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
    }

    public static void viewport(int x, int y, int width, int height) {
        assertOnRenderThread();
        GlStateManager.viewport(x, y, width, height);
    }

    public static void clearColor(float red, float green, float blue, float alpha) {
        assertOnRenderThread();
        GlStateManager.clearColor(red, green, blue, alpha);
    }

    public static void clearDepth(double depth) {
        assertOnRenderThread();
        GlStateManager.clearDepth((float)depth);
    }

    public static void clear(int mask, boolean checkError) {
        assertOnRenderThread();
        GlStateManager.clear(mask);
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglColorMask(red, green, blue, alpha);
    }

    public static void polygonOffset(float factor, float units) {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglPolygonOffset(factor, units);
    }

    public static void enablePolygonOffset() {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglEnable(GLES20.GL_POLYGON_OFFSET_FILL);
    }

    public static void disablePolygonOffset() {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglDisable(GLES20.GL_POLYGON_OFFSET_FILL);
    }

    public static void texParameter(int target, int parameter, int value) {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglTexParameteri(target, parameter, value);
    }

    private static volatile int maxSupportedTextureSize = -1;

    public static int maxSupportedTextureSize() {
        int cached = maxSupportedTextureSize;
        if (cached != -1) {
            return cached;
        }
        if (!isOnRenderThread()) {
            // Resource reload workers construct TextureAtlas instances and need
            // this value, but they must never issue GL calls. By the time the
            // game is running the render thread has always populated the cache.
            // Fall back to the ES 3.0 guaranteed minimum if it somehow has not.
            return 2048;
        }
        assertOnRenderThread();
        int size = net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglGetInteger(net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_MAX_TEXTURE_SIZE);
        if (size <= 0) {
            size = 2048;
        }
        maxSupportedTextureSize = size;
        return size;
    }

    public static void setTextureMatrix(Matrix4f matrix) {
        assertOnRenderThread();
        textureMatrix = new Matrix4f(matrix);
        if (shader != null && shader.TEXTURE_MATRIX != null) {
            shader.TEXTURE_MATRIX.set(textureMatrix);
            shader.apply();
        }
    }

    public static void resetTextureMatrix() {
        setTextureMatrix(new Matrix4f());
    }

    public static Matrix4f getTextureMatrix() { return new Matrix4f(textureMatrix); }
    public static Vector4f getShaderColor() { return new Vector4f(shaderRed, shaderGreen, shaderBlue, shaderAlpha); }

    public static void setShaderFogStart(float value) {
        shaderFogStart = value;
        if (shader != null && shader.FOG_START != null) { shader.FOG_START.set(value); shader.apply(); }
    }

    public static float getShaderFogStart() { return shaderFogStart; }
    public static void setShaderFogEnd(float value) {
        shaderFogEnd = value;
        if (shader != null && shader.FOG_END != null) { shader.FOG_END.set(value); shader.apply(); }
    }

    public static float getShaderFogEnd() { return shaderFogEnd; }
    public static void setShaderFogColor(float red, float green, float blue) {
        shaderFogColor[0] = red; shaderFogColor[1] = green; shaderFogColor[2] = blue; shaderFogColor[3] = 1.0F;
        if (shader != null && shader.FOG_COLOR != null) { shader.FOG_COLOR.set(shaderFogColor); shader.apply(); }
    }

    public static float[] getShaderFogColor() { return shaderFogColor.clone(); }
    public static void setShaderFogShape(FogShape value) {
        shaderFogShape = value;
        if (shader != null && shader.FOG_SHAPE != null) { shader.FOG_SHAPE.set(value.getIndex()); shader.apply(); }
    }

    public static FogShape getShaderFogShape() { return shaderFogShape; }
    public static void setShaderGameTime(long gameTime, float partialTick) {
        shaderGameTime = ((gameTime % 24000L) + partialTick) / 24000.0F;
        if (shader != null && shader.GAME_TIME != null) { shader.GAME_TIME.set(shaderGameTime); shader.apply(); }
    }

    public static float getShaderGameTime() { return shaderGameTime; }
    public static void setInverseViewRotationMatrix(Matrix3f matrix) {
        inverseViewRotationMatrix.m00 = matrix.m00; inverseViewRotationMatrix.m01 = matrix.m01; inverseViewRotationMatrix.m02 = matrix.m02;
        inverseViewRotationMatrix.m10 = matrix.m10; inverseViewRotationMatrix.m11 = matrix.m11; inverseViewRotationMatrix.m12 = matrix.m12;
        inverseViewRotationMatrix.m20 = matrix.m20; inverseViewRotationMatrix.m21 = matrix.m21; inverseViewRotationMatrix.m22 = matrix.m22;
        if (shader != null && shader.INVERSE_VIEW_ROTATION_MATRIX != null) { shader.INVERSE_VIEW_ROTATION_MATRIX.set(inverseViewRotationMatrix); shader.apply(); }
    }

    public static void backupProjectionMatrix() { backupProjectionMatrix = new Matrix4f(projectionMatrix); }
    public static void restoreProjectionMatrix() { if (backupProjectionMatrix != null) setProjectionMatrix(backupProjectionMatrix); }

    public static void pixelStore(int parameter, int value) {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglPixelStorei(parameter, value);
    }

    public static void readPixels(int x, int y, int width, int height, int format, int type, ByteBuffer pixels) {
        assertOnRenderThread();
        GLES20.glReadPixels(x, y, width, height, format, type, pixels);
    }

    public static void setShaderColor(float red, float green, float blue, float alpha) {
        assertOnRenderThread();
        shaderRed = red;
        shaderGreen = green;
        shaderBlue = blue;
        shaderAlpha = alpha;
        if (shader != null && shader.COLOR_MODULATOR != null) {
            shader.COLOR_MODULATOR.set(red, green, blue, alpha);
            shader.apply();
        }
    }

    public static void setShader(Supplier<ShaderInstance> shaderSupplier) {
        assertOnRenderThread();
        ShaderInstance next = shaderSupplier.get();
        if (next == null) {
            // Vanilla 1.19.2 allows clearing the active shader. LevelRenderer builds
            // its sky/star buffers before GameRenderer.preloadUiShader() has run, so
            // the shader suppliers return null here. No draw calls happen while the
            // buffers are built; unbinding the program is the correct behavior.
            shader = null;
            GLES20.glUseProgram(0);
            return;
        }
        shader = next;
        setupShaderLights(next);
        applyShaderUniforms(next);
        next.apply();
    }

    public static void setShaderLights(Vector3f diffuseLight0, Vector3f diffuseLight1) {
        assertOnRenderThread();
        RenderSystem.diffuseLight0.set(diffuseLight0);
        RenderSystem.diffuseLight1.set(diffuseLight1);
        if (shader != null) {
            setupShaderLights(shader);
        }
    }

    public static void setupShaderLights(ShaderInstance shaderInstance) {
        if (shaderInstance == null) {
            return;
        }
        if (shaderInstance.LIGHT0_DIRECTION != null) {
            shaderInstance.LIGHT0_DIRECTION.set(diffuseLight0.x, diffuseLight0.y, diffuseLight0.z);
        }
        if (shaderInstance.LIGHT1_DIRECTION != null) {
            shaderInstance.LIGHT1_DIRECTION.set(diffuseLight1.x, diffuseLight1.y, diffuseLight1.z);
        }
    }

    public static void setupDefaultState(int x, int y, int width, int height) {
        assertOnRenderThreadOrInit();
        GlStateManager._enableDepthTest();
        GlStateManager._depthFunc(515);
        GlStateManager._disableCull();
        GlStateManager._enableBlend();
        defaultBlendFunc();
        GlStateManager._viewport(x, y, width, height);
    }

    public static ShaderInstance getShader() {
        return shader;
    }

    public static void setShaderTexture(int slot, ResourceLocation texture) {
        checkTextureSlot(slot);
        assertOnRenderThread();
        GlStateManager.setActiveTexture(33984 + slot);
        Minecraft.getInstance().getTextureManager().bindForSetup(texture);
        shaderTextures[slot] = Minecraft.getInstance().getTextureManager().getTexture(texture).getId();
        GlStateManager.setActiveTexture(33984);
    }

    public static void setShaderTexture(int slot, int texture) {
        checkTextureSlot(slot);
        assertOnRenderThread();
        shaderTextures[slot] = texture;
        GlStateManager.setActiveTexture(33984 + slot);
        GlStateManager.bindTexture(texture);
        GlStateManager.setActiveTexture(33984);
    }

    public static int getShaderTexture(int slot) {
        checkTextureSlot(slot);
        return shaderTextures[slot];
    }


    public static void activeTexture(int texture) {
        assertOnRenderThread();
        GlStateManager.setActiveTexture(texture);
    }

    public static void bindTexture(int texture) {
        assertOnRenderThread();
        GlStateManager.bindTexture(texture);
    }

    public static void lineWidth(float width) {
        assertOnRenderThread();
        net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL._wglLineWidth(width);
    }

    public static void limitDisplayFPS(int framesPerSecond) {
        assertOnRenderThread();
        Minecraft.getInstance().getWindow().setFramerateLimit(framesPerSecond);
    }

    /**
     * Renders the 3D debug crosshair drawn when the F3 overlay is enabled. The
     * crosshair is a pair of perpendicular lines lying in the view plane, drawn with
     * the {@code rendertype_lines} shader so that it is lit and depth-tested against
     * the world like the vanilla debug overlay produces.
     */
    public static void renderCrosshair(int width) {
        assertOnRenderThread();
        float half = (float) width * 0.5F;
        ShaderInstance lines = net.minecraft.client.renderer.GameRenderer.getRendertypeLinesShader();
        setShader(() -> lines);
        lineWidth((float) width);
        enableBlend();
        defaultBlendFunc();
        depthFunc(519);
        depthMask(false);
        disableCull();
        setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferbuilder = renderThreadTesselator().getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
        vertexLine(bufferbuilder, -half, half, 0.0D, half, half, 0.0D, 255);
        vertexLine(bufferbuilder, half, half, 0.0D, half, -half, 0.0D, 255);
        vertexLine(bufferbuilder, half, -half, 0.0D, -half, -half, 0.0D, 255);
        vertexLine(bufferbuilder, -half, -half, 0.0D, -half, half, 0.0D, 255);
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(bufferbuilder.end());

        depthMask(true);
        depthFunc(515);
        enableCull();
        lineWidth(1.0F);
    }

    private static void vertexLine(BufferBuilder builder, double x1, double y1, double z1, double x2,
            double y2, double z2, int color) {
        float dx = (float) (x2 - x1);
        float dy = (float) (y2 - y1);
        float dz = (float) (z2 - z1);
        float len = (float) Math.sqrt((double) (dx * dx + dy * dy + dz * dz));
        if (len < 1.0E-5F) {
            dx = 0.0F;
            dy = 0.0F;
            dz = 1.0F;
        } else {
            dx /= len;
            dy /= len;
            dz /= len;
        }
        int r = (color >> 16) & 255;
        int g = (color >> 8) & 255;
        int b = color & 255;
        builder.vertex(x1, y1, z1).color(r, g, b, 255).normal(dx, dy, dz).endVertex();
        builder.vertex(x2, y2, z2).color(r, g, b, 255).normal(dx, dy, dz).endVertex();
    }

    public static PoseStack getModelViewStack() {
        return modelViewStack;
    }

    public static void applyModelViewMatrix() {
        assertOnRenderThread();
        if (shader != null && shader.MODEL_VIEW_MATRIX != null) {
            shader.MODEL_VIEW_MATRIX.set(modelViewStack.last().pose());
            shader.apply();
        }
    }

    public static void setProjectionMatrix(Matrix4f matrix) {
        assertOnRenderThread();
        projectionMatrix = new Matrix4f(matrix);
        if (shader != null && shader.PROJECTION_MATRIX != null) {
            shader.PROJECTION_MATRIX.set(projectionMatrix);
            shader.apply();
        }
    }

    public static Matrix4f getProjectionMatrix() {
        return new Matrix4f(projectionMatrix);
    }

    public static Tesselator renderThreadTesselator() {
        return Tesselator.getInstance();
    }

    private static void applyShaderUniforms(ShaderInstance target) {
        if (target.MODEL_VIEW_MATRIX != null) {
            target.MODEL_VIEW_MATRIX.set(modelViewStack.last().pose());
        }
        if (target.PROJECTION_MATRIX != null) {
            target.PROJECTION_MATRIX.set(projectionMatrix);
        }
        if (target.COLOR_MODULATOR != null) {
            target.COLOR_MODULATOR.set(shaderRed, shaderGreen, shaderBlue, shaderAlpha);
        }
        if (target.TEXTURE_MATRIX != null) {
            target.TEXTURE_MATRIX.set(textureMatrix);
        }
        if (target.FOG_START != null) target.FOG_START.set(shaderFogStart);
        if (target.FOG_END != null) target.FOG_END.set(shaderFogEnd);
        if (target.FOG_COLOR != null) target.FOG_COLOR.set(shaderFogColor);
        if (target.FOG_SHAPE != null) target.FOG_SHAPE.set(shaderFogShape.getIndex());
        if (target.GAME_TIME != null) target.GAME_TIME.set(shaderGameTime);
        if (target.INVERSE_VIEW_ROTATION_MATRIX != null) target.INVERSE_VIEW_ROTATION_MATRIX.set(inverseViewRotationMatrix);
    }

    public static void checkTextureSlot(int slot) {
        if (slot < 0 || slot >= shaderTextures.length) {
            throw new IllegalArgumentException("Texture slot is out of range: " + slot);
        }
    }
}
