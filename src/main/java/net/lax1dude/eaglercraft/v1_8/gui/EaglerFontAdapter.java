package net.lax1dude.eaglercraft.v1_8.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;

public final class EaglerFontAdapter {
	private Font font;
	private PoseStack poseStack;
	public int FONT_HEIGHT;

	void bind(Font font, PoseStack poseStack) {
		this.font = font;
		this.poseStack = poseStack;
		this.FONT_HEIGHT = font == null ? 0 : font.lineHeight;
	}

	public int getStringWidth(String text) {
		return font().width(text);
	}

	public int getCharWidth(char character) {
		return font().width(String.valueOf(character));
	}

	public int drawString(String text, float x, float y, int color) {
		return font().draw(poseStack(), text, x, y, color);
	}

	public int drawStringWithShadow(String text, float x, float y, int color) {
		return font().drawShadow(poseStack(), text, x, y, color);
	}

	Font font() {
		if (font == null) {
			throw new IllegalStateException("The Eagler font adapter has not been initialized");
		}
		return font;
	}

	PoseStack poseStack() {
		if (poseStack == null) {
			throw new IllegalStateException("The Eagler font adapter is not in a render callback");
		}
		return poseStack;
	}
}
