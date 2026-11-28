/*
 * Copyright (c) 2022-2024 lax1dude, ayunami2000. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.v1_8.sp.gui;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerButton;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayManager;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayServer;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.ChatFormatting;

public class GuiScreenRelay extends EaglerScreen {

	private final EaglerScreen screen;
	private GuiSlotRelay slots;
	private boolean hasPinged;
	private boolean addingNew = false;
	private boolean deleting = false;
	int selected;

	private EaglerButton deleteRelay;
	private EaglerButton setPrimary;

	private String tooltipString = null;

	private long lastRefresh = 0l;

	public GuiScreenRelay(EaglerScreen screen) {
		this.screen = screen;
	}

	public void initGui() {
		selected = -1;
		buttonList.clear();
		buttonList.add(new EaglerButton(0, this.width / 2 + 54, this.height - 28, 100, 20, I18n.get("gui.done")));
		buttonList.add(new EaglerButton(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.get("networkSettings.add")));
		buttonList.add(deleteRelay = new EaglerButton(2, this.width / 2 - 50, this.height - 52, 100, 20, I18n.get("networkSettings.delete")));
		buttonList.add(setPrimary = new EaglerButton(3, this.width / 2 + 54, this.height - 52, 100, 20, I18n.get("networkSettings.default")));
		buttonList.add(new EaglerButton(4, this.width / 2 - 50, this.height - 28, 100, 20, I18n.get("networkSettings.refresh")));
		buttonList.add(new EaglerButton(5, this.width / 2 - 154, this.height - 28, 100, 20, I18n.get("networkSettings.loadDefaults")));
		buttonList.add(new EaglerButton(6, this.width - 100, 0, 100, 20, I18n.get("networkSettings.downloadRelay")));
		updateButtons();
		this.slots = new GuiSlotRelay(this);
		this.addWidget(slots);
		if(!hasPinged) {
			hasPinged = true;
			slots.relayManager.ping();
		}
	}

	void updateButtons() {
		if(selected < 0) {
			deleteRelay.enabled = false;
			setPrimary.enabled = false;
		}else {
			deleteRelay.enabled = true;
			setPrimary.enabled = true;
		}
	}

	protected void actionPerformed(EaglerButton btn) {
		if(btn.id == 0) {
			RelayManager.relayManager.save();
			mc.setScreen(screen);
		} else if(btn.id == 1) {
			addingNew = true;
			mc.setScreen(new GuiScreenAddRelay(this));
		} else if(btn.id == 2) {
			if(selected >= 0) {
				RelayServer srv = RelayManager.relayManager.get(selected);
				final int selectedIndex = selected;
				mc.setScreen(new ConfirmScreen(confirmed -> confirmClicked(confirmed, selectedIndex),
						Component.literal(I18n.get("networkSettings.delete")),
						Component.literal(I18n.get("addRelay.removeText1") + ChatFormatting.GRAY + " '"
								+ srv.comment + "' (" + srv.address + ")")));
				deleting = true;
			}
		} else if(btn.id == 3) {
			if(selected >= 0) {
				slots.relayManager.setPrimary(selected);
				selected = 0;
				slots.refreshEntries();
			}
		} else if(btn.id == 4) {
			long millis = EagRuntime.steadyTimeMillis();
			if(millis - lastRefresh > 700l) {
				lastRefresh = millis;
				slots.relayManager.ping();
			}
			lastRefresh += 60l;
		} else if(btn.id == 5) {
			slots.relayManager.loadDefaults();
			slots.refreshEntries();
			long millis = EagRuntime.steadyTimeMillis();
			if(millis - lastRefresh > 700l) {
				lastRefresh = millis;
				slots.relayManager.ping();
			}
			lastRefresh += 60l;
		} else if(btn.id == 6) {
			EagRuntime.downloadFileWithName("EaglerSPRelay.zip", EagRuntime.getRequiredResourceBytes("relay_download.zip"));
		}
	}

	public void updateScreen() {
		slots.relayManager.update();
		slots.refreshEntriesIfNeeded();
	}

	private int mx = 0;
	private int my = 0;

	int getFrameMouseX() {
		return mx;
	}

	int getFrameMouseY() {
		return my;
	}

	public void drawScreen(int par1, int par2, float par3) {
		mx = par1;
		my = par2;
		drawDefaultBackground();
		slots.render(poseStack(), par1, par2, par3);

		if(tooltipString != null) {
			int ww = fontRendererObj.getStringWidth(tooltipString);
			drawRect(par1 + 1, par2 - 14, par1 + ww + 7, par2 - 2, 0xC0000000);
			drawString(fontRendererObj, tooltipString, par1 + 4, par2 - 12, 0xFF999999);
			tooltipString = null;
		}

		this.drawCenteredString(fontRendererObj, I18n.get("networkSettings.title"), this.width / 2, 16, 16777215);

		String str = I18n.get("networkSettings.relayTimeout") + " "
				+ RelayManager.relayManager.getRelayTimeoutSeconds();
		int w = fontRendererObj.getStringWidth(str);
		this.drawString(fontRendererObj, str, 3, 3, 0xDDDDDD);

		GlStateManager.pushMatrix();
		GlStateManager.translate(w + 7, 4, 0.0f);
		GlStateManager.scale(0.75f, 0.75f, 0.75f);
		str = ChatFormatting.UNDERLINE + I18n.get("networkSettings.relayTimeoutChange");
		int w2 = fontRendererObj.getStringWidth(str);
		boolean b = par1 > w + 5 && par1 < w + 7 + w2 * 3 / 4 && par2 > 3 && par2 < 11;
		if(b) Mouse.showCursor(EnumCursorType.HAND);
		this.drawString(fontRendererObj, ChatFormatting.UNDERLINE + I18n.get("networkSettings.relayTimeoutChange"), 0, 0, b ? 0xCCCCCC : 0x999999);
		GlStateManager.popMatrix();

		super.drawScreen(par1, par2, par3);
	}

	protected void mouseClicked(int par1, int par2, int par3) {
		if(par3 == 0) {
			String str = I18n.get("networkSettings.relayTimeout") + " "
					+ RelayManager.relayManager.getRelayTimeoutSeconds();
			int w = fontRendererObj.getStringWidth(str);
			str = I18n.get("networkSettings.relayTimeoutChange");
			int w2 = fontRendererObj.getStringWidth(str);
			if(par1 > w + 5 && par1 < w + 7 + w2 * 3 / 4 && par2 > 3 && par2 < 11) {
				this.mc.setScreen(new GuiScreenChangeRelayTimeout(this));
				net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen.playButtonPressSound(this.mc);
			}
		}
	}

	void setToolTip(String str) {
		tooltipString = str;
	}

	String addNewName;
	String addNewAddr;
	boolean addNewPrimary;

	public void confirmClicked(boolean par1, int par2) {
		if(par1) {
			if(addingNew) {
				RelayManager.relayManager.addNew(addNewAddr, addNewName, addNewPrimary);
				addNewAddr = null;
				addNewName = null;
				addNewPrimary = false;
				selected = -1;
				updateButtons();
				slots.refreshEntries();
			}else if(deleting) {
				RelayManager.relayManager.remove(par2);
				selected = -1;
				updateButtons();
				slots.refreshEntries();
			}
		}
		addingNew = false;
		deleting = false;
		this.mc.setScreen(this);
	}

}