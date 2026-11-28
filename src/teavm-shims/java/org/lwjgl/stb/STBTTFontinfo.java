package org.lwjgl.stb;

/** Browser stand-in for the stb_truetype font info handle. */
public class STBTTFontinfo {

	byte[] fontData;

	public long address() {
		return 0L;
	}

	public void free() {
	}

	public static STBTTFontinfo malloc() {
		return new STBTTFontinfo();
	}

	public static STBTTFontinfo create() {
		return new STBTTFontinfo();
	}
}
