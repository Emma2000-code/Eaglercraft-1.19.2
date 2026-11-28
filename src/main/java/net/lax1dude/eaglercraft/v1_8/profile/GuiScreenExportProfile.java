/*
 * Copyright (c) 2024 lax1dude. All Rights Reserved.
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

package net.lax1dude.eaglercraft.v1_8.profile;

import java.io.IOException;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.minecraft.EaglerFolderResourcePack;
import net.lax1dude.eaglercraft.v1_8.minecraft.GuiScreenGenericErrorMessage;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerButton;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen;
import net.minecraft.client.resources.language.I18n;

public class GuiScreenExportProfile extends EaglerScreen {

	private EaglerScreen back;

	private EaglerButton exportProfile;
	private boolean doExportProfile = true;
	private EaglerButton exportSettings;
	private boolean doExportSettings = true;
	private EaglerButton exportServers;
	private boolean doExportServers = true;
	private EaglerButton exportResourcePacks;
	private boolean doExportResourcePacks = false;

	public GuiScreenExportProfile(EaglerScreen back) {
		this.back = back;
	}

	public void initGui() {
		this.buttonList.add(exportProfile = new EaglerButton(2, this.width / 2 - 100, this.height / 4, I18n.get("settingsBackup.export.option.profile") + " " + I18n.get(doExportProfile ? "gui.yes" : "gui.no")));
		this.buttonList.add(exportSettings = new EaglerButton(3, this.width / 2 - 100, this.height / 4 + 25, I18n.get("settingsBackup.export.option.settings") + " " + I18n.get(doExportSettings ? "gui.yes" : "gui.no")));
		this.buttonList.add(exportServers = new EaglerButton(4, this.width / 2 - 100, this.height / 4 + 50, I18n.get("settingsBackup.export.option.servers") + " " + I18n.get(doExportServers ? "gui.yes" : "gui.no")));
		this.buttonList.add(exportResourcePacks = new EaglerButton(5, this.width / 2 - 100, this.height / 4 + 75, I18n.get("settingsBackup.export.option.resourcePacks") + " " + I18n.get(doExportResourcePacks ? "gui.yes" : "gui.no")));
		exportResourcePacks.enabled = EaglerFolderResourcePack.isSupported();
		this.buttonList.add(new EaglerButton(0, this.width / 2 - 100, this.height / 4 + 115, I18n.get("settingsBackup.export.option.export")));
		this.buttonList.add(new EaglerButton(1, this.width / 2 - 100, this.height / 4 + 140, I18n.get("gui.cancel")));
	}

	protected void actionPerformed(EaglerButton par1GuiButton) {
		if(par1GuiButton.id == 0) {
			if(!doExportProfile && !doExportSettings && !doExportServers && !doExportResourcePacks) {
				mc.setScreen(back);
			}else {
				mc.loadingScreen.eaglerShow(I18n.get("settingsBackup.exporting.1"), I18n.get("settingsBackup.exporting.2"));
				try {
					ProfileExporter.exportProfileAndSettings(doExportProfile, doExportSettings, doExportServers, doExportResourcePacks);
					mc.setScreen(back);
				} catch (IOException e) {
					EagRuntime.debugPrintStackTrace(e);
					mc.setScreen(new GuiScreenGenericErrorMessage("settingsBackup.exporting.failed.1", "settingsBackup.exporting.failed.2", back));
				}
			}
		}else if(par1GuiButton.id == 1) {
			mc.setScreen(back);
		}else if(par1GuiButton.id == 2) {
			doExportProfile = !doExportProfile;
			exportProfile.displayString = I18n.get("settingsBackup.export.option.profile") + " " + I18n.get(doExportProfile ? "gui.yes" : "gui.no");
		}else if(par1GuiButton.id == 3) {
			doExportSettings = !doExportSettings;
			exportSettings.displayString = I18n.get("settingsBackup.export.option.settings") + " " + I18n.get(doExportSettings ? "gui.yes" : "gui.no");
		}else if(par1GuiButton.id == 4) {
			doExportServers = !doExportServers;
			exportServers.displayString = I18n.get("settingsBackup.export.option.servers") + " " + I18n.get(doExportServers ? "gui.yes" : "gui.no");
		}else if(par1GuiButton.id == 5) {
			doExportResourcePacks = !doExportResourcePacks;
			exportResourcePacks.displayString = I18n.get("settingsBackup.export.option.resourcePacks") + " " + I18n.get(doExportResourcePacks ? "gui.yes" : "gui.no");
		}
	}

	public void drawScreen(int par1, int par2, float par3) {
		this.drawDefaultBackground();
		this.drawCenteredString(this.fontRendererObj, I18n.get("settingsBackup.export.title"), this.width / 2, this.height / 4 - 25, 16777215);
		super.drawScreen(par1, par2, par3);
	}
}