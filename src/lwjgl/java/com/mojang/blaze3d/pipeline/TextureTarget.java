package com.mojang.blaze3d.pipeline;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A {@link RenderTarget} backed by a plain texture with no depth or stencil
 * attachment. Used for every intermediate buffer in a post-processing chain
 * (clouds, translucent geometry, weather, particles...) where only colour is
 * needed.
 */
@OnlyIn(Dist.CLIENT)
public class TextureTarget extends RenderTarget {
    public TextureTarget(int width, int height, boolean useDepth, boolean onOsx) {
        super(width, height, useDepth, onOsx);
        this.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
    }
}
