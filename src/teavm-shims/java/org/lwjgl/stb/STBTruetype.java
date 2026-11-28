package org.lwjgl.stb;

import java.nio.ByteBuffer;

/**
 * Minimal pure-Java stand-in for the stb_truetype entry points used by the
 * client font loader. Only the metrics needed to lay out glyphs are
 * implemented; bitmap rasterisation is not available in the browser build, so
 * {@link #stbtt_GetCodepointBitmap} reports an empty glyph and the bitmap font
 * providers remain the ones that supply visible text.
 */
public final class STBTruetype {

	private STBTruetype() {
	}

	public static boolean stbtt_InitFont(STBTTFontinfo info, ByteBuffer data) {
		if (info == null || data == null) {
			return false;
		}
		ByteBuffer duplicate = data.duplicate();
		byte[] bytes = new byte[duplicate.remaining()];
		duplicate.get(bytes);
		info.fontData = bytes;
		if (bytes.length < 4) {
			return false;
		}
		int tag = ((bytes[0] & 255) << 24) | ((bytes[1] & 255) << 16) | ((bytes[2] & 255) << 8) | (bytes[3] & 255);
		return tag == 0x00010000 || tag == 0x74727565 || tag == 0x4F54544F || tag == 0x74746366;
	}

	public static float stbtt_ScaleForPixelHeight(STBTTFontinfo info, float height) {
		return height <= 0.0f ? 1.0f : height / 16.0f;
	}

	public static void stbtt_GetFontVMetrics(STBTTFontinfo info, int[] ascent, int[] descent, int[] lineGap) {
		if (ascent != null && ascent.length > 0) {
			ascent[0] = 12;
		}
		if (descent != null && descent.length > 0) {
			descent[0] = -4;
		}
		if (lineGap != null && lineGap.length > 0) {
			lineGap[0] = 0;
		}
	}

	public static int stbtt_FindGlyphIndex(STBTTFontinfo info, int codepoint) {
		if (info == null || info.fontData == null) {
			return 0;
		}
		return codepoint >= 0 && codepoint < 0xFFFF ? Math.max(1, codepoint + 1) : 0;
	}

	public static void stbtt_GetCodepointHMetrics(STBTTFontinfo info, int codepoint, int[] advanceWidth,
			int[] leftSideBearing) {
		if (advanceWidth != null && advanceWidth.length > 0) {
			advanceWidth[0] = 8;
		}
		if (leftSideBearing != null && leftSideBearing.length > 0) {
			leftSideBearing[0] = 0;
		}
	}

	public static ByteBuffer stbtt_GetCodepointBitmap(STBTTFontinfo info, float scaleX, float scaleY, int codepoint,
			int[] width, int[] height, int[] xoff, int[] yoff) {
		if (width != null && width.length > 0) {
			width[0] = 0;
		}
		if (height != null && height.length > 0) {
			height[0] = 0;
		}
		if (xoff != null && xoff.length > 0) {
			xoff[0] = 0;
		}
		if (yoff != null && yoff.length > 0) {
			yoff[0] = 0;
		}
		return null;
	}

	public static void stbtt_FreeBitmap(ByteBuffer bitmap) {
	}

	public static void stbtt_FreeBitmap(ByteBuffer bitmap, long userdata) {
	}
}
