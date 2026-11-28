package com.mojang.blaze3d.font;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryUtil;

/** TrueType font provider using the bundled stb_truetype rasterizer. */
@OnlyIn(Dist.CLIENT)
public final class TrueTypeGlyphProvider implements GlyphProvider {
    private final ByteBuffer fontData;
    private final STBTTFontinfo fontInfo;
    private final float scale;
    private final float oversample;
    private final float shiftX;
    private final float shiftY;
    private final float ascent;
    private final String skip;
    private final IntSet supported = new IntOpenHashSet();

    public TrueTypeGlyphProvider(ByteBuffer fontData, STBTTFontinfo fontInfo, float size, float oversample,
            float shiftX, float shiftY, String skip) {
        this.fontData = fontData;
        this.fontInfo = fontInfo;
        this.scale = STBTruetype.stbtt_ScaleForPixelHeight(fontInfo, size * oversample);
        this.oversample = oversample;
        this.shiftX = shiftX;
        this.shiftY = shiftY;
        this.skip = skip;
        int[] ascent = new int[1];
        int[] descent = new int[1];
        int[] lineGap = new int[1];
        STBTruetype.stbtt_GetFontVMetrics(fontInfo, ascent, descent, lineGap);
        this.ascent = ascent[0] * this.scale / oversample;
        Set<Integer> excluded = new HashSet<>();
        skip.codePoints().forEach(excluded::add);
        for (int codepoint = 32; codepoint <= 0xFFFF; ++codepoint) {
            if (!excluded.contains(codepoint) && STBTruetype.stbtt_FindGlyphIndex(fontInfo, codepoint) != 0) {
                this.supported.add(codepoint);
            }
        }
    }

    @Nullable
    @Override
    public GlyphInfo getGlyph(int codepoint) {
        if (codepoint < 0 || codepoint > Character.MAX_CODE_POINT || this.skip.indexOf(codepoint) >= 0
                || STBTruetype.stbtt_FindGlyphIndex(this.fontInfo, codepoint) == 0) {
            return null;
        }
        int[] advanceWidth = new int[1];
        int[] leftSideBearing = new int[1];
        STBTruetype.stbtt_GetCodepointHMetrics(this.fontInfo, codepoint, advanceWidth, leftSideBearing);
        return new GlyphInfo() {
            @Override
            public float getAdvance() {
                return advanceWidth[0] * TrueTypeGlyphProvider.this.scale / TrueTypeGlyphProvider.this.oversample
                        + TrueTypeGlyphProvider.this.shiftX;
            }

            @Override
            public BakedGlyph bake(java.util.function.Function<SheetGlyphInfo, BakedGlyph> stitch) {
                int[] width = new int[1];
                int[] height = new int[1];
                int[] offsetX = new int[1];
                int[] offsetY = new int[1];
                ByteBuffer bitmap = STBTruetype.stbtt_GetCodepointBitmap(TrueTypeGlyphProvider.this.fontInfo,
                        TrueTypeGlyphProvider.this.scale, TrueTypeGlyphProvider.this.scale, codepoint,
                        width, height, offsetX, offsetY);
                int pixelWidth = Math.max(1, width[0]);
                int pixelHeight = Math.max(1, height[0]);
                NativeImage image = new NativeImage(NativeImage.Format.ALPHA, pixelWidth, pixelHeight, false);
                if (bitmap != null) {
                    for (int y = 0; y < height[0]; ++y) {
                        for (int x = 0; x < width[0]; ++x) {
                            int coverage = bitmap.get(y * width[0] + x) & 255;
                            image.setPixelRGBA(x, y, NativeImage.combine(coverage, 0, 0, 0));
                        }
                    }
                    STBTruetype.stbtt_FreeBitmap(bitmap);
                }
                image.untrack();
                int glyphWidth = width[0];
                int glyphHeight = height[0];
                return stitch.apply(new SheetGlyphInfo() {
                    @Override public int getPixelWidth() { return pixelWidth; }
                    @Override public int getPixelHeight() { return pixelHeight; }
                    @Override public boolean isColored() { return false; }
                    @Override public float getOversample() { return TrueTypeGlyphProvider.this.oversample; }
                    @Override public float getBearingX() { return offsetX[0] / TrueTypeGlyphProvider.this.oversample + TrueTypeGlyphProvider.this.shiftX; }
                    @Override public float getBearingY() { return offsetY[0] / TrueTypeGlyphProvider.this.oversample + TrueTypeGlyphProvider.this.ascent + TrueTypeGlyphProvider.this.shiftY; }
                    @Override public float getRight() { return this.getBearingX() + (float)glyphWidth / this.getOversample(); }
                    @Override public float getDown() { return this.getBearingY() + (float)glyphHeight / this.getOversample(); }
                    @Override
                    public void upload(int x, int y) {
                        try { image.upload(0, x, y, false); }
                        finally { image.close(); }
                    }
                });
            }
        };
    }

    @Override
    public IntSet getSupportedGlyphs() {
        return this.supported;
    }

    @Override
    public void close() {
        this.fontInfo.free();
        MemoryUtil.memFree(this.fontData);
    }
}
