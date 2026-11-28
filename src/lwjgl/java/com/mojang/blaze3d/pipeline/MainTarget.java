package com.mojang.blaze3d.pipeline;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The primary render target that the game renders the world into. It always
 * carries a depth attachment and, unlike the resizeable post-processing targets,
 * is created once at startup at the initial window size and only reallocated when
 * the window resolution changes.
 */
@OnlyIn(Dist.CLIENT)
public class MainTarget extends RenderTarget {
    public MainTarget(int width, int height) {
        super(width, height, true, net.minecraft.Util.getPlatform() == net.minecraft.Util.OS.OSX);
    }
}
