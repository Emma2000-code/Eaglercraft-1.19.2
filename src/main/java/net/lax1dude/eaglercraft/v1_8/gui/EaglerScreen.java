package net.lax1dude.eaglercraft.v1_8.gui;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.minecraft.EnumInputEvent;

public abstract class EaglerScreen extends Screen {
	public final Minecraft mc;
	public final EaglerFontAdapter fontRendererObj = new EaglerFontAdapter();
	public final List<EaglerButton> buttonList = new ButtonList();

	private PoseStack poseStack;

	protected EaglerScreen() {
		super(Component.empty());
		this.mc = Minecraft.getInstance();
	}

	public static void playButtonPressSound(Minecraft minecraft) {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	@Override
	protected void init() {
		fontRendererObj.bind(font, poseStack);
		initGui();
	}

	public void initGui() {
	}

	@Override
	public void tick() {
		super.tick();
		updateScreen();
	}

	public void updateScreen() {
	}

	@Override
	public void removed() {
		onGuiClosed();
		super.removed();
	}

	public void onGuiClosed() {
	}

	@Override
	public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
		this.poseStack = poseStack;
		fontRendererObj.bind(font, poseStack);
		drawScreen(mouseX, mouseY, partialTicks);
		super.render(poseStack, mouseX, mouseY, partialTicks);
	}

	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		for (int i = 0, l = buttonList.size(); i < l; ++i) {
			buttonList.get(i).drawButton(mc, mouseX, mouseY);
		}
	}

	protected void actionPerformed(EaglerButton button) {
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		boolean handled = super.mouseClicked(mouseX, mouseY, button);
		if (!handled && button == 0) {
			for (int i = 0, l = buttonList.size(); i < l; ++i) {
				EaglerButton eaglerButton = buttonList.get(i);
				if (eaglerButton.mousePressed(mc, (int)mouseX, (int)mouseY)) {
					playButtonPressSound(mc);
					eaglerButton.onPress();
					return true;
				}
			}
		}
		if (!handled) {
			mouseClicked((int)mouseX, (int)mouseY, button);
		}
		return handled;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		boolean handled = super.mouseReleased(mouseX, mouseY, button);
		for (int i = 0, l = buttonList.size(); i < l; ++i) {
			buttonList.get(i).mouseReleased((int)mouseX, (int)mouseY);
		}
		return handled;
	}

	protected void mouseClicked(int mouseX, int mouseY, int button) {
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
		if (!handled) {
			keyTyped('\0', keyCode);
		}
		return handled;
	}

	protected void keyTyped(char character, int keyCode) {
	}

	@Override
	public boolean charTyped(char character, int modifiers) {
		boolean handled = super.charTyped(character, modifiers);
		if (!handled) {
			keyTyped(character, 0);
		}
		return handled;
	}

	public void drawDefaultBackground() {
		renderBackground(poseStack());
	}

	public void drawRect(int left, int top, int right, int bottom, int color) {
		GuiComponent.fill(poseStack(), left, top, right, bottom, color);
	}

	protected void drawBackground() {
		drawDefaultBackground();
	}

	protected void drawBackground(int tint) {
		renderBackground(poseStack(), tint);
	}

	public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height) {
		GuiComponent.blit(poseStack(), x, y, 0, (float)u, (float)v, width, height, 256, 256);
	}

	public void drawString(EaglerFontAdapter renderer, String text, int x, int y, int color) {
		GuiComponent.drawString(poseStack(), renderer.font(), text, x, y, color);
	}

	public void drawCenteredString(EaglerFontAdapter renderer, String text, int x, int y, int color) {
		GuiComponent.drawCenteredString(poseStack(), renderer.font(), text, x, y, color);
	}

	protected void drawString(Font renderer, String text, int x, int y, int color) {
		GuiComponent.drawString(poseStack(), renderer, text, x, y, color);
	}

	protected void drawCenteredString(Font renderer, String text, int x, int y, int color) {
		GuiComponent.drawCenteredString(poseStack(), renderer, text, x, y, color);
	}

	public Font getFontRenderer() {
		return font;
	}

	public boolean doesGuiPauseGame() {
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return doesGuiPauseGame();
	}

	public boolean canCloseGui() {
		return true;
	}

	public boolean blockPTTKey() {
		return false;
	}

	public boolean showCopyPasteButtons() {
		return false;
	}

	public void fireInputEvent(EnumInputEvent event, String param) {
		GuiEventListener focused = getFocused();
		if (focused instanceof EditBox) {
			EditBox editBox = (EditBox)focused;
			switch (event) {
			case CLIPBOARD_COPY:
				EagRuntime.setClipboard(editBox.getHighlighted());
				break;
			case CLIPBOARD_PASTE:
				String clipboard = EagRuntime.getClipboard();
				if (clipboard != null) {
					editBox.insertText(clipboard);
				}
				break;
			}
		}
	}

	protected PoseStack poseStack() {
		if (poseStack == null) {
			throw new IllegalStateException("The Eagler screen is not in a render callback");
		}
		return poseStack;
	}

	public PoseStack getPoseStack() {
		return poseStack();
	}

	private final class ButtonList extends AbstractList<EaglerButton> {
		private final List<EaglerButton> buttons = new ArrayList<>();

		@Override
		public EaglerButton get(int index) {
			return buttons.get(index);
		}

		@Override
		public int size() {
			return buttons.size();
		}

		@Override
		public void add(int index, EaglerButton button) {
			button.bind(EaglerScreen.this);
			buttons.add(index, button);
		}

		@Override
		public EaglerButton remove(int index) {
			return buttons.remove(index);
		}

		@Override
		public void clear() {
			buttons.clear();
		}
	}
}
