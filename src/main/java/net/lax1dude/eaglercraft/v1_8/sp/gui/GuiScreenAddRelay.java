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
import net.lax1dude.eaglercraft.v1_8.Keyboard;
import net.lax1dude.eaglercraft.v1_8.sp.relay.RelayManager;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerButton;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.language.I18n;

public class GuiScreenAddRelay extends EaglerScreen {

	/** This GUI's parent GUI. */
	private GuiScreenRelay parentGui;
	private EditBox serverAddress;
	private EditBox serverName;

	public GuiScreenAddRelay(GuiScreenRelay par1GuiScreen) {
		this.parentGui = par1GuiScreen;
	}

	/**
	 * Called from the main game loop to update the screen.
	 */
	public void updateScreen() {
		this.serverName.tick();
		this.serverAddress.tick();
	}

	/**
	 * Adds the buttons (and other controls) to the screen in question.
	 */
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		this.buttonList.clear();
		this.parentGui.addNewName = RelayManager.relayManager.makeNewRelayName();
		this.parentGui.addNewAddr = "";
		this.parentGui.addNewPrimary = RelayManager.relayManager.count() == 0;
		int sslOff = EagRuntime.requireSSL() ? 36 : 0;
		this.buttonList.add(new EaglerButton(0, this.width / 2 - 100, this.height / 4 + 96 + 12 + sslOff, I18n.get("addRelay.add")));
		this.buttonList.add(new EaglerButton(1, this.width / 2 - 100, this.height / 4 + 120 + 12 + sslOff, I18n.get("gui.cancel")));
		this.buttonList.add(new EaglerButton(2, this.width / 2 - 100, 142, I18n.get("addRelay.primary") + ": " + (this.parentGui.addNewPrimary ? I18n.get("gui.yes") : I18n.get("gui.no"))));
		this.serverName = this.addRenderableWidget(new EditBox(this.font, this.width / 2 - 100, 106, 200, 20,
				Component.empty()));
		this.serverAddress = this.addRenderableWidget(new EditBox(this.font, this.width / 2 - 100, 66, 200, 20,
				Component.empty()));
		this.serverAddress.setMaxLength(128);
		this.serverName.setResponder(text -> updateAddButton());
		this.serverAddress.setResponder(text -> updateAddButton());
		this.setFocused(this.serverAddress);
		this.serverName.setValue(this.parentGui.addNewName);
		updateAddButton();
	}

	private void updateAddButton() {
		((EaglerButton)this.buttonList.get(0)).enabled = !this.serverAddress.getValue().isEmpty()
				&& !this.serverName.getValue().isEmpty();
	}

	/**
	 * Called when the screen is unloaded. Used to disable keyboard repeat events
	 */
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	/**
	 * Fired when a control is clicked. This is the equivalent of
	 * ActionListener.actionPerformed(ActionEvent e).
	 */
	protected void actionPerformed(EaglerButton par1GuiButton) {
		if (par1GuiButton.enabled) {
			if (par1GuiButton.id == 1) {
				this.parentGui.confirmClicked(false, 0);
			} else if (par1GuiButton.id == 0) {
				this.parentGui.addNewName = this.serverName.getValue();
				this.parentGui.addNewAddr = this.serverAddress.getValue();
				this.parentGui.confirmClicked(true, 0);
			} else if (par1GuiButton.id == 2) {
				this.parentGui.addNewPrimary = !this.parentGui.addNewPrimary;
				((EaglerButton) this.buttonList.get(2)).displayString = I18n.get("addRelay.primary") + ": " + (this.parentGui.addNewPrimary ? I18n.get("gui.yes") : I18n.get("gui.no"));
			}
		}
	}

	/**
	 * Fired when a key is typed. This is the equivalent of
	 * KeyListener.keyTyped(KeyEvent e).
	 */
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == 257 || keyCode == 335) {
			this.actionPerformed((EaglerButton) this.buttonList.get(0));
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	/**
	 * Draws the screen and all the components in it.
	 */
	public void drawScreen(int par1, int par2, float par3) {
		this.drawBackground(0);
		this.drawCenteredString(this.fontRendererObj, I18n.get("addRelay.title"), this.width / 2, 17, 16777215);
		this.drawString(this.fontRendererObj, I18n.get("addRelay.address"), this.width / 2 - 100, 53, 10526880);
		this.drawString(this.fontRendererObj, I18n.get("addRelay.name"), this.width / 2 - 100, 94, 10526880);
		if(EagRuntime.requireSSL()) {
			this.drawCenteredString(this.fontRendererObj, I18n.get("addServer.SSLWarn1"), this.width / 2, 169, 0xccccff);
			this.drawCenteredString(this.fontRendererObj, I18n.get("addServer.SSLWarn2"), this.width / 2, 181, 0xccccff);
		}
		super.drawScreen(par1, par2, par3);
	}

	public boolean blockPTTKey() {
		return this.serverName.isFocused() || this.serverAddress.isFocused();
	}

	@Override
	public boolean showCopyPasteButtons() {
		return this.serverName.isFocused() || this.serverAddress.isFocused();
	}

}