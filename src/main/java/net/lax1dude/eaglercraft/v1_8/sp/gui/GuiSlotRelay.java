package net.lax1dude.eaglercraft.v1_8.sp.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayManager;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayQuery;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayServer;

class GuiSlotRelay extends ObjectSelectionList<GuiSlotRelay.RelayEntry> {
	final GuiScreenRelay screen;
	final RelayManager relayManager;

	GuiSlotRelay(GuiScreenRelay screen) {
		super(Minecraft.getInstance(), screen.width, screen.height, 32, screen.height - 64, 26);
		this.screen = screen;
		this.relayManager = RelayManager.relayManager;
		setRenderBackground(false);
		setRenderTopAndBottom(false);
		refreshEntries();
	}

	@Override
	public int getRowWidth() {
		return 220;
	}

	void refreshEntriesIfNeeded() {
		if (children().size() != relayManager.count()) {
			refreshEntries();
		}
	}

	void refreshEntries() {
		clearEntries();
		for (int i = 0; i < relayManager.count(); ++i) {
			addEntry(new RelayEntry(i));
		}
		setSelected(screen.selected >= 0 && screen.selected < children().size()
				? children().get(screen.selected) : null);
	}

	final class RelayEntry extends ObjectSelectionList.Entry<RelayEntry> {
		private final int relayIndex;

		private RelayEntry(int relayIndex) {
			this.relayIndex = relayIndex;
		}

		@Override
		public void render(com.mojang.blaze3d.vertex.PoseStack poseStack, int index, int top, int left,
				int rowWidth, int rowHeight, int mouseX, int mouseY, boolean hovered, float partialTicks) {
			RelayServer relay = relayManager.get(relayIndex);
			String comment = relay.comment + (relay.isPrimary() ? " [Default]" : "");
			String pingText;
			int pingColor;
			long ping = relay.getPing();
			if (ping == 0L) {
				pingText = "No Connection";
				pingColor = 0xFFFF5555;
			} else if (ping < 0L) {
				pingText = "Polling...";
				pingColor = 0xFFFFFF55;
			} else if (!relay.getPingCompatible().isCompatible()) {
				pingText = "Incompatible";
				pingColor = 0xFFFF5555;
			} else {
				String pingComment = relay.getPingComment().trim();
				pingText = pingComment.isEmpty() ? ping + "ms" : pingComment;
				pingColor = ping < 150L ? 0xFF55FF55 : ping < 600L ? 0xFFFFFF55 : 0xFFFFAA55;
			}

			GuiComponent.drawString(poseStack, screen.getFontRenderer(), comment, left + 22, top + 2, 0xFFFFFFFF);
			GuiComponent.drawString(poseStack, screen.getFontRenderer(), relay.address, left + 22, top + 12, 0xFF999999);
			GuiComponent.drawString(poseStack, screen.getFontRenderer(), pingText, left + rowWidth - 68, top + 2,
					pingColor);
		}

		@Override
		public boolean mouseClicked(double mouseX, double mouseY, int button) {
			if (button == 0) {
				setSelected(this);
				screen.selected = relayIndex;
				screen.updateButtons();
				return true;
			}
			return false;
		}

		@Override
		public Component getNarration() {
			RelayServer relay = relayManager.get(relayIndex);
			return Component.literal(relay.comment + ", " + relay.address);
		}
	}
}
