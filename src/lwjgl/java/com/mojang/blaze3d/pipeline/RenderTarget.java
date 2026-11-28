package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.opengles.GLES20;
import org.lwjgl.opengles.GLES30;
import org.lwjgl.system.MemoryUtil;

/**
 * An off-screen OpenGL framebuffer with an optional colour texture, depth
 * attachment and (optionally) an 8-bit stencil buffer. The game renders into one
 * or more of these and then blits or samples them to compose the final frame.
 *
 * <p>This is a real GLES/OpenGL implementation: it allocates genuine texture and
 * renderbuffer objects through the LWJGL bindings and is what makes the desktop
 * renderer draw into the same intermediate targets vanilla Minecraft uses.
 */
@OnlyIn(Dist.CLIENT)
public class RenderTarget {
    /** Number of colour attachment points the main target reserves. */
    public static final int RADIANCE_FORMAT = 0;
    /** Depth attachment point index. */
    public static final int DEPTH_FORMAT = 1;

    public int width;
    public int height;
    /** Logical view size used by Minecraft's post-processing chains. */
    public int viewWidth;
    public int viewHeight;
    public final int frameBufferId;
    public final int colorTextureId;
    public final int depthBufferId;
    public int filterMode = GLES20.GL_LINEAR;
    public boolean useDepth = false;
    private float clearRed = 1.0F;
    private float clearGreen = 1.0F;
    private float clearBlue = 1.0F;
    private float clearAlpha = 0.0F;
    private boolean stencilEnabled = false;

    public RenderTarget(int width, int height, boolean useDepth, boolean onOsx) {
        this.width = width;
        this.height = height;
        this.viewWidth = width;
        this.viewHeight = height;
        this.useDepth = useDepth;
        this.frameBufferId = GLES20.glGenFramebuffers();
        this.colorTextureId = TextureUtil.generateTextureId();
        this.depthBufferId = useDepth ? GLES20.glGenRenderbuffers() : 0;
        this.createBuffers(onOsx);
    }

