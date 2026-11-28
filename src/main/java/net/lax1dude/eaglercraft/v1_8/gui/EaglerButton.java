package net.lax1dude.eaglercraft.v1_8.gui;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_SRC_ALPHA;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;

public class EaglerButton extends Button {
	public static final ResourceLocation buttonTextures = new ResourceLocation("textures/gui/widgets.png");

	public final int id;
	public int xPosition;
	public int yPosition;
	public int width;
	public int height;
	public boolean enabled = true;
	public String displayString;
	public boolean hovered;
	public float fontScale = 1.0F;

	private EaglerScreen screen;
	private PoseStack poseStack;

	public EaglerButton(int id, int x, int y, String text) {
		this(id, x, y, 200, 20, text);
	}

	public EaglerButton(int id, int x, int y, int width, int height, String text) {
		super(x, y, width, height, Component.literal(text == null ? "" : text), button -> {});
		this.id = id;
		this.xPosition = x;
		this.yPosition = y;
		this.width = width;
		this.height = height;
		this.displayString = text == null ? "" : text;
	}

	void bind(EaglerScreen screen) {
		this.screen = screen;
	}

	public void renderEagler(PoseStack poseStack, int mouseX, int mouseY) {
		this.poseStack = poseStack;
		syncWidgetState();
		this.drawButton(Minecraft.getInstance(), mouseX, mouseY);
		this.hovered = this.isHovered;
	}

	@Override
	public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
		this.poseStack = poseStack;
		drawButton(Minecraft.getInstance(), mouseX, mouseY);
	}

	public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
		syncWidgetState();
		if (!this.visible) {
			return;
		}

		Font font = minecraft.font;
		minecraft.getTextureManager().bindForSetup(buttonTextures);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
				&& mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
		this.isHovered = this.hovered;
		if (this.enabled && this.hovered) {
			Mouse.showCursor(EnumCursorType.HAND);
		}

		int hoverState = getHoverState(this.hovered);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		GlStateManager.blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		drawTexturedModalRect(this.xPosition, this.yPosition, 0, 46 + hoverState * 20,
				this.width / 2, this.height);
		drawTexturedModalRect(this.xPosition + this.width / 2, this.yPosition, 200 - this.width / 2,
				46 + hoverState * 20, this.width / 2, this.height);
		this.mouseDragged(minecraft, mouseX, mouseY);

		int color = !this.enabled ? 10526880 : this.hovered ? 16777120 : 14737632;
		if (fontScale == 1.0F) {
			drawCenteredString(font, this.displayString, this.xPosition + this.width / 2,
					this.yPosition + (this.height - 8) / 2, color);
		} else {
			float yScale = 1.0F + (fontScale - 1.0F) * 0.7F;
			poseStack().pushPose();
			poseStack().translate(this.xPosition + this.width / 2.0F,
					this.yPosition + (this.height - 8.0F * yScale) / 2.0F, 1.0F);
			poseStack().scale(fontScale, yScale, 1.0F);
			drawString(font, this.displayString, -font.width(this.displayString) / 2, 0, color);
			poseStack().popPose();
		}
	}

	protected void mouseDragged(Minecraft minecraft, int mouseX, int mouseY) {
	}

	public boolean mousePressed(Minecraft minecraft, int mouseX, int mouseY) {
		syncWidgetState();
		return this.active && this.visible && mouseX >= this.xPosition && mouseY >= this.yPosition
				&& mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
	}

	public void mouseReleased(int mouseX, int mouseY) {
	}

	protected int getHoverState(boolean isHovered) {
		return !this.enabled ? 0 : isHovered ? 2 : 1;
	}

	protected void drawTexturedModalRect(int x, int y, int u, int v, int width, int height) {
		GuiComponent.blit(poseStack(), x, y, 0, (float)u, (float)v, width, height, 256, 256);
	}

	protected void drawString(Font font, String text, int x, int y, int color) {
		GuiComponent.drawString(poseStack(), font, text, x, y, color);
	}

	protected void drawCenteredString(Font font, String text, int x, int y, int color) {
		GuiComponent.drawCenteredString(poseStack(), font, text, x, y, color);
	}

	@Override
	public void onPress() {
		if (screen != null) {
			screen.actionPerformed(this);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		syncWidgetState();
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		boolean released = super.mouseReleased(mouseX, mouseY, button);
		mouseReleased((int)mouseX, (int)mouseY);
		return released;
	}

	private void syncWidgetState() {
		this.x = this.xPosition;
		this.y = this.yPosition;
		super.setWidth(this.width);
		super.height = this.height;
		super.active = this.enabled;
		super.setMessage(Component.literal(this.displayString == null ? "" : this.displayString));
	}

	private PoseStack poseStack() {
		if (poseStack == null) {
			throw new IllegalStateException("The Eagler button is not in a render callback");
		}
		return poseStack;
	}
}
