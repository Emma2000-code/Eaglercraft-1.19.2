package net.lax1dude.eaglercraft.v1_8.sp.gui;

import net.lax1dude.eaglercraft.v1_8.gui.EaglerButton;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayManager;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.language.I18n;

public class GuiScreenChangeRelayTimeout extends EaglerScreen {

	private final EaglerScreen parent;
	private int timeoutSeconds;
	private String title;

	public GuiScreenChangeRelayTimeout(EaglerScreen parent) {
		this.parent = parent;
	}

	@Override
	public void initGui() {
		title = I18n.get("networkSettings.relayTimeoutTitle");
		timeoutSeconds = RelayManager.relayManager.getRelayTimeoutSeconds();
		buttonList.clear();
		buttonList.add(new EaglerButton(0, width / 2 - 100, height / 3 + 55, I18n.get("gui.done")));
		buttonList.add(new EaglerButton(1, width / 2 - 100, height / 3 + 85, I18n.get("gui.cancel")));
		addRenderableWidget(new AbstractSliderButton(width / 2 - 100, height / 3 + 10, 200, 20,
				Component.literal(timeoutSeconds + "s"), (timeoutSeconds - 1) / 14.0D) {
			@Override
			protected void updateMessage() {
				timeoutSeconds = (int)(this.value * 14.0D) + 1;
				this.setMessage(Component.literal(timeoutSeconds + "s"));
			}

			@Override
			protected void applyValue() {
				timeoutSeconds = (int)(this.value * 14.0D) + 1;
			}
		});
	}

	@Override
	protected void actionPerformed(EaglerButton button) {
		if (button.id == 0) {
			RelayManager.relayManager.setRelayTimeoutSeconds(timeoutSeconds);
			RelayManager.relayManager.save();
			mc.setScreen(parent);
		} else if (button.id == 1) {
			mc.setScreen(parent);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawBackground(0);
		drawCenteredString(fontRendererObj, title, width / 2, height / 3 - 20, 0xFFFFFF);
	}
}