    /**
     * (Re)allocates the GPU storage for this target. Existing objects are reused;
     * only their storage is re-specified, which is what enables cheap on-the-fly
     * resizing when the window changes size.
     */
    public void createBuffers(boolean onOsx) {
        RenderSystem.assertOnRenderThreadOrInit();
        if (this.width <= 0 || this.height <= 0) {
            this.width = Math.max(1, this.width);
            this.height = Math.max(1, this.height);
            this.viewWidth = Math.max(1, this.viewWidth);
            this.viewHeight = Math.max(1, this.viewHeight);
        }
        if (this.stencilEnabled) {
            // Ask for a packed depth-stencil renderbuffer when stencil is required.
            GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, this.depthBufferId);
            GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, GLES30.GL_DEPTH24_STENCIL8, this.width,
                    this.height);
        } else if (this.useDepth) {
            GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, this.depthBufferId);
            GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, GLES20.GL_DEPTH_COMPONENT16, this.width,
                    this.height);
        }

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, this.colorTextureId);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, this.filterMode);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, this.filterMode);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES30.GL_RGBA8, this.width, this.height, 0, GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, this.frameBufferId);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D,
                this.colorTextureId, 0);
        if (this.useDepth) {
            int attachment = this.stencilEnabled ? GLES30.GL_DEPTH_STENCIL_ATTACHMENT
                    : GLES20.GL_DEPTH_ATTACHMENT;
            GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER, attachment, GLES20.GL_RENDERBUFFER,
                    this.depthBufferId);
        }

        this.checkStatus();
        this.viewport();
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, 0);
    }

    /** Verifies that the framebuffer is complete, throwing a descriptive error otherwise. */
    public void checkStatus() {
        if (this.width <= 0 || this.height <= 0) {
            return;
        }
        int status = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);
        if (status != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Framebuffer status check failed: " + status + " ("
                    + this.width + "x" + this.height + ", depth=" + this.useDepth + ")");
        }
    }

    /** @return the colour attachment texture id. */
    public int getColorTextureId() {
        return this.colorTextureId;
    }

    /** @return the depth attachment id, or {@code -1} when this target has no depth. */
    public int getDepthTextureId() {
        return this.useDepth ? this.depthBufferId : -1;
    }

    /** @return the underlying framebuffer object id. */
    public int getFrameBufferId() {
        return this.frameBufferId;
    }

    /** Selects the min/mag filter used by the colour texture. */
    public void setFilterMode(int filterMode) {
        RenderSystem.assertOnRenderThreadOrInit();
        this.filterMode = filterMode;
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, this.colorTextureId);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, filterMode);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, filterMode);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
    }

    /** Re-specifies the size of the colour/depth attachments. */
    public void resize(int width, int height, boolean onOsx) {
        RenderSystem.assertOnRenderThreadOrInit();
        if (width <= 0 || height <= 0) {
            width = Math.max(1, width);
            height = Math.max(1, height);
        }
        if (width == this.width && height == this.height) {
            return;
        }
        this.width = width;
        this.height = height;
        this.viewWidth = width;
        this.viewHeight = height;
        this.createBuffers(onOsx);
    }

    public void setClearColor(float red, float green, float blue, float alpha) {
        this.clearRed = red;
        this.clearGreen = green;
        this.clearBlue = blue;
        this.clearAlpha = alpha;
    }

    public void clear(boolean onOsx) {
        this.clear(onOsx, true);
    }

    /**
     * Clears the colour and depth attachments. When {@code clearColor} is true the
     * colour buffer is cleared using the configured clear colour; otherwise the
     * colour buffer is left untouched.
     */
    public void clear(boolean onOsx, boolean clearColor) {
        RenderSystem.assertOnRenderThreadOrInit();
        if (clearColor) {
            RenderSystem.clearColor(this.clearRed, this.clearGreen, this.clearBlue, this.clearAlpha);
        }
        RenderSystem.clear(GLES20.GL_COLOR_BUFFER_BIT | (this.useDepth ? GLES20.GL_DEPTH_BUFFER_BIT : 0)
                | (this.stencilEnabled ? GLES20.GL_STENCIL_BUFFER_BIT : 0), false);
    }

    /** Sets the viewport to this target's dimensions. */
    public void viewport() {
        RenderSystem.assertOnRenderThreadOrInit();
        RenderSystem.viewport(0, 0, this.width, this.height);
    }

    /**
     * Binds this framebuffer as the draw target.
     *
     * @param setViewport whether the GL viewport should follow this target.
     */
    public void bindWrite(boolean setViewport) {
        RenderSystem.assertOnRenderThreadOrInit();
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, this.frameBufferId);
        if (setViewport) {
            this.viewport();
        }
    }

    /** Binds the default framebuffer (the window backbuffer) as the draw target. */
    public void unbindWrite() {
        RenderSystem.assertOnRenderThreadOrInit();
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
    }

    /** Binds this target's colour texture for reading, used by post-processing. */
    public void bindRead() {
        RenderSystem.assertOnRenderThreadOrInit();
        GLES20.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, this.frameBufferId);
    }

    /** Restores the default read framebuffer. */
    public void unbindRead() {
        RenderSystem.assertOnRenderThreadOrInit();
        GLES20.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, 0);
    }

    public void blitToScreen(int width, int height) {
        this.blitToScreen(width, height, true);
    }

    /**
     * Blits this target's colour buffer to the window backbuffer.
     */
    public void blitToScreen(int width, int height, boolean blitColor) {
        RenderSystem.assertOnRenderThreadOrInit();
        if (width <= 0) {
            width = 1;
        }
        if (height <= 0) {
            height = 1;
        }
        if (this.width <= 0) {
            this.width = width;
        }
        if (this.height <= 0) {
            this.height = height;
        }
        GLES20.glBindFramebuffer(GLES30.GL_DRAW_FRAMEBUFFER, 0);
        GLES20.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, this.frameBufferId);
        GLES30.glBlitFramebuffer(0, 0, this.width, this.height, 0, 0, width, height,
                blitColor ? GLES20.GL_COLOR_BUFFER_BIT : 0, GLES20.GL_NEAREST);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        RenderSystem.viewport(0, 0, width, height);
    }

    /**
     * Copies the depth attachment of another target into this one. Used by the
     * transparency post-process so that sorted transparent geometry shares the
     * opaque pass's depth buffer.
     */
    public void copyDepthFrom(RenderTarget source) {
        RenderSystem.assertOnRenderThreadOrInit();
        if (source.useDepth && this.useDepth) {
            GLES20.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, source.frameBufferId);
            GLES20.glBindFramebuffer(GLES30.GL_DRAW_FRAMEBUFFER, this.frameBufferId);
            GLES30.glBlitFramebuffer(0, 0, source.width, source.height, 0, 0, this.width, this.height,
                    GLES20.GL_DEPTH_BUFFER_BIT, GLES20.GL_NEAREST);
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            this.viewport();
        }
    }

    /** Enables an 8-bit stencil attachment, reallocating the depth buffer. */
    public void enableStencil() {
        if (!this.stencilEnabled) {
            this.stencilEnabled = true;
            this.createBuffers(net.minecraft.Util.getPlatform() == net.minecraft.Util.OS.OSX);
        }
    }

    public boolean isStencilEnabled() {
        return this.stencilEnabled;
    }

    /** Releases every GL object owned by this target. */
    public void destroyBuffers() {
        RenderSystem.assertOnRenderThreadOrInit();
        this.unbindRead();
        TextureUtil.releaseTextureId(this.colorTextureId);
        if (this.depthBufferId != 0) {
            GLES20.glDeleteRenderbuffers(this.depthBufferId);
        }
        GLES20.glDeleteFramebuffers(this.frameBufferId);
    }

    /**
     * Reads the colour attachment back into CPU memory. Used by the screenshot
     * code; the pixels are returned bottom-up exactly as GL stores them.
     */
    @OnlyIn(Dist.CLIENT)
    public void downloadPixels(IntBuffer output) {
        RenderSystem.assertOnRenderThreadOrInit();
        this.bindRead();
        GLES20.glReadPixels(0, 0, this.width, this.height, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, output);
        this.unbindRead();
    }

    /** @return the packed colour of the pixel at (x, y) for the current state. */
    public float[] getClearColor() {
        return new float[] { this.clearRed, this.clearGreen, this.clearBlue, this.clearAlpha };
    }

    /** Utility mirroring vanilla: number of colour attachments. */
    public static int getMaxColorAttachments() {
        return GLES20.glGetInteger(GLES30.GL_MAX_COLOR_ATTACHMENTS);
    }

    /** @return the packed 32-bit colour of the most recently cleared pixel area. */
    public int[] makePixelArray() {
        int[] pixels = new int[this.width * this.height];
        IntBuffer buffer = MemoryUtil.memAllocInt(pixels.length);
        this.downloadPixels(buffer);
        buffer.get(pixels);
        MemoryUtil.memFree(buffer);
        return pixels;
    }

    /** Enables or disables colour writes; used before blitting depth-only passes. */
    public void setClearAlpha(float alpha) {
        this.clearAlpha = alpha;
    }

    /** Mirrors the vanilla helper used by the options preview renderer. */
    public void setColorWrite(boolean enabled) {
        GlStateManager.colorMask(enabled, enabled, enabled, enabled);
    }
}
